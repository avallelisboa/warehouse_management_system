package com.wms.configuration;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import com.wms.servicelayer.ServiceFactory;

@Component
public final class InitialAdministratorProvisioner implements ApplicationRunner {
    private final Environment environment;
    public InitialAdministratorProvisioner(Environment environment){this.environment=environment;}

    @Override public void run(ApplicationArguments arguments)throws Exception {
        ServiceFactory.getInstance().createUserService().provisionAdministrator(
            environment.getProperty("INITIAL_ADMIN_USERNAME"),
            environment.getProperty("INITIAL_ADMIN_EMAIL"),
            environment.getProperty("INITIAL_ADMIN_PASSWORD"));
    }
}
