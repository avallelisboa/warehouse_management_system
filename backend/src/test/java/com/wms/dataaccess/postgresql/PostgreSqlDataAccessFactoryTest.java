package com.wms.dataaccess.postgresql;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;

class PostgreSqlDataAccessFactoryTest {
    @Test
    void retriesEntityManagerFactoryCloseAfterPartialFailure() throws Exception {
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
        TransactionAdmissionGate admissionGate = mock(TransactionAdmissionGate.class);

        when(admissionGate.beginShutdownAndWait(30, java.util.concurrent.TimeUnit.SECONDS))
            .thenReturn(true);

        RuntimeException firstCloseFailure = new RuntimeException("emf close failed");
        doThrow(firstCloseFailure).doNothing().when(entityManagerFactory).close();

        PostgreSqlDataAccessFactory factory = new PostgreSqlDataAccessFactory(
            dataSource,
            entityManagerFactory,
            admissionGate);

        assertThrows(RuntimeException.class, factory::shutdown);
        factory.shutdown();

        verify(entityManagerFactory, org.mockito.Mockito.times(2)).close();
        verify(dataSource).close();
    }

    @Test
    void retriesDataSourceCloseAfterPartialFailure() throws Exception {
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
        TransactionAdmissionGate admissionGate = mock(TransactionAdmissionGate.class);

        when(admissionGate.beginShutdownAndWait(30, java.util.concurrent.TimeUnit.SECONDS))
            .thenReturn(true);

        RuntimeException firstCloseFailure = new RuntimeException("data source close failed");
        doThrow(firstCloseFailure).doNothing().when(dataSource).close();

        PostgreSqlDataAccessFactory factory = new PostgreSqlDataAccessFactory(
            dataSource,
            entityManagerFactory,
            admissionGate);

        assertThrows(RuntimeException.class, factory::shutdown);
        factory.shutdown();

        verify(entityManagerFactory).close();
        verify(dataSource, org.mockito.Mockito.times(2)).close();
    }

    @Test
    void timeoutRejectsResourceClosureAndAllowsRetry() throws Exception {
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
        TransactionAdmissionGate admissionGate = mock(TransactionAdmissionGate.class);

        when(admissionGate.beginShutdownAndWait(30, java.util.concurrent.TimeUnit.SECONDS))
            .thenReturn(false, true);

        PostgreSqlDataAccessFactory factory = new PostgreSqlDataAccessFactory(
            dataSource,
            entityManagerFactory,
            admissionGate);

        assertThrows(IllegalStateException.class, factory::shutdown);
        factory.shutdown();

        verify(entityManagerFactory).close();
        verify(dataSource).close();
    }

    @Test
    void interruptionPreservesInterruptFlagAndDoesNotCloseResources() throws Exception {
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);
        TransactionAdmissionGate admissionGate = mock(TransactionAdmissionGate.class);

        when(admissionGate.beginShutdownAndWait(30, java.util.concurrent.TimeUnit.SECONDS))
            .thenThrow(new InterruptedException("shutdown interrupted"));

        PostgreSqlDataAccessFactory factory = new PostgreSqlDataAccessFactory(
            dataSource,
            entityManagerFactory,
            admissionGate);

        assertThrows(IllegalStateException.class, factory::shutdown);
        assertTrue(Thread.currentThread().isInterrupted());

        Thread.interrupted();
        verify(entityManagerFactory, never()).close();
        verify(dataSource, never()).close();
    }
}
