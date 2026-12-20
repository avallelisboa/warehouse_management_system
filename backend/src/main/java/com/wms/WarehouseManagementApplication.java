package com.wms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.wms.configuration.ApplicationConfiguration;
import com.wms.dataaccess.DataAccessFactory;
import com.wms.servicelayer.ServiceFactory;

@SpringBootApplication
public class WarehouseManagementApplication {
    public static void main(String[] args) {
        SpringApplication application =
            new SpringApplication(WarehouseManagementApplication.class);

        application.addInitializers(context -> {
            ApplicationConfiguration configuration =
                new ApplicationConfiguration(context.getEnvironment());

            DataAccessFactory.initialize(
                configuration.getDataAccessProvider(),
                configuration.getDatabaseConfiguration());

            ServiceFactory.initialize(configuration.getServiceProvider());
        });

        application.run(args);
    }
}
