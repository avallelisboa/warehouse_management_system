# Warehouse Management System

A full-stack inventory and warehouse management application using a Java/Spring Boot backend and a React/JavaScript frontend. The backend follows a five-layer Modular Layered Architecture and is a single Maven module. The frontend is a separate Vite application.

## Selected Foundation Versions

- Java 25.0.5.1 and Maven 3.9.9 via Maven Wrapper.
- Spring Boot 4.2.1, Spring Framework 7.1.1 and Hibernate ORM 7.4.18.Final.
- PostgreSQL 18 in Docker and PostgreSQL JDBC 42.7.15.
- Flyway 12.11.0, JUnit 6.1.3, Mockito 5.24.0 and Testcontainers 2.0.5.
- React 19.3.1, Vite 8.4.4 and Vitest 4.1.12.
- Redux Toolkit 2.16.0, React Router 7.18.8 and MUI 9.6.0.

## Current Implementation

The portfolio is **not complete**. The repository contains the modules below, but operational company authorization, workflow UI integration and acceptance coverage remain incomplete. See [PROJECT_STATUS.md](PROJECT_STATUS.md) for verified progress and blockers. Existing implementation is not approval of policies explicitly left pending in the binding documents.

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

The portfolio application contains company, identity, catalog, warehouse, inventory, purchasing, sales and dashboard code. Production deployment remains pending.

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

Flyway migration V4 seeds two companies, three categories, three units of measurement, four products, two warehouses, two locations, stock balances, one supplier and one customer. This migration runs on every fresh database, including databases initialized outside Docker.

The initial administrator is not committed to the repository. Supply environment variables when starting:

```text
INITIAL_ADMIN_USERNAME=demo_admin
INITIAL_ADMIN_EMAIL=demo@example.com
INITIAL_ADMIN_PASSWORD=<at-least-12-characters>
```

## Prerequisites

- Java 25.
- Set `JAVA_HOME` to your Java 25 JDK directory if it is not already configured.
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

Flyway runs during DataAccessFactory initialization, before Hibernate schema validation. Migrations V1–V5 create identity, catalog and operations tables, insert demonstration data, and align unit precision metadata. Do not edit applied migrations.

## Backend Startup

After PostgreSQL is healthy:

```bash
cd backend
./mvnw spring-boot:run
```

The backend defaults to `http://localhost:8080`; health is exposed at `http://localhost:8080/actuator/health`. Stop the foreground process with Ctrl+C; restart with the same command.

Set the three `INITIAL_ADMIN_*` variables in the backend process environment for first-user provisioning. They default to empty and must be supplied for an empty user database. `SESSION_COOKIE_SECURE` defaults to `false` for local HTTP; `true` requires HTTPS. Database variables are optional locally because the defaults match Compose. Files named `.env` are examples for configuration; Spring Boot does not automatically load them as shell environment variables.

## Frontend Setup

From the repository root:

```bash
cd PresentationLayer
npm ci
npm run dev
```

The Vite development server uses `http://localhost:5173` and fails if that port is occupied. Its `/api` development proxy forwards to `http://localhost:8080`, so start both backend and frontend. Stop either foreground process with Ctrl+C and repeat its startup command to restart.

Frontend environment configuration:

```text
VITE_API_BASE_URL=/api
```

A safe example is provided in `PresentationLayer/.env.example`.

`VITE_API_BASE_URL` is optional and defaults to `/api`. Frontend configuration is public: never put credentials in `VITE_*` variables.

## Verification

Backend:

```bash
cd backend
./mvnw test
./mvnw package
```

To include PostgreSQL integration tests, enable Docker and run from `backend/`:

```bash
WMS_POSTGRES_TESTS=true ./mvnw package
```

These tests create and remove a disposable PostgreSQL 18 container, apply V1–V5, and exercise real business objects and persistence. They do not use the Compose database. Without `WMS_POSTGRES_TESTS=true`, the four integration tests are skipped. The integration tests verify partial receipt/dispatch, aggregate version changes and atomic rollback on conflicting fulfillment.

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

- Backend build artifact: `backend/target/warehouse-management-0.0.1-SNAPSHOT.jar`.
- Frontend build artifacts: `PresentationLayer/dist/`.
- The packaged backend can be started locally from the root with `java -jar backend/target/warehouse-management-0.0.1-SNAPSHOT.jar`, using the same environment and PostgreSQL prerequisites. Packaging is verified; this launch command was not exercised in the current review.
- Production hosting must provide React Router history fallback and `/api` routing; the Vite development proxy is not part of the production build.
- Production secrets, HTTPS, migration rollout, backup/restore and rollback procedures remain pending. The current migrations include demo data; production seed selection has not been approved.

## Authorized Development Scope

Company and identity management, shared catalog, warehouses, inventory, purchasing, sales, dashboard/reporting and demonstration data are authorized. Functional completion and acceptance remain in progress. Product variants, unit conversions and complex approval workflows remain excluded. Detailed policies explicitly marked pending in [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md) still require an approved decision.

## Implemented Functional Scope

- Company and user management with memberships and session security.
- Shared category, unit and product catalog, SKUs and barcodes.
- Company warehouses and storage locations.
- Stock balances, movements, reception, dispatch, adjustments and transfers.
- Suppliers, customers, purchase orders and sales orders.
- Dashboard summaries and low-stock/movement views.

Warehouse, purchasing and sales frontend screens currently provide basic listing and creation. Receipt and dispatch endpoints exist, but order fulfillment actions are not connected to the UI.

Receipt/dispatch quantities must be positive. Signed stock adjustments remain supported. Fulfillment validates all requested lines against the selected order before mutation, rejects duplicates and excess quantities, and marks an order complete only when all its quantities are fulfilled. Closed orders reject fulfillment; completed status cannot be assigned through the generic status endpoint. Partial fulfillment advances the aggregate version even when its status is unchanged.

## Known Limitations

- Advanced product variants, unit conversions and complex approval workflows are intentionally excluded.
- Placeholder frontend routes do not call the backend.
- Company membership and cross-company policy enforcement are incomplete in operational endpoints. Authentication alone currently permits several operational reads and writes.
- Reservations and returns are not implemented; detailed policies remain unapproved.
- Reports navigation, several management routes, lifecycle actions, server-side table controls and consistent operational form feedback remain incomplete.
- Business-layer ownership checks and the placement of stock rules in DataAccessLayer still need correction against the approved architecture.
- PostgreSQL V1–V5 migration and order-fulfillment persistence tests passed in this review. Full HTTP/browser acceptance and production deployment were not verified.
- Frontend production build passes with a bundle-size warning.

## Troubleshooting

- `JAVA_HOME ... not defined correctly`: point it at a Java 25 JDK, then rerun the Maven Wrapper command.
- API connection failure in development: ensure the backend is running on port 8080 and Vite on 5173. The default relative `/api` URL uses Vite's development proxy.
- Cannot authenticate on local HTTP: leave `SESSION_COOKIE_SECURE=false`; secure cookies require HTTPS.
- Database connection failure: check `docker compose ps`, port 5432 availability and that backend database variables match Compose.
- Integration tests skipped: set `WMS_POSTGRES_TESTS=true` and ensure Docker is accessible.
- Configuration or deployment questions: consult the binding documents and pending decisions in `PROJECT_STATUS.md`; no production deployment procedure has been verified.
