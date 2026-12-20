package com.wms.configuration;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import com.wms.business.identity.ApplicationUser;
import com.wms.business.identity.PasswordHasher;
import com.wms.business.identity.SystemRole;
import com.wms.business.repositories.IUserRepository;
import com.wms.business.transactions.IUnitOfWorkExecutor;
import com.wms.dataaccess.DataAccessFactory;

@Component
public final class InitialAdministratorProvisioner implements ApplicationRunner {
    private final Environment environment;

    public InitialAdministratorProvisioner(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        DataAccessFactory factory = DataAccessFactory.getInstance();
        IUnitOfWorkExecutor executor = factory.createUnitOfWorkExecutor();
        IUserRepository userRepository = factory.createUserRepository();
        PasswordHasher passwordHasher = factory.createPasswordHasher();

        executor.execute(unitOfWork -> {
            if (userRepository.count(unitOfWork) > 0) {
                return null;
            }

            String username = environment.getProperty("INITIAL_ADMIN_USERNAME");
            String email = environment.getProperty("INITIAL_ADMIN_EMAIL");
            String password = environment.getProperty("INITIAL_ADMIN_PASSWORD");

            if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 12) {
                throw new IllegalStateException(
                    "INITIAL_ADMIN_USERNAME, INITIAL_ADMIN_EMAIL and a 12-character INITIAL_ADMIN_PASSWORD are required for initial provisioning");
            }

            ApplicationUser administrator = new ApplicationUser(
                null,
                username.trim().toLowerCase(),
                email.trim().toLowerCase(),
                "Initial Administrator",
                passwordHasher.hash(password),
                SystemRole.SYSTEM_ADMIN,
                true,
                true,
                0,
                null,
                null,
                null,
                null);

            userRepository.save(unitOfWork, administrator);
            return null;
        });
    }
}
