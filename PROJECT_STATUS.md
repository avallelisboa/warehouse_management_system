# Project Status

- Last updated: 2026-12-20
- Project: Inventory and Warehouse Management System
- Architecture: five-layer Modular Layered Architecture
- Phase: autonomous portfolio implementation and correctness review
- Authorization: Phase 2.1 and subsequent portfolio modules authorized, subject to binding policy constraints
- Implementation state: incomplete; business-policy decisions and functional integration remain outstanding
- Foundation baseline: Phase 1 accepted at commit/tag v0.1.0-foundation

- Existing uncommitted identity, catalog, warehouse, inventory, purchasing, sales, reporting and demonstration-data work was preserved.
- Earlier statements that the complete portfolio was implemented and verified were contradicted by code inspection. Passing the current tests does not establish full acceptance.

## Current Review: 2026-12-20

### Completed in this continuation

- Read the binding documents and inspected tracked and untracked implementation.
- Rejected null, zero and negative receipt/dispatch quantities before storage calls; retained signed adjustments.
- Validated all fulfillment lines before mutation: ownership by the requested order, unique line IDs, positive quantities and outstanding-quantity bounds.
- Rejected stale aggregate versions and fulfillment of closed orders.
- Prevented assigning fulfilled statuses through generic status updates.
- Kept partially fulfilled orders open until every line is complete.
- Made order persistence advance its optimistic version on partial fulfillment even when status stays unchanged.
- Documented aggregate save/transaction guarantees in purchase and sales repository contracts.
- Added 11 business regression tests and four real PostgreSQL integration tests for partial fulfillment and rollback of line, stock and movement changes after an interleaved transaction conflict.
- Added the missing Vite `/api` development proxy to the backend at port 8080.
- Updated README setup, integration verification, current limitations and build/deployment documentation.

### Remaining work and essential policy blockers

The autonomous authorization does not override the explicit prohibition on inventing pending domain policies in `PROJECT_CONTEXT.md` and `AGENTS.md`. Completion requires decisions on:

1. Operational permissions for OWNER, ADMIN, MEMBER and VIEWER; company visibility, membership revocation and authorized cross-company operations/reporting.
2. Reservation lifecycle and available-stock semantics; returns eligibility, quantities, destination and audit behavior.
3. Receipt/dispatch confirmation requirements, partial-fulfillment cancellation, transfer lifecycle, quantity precision and costing.

Current code has operational company-access gaps: several endpoints admit any authenticated user, and the operations service does not enforce membership. Parent-company compatibility is not consistently validated for partners, orders and locations. These are existing defects, not approved policies or production-ready behavior.

Routine implementation still needed after policy resolution:

- Connect receipt/dispatch and lifecycle UI actions; replace report and management placeholders.
- Complete navigation, permission-aware controls, operational forms, error feedback, pagination and selection/cache behavior.
- Implement reservations and returns under approved rules.
- Move authoritative stock/domain rules out of persistence, narrow the oversized operations units, and review architecture tests and API contracts.
- Add security, API, repository concurrency and browser acceptance coverage across companies.

No complete-portfolio acceptance or production readiness is claimed.

## Approved Application Model

- The application supports multiple ordinary Company domain entities in one database.
- Multi-tenant architecture and tenancy frameworks are prohibited.
- No tenant entity, tenant identifier, tenant context or tenant resolution middleware is allowed.
- Warehouses and company-operational resources use explicit domain ownership relationships.
- Shared catalog masters are the default for products, variants, categories and units of measurement unless a detailed approved requirement establishes otherwise.
- Cross-company operations and reporting require explicit business operations and authorization.
- Company-specific visibility is not implemented by implicit repository filtering.

## Binding Documents

- `AGENTS.md`
- `PROJECT_CONTEXT.md`
- `BACKEND_ARCHITECTURE.md`
- `FRONTEND_REQUIREMENTS.md`
- `PROJECT_STATUS.md`
- `README.md`
- `opencode.json`

## Existing Phase 2.1 Implementation (full acceptance not reverified)

