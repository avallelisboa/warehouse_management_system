package com.wms.servicelayer;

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

    public static ServiceFactory getInstance() {
        ServiceFactory selected = instance;
        if (selected == null) {
            throw new IllegalStateException("ServiceFactory not initialized");
        }
        return selected;
    }
}
