package com.wms.transactions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import com.wms.dataaccess.postgresql.TransactionAdmissionGate;

class TransactionAdmissionGateTest {
    @Test
    void rejectsAdmissionAfterShutdownBegins() throws Exception {
        TransactionAdmissionGate gate = new TransactionAdmissionGate();
        assertNotNull(gate.tryBegin());

        assertFalse(gate.beginShutdownAndWait(1, TimeUnit.NANOSECONDS));
        assertNull(gate.tryBegin());
    }

    @Test
    void admissionAndShutdownRemainConsistentAcrossConcurrentCalls() throws Exception {
        TransactionAdmissionGate gate = new TransactionAdmissionGate();
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);

        var operations = new java.util.ArrayList<java.util.concurrent.Future<TransactionAdmissionGate.ReleaseHandle>>();
        for (int i = 0; i < 50; i++) {
            operations.add(executor.submit(() -> {
                start.await();
                return gate.tryBegin();
            }));
        }

        start.countDown();

        for (var operation : operations) {
            TransactionAdmissionGate.ReleaseHandle handle = operation.get();
            if (handle != null) {
                handle.release();
            }
        }

        assertTrue(gate.beginShutdownAndWait(1, TimeUnit.SECONDS));
        executor.shutdownNow();
        assertNull(gate.tryBegin());
    }

    @Test
    void releaseHandleIsExactlyOnce() throws Exception {
        TransactionAdmissionGate gate = new TransactionAdmissionGate();
        TransactionAdmissionGate.ReleaseHandle handle = gate.tryBegin();

        handle.release();
        handle.release();

        assertTrue(gate.beginShutdownAndWait(1, TimeUnit.SECONDS));
    }
}
