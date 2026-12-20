package com.wms.dataaccess.postgresql;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class TransactionAdmissionGate {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition drained = lock.newCondition();
    private int activeOperations;
    private boolean closing;

    public ReleaseHandle tryBegin() {
        lock.lock();
        try {
            if (closing) {
                return null;
            }
            activeOperations++;
            return new ReleaseHandle(this);
        } finally {
            lock.unlock();
        }
    }

    public boolean beginShutdownAndWait(long timeout, TimeUnit unit) throws InterruptedException {
        lock.lock();
        try {
            closing = true;
            long remainingNanos = unit.toNanos(timeout);
            while (activeOperations > 0 && remainingNanos > 0) {
                remainingNanos = drained.awaitNanos(remainingNanos);
            }
            return activeOperations == 0;
        } finally {
            lock.unlock();
        }
    }

    private void release() {
        lock.lock();
        try {
            if (activeOperations <= 0) {
                throw new IllegalStateException("Active operation count cannot become negative");
            }
            activeOperations--;
            if (activeOperations == 0) {
                drained.signalAll();
            }
        } finally {
            lock.unlock();
        }
    }

    public static final class ReleaseHandle {
        private final TransactionAdmissionGate gate;
        private final AtomicBoolean released = new AtomicBoolean();

        private ReleaseHandle(TransactionAdmissionGate gate) {
            this.gate = gate;
        }

        public void release() {
            if (released.compareAndSet(false, true)) {
                gate.release();
            }
        }
    }
}
