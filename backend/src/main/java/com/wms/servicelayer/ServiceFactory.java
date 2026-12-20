package com.wms.servicelayer;

import com.wms.servicelayer.identity.ICompanyService;
import com.wms.servicelayer.identity.IUserService;
import com.wms.servicelayer.identity.IMembershipService;
import com.wms.servicelayer.identity.IAuthenticationService;
import com.wms.servicelayer.catalog.ICatalogService;
import com.wms.servicelayer.operations.IOperationsService;

public abstract class ServiceFactory {
    private static volatile ServiceFactory instance;

    public static synchronized void initialize(ServiceProvider provider) {
        if (instance != null) {
            throw new IllegalStateException("ServiceFactory already initialized");
        }

        instance = switch (provider) {
            case DEFAULT -> new DefaultServiceFactory();
        };
    }

    public abstract ICompanyService createCompanyService();
    public abstract IUserService createUserService();
    public abstract IMembershipService createMembershipService();
    public abstract IAuthenticationService createAuthenticationService();
    public abstract ICatalogService createCatalogService();
    public abstract IOperationsService createOperationsService();

    public static ServiceFactory getInstance() {
        ServiceFactory selected = instance;
        if (selected == null) {
            throw new IllegalStateException("ServiceFactory not initialized");
        }
        return selected;
    }
}
