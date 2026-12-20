# Backend architecture

## Binding architecture

Use Modular Layered Architecture with exactly five logical layers. Java and Spring Boot provide the backend; React provides PresentationLayer. No microservices or additional layers.

| Layer | Responsibility | Implementation policy |
|---|---|---|
| PresentationLayer | React UI, direct REST communication | Concrete, never mocked |
| API | Spring Boot REST controllers, HTTP mapping | Concrete, never mocked |
| ServiceLayer | Application operations and coordination, invokes concrete business objects | Interface-based, interchangeable, mockable |
| BusinessLayer | Authoritative domain rules and validation | Concrete, never mocked |
| DataAccessLayer | All database and storage access | Interface-based, interchangeable, mockable |

Runtime flow: PresentationLayer → API → ServiceLayer → BusinessLayer → DataAccessLayer contracts. Business objects receive repository interfaces through constructor injection; services receive concrete business objects through constructor injection. Neither business nor service objects access factories themselves. API controllers obtain service interfaces directly from ServiceFactory. Only DataAccessLayer accesses storage. Keep persistence-specific types, SQL and ORM annotations out of business contracts and domain objects; map persistence records to plain domain entities. Repository contracts must preserve behavioral, atomicity, uniqueness and concurrency guarantees across providers. PostgreSQL is the proposed initial provider; files or other databases may be supported later.

Repository contracts are physically located in lowercase BusinessLayer packages within the single Maven module. Repository contracts and transaction contracts expose no JPA, JDBC or SQL types.

Company relationships are ordinary BusinessLayer domain relationships. They must not introduce tenant identifiers or implicit filtering. Repository contracts may accept an explicit company or authorized operation context only when a business operation legitimately requires company scope. Persistence implementations must not derive hidden tenant context or automatically add company predicates.

A Unit of Work is created and owned by an operation-scoped storage-independent executor. The executor exclusively begins, commits, rolls back and closes transactions. Ordinary business objects receive only the Unit of Work context and repository contracts; they cannot control the transaction lifecycle.

## Mandatory factory and DI design

Use Abstract Factory with abstract classes, not factory interfaces. Each factory owns its own static singleton instance. A concrete static initialize(provider) method explicitly selects a concrete factory using a switch; reject double initialization and uninitialized getInstance calls. Use thread-safe publication. The provider is read explicitly from application.yml at startup, not selected automatically by Spring. Initialize DataAccessFactory before ServiceFactory, before controller creation.

Do not add ApplicationInitializer intermediaries, factory getter delegators, per-service @Bean registrations, @ConditionalOnProperty, @ConfigurationProperties or automatic implementation discovery for this selection. Spring supplies HTTP infrastructure and environment loading. Constructor injection wires the actual object graph manually.

Illustrative configuration:

```yaml
application:
  implementations:
    service: DEFAULT
    data-access: POSTGRESQL
```

Illustrative Java (separate files, imports omitted; not a complete compilable implementation):

```java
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

    public abstract IProductService createProductService();
}

public abstract class DataAccessFactory {
    private static volatile DataAccessFactory instance;

    public static synchronized void initialize(DataAccessProvider provider) {
        if (instance != null) {
            throw new IllegalStateException("DataAccessFactory already initialized");
        }
        instance = switch (provider) {
            case POSTGRESQL -> new PostgreSqlDataAccessFactory();
        };
    }

    public static DataAccessFactory getInstance() {
        DataAccessFactory selected = instance;
        if (selected == null) {
            throw new IllegalStateException("DataAccessFactory not initialized");
        }
        return selected;
    }

    public abstract IProductRepository createProductRepository();
}

public final class DefaultServiceFactory extends ServiceFactory {
    @Override
    public IProductService createProductService() {
        IProductRepository repository = DataAccessFactory.getInstance()
            .createProductRepository();
        return new ProductService(new ProductBusiness(repository));
    }
}

public final class ApplicationConfiguration {
    private final Environment environment;

    public ApplicationConfiguration(Environment environment) {
        this.environment = environment;
    }

    public ServiceProvider getServiceProvider() {
        return ServiceProvider.valueOf(environment.getRequiredProperty(
            "application.implementations.service"));
    }

    public DataAccessProvider getDataAccessProvider() {
        return DataAccessProvider.valueOf(environment.getRequiredProperty(
            "application.implementations.data-access"));
    }
}

@SpringBootApplication
public class InventoryApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(InventoryApplication.class);
        application.addInitializers(context -> {
            var configuration = new ApplicationConfiguration(context.getEnvironment());
            DataAccessFactory.initialize(configuration.getDataAccessProvider());
            ServiceFactory.initialize(configuration.getServiceProvider());
        });
        application.run(args);
    }
}

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final IProductService service;

    public ProductController() {
        service = ServiceFactory.getInstance().createProductService();
    }
    // HTTP endpoint methods omitted.
}
```

Provider enums and concrete persistence factory implementation are omitted intentionally. Factory selection is a Simple Factory operation within the Abstract Factory design; singleton access is explicitly approved. The switch is a localized extension point requiring modification for new providers. Do not replace this design with a service locator elsewhere or automatic DI selection.

## Testing

- API tests exercise real controllers with mock ServiceLayer implementations.
- Service tests exercise real services and concrete business objects with mock DataAccessLayer implementations.
- Business tests exercise real business objects with mock DataAccessLayer implementations.
- DataAccess integration tests exercise real storage; common repository contract tests are recommended for all providers.
- End-to-end tests exercise actual layers together. Do not mock API, BusinessLayer or PresentationLayer.

## Foundation decisions

- ServiceFactory owns reusable service dependency composition.
- DataAccessFactory owns persistence infrastructure and resource lifecycle.
- Flyway runs before EntityManagerFactory initialization.
- The DataAccessFactory singleton is published only after successful resource initialization.
- Startup failure releases partially initialized resources.
- Shutdown rejects new transactions and coordinates active operations before closing persistence resources.
- JPA/SQL exceptions are translated at the DataAccessLayer boundary.
- Company ownership is determined by domain relationships and repository/business contracts, not by infrastructure tenancy abstractions.
- Cross-company operations require explicit business operations and authorization checks.
- Transaction state transitions, rollback, cleanup and exactly-once operation accounting are executor-owned and tested.

## Pending technical decisions

Phase 2.1 uses Spring Security cookie sessions, CSRF protection, BCrypt passwords and server-authoritative authorization. Deployment secrets and production session hardening remain pending deployment approval. Repository creation and update semantics are defined only when corresponding repositories are implemented. The example deliberately does not pretend to solve these issues. Manually constructed objects do not automatically receive Spring transactional proxies; establish an explicit transaction strategy before stock-changing operations. Do not weaken singleton guards or add hidden reset mechanisms without approval.

## Backend operational documentation

Keep the root README.md synchronized with backend changes according to AGENTS.md. Document actual Java/build-tool prerequisites, dependency installation, backend configuration and explicit factory provider selection, database setup and migrations, local startup commands and URLs, test/build commands, production artifacts, and approved deployment and verification procedures. Describe transaction or storage setup requirements when relevant. Use safe configuration examples, never real secrets. Pending infrastructure, provider and lifecycle decisions must remain clearly marked; do not invent commands or imply deployment has been tested when it has not.