- Company creation, modification, listing, details and deactivation.
- Application-wide user creation, modification, listing, details and deactivation.
- Company membership creation, listing and activation/deactivation.
- BCrypt password hashing and password change/reset operations.
- HttpOnly cookie sessions with CSRF protection and session fixation migration.
- Spring Security method authorization with system and company membership authorities.
- Secure initial administrator provisioning through environment variables.
- Authenticated React routing and Administration management screens.
- Server-side company and user pagination, search and sorting.
- Optimistic version columns for companies, users and memberships.

## Approved Architecture

- Single Maven module backend and separate JavaScript React frontend.
- Exactly five logical layers with package-level backend separation.
- Lowercase repository contracts in BusinessLayer packages.
- Abstract Factory infrastructure using static singletons and explicit initialization.
- DataAccessFactory initialized before ServiceFactory.
- ServiceFactory responsible for reusable service dependency composition.
- DataAccessFactory responsible for persistence resources and shutdown.
- Services receive concrete business objects by constructor injection.
- Business objects receive storage-independent repository contracts by constructor injection.
- Operation-scoped Unit of Work and transaction executor.
- No ThreadLocal state, service locators or factory access from ordinary services/business objects.
- ServiceLayer and DataAccessLayer only may be interchangeable or mocked.
- API, BusinessLayer and PresentationLayer remain concrete.
- ArchUnit enforces package and dependency boundaries.

## Transaction Decisions

- The transaction executor exclusively commits, rolls back and closes transactions.
- IUnitOfWork is a storage-independent marker context.
- JPA/EntityManager details are confined to DataAccessLayer.
- PostgreSQL unit of work state transitions are explicit.
- Cleanup failures are suppressed into original exceptions or errors.
- Resource closure is idempotent.
- Admission and shutdown use an atomic gate.
- Release handles use exactly-once active-operation accounting.
- Persistence exceptions are translated to StorageException at the executor boundary.

## Phase 1 Implementation

Completed so far:

- Java 25 and Maven Foundation.
- Maven Wrapper 3.9.9.
- Spring Boot 4.2.1 backend shell.
- Backend package boundaries and factory infrastructure.
- Storage-independent transaction contracts.
- PostgreSQL/JPA Unit of Work and transaction executor foundations.
- Atomic admission/shutdown gate.
- JUnit 6, Mockito and ArchUnit test foundation.
- React/Vite JavaScript shell.
- Redux Toolkit, RTK Query, React Router and MUI foundation.
- Approved three-primary-navigation shell with placeholders.
- Vitest/Testing Library and ESLint foundation.
- Docker Compose PostgreSQL configuration.

Remaining optional or deferred:

- Dependency convergence review remains an optional hardening task.

The former foundation deferrals have substantial implementation in the working tree. The current review above identifies remaining work. Production hardening and deployment remain pending.

## Verified Versions

Backend:

- Spring Boot 4.2.1 and Spring Framework 7.1.1.
- Hibernate ORM 7.4.18.Final.
- PostgreSQL JDBC 42.7.15.
- Flyway 12.11.0.
- JUnit 6.1.3.
- Mockito 5.24.0.
- Testcontainers 2.0.5.
- ArchUnit 1.5.1.
- Maven Compiler Plugin 3.14.1.
- Maven Surefire Plugin 3.5.4.
- Maven Wrapper/Maven 3.9.9.

Frontend:

- React and React DOM 19.3.1.
- Vite 8.4.4.
- Vitest 4.1.12.
- Redux Toolkit 2.16.0 and React Redux 9.3.2.
- React Router DOM 7.18.8.
- MUI Material and Icons 9.6.0.
- Testing Library React 16.3.3 and Jest DOM 6.9.1.
- Sass 1.109.0.

Infrastructure:

- PostgreSQL Docker image 18-alpine, running PostgreSQL 18.7 during smoke testing.
- Docker Compose v2.40.3-desktop.1.

## Verification Status — Current Review

Backend:

