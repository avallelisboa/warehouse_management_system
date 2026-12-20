package com.wms.factories;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import com.wms.dataaccess.DataAccessFactory;
import com.wms.servicelayer.ServiceFactory;

class FactoryInitializationTest {
    @Test
    void dataAccessFactoryRejectsGetInstanceBeforeInitialization() {
        assertThrows(IllegalStateException.class, DataAccessFactory::getInstance);
    }

    @Test
    void serviceFactoryInitializesOnceWithExplicitProvider() {
        assertThrows(IllegalStateException.class, ServiceFactory::getInstance);

        ServiceFactory.initialize(com.wms.servicelayer.ServiceProvider.DEFAULT);
        com.wms.servicelayer.ServiceFactory initialized = ServiceFactory.getInstance();
        assertSame(initialized, ServiceFactory.getInstance());
        assertThrows(IllegalStateException.class,
            () -> ServiceFactory.initialize(com.wms.servicelayer.ServiceProvider.DEFAULT));
    }
}
