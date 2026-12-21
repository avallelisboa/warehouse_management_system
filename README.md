# Warehouse Management System

A full-stack portfolio application for shared product catalogs, company-owned warehouses, stock, purchasing and sales. Java/Spring Boot and React/JavaScript implement the approved **five-layer Modular Layered Architecture**.

## Implemented release — v1.0.0

Accepted portfolio release, dated 2026-12-21. The Git release tag is `v1.0.0`; build artifact names retain their existing project versions.

- Session login/logout, mandatory initial password change, password reset, users, companies and company memberships.
- Shared categories, units, products, SKUs, initial barcodes and lifecycle editing.
- Company-owned warehouses, storage locations, suppliers and customers.
- Stock balances, signed movement history, manual receipt/dispatch, reasoned adjustments and same-company transfers.
- Multi-line purchase/sales orders, details, confirmation, cancellation before fulfillment, partial goods reception and partial dispatch.
- Company dashboard, low-stock balances, stock/movement reports and CSV downloads. All-company movement reporting is system-administrator-only.
- Three navigation groups, responsive drawer, company selector, permission-aware controls, validated forms and visible errors.
- Demonstration companies, catalog, locations, opening stock, partners and ready-to-process orders.

Reservations, returns, cross-company transfers, product variants, unit conversions, costing and complex approvals are outside this release. See [PROJECT_STATUS.md](PROJECT_STATUS.md) for actual verification and limitations.

## Architecture and ownership

Runtime flow:

**PresentationLayer → API → ServiceLayer → BusinessLayer → DataAccessLayer contracts**

- Presentation and API implementations are concrete.
- Service interfaces coordinate concrete business objects through constructor injection.
- Business objects enforce authorization, ownership, quantities and workflow rules.
- DataAccessLayer owns PostgreSQL/JPA, mappings, locking and executor-controlled transactions.
- Abstract `ServiceFactory` and `DataAccessFactory` select implementations explicitly at startup; their singleton guards remain intact.

Companies are ordinary domain entities in one database. Warehouses and partners have explicit company ownership; locations, stock and movements derive ownership through operational parents. Products, categories and units are shared. There is no tenant identifier, tenant resolution, tenant context, tenant schema or hidden repository filtering.

Binding documents:

- [AGENTS.md](AGENTS.md): engineering and autonomous implementation rules.
- [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md): release scope and business policies.
- [BACKEND_ARCHITECTURE.md](BACKEND_ARCHITECTURE.md): layers, factories, transactions and testing.
- [FRONTEND_REQUIREMENTS.md](FRONTEND_REQUIREMENTS.md): JavaScript stack, state, forms and navigation.

### Permissions and integrity

| Role | Company access | Operations | Resource administration |
|---|---|---|---|
| SYSTEM_ADMIN | All companies | Yes | Yes; also shared catalog, users and memberships |
| OWNER / ADMIN | Active memberships | Yes | Yes, within the company |
| MEMBER | Active memberships | Purchasing, sales and stock | No |
| VIEWER | Active memberships | Read-only | No |

Every operational request supplies the authenticated actor explicitly. Backend rules validate current account/membership state and actual company ownership; UI visibility is not authorization. Session authorities refresh on each request, so deactivation and role revocation take effect on subsequent requests.

Stock validation locks the location until transaction completion, including creation of an initially absent balance. Negative stock is rejected. Transfers acquire locks in location-ID order and move both sides atomically. Quantities must respect the product unit’s precision.

Fulfillment requests include the displayed order `version`. A stale or replayed version returns HTTP 409 without another inventory update. Line ownership, duplicate lines, positive quantities and outstanding quantities are validated before mutation. Stock, movements, order lines and aggregate version commit or roll back together. A partial operation leaves the order open; completion is automatic when all quantities are fulfilled. Manual inventory actions do not fulfill orders.

## Stack and repository

- Java 25; Maven Wrapper 3.9.9; Spring Boot 4.2.1.
- PostgreSQL 18; Hibernate 7.4.18.Final; Flyway 12.11.0.
- React 19.3.1; Vite 8.4.4; Redux Toolkit / RTK Query; React Router; MUI; Sass.
- React Hook Form and Zod.
- JUnit, Mockito (only permitted abstractions), ArchUnit, Testcontainers, Vitest / Testing Library and Playwright.

```text
backend/                 Maven backend, migrations and tests
PresentationLayer/       React application and browser verification
docker-compose.yml       Local PostgreSQL
.env.example             Safe backend configuration examples
PROJECT_STATUS.md        Current acceptance record
```

