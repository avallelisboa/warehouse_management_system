package com.wms.dataaccess.postgresql;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;

import com.wms.dataaccess.postgresql.PostgreSqlUnitOfWorkExecutor;
import com.wms.dataaccess.postgresql.TransactionAdmissionGate;

class PostgreSqlUnitOfWorkExecutorTest {
    @Test
    void preservesOriginalOperationFailureDuringRollbackAndClose() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);

        IllegalStateException operationFailure =
            new IllegalStateException("operation failed");

        PostgreSqlUnitOfWorkExecutor executor =
            new PostgreSqlUnitOfWorkExecutor(factory, new TransactionAdmissionGate());

        IllegalStateException thrown = assertThrows(IllegalStateException.class, () ->
            executor.execute(unitOfWork -> {
                throw operationFailure;
            }));

        assertInstanceOf(IllegalStateException.class, thrown);
    }

    @Test
    void preservesOriginalErrorAndAddsCleanupFailures() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);

        AssertionError operationError = new AssertionError("operation error");
        RuntimeException rollbackFailure = new RuntimeException("rollback failed");
        RuntimeException closeFailure = new RuntimeException("close failed");
        doThrow(rollbackFailure).when(transaction).rollback();
        doThrow(closeFailure).when(entityManager).close();

        PostgreSqlUnitOfWorkExecutor executor =
            new PostgreSqlUnitOfWorkExecutor(factory, new TransactionAdmissionGate());

        AssertionError thrown = assertThrows(AssertionError.class, () ->
            executor.execute(unitOfWork -> {
                throw operationError;
            }));

        assertSame(operationError, thrown);
        assertSame(rollbackFailure, thrown.getSuppressed()[0]);
        assertSame(closeFailure, thrown.getSuppressed()[1]);
    }

    @Test
    void transactionInitializationFailureClosesCreatedEntityManager() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);
        RuntimeException initializationFailure = new RuntimeException("begin failed");

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        doThrow(initializationFailure).when(transaction).begin();

        PostgreSqlUnitOfWorkExecutor executor =
            new PostgreSqlUnitOfWorkExecutor(factory, new TransactionAdmissionGate());

        RuntimeException thrown = assertThrows(RuntimeException.class, () ->
            executor.execute(unitOfWork -> null));

        assertSame(initializationFailure, thrown);
    }
}
