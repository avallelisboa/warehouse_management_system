package com.wms.dataaccess.postgresql;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import com.wms.business.transactions.IUnitOfWork;

public final class PostgreSqlUnitOfWork implements IUnitOfWork {
    private enum State {
        ACTIVE,
        COMMITTED,
        ROLLED_BACK,
        CLOSED
    }

    private final EntityManager entityManager;
    private final EntityTransaction transaction;
    private State state;

    private PostgreSqlUnitOfWork(EntityManager entityManager) {
        this.entityManager = entityManager;
        this.transaction = entityManager.getTransaction();
        this.state = State.ACTIVE;
    }

    static PostgreSqlUnitOfWork begin(EntityManagerFactory entityManagerFactory) {
        EntityManager entityManager = null;

        try {
            entityManager = entityManagerFactory.createEntityManager();
            entityManager.getTransaction().begin();
            return new PostgreSqlUnitOfWork(entityManager);
        } catch (Throwable startupFailure) {
            if (entityManager != null) {
                rollbackAndClose(entityManager, startupFailure);
            }
            if (startupFailure instanceof RuntimeException runtimeFailure) {
                throw runtimeFailure;
            }
            if (startupFailure instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Transaction initialization failed", startupFailure);
        }
    }

    public EntityManager entityManager() {
        requireActive();
        return entityManager;
    }

    public boolean isActive() {
        return state == State.ACTIVE;
    }

    void commit() {
        requireActive();

        try {
            transaction.commit();
            state = State.COMMITTED;
        } catch (Throwable commitFailure) {
            try {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
            } catch (Throwable rollbackFailure) {
                commitFailure.addSuppressed(rollbackFailure);
            }
            state = State.ROLLED_BACK;

            if (commitFailure instanceof RuntimeException runtimeFailure) {
                throw runtimeFailure;
            }
            if (commitFailure instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Transaction commit failed", commitFailure);
        }
    }

    void rollback() {
        requireActive();

        try {
            if (transaction.isActive()) {
                transaction.rollback();
            }
        } catch (Throwable rollbackFailure) {
            state = State.ROLLED_BACK;
            throw asRuntimeOrError(rollbackFailure);
        } finally {
            state = State.ROLLED_BACK;
        }
    }

    void close() {
        if (state == State.CLOSED) {
            return;
        }

        Throwable cleanupFailure = null;

        if (state == State.ACTIVE) {
            try {
                rollback();
            } catch (Throwable rollbackFailure) {
                cleanupFailure = rollbackFailure;
            }
        }

        try {
            entityManager.close();
        } catch (Throwable closeFailure) {
            if (cleanupFailure == null) {
                cleanupFailure = closeFailure;
            } else {
                cleanupFailure.addSuppressed(closeFailure);
            }
        } finally {
            state = State.CLOSED;
        }

        if (cleanupFailure instanceof RuntimeException runtimeFailure) {
            throw runtimeFailure;
        }
        if (cleanupFailure instanceof Error error) {
            throw error;
        }
        if (cleanupFailure != null) {
            throw new IllegalStateException("Transaction close failed", cleanupFailure);
        }
    }

    private static RuntimeException asRuntimeOrError(Throwable failure) {
        if (failure instanceof RuntimeException runtimeFailure) {
            return runtimeFailure;
        }
        if (failure instanceof Error error) {
            throw error;
        }
        return new IllegalStateException("Transaction operation failed", failure);
    }

    private void requireActive() {
        if (state != State.ACTIVE) {
            throw new IllegalStateException("Unit of Work is invalid in state " + state);
        }
    }

    private static void rollbackAndClose(EntityManager entityManager, Throwable original) {
        try {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
        } catch (Throwable rollbackFailure) {
            original.addSuppressed(rollbackFailure);
        }

        try {
            entityManager.close();
        } catch (Throwable closeFailure) {
            original.addSuppressed(closeFailure);
        }
    }
}
