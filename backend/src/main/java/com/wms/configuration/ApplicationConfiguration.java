package com.wms.configuration;

import org.springframework.core.env.Environment;
import com.wms.dataaccess.DataAccessProvider;
import com.wms.dataaccess.DatabaseConfiguration;
import com.wms.servicelayer.ServiceProvider;

public final class ApplicationConfiguration {
    private final Environment environment;

    public ApplicationConfiguration(Environment environment) {
        this.environment = environment;
    }

    public DataAccessProvider getDataAccessProvider() {
        return DataAccessProvider.valueOf(
            environment.getRequiredProperty("application.implementations.data-access").toUpperCase());
    }

    public ServiceProvider getServiceProvider() {
        return ServiceProvider.valueOf(
            environment.getRequiredProperty("application.implementations.service").toUpperCase());
    }

    public DatabaseConfiguration getDatabaseConfiguration() {
        return new DatabaseConfiguration(
            environment.getRequiredProperty("spring.datasource.url"),
            environment.getRequiredProperty("spring.datasource.username"),
            environment.getRequiredProperty("spring.datasource.password"));
    }
}
