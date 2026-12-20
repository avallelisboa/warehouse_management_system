# Warehouse Management System

A full-stack inventory and warehouse management application using a Java/Spring Boot backend and a React/JavaScript frontend. The backend follows a five-layer Modular Layered Architecture and is a single Maven module. The frontend is a separate Vite application.

## Selected Foundation Versions

- Java 25.0.5.1 and Maven 3.9.9 via Maven Wrapper.
- Spring Boot 4.2.1, Spring Framework 7.1.1 and Hibernate ORM 7.4.18.Final.
- PostgreSQL 18 in Docker and PostgreSQL JDBC 42.7.15.
- Flyway 12.11.0, JUnit 6.1.3, Mockito 5.24.0 and Testcontainers 2.0.5.
- React 19.3.1, Vite 8.4.4 and Vitest 4.1.12.
- Redux Toolkit 2.16.0, React Router 7.18.8 and MUI 9.6.0.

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

No business entities, database schemas, domain rules or functional workflows are implemented.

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

## Known Limitations

- No functional domain vertical slice exists.
- Placeholder frontend routes do not call the backend.
- Repository and optimistic concurrency contracts are pending their corresponding approved repositories.
- PostgreSQL startup, Flyway initialization and actuator health were verified during local Phase 1 testing.
- Authentication, authorization and API contracts remain pending.
- The initial Vitest 4.1.0 dependency audit reported 2 moderate findings. Vitest was updated to 4.1.12; the current npm audit reports zero vulnerabilities.