package com.wms.dataaccess.postgresql;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;

import com.wms.dataaccess.postgresql.PostgreSqlUnitOfWork;

class PostgreSqlUnitOfWorkTest {
    @Test
    void startsAndCommitsItsOperationTransaction() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);

        PostgreSqlUnitOfWork unitOfWork = PostgreSqlUnitOfWork.begin(factory);
        unitOfWork.commit();
        unitOfWork.close();

        verify(transaction).begin();
        verify(transaction).commit();
        verify(entityManager).close();
    }

    @Test
    void rejectsCommitAfterClose() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);

        PostgreSqlUnitOfWork unitOfWork = PostgreSqlUnitOfWork.begin(factory);
        unitOfWork.close();

        assertThrows(IllegalStateException.class, unitOfWork::commit);
    }

    @Test
    void commitFailureAttemptsRollbackAndPreservesFailure() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);
        RuntimeException commitFailure = new RuntimeException("commit failed");

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        doThrow(commitFailure).when(transaction).commit();

        PostgreSqlUnitOfWork unitOfWork = PostgreSqlUnitOfWork.begin(factory);

        RuntimeException thrown = assertThrows(RuntimeException.class, unitOfWork::commit);
        assertSame(commitFailure, thrown);
        verify(transaction).rollback();
    }

    @Test
    void closePreservesRollbackAndCloseFailures() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);
        RuntimeException rollbackFailure = new RuntimeException("rollback failed");
        RuntimeException closeFailure = new RuntimeException("close failed");

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);
        when(transaction.isActive()).thenReturn(true);
        doThrow(rollbackFailure).when(transaction).rollback();
        doThrow(closeFailure).when(entityManager).close();

        PostgreSqlUnitOfWork unitOfWork = PostgreSqlUnitOfWork.begin(factory);

        RuntimeException thrown = assertThrows(RuntimeException.class, unitOfWork::close);
        assertSame(rollbackFailure, thrown);
        assertSame(closeFailure, thrown.getSuppressed()[0]);
    }

    @Test
    void closeIsIdempotent() {
        EntityManagerFactory factory = mock(EntityManagerFactory.class);
        EntityManager entityManager = mock(EntityManager.class);
        EntityTransaction transaction = mock(EntityTransaction.class);

        when(factory.createEntityManager()).thenReturn(entityManager);
        when(entityManager.getTransaction()).thenReturn(transaction);

        PostgreSqlUnitOfWork unitOfWork = PostgreSqlUnitOfWork.begin(factory);
        unitOfWork.close();
        unitOfWork.close();

        verify(entityManager).close();
    }
}
