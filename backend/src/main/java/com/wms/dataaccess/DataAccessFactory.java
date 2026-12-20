package com.wms.dataaccess;

import com.wms.business.transactions.IUnitOfWorkExecutor;

public abstract class DataAccessFactory {
    private static volatile DataAccessFactory instance;

    public static synchronized void initialize(DataAccessProvider provider, DatabaseConfiguration configuration) {
        if (instance != null) {
            throw new IllegalStateException("DataAccessFactory already initialized");
        }

        instance = switch (provider) {
            case POSTGRESQL -> com.wms.dataaccess.postgresql.PostgreSqlDataAccessFactory.initialize(configuration);
        };
    }

    public static DataAccessFactory getInstance() {
        DataAccessFactory selected = instance;
        if (selected == null) {
            throw new IllegalStateException("DataAccessFactory not initialized");
        }
        return selected;
    }

    public abstract IUnitOfWorkExecutor createUnitOfWorkExecutor();

    public abstract void shutdown();
}
