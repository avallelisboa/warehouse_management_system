# Warehouse Management System

A full-stack inventory and warehouse management application using a Java/Spring Boot backend and a React/JavaScript frontend. The backend follows a five-layer Modular Layered Architecture and is a single Maven module. The frontend is a separate Vite application.

## Selected Foundation Versions

- Java 25.0.5.1 and Maven 3.9.9 via Maven Wrapper.
- Spring Boot 4.2.1, Spring Framework 7.1.1 and Hibernate ORM 7.4.18.Final.
- PostgreSQL 18 in Docker and PostgreSQL JDBC 42.7.15.
- Flyway 12.11.0, JUnit 6.1.3, Mockito 5.24.0 and Testcontainers 2.0.5.
- React 19.3.1, Vite 8.4.4 and Vitest 4.1.12.
- Redux Toolkit 2.16.0, React Router 7.18.8 and MUI 9.6.0.

## Implemented Modules

- Company and identity management.
- Catalog categories, units, products and barcodes.
- Warehouses and locations.
- Inventory balances, movement history, reception, dispatch, adjustment and transfers.
- Suppliers, customers, purchase orders and sales orders.
- Dashboard summaries and low-stock/recent-movement views.
- CSV endpoints for movement and stock reports.

## Implemented Foundation

- Java 25 backend with Maven Wrapper.
- Spring Boot 4.2.1 application shell.
- Abstract Factory infrastructure and explicit provider selection.
- Storage-independent operation-scoped transaction contracts.
- PostgreSQL/JPA transaction infrastructure owned by DataAccessLayer.
- Flyway preparation and Docker Compose PostgreSQL configuration.
- JUnit 6, Mockito and ArchUnit test infrastructure.
- React 19, Vite, Redux Toolkit, RTK Query, React Router, MUI and Sass shell.
- Approved three-primary-navigation placeholder layout.

The portfolio application includes company, identity, catalog, warehouse, inventory, purchasing, sales and dashboard workflows. Production deployment hardening remains outside the portfolio scope.

## Multi-Company Application Model

The system supports multiple ordinary `Company` business entities in a single database. This is not a multi-tenant architecture.

- Companies own warehouses and company-operational resources through explicit relationships.
- Products, variants, categories and units of measurement are initially shared catalog masters.
- Stock and operational company scope derive from warehouse and operation relationships instead of implicit tenant filtering.
- Cross-company operations require explicit business logic and authorization.
- No tenant identifier, tenant context, tenant resolution, tenant-specific schema or dynamic routing is used or planned.
- CompanyId is used only for legitimate ownership relationships when an approved domain model requires it.

## Authentication and Initial Administrator

Phase 2.1 uses Spring Security server-side sessions:

- Session cookie: HttpOnly, Lax SameSite and configurable Secure attribute.
- CSRF protection for state-changing requests.
- BCrypt password hashes with a work factor of 12.
- Session fixation protection and one active session per user.
- Backend authorization is authoritative; frontend permission checks are presentation-only.

Provision the first administrator with environment variables. Do not commit credentials:

```text
INITIAL_ADMIN_USERNAME=<required>
INITIAL_ADMIN_EMAIL=<required>
INITIAL_ADMIN_PASSWORD=<required-12-character-minimum>
SESSION_COOKIE_SECURE=true
```

Provisioning runs only when the application has no users. The initial administrator must change the password after first login.

## Demo Data

Docker migrations seed two companies, three categories, units of measurement, four products, one warehouse, one location, stock balances, one supplier and one customer.

The initial administrator is not committed to the repository. Supply environment variables when starting:

```text
INITIAL_ADMIN_USERNAME=demo_admin
INITIAL_ADMIN_EMAIL=demo@example.com
INITIAL_ADMIN_PASSWORD=<at-least-12-characters>
```

## Prerequisites

- Java 25.
- Docker with Docker Compose.
- Node.js 25 or a compatible supported Node.js release.
- npm 11 or a compatible npm release.

## Repository Structure

