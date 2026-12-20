package com.wms.dataaccess.postgresql;

import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import com.wms.business.transactions.IUnitOfWorkExecutor;
import com.wms.business.repositories.ICompanyRepository;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.repositories.IMembershipRepository;
import com.wms.business.identity.PasswordHasher;
import com.wms.business.repositories.ICategoryRepository;
import com.wms.business.repositories.IUnitOfMeasurementRepository;
import com.wms.business.repositories.IProductRepository;
import com.wms.business.repositories.IWarehouseRepository;
import com.wms.business.repositories.IInventoryRepository;
import com.wms.business.repositories.IPurchaseRepository;
import com.wms.business.repositories.ISalesRepository;
import com.wms.business.repositories.ITradingPartnerRepository;
import com.wms.dataaccess.DataAccessFactory;
import com.wms.dataaccess.DatabaseConfiguration;

public final class PostgreSqlDataAccessFactory extends DataAccessFactory {
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 30;

    private final HikariDataSource dataSource;
    private final EntityManagerFactory entityManagerFactory;
    private final TransactionAdmissionGate admissionGate;
    private final PostgreSqlUnitOfWorkExecutor executor;
    private final ReentrantLock shutdownLock = new ReentrantLock();
    private final AtomicBoolean entityManagerFactoryClosed = new AtomicBoolean();
    private final AtomicBoolean dataSourceClosed = new AtomicBoolean();

    PostgreSqlDataAccessFactory(
        HikariDataSource dataSource,
        EntityManagerFactory entityManagerFactory,
        TransactionAdmissionGate admissionGate
    ) {
        this.dataSource = dataSource;
        this.entityManagerFactory = entityManagerFactory;
        this.admissionGate = admissionGate;
        this.executor = new PostgreSqlUnitOfWorkExecutor(entityManagerFactory, admissionGate);
    }

    public static PostgreSqlDataAccessFactory initialize(DatabaseConfiguration configuration) {
        HikariDataSource dataSource = null;
        EntityManagerFactory entityManagerFactory = null;
        LocalContainerEntityManagerFactoryBean entityManagerFactoryBean = null;

        try {
            HikariConfig hikariConfig = new HikariConfig();
            hikariConfig.setJdbcUrl(configuration.jdbcUrl());
            hikariConfig.setUsername(configuration.username());
            hikariConfig.setPassword(configuration.password());
            hikariConfig.setPoolName("warehouse-management");
            dataSource = new HikariDataSource(hikariConfig);

            Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();

            LocalContainerEntityManagerFactoryBean emfb =
                new LocalContainerEntityManagerFactoryBean();
            entityManagerFactoryBean = emfb;
            JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();

            emfb.setPersistenceUnitName("warehouse-management");
            emfb.setDataSource(dataSource);
            emfb.setJpaVendorAdapter(vendorAdapter);
            emfb.setPackagesToScan("com.wms");

            Properties jpaProperties = new Properties();
                    jpaProperties.setProperty("hibernate.hbm2ddl.auto", "validate");
            jpaProperties.setProperty("hibernate.jdbc.time_zone", "UTC");
            emfb.setJpaProperties(jpaProperties);

            emfb.afterPropertiesSet();
            entityManagerFactory = emfb.getObject();
            if (entityManagerFactory == null) {
                throw new IllegalStateException("EntityManagerFactory initialization returned null");
            }

            return new PostgreSqlDataAccessFactory(
                dataSource,
                entityManagerFactory,
                new TransactionAdmissionGate());
        } catch (Throwable initializationFailure) {
            if (entityManagerFactory != null) {
                try {
                    entityManagerFactory.close();
                } catch (Throwable closeFailure) {
                    initializationFailure.addSuppressed(closeFailure);
                }
            } else if (entityManagerFactoryBean != null) {
                try {
                    entityManagerFactoryBean.destroy();
                } catch (Throwable closeFailure) {
                    initializationFailure.addSuppressed(closeFailure);
                }
            }

            if (dataSource != null) {
                try {
                    dataSource.close();
                } catch (Throwable closeFailure) {
                    initializationFailure.addSuppressed(closeFailure);
                }
            }

            if (initializationFailure instanceof RuntimeException runtimeFailure) {
                throw runtimeFailure;
            }
            if (initializationFailure instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("Persistence initialization failed", initializationFailure);
        }
    }

    @Override
    public IUnitOfWorkExecutor createUnitOfWorkExecutor() {
        return executor;
    }

    @Override
    public ICompanyRepository createCompanyRepository() {
        return new PostgreSqlCompanyRepository();
    }

    @Override
    public IUserRepository createUserRepository() {
        return new PostgreSqlUserRepository();
    }

    @Override
    public IMembershipRepository createMembershipRepository() {
        return new PostgreSqlMembershipRepository();
    }

    @Override
    public PasswordHasher createPasswordHasher() {
        return new BCryptPasswordHasher();
    }

    @Override
    public ICategoryRepository createCategoryRepository() {
        return new PostgreSqlCategoryRepository();
    }

    @Override
    public IUnitOfMeasurementRepository createUnitOfMeasurementRepository() {
        return new PostgreSqlUnitOfMeasurementRepository();
    }

    @Override
    public IProductRepository createProductRepository() {
        return new PostgreSqlProductRepository();
    }

    @Override public IWarehouseRepository createWarehouseRepository(){return new PostgreSqlOperationsRepository();}
    @Override public IInventoryRepository createInventoryRepository(){return new PostgreSqlOperationsRepository();}
    @Override public IPurchaseRepository createPurchaseRepository(){return new PostgreSqlOperationsRepository();}
    @Override public ISalesRepository createSalesRepository(){return new PostgreSqlOperationsRepository();}
    @Override public ITradingPartnerRepository createTradingPartnerRepository(){return new PostgreSqlOperationsRepository();}

    @Override
    public void shutdown() {
        shutdownLock.lock();
        try {
            if (entityManagerFactoryClosed.get() && dataSourceClosed.get()) {
                return;
            }

            try {
                boolean drained = admissionGate.beginShutdownAndWait(
                    SHUTDOWN_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS);
                if (!drained) {
                    throw new IllegalStateException("Persistence shutdown timed out with active operations");
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Persistence shutdown interrupted", interrupted);
            }

            Throwable closeFailure = null;

            if (!entityManagerFactoryClosed.get()) {
                try {
                    entityManagerFactory.close();
                    entityManagerFactoryClosed.set(true);
                } catch (Throwable emfFailure) {
                    closeFailure = emfFailure;
                }
            }

            if (!dataSourceClosed.get()) {
                try {
                    dataSource.close();
                    dataSourceClosed.set(true);
                } catch (Throwable dataSourceFailure) {
                    if (closeFailure == null) {
                        closeFailure = dataSourceFailure;
                    } else {
                        closeFailure.addSuppressed(dataSourceFailure);
                    }
                }
            }

            if (closeFailure instanceof RuntimeException runtimeFailure) {
                throw runtimeFailure;
            }
            if (closeFailure instanceof Error error) {
                throw error;
            }
            if (closeFailure != null) {
                throw new IllegalStateException("Persistence resource close failed", closeFailure);
            }
        } finally {
            shutdownLock.unlock();
        }
    }
}
