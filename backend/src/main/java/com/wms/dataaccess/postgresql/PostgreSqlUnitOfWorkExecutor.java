package com.wms.dataaccess.postgresql;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceException;
import org.hibernate.HibernateException;
import com.wms.business.transactions.IUnitOfWorkExecutor;
import com.wms.business.transactions.StorageException;
import com.wms.business.transactions.UnitOfWorkOperation;

public final class PostgreSqlUnitOfWorkExecutor implements IUnitOfWorkExecutor {
    private final EntityManagerFactory entityManagerFactory;
    private final TransactionAdmissionGate admissionGate;

    public PostgreSqlUnitOfWorkExecutor(
        EntityManagerFactory entityManagerFactory,
        TransactionAdmissionGate admissionGate
    ) {
        this.entityManagerFactory = entityManagerFactory;
        this.admissionGate = admissionGate;
    }

    @Override
    public <T> T execute(UnitOfWorkOperation<T> operation) throws Exception {
        TransactionAdmissionGate.ReleaseHandle releaseHandle = admissionGate.tryBegin();
        if (releaseHandle == null) {
            throw new StorageException("Application is shutting down", null);
        }

        PostgreSqlUnitOfWork unitOfWork = null;
        T result = null;
        Throwable failure = null;

        try {
            unitOfWork = PostgreSqlUnitOfWork.begin(entityManagerFactory);
            result = operation.execute(unitOfWork);
            unitOfWork.commit();
        } catch (Throwable operationFailure) {
            failure = operationFailure;

            if (unitOfWork != null && unitOfWork.isActive()) {
                try {
                    unitOfWork.rollback();
                } catch (Throwable rollbackFailure) {
                    operationFailure.addSuppressed(rollbackFailure);
                }
            }
        } finally {
            if (unitOfWork != null) {
                try {
                    unitOfWork.close();
                } catch (Throwable closeFailure) {
                    if (failure != null) {
                        failure.addSuppressed(closeFailure);
                    } else {
                        failure = closeFailure;
                    }
                }
            }
            releaseHandle.release();
        }

        if (failure != null) {
            Throwable translated = translate(failure);
            throwFailure(translated);
        }

        return result;
    }

    private Throwable translate(Throwable failure) {
        if(failure instanceof org.hibernate.exception.ConstraintViolationException) {
            return new com.wms.business.errors.ConflictException("Record conflicts with an existing record or referenced data");
        }
        if (failure instanceof StorageException) {
            return failure;
        }
        if (failure instanceof PersistenceException || failure instanceof HibernateException) {
            return new StorageException("PostgreSQL operation failed", failure);
        }
        return failure;
    }

    private void throwFailure(Throwable failure) throws Exception {
        if (failure instanceof Exception exception) {
            throw exception;
        }
        if (failure instanceof Error error) {
            throw error;
        }
        throw new StorageException("Unexpected storage failure", failure);
    }
}