## Prerequisites

- Java **25** JDK with `JAVA_HOME` pointing to its directory.
- Node.js **25** and npm **11** are the verified frontend toolchain.
- Docker and Docker Compose for local PostgreSQL and integration tests.
- Google Chrome for browser tests. Linux defaults to `/usr/bin/google-chrome`; set `CHROME_PATH` for another installed Chromium executable.

Maven dependencies are downloaded by `./mvnw`; frontend dependencies are pinned by `package-lock.json`.

## Local setup and development

### 1. Start PostgreSQL — repository root

```bash
docker compose up -d --wait postgres
```

Compose exposes PostgreSQL on `localhost:5432`, with database `warehouse_management` and local-only username/password `warehouse`. Data persists in the Compose-managed `warehouse_postgres_data` volume.

### 2. Start the backend — repository root

Supply initial credentials through the process environment; no administrator password is committed:

```bash
export INITIAL_ADMIN_USERNAME=demo_admin
export INITIAL_ADMIN_EMAIL=demo@example.com
read -rsp 'Initial administrator password: ' INITIAL_ADMIN_PASSWORD
export INITIAL_ADMIN_PASSWORD
cd backend
./mvnw spring-boot:run
```

The password must have at least 12 characters and at most 72 UTF-8 bytes. Provisioning runs only if no users exist. Change the password at first login before accessing operational screens.

- Backend: `http://localhost:8080`
- Health: `http://localhost:8080/actuator/health`

### 3. Start the frontend — another terminal, repository root

```bash
cd PresentationLayer
npm ci
npm run dev
```

Open **http://localhost:5173**. Vite requires that port to be available and proxies `/api` to `http://localhost:8080`.

Stop foreground backend/frontend processes with Ctrl+C; repeat their startup commands to restart. Stop PostgreSQL from the repository root with `docker compose down` (retains data). Do not remove volumes unless intentionally discarding local data.

### Configuration

Backend configuration is in `backend/src/main/resources/application.properties`:

| Environment variable | Required? | Purpose / safe local default |
|---|---|---|
| `DATABASE_URL` | Optional locally | `jdbc:postgresql://localhost:5432/warehouse_management` |
| `DATABASE_USERNAME` | Optional locally | `warehouse` |
| `DATABASE_PASSWORD` | Optional locally | `warehouse`; inject a secret outside local development |
| `INITIAL_ADMIN_USERNAME` | On empty user database | Initial login name, e.g. `demo_admin` |
| `INITIAL_ADMIN_EMAIL` | On empty user database | Initial email, e.g. `demo@example.com` |
| `INITIAL_ADMIN_PASSWORD` | On empty user database | User-supplied secret; no default |
| `SESSION_COOKIE_SECURE` | Optional | `false` for local HTTP; `true` requires HTTPS |
| `CORS_ALLOWED_ORIGINS` | Optional | Comma-separated exact origins; default `http://localhost:5173` |

Factory provider properties are `application.implementations.service=DEFAULT` and `application.implementations.data-access=POSTGRESQL`. Spring sessions use an HttpOnly, SameSite=Lax `WMS_SESSION` cookie and a 30-minute timeout. State-changing requests require CSRF protection.

Frontend variables:

- `VITE_API_BASE_URL`: optional, defaults to `/api`; see `PresentationLayer/.env.example`. All `VITE_*` values are public.
- `WMS_API_PROXY_TARGET`: optional Vite-process variable; defaults to `http://localhost:8080`. Useful when running an alternate local backend port.

Spring Boot does not automatically source the root `.env.example` or `.env` as shell environment variables. Export the values or inject them through the process runner. Never place secrets in frontend configuration.

## Migrations and demo walkthrough

Flyway applies migrations before Hibernate validates the schema:

- V1–V3: identity, shared catalog and operational tables.
- V4: demonstration companies, catalog, partners and opening inventory.
- V5: unit precision column alignment.
- V6: signed movements and database fulfillment bounds.
- V7: an additional same-company warehouse and demonstration orders.

These are portfolio migrations and include demo records on every fresh database. No separate seed command is required: starting the backend applies them automatically. Existing databases receive only pending migrations; restarting does not reset completed demo orders or stock. Do not edit applied migrations.

After login and password change:

