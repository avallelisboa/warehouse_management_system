package com.wms.servicelayer;

import com.wms.business.identity.CompanyBusiness;
import com.wms.business.identity.MembershipBusiness;
import com.wms.business.identity.UserBusiness;
import com.wms.dataaccess.DataAccessFactory;
import com.wms.servicelayer.identity.DefaultCompanyService;
import com.wms.servicelayer.identity.DefaultMembershipService;
import com.wms.servicelayer.identity.DefaultUserService;
import com.wms.servicelayer.identity.ICompanyService;
import com.wms.servicelayer.identity.IMembershipService;
import com.wms.servicelayer.identity.IUserService;
import com.wms.servicelayer.identity.IAuthenticationService;
import com.wms.servicelayer.identity.DefaultAuthenticationService;
import com.wms.business.identity.AuthenticationBusiness;
import com.wms.business.catalog.CategoryBusiness;
import com.wms.business.catalog.UnitOfMeasurementBusiness;
import com.wms.business.catalog.ProductBusiness;
import com.wms.servicelayer.catalog.DefaultCatalogService;
import com.wms.servicelayer.catalog.ICatalogService;
import com.wms.servicelayer.operations.DefaultOperationsService;
import com.wms.servicelayer.operations.IOperationsService;
import com.wms.business.operations.WarehouseBusiness;
import com.wms.business.operations.InventoryBusiness;
import com.wms.business.operations.TradingPartnerBusiness;
import com.wms.business.operations.PurchaseBusiness;
import com.wms.business.operations.SalesBusiness;

public final class DefaultServiceFactory extends ServiceFactory {
    @Override
    public ICompanyService createCompanyService() {
        DataAccessFactory dataAccessFactory = DataAccessFactory.getInstance();
        return new DefaultCompanyService(
            new CompanyBusiness(dataAccessFactory.createCompanyRepository()),
            dataAccessFactory.createUnitOfWorkExecutor());
    }

    @Override
    public IUserService createUserService() {
        DataAccessFactory dataAccessFactory = DataAccessFactory.getInstance();
        return new DefaultUserService(
            new UserBusiness(
                dataAccessFactory.createUserRepository(),
                dataAccessFactory.createPasswordHasher()),
            dataAccessFactory.createUnitOfWorkExecutor());
    }

    @Override
    public IAuthenticationService createAuthenticationService() {
        DataAccessFactory dataAccessFactory = DataAccessFactory.getInstance();
        return new DefaultAuthenticationService(
            new AuthenticationBusiness(
                dataAccessFactory.createUserRepository(),
                dataAccessFactory.createMembershipRepository()),
            dataAccessFactory.createUnitOfWorkExecutor());
    }

    @Override
    public ICatalogService createCatalogService() {
        DataAccessFactory dataAccessFactory=DataAccessFactory.getInstance();
        return new DefaultCatalogService(
            new CategoryBusiness(dataAccessFactory.createCategoryRepository()),
            new UnitOfMeasurementBusiness(dataAccessFactory.createUnitOfMeasurementRepository()),
            new ProductBusiness(dataAccessFactory.createProductRepository(),dataAccessFactory.createCategoryRepository(),dataAccessFactory.createUnitOfMeasurementRepository()),
            dataAccessFactory.createUnitOfWorkExecutor());
    }

    @Override
    public IOperationsService createOperationsService() {
        DataAccessFactory dataAccessFactory=DataAccessFactory.getInstance();
        return new DefaultOperationsService(
            new WarehouseBusiness(dataAccessFactory.createWarehouseRepository()),
            new InventoryBusiness(dataAccessFactory.createInventoryRepository()),
            new TradingPartnerBusiness(dataAccessFactory.createTradingPartnerRepository()),
            new PurchaseBusiness(dataAccessFactory.createPurchaseRepository(),dataAccessFactory.createInventoryRepository()),
            new SalesBusiness(dataAccessFactory.createSalesRepository(),dataAccessFactory.createInventoryRepository()),
            dataAccessFactory.createUnitOfWorkExecutor());
    }

    @Override
    public IMembershipService createMembershipService() {
        DataAccessFactory dataAccessFactory = DataAccessFactory.getInstance();
        return new DefaultMembershipService(
            new MembershipBusiness(
                dataAccessFactory.createMembershipRepository(),
                dataAccessFactory.createUserRepository(),
                dataAccessFactory.createCompanyRepository()),
            dataAccessFactory.createUnitOfWorkExecutor());
    }
}