- Maven dependency resolution: passed.
- Backend compilation: passed.
- Backend test suite with PostgreSQL integration enabled: 51 tests passed, 0 failures, 0 errors, 0 skipped.
- Maven package build: passed and produced a re-packaged Spring Boot JAR.
- ArchUnit: 8 rules passed.
- Disposable PostgreSQL 18.7 startup, Hibernate validation and all five Flyway migrations passed in integration tests.
- HTTP health/login and full browser flows were not rerun in this continuation.

Frontend:

- ESLint: passed.
- Vitest: 2 tests passed (shell navigation and operations rendering).
- Vite production build: passed.
- Build reports a bundle-size warning for further code-splitting, not a build failure.

Tools:

- Java 25.0.5.1.
- Maven 3.9.9.
- Node 25.2.1.
- npm 11.6.2.
- Docker 26.1.5.
- Docker Compose v2.40.3-desktop.1.

## Formal Acceptance

Phase 1 is accepted at commit `5eb8242` with tag `v0.1.0-foundation`. Autonomous completion authorization covers the remaining portfolio modules implemented here.

## Historical Foundation Review

These are the prior foundation review notes, not a renewed acceptance of the expanded portfolio. In particular, the current desktop drawer and expanded navigation require review, and the dependency audit was not rerun in this continuation.

1. **Shutdown permanent partial-close state:** Resolved. EMF and Hikari closure are tracked independently; successful resources remain closed and failed resources remain retryable.
2. **Partial startup cleanup:** Resolved. The factory bean and independently acquired EMF/DataSource are cleaned with failures preserved.
3. **Incorrect ArchUnit factory package exception:** Resolved. Factory exceptions are assigned to concrete factory types rather than nonexistent package exclusions.
4. **Incomplete factory and service restrictions:** Resolved. Exact application-package scopes and additional layer/dependency rules are present.
5. **Rollback cleanup preserving only RuntimeException:** Resolved. Cleanup catches Throwable where necessary and retains primary RuntimeException/Error instances.
6. **Unit close only catching runtime exceptions:** Resolved. Unit close and startup cleanup use Throwable-safe cleanup boundaries.
7. **Insufficient transaction test coverage:** Resolved. Success, operation failure, commit, rollback, close, initialization, Error, suppression, concurrency and shutdown scenarios have tests.
8. **Weak factory tests:** Resolved. Preinitialization, explicit provider selection, successful reuse and repeated initialization rejection are tested.
9. **Contradictory status information:** Resolved. Verified startup, packaging, health and audit results now agree across status and README documentation.
10. **Non-collapsible frontend drawer:** Resolved. Desktop persistent drawer and mobile temporary drawer are responsive and testable.
11. **Incomplete frontend module structure:** Resolved as intentionally deferred. No speculative functional modules were created; modules begin with their authorized vertical slices.
12. **Unnecessary React type packages:** Resolved as retained. They support editor/JSDoc tooling and do not introduce TypeScript source.
13. **Vitest vulnerabilities:** Resolved. Vitest 4.1.12 was installed directly and the final npm audit reports zero vulnerabilities.

## Significant Implementation Decisions

- A Spring application initializer explicitly initializes DataAccessFactory before ServiceFactory.
- Persistence infrastructure is created manually, preventing duplicate Spring JPA/DataSource infrastructure.
- Transaction lifecycle is executor-owned; business objects receive only the storage-independent unit context.
- The admission gate atomically rejects new transactions during shutdown and exactly once releases active-operation counts.
- EMF closure precedes DataSource closure.
- Frontend sidebar state remains local to `ApplicationLayout`; Redux is reserved for approved shared state.
- React 19 type declarations are retained because JavaScript-only source is unchanged and editor tooling remains valid.

## Files Created or Modified

Primary implementation areas:

- `backend/pom.xml`
- `backend/src/main/java/com/wms/**`
- `backend/src/test/java/com/wms/**`
- `backend/src/main/resources/application.properties`
- `PresentationLayer/package.json`
- `PresentationLayer/package-lock.json`
- `PresentationLayer/src/app/store.js`
- `PresentationLayer/src/layouts/ApplicationLayout.jsx`
- `PresentationLayer/src/shared/api/baseApi.js`
- `PresentationLayer/src/theme/theme.js`
- `PresentationLayer/src/styles/main.scss`
- `PresentationLayer/src/test/**`
- `PresentationLayer/vite.config.js`
- `PresentationLayer/eslint.config.js`
- `docker-compose.yml`
- `.env.example`
- `PresentationLayer/.env.example`
- `README.md`
- `PROJECT_STATUS.md`
- Binding project documents updated for approved foundation decisions.

## Automated Tests

- 51 backend tests with `WMS_POSTGRES_TESTS=true`, including 8 ArchUnit rules and four PostgreSQL integration tests.
- Unit-of-work commit, rollback, close, initialization and Error-preservation tests.
- Admission/shutdown concurrency and exactly-once release tests.
- Partial resource-close, timeout and interruption tests.
- Explicit provider and repeated factory initialization tests.
- Frontend navigation shell and operations rendering tests.
- Inventory quantity regression tests and order-line ownership, prevalidation, duplicate-line, quantity, status and version tests.
- PostgreSQL successive partial/full receipt/dispatch and conflicting-transaction rollback tests.

## Actual Verification Commands and Results

```bash
cd backend
JAVA_HOME=/home/andrew/.cache/jdks/jdk-25.0.5.1+2 WMS_POSTGRES_TESTS=true ./mvnw package
```

Results: 51 tests passed, no failures/errors/skips; executable JAR produced. Integration tests used disposable PostgreSQL with V1–V5 and demo data; containers and factory resources were closed afterward. The initial plain `./mvnw test` failed because `JAVA_HOME` was invalid; the existing cached Java 25 JDK resolved this environment issue. Regression tests were run before the fixes and exposed nine failing test cases, then passed after implementation.

```bash
cd PresentationLayer
npm run lint
npm run test
npm run build
```

Results: lint passed; 2 tests passed; production build passed with a bundle-size warning. Dependency audit was not rerun. See README for portable JDK setup and integration commands.

```bash
docker compose config
docker compose up -d postgres
docker compose down
```

Historical result from the earlier continuation: Compose configuration validated and PostgreSQL was started/stopped. This continuation used Testcontainers instead of changing the Compose database.

## Existing Functional Modules (not complete acceptance)

- Company and identity management.
- Shared category, unit of measurement and product catalog.
- Product barcodes and activation state.
- Company-owned warehouses and storage locations.
- Stock balances, movements, reception, dispatch, adjustments and transfers.
- Suppliers and customers.
- Purchase and sales order domain workflows.
- Dashboard and stock/movement reporting with CSV export endpoints.
- Seed demonstration data.

## Known Limits

- The current review lists functional, authorization and policy gaps.
- Frontend operational screens provide basic listing/creation; they do not complete all workflows.
- The PostgreSQL integration suite covers order fulfillment only, not complete application acceptance.
- Production authentication hardening and deployment approval remain pending.
- Prior dependency audit results are historical; no current audit claim is made.

## Historical Phase 2.1 Smoke Verification

- V1 Phase 2 identity migration applied successfully.
- Initial administrator provisioning and environment-only credentials verified.
- Session login, CSRF cookie and `/api/auth/me` verified.
- `/api/companies` creation verified during smoke testing.
- Backend package build is verified through the final test run.
- Frontend lint, test and production build passed.
- npm audit reports zero vulnerabilities.
- PostgreSQL and application processes were stopped after verification.

## Completion State

- Portfolio implementation remains incomplete. Current fixes and automated verification passed; policy decisions and the listed functional/security work remain.
- Testcontainers resources started by this continuation were stopped. Production deployment and advanced variants/conversions/approval workflows remain outside scope.

## Formal Completion Recommendation

Phase 1 remains accepted at tag `v0.1.0-foundation`. Do not accept the full portfolio until the listed policy, authorization, functional and acceptance gaps are resolved.