1. Select **Acme Distribution**.
2. Open **Management → Resources**: Main Warehouse and Overflow Warehouse have storage locations suitable for transfers.
3. Open **Operations → Purchasing**, then details for `PO-DEMO-001`. Receive some or all five laptops into Main Warehouse / Aisle A Bin 01.
4. Open **Operations → Sales**, then `SO-DEMO-001`. Dispatch some or all two mice from the stocked Main location.
5. Open **Operations → Inventory** to view balances, adjust counts or transfer stock between Acme locations.
6. Open **Overview → Reports** for movement history and CSV export, or Dashboard for counts and low-stock balances.
7. Create ordinary users and assign company roles under **Management → Administration**. Ordinary users only see their authorized companies.

North Retail Group is separate and initially has no opening stock. Switching companies resets local workflow state and RTK Query caches.

## Verification

### Backend — from `backend/`

```bash
./mvnw test
WMS_POSTGRES_TESTS=true ./mvnw package
```

The first command runs unit/architecture tests and skips the eight opt-in integration tests. The second requires Docker, runs all tests against disposable PostgreSQL instances, and builds the executable JAR. It does not modify the Compose database.

Coverage includes factory/transaction lifecycle, authorization roles, invalid and duplicated fulfillment, real HTTP sessions/CSRF, membership revocation, cross-company denial, replay protection, concurrent dispatch without overselling and rollback of order/stock/movement changes.

### Frontend — from `PresentationLayer/`

```bash
npm run lint
npm run test
npm run build
npm audit
```

### Real browser acceptance — from `PresentationLayer/`

First build the backend JAR, then:

```bash
npm run test:e2e
```

Requires Java 25, Docker and Chrome. The runner starts disposable PostgreSQL, the packaged backend and Vite on temporary ports, generates temporary credentials, runs Playwright, and cleans up its processes/container. `CHROME_PATH=/path/to/chrome npm run test:e2e` overrides the browser executable.

The browser scenario exercises login/password change, purchase/sales creation and partial fulfillment, location creation, transfer, CSV download, company switching, user/membership administration and viewer restrictions. Application layers are real, not mocked.

Failure traces/screenshots are ignored under `PresentationLayer/test-results/`. These may contain temporary test data; do not publish them without review. Server logs are under `backend/target/browser-*.log` and `backend/target/portfolio-http.log`.

**Latest results:** see [PROJECT_STATUS.md](PROJECT_STATUS.md). Passing this suite is portfolio acceptance, not exhaustive production certification.

## Build artifacts and deployment

- Backend: `backend/target/warehouse-management-0.0.1-SNAPSHOT.jar`.
- Frontend: `PresentationLayer/dist/`.

With the same environment and a running database, the packaged backend can be started from the repository root:

```bash
java -jar backend/target/warehouse-management-0.0.1-SNAPSHOT.jar
```

Packaged startup and health were exercised by browser acceptance. The Vite proxy is development-only. A production frontend host must provide React Router history fallback and `/api` routing to the backend.

**No production target or deployment procedure is approved or tested.** Hosting, HTTPS/secret injection, production seed selection, migration rollout, session infrastructure and backup/restore/rollback procedures remain deployment work. Do not use the Compose development credentials in production. Applied migrations are forward-only; preserve a database backup before a future deployment and validate recovery procedures for that target.

## Limitations and troubleshooting

- Reservations, returns, cross-company transfers, costing, variants, conversions and complex approvals are excluded.
- Product/company/user tables have server pagination; company resource and order lists target modest portfolio datasets. Movement history/CSV exports are limited to the latest 500 rows (50 in the operational view).
- Reports use product/location identifiers; quantities are in each product’s unit, not a common valuation unit.
- The frontend build currently emits a bundle-size advisory. Full mobile/browser-matrix, accessibility certification, sustained-load and production hardening remain outside acceptance.
- Earlier pre-V6 adjustment records stored an unsigned amount; their historical sign cannot be reconstructed automatically. New adjustments and movements are signed.
- Invalid `JAVA_HOME`: point it at a Java 25 JDK before running Maven.
- Database startup failure: check `docker compose ps`, port 5432 and matching database environment values.
- Login/CSRF or CORS failure: use the documented frontend origin, confirm `CORS_ALLOWED_ORIGINS`, and refresh the login page. Secure cookies require HTTPS.
- HTTP 403: confirm account, active membership, selected company and role; initial password change must be completed.
- HTTP 409 during fulfillment: refresh order details before retrying; the previous request may already have succeeded.
- Skipped integration tests: set `WMS_POSTGRES_TESTS=true` with Docker accessible.
- Browser executable not found: set `CHROME_PATH` to an installed Chromium/Chrome executable.
