package com.wms.dataaccess;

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
    public abstract ICompanyRepository createCompanyRepository();
    public abstract IUserRepository createUserRepository();
    public abstract IMembershipRepository createMembershipRepository();
    public abstract PasswordHasher createPasswordHasher();
    public abstract ICategoryRepository createCategoryRepository();
    public abstract IUnitOfMeasurementRepository createUnitOfMeasurementRepository();
    public abstract IProductRepository createProductRepository();
    public abstract IWarehouseRepository createWarehouseRepository();
    public abstract IInventoryRepository createInventoryRepository();
    public abstract IPurchaseRepository createPurchaseRepository();
    public abstract ISalesRepository createSalesRepository();
    public abstract ITradingPartnerRepository createTradingPartnerRepository();

    public abstract void shutdown();
}