- `backend/`: single-module Spring Boot Maven backend.
- `PresentationLayer/`: Vite React/JavaScript frontend.
- `docker-compose.yml`: local PostgreSQL service.
- `PROJECT_CONTEXT.md`: project scope.
- `BACKEND_ARCHITECTURE.md`: binding backend architecture.
- `FRONTEND_REQUIREMENTS.md`: binding frontend requirements.
- `PROJECT_STATUS.md`: implementation state and verification.
- `AGENTS.md`: engineering and workflow requirements.

## Backend Setup

From the repository root:

```bash
cd backend
./mvnw test
./mvnw package -DskipTests
```

The backend uses:

- `spring.datasource.url`.
- `spring.datasource.username`.
- `spring.datasource.password`.
- `application.implementations.data-access`.
- `application.implementations.service`.

Safe local defaults are defined in `backend/src/main/resources/application.properties`. Environment variables override the defaults:

```properties
DATABASE_URL=jdbc:postgresql://localhost:5432/warehouse_management
DATABASE_USERNAME=warehouse
DATABASE_PASSWORD=warehouse
```

The provider names are `POSTGRESQL` and `DEFAULT`.

## Database and Flyway

Start PostgreSQL:

```bash
docker compose up -d postgres
```

Stop PostgreSQL:

```bash
docker compose down
```

PostgreSQL data is retained in the `warehouse_postgres_data` Docker volume.

Flyway runs during DataAccessFactory initialization. No application migration or domain schema exists in Phase 1.

## Backend Startup

After PostgreSQL is healthy:

```bash
cd backend
./mvnw spring-boot:run
```

The actuator health endpoint is exposed at `/actuator/health`.

## Frontend Setup

From the repository root:

```bash
cd PresentationLayer
npm install
npm run dev
```

The Vite development server URL is reported by Vite, normally `http://localhost:5173`.

Frontend environment configuration:

```text
VITE_API_BASE_URL=/api
```

A safe example is provided in `PresentationLayer/.env.example`.

## Verification

Backend:

```bash
cd backend
./mvnw test
./mvnw package
```

Frontend:

```bash
cd PresentationLayer
npm run lint
npm run test
npm run build
```

Docker Compose validation:

```bash
docker compose config
```

## Testing Boundaries

- API tests mock only ServiceLayer implementations.
- Service tests use concrete services and business objects with mock repositories.
- Business tests use concrete business objects with mock repositories.
- DataAccess tests use real storage or approved integration infrastructure.
- PresentationLayer, API and BusinessLayer implementations remain concrete.
- No singleton reset methods are used.

## Deployment

Deployment configuration is pending. No production target or deployment procedure is approved.

## Phase 2 Plan

1. **Phase 2.1: Company and identity management** - authorized.
2. **Phase 2.2: Catalog reference data** - deferred.
3. **Phase 2.3: Product management** - deferred.
4. **Phase 2.4: Integration, verification and acceptance** - deferred.

Warehouse management, inventory, purchasing, sales, product variants and operational reporting remain outside this plan.

## Implemented Functional Scope

- Company and user management with memberships and session security.
- Shared category, unit and product catalog, SKUs and barcodes.
- Company warehouses and storage locations.
- Stock balances, movements, reception, dispatch, adjustments and transfers.
- Suppliers, customers, purchase orders and sales orders.
- Dashboard summaries and low-stock/movement views.

Warehouse, purchasing and sales frontend screens are available as operational management surfaces. Advanced variants, unit conversions and complex approval workflows are intentionally excluded.

## Known Limitations

- Advanced product variants, unit conversions and complex approval workflows are intentionally excluded.
- Placeholder frontend routes do not call the backend.
- Repository and optimistic concurrency contracts are pending their corresponding approved repositories.
- PostgreSQL startup, Flyway initialization and actuator health were verified during local Phase 1 testing.
- Authentication, authorization and API contracts are implemented for Phase 2.1; production deployment hardening remains pending.
- The initial Vitest 4.1.0 dependency audit reported 2 moderate findings. Vitest was updated to 4.1.12; the current npm audit reports zero vulnerabilities.