# Project Status

- Last updated: **2026-12-21**
- Project: Inventory and Warehouse Management System
- State: **Portfolio release v1.0.0 accepted by the owner; final verification recorded below**
- Architecture: five-layer Modular Layered Architecture
- Foundation acceptance: `5eb8242`, tag `v0.1.0-foundation`
- Production deployment: not approved or performed

## Authorization

The owner accepted the earlier correctness corrections and explicitly delegated remaining routine functional and technical decisions. Earlier requirements for individual business-policy approvals are superseded. `AGENTS.md`, `PROJECT_CONTEXT.md`, `BACKEND_ARCHITECTURE.md` and `FRONTEND_REQUIREMENTS.md` were synchronized with this authorization.

Explicit architectural requirements, Abstract Factory, constructor injection, mocking restrictions and the prohibition on multi-tenancy remain unchanged.

## Implemented release

| Area | Implemented behavior |
|---|---|
| Identity | Login/logout, CSRF, initial provisioning, forced initial password change, user/company editing and activation, password reset, company roles/memberships |
| Authorization | Fresh account/role checks, active company memberships, explicit actor propagation, backend ownership validation, system-admin-only global reporting/catalog modifications |
| Catalog | Shared categories/units/products, SKU and initial barcodes, search/pagination/sorting, lifecycle editing |
| Resources | Company warehouses and locations, warehouse editing/activation, suppliers/customers |
| Inventory | Balances, manual reception/dispatch, signed adjustments with reasons, atomic same-company transfers, movement history |
| Purchasing | Multi-line orders, details, confirmation, pre-fulfillment cancellation, partial reception and automatic completion |
| Sales | Multi-line orders, details, confirmation, pre-fulfillment cancellation, partial dispatch and automatic completion |
| Reporting | Company dashboard, low-stock balances, scoped stock/movement views, CSV, administrator all-company movement reporting |
| UI | Three navigation groups, responsive collapsible drawer, breadcrumbs, company selection/cache reset, permission-aware controls, form validation and feedback |
| Demonstration | Two companies, three warehouses/locations, four products, opening stock, supplier/customer and ready-to-process purchase/sales orders |

## Significant decisions

- SYSTEM_ADMIN accesses every company and administers shared catalog, users and memberships.
- OWNER/ADMIN manage their company resources and operations; MEMBER operates stock and orders; VIEWER is read-only.
- Sessions refresh authorities for every HTTP request. Operational BusinessLayer checks current membership/account/company records.
- Company ownership is explicit through domain relationships. No tenant identifiers, contexts, resolution, schemas or implicit repository predicates were added.
- Catalog masters remain application-wide.
- Reservations and returns are deferred. Cross-company transfers are excluded.
- Negative stock is prohibited. Location locks serialize availability checks, including initially absent balances. Transfers lock locations in ascending ID order.
- Orders can be fulfilled directly from draft or confirmed state. Cancellation is allowed only before any fulfillment.
- Receipt/dispatch requests carry the displayed aggregate version. Replays/stale versions are rejected with HTTP 409 and no additional inventory changes.
- Fulfillment validates line ownership, uniqueness and outstanding quantities before mutation. Partial fulfillment advances the aggregate version even when status stays unchanged.
- Quantities respect product unit precision. Movements store signed quantities; order, line, movement and balance changes share an executor-owned transaction.
- Playwright was selected as a development-only acceptance tool. Browser, API, ServiceLayer, BusinessLayer and PostgreSQL are real in browser tests.
- Exact CORS origins are configurable for local/browser-test hosts. Production hosting remains undecided.

## Architecture verification

- Abstract factories retain explicit provider switches, singleton guards and initialization order.
- Services depend on concrete business objects and storage-independent transaction contracts.
- Authentication lookup and administrator provisioning now pass through ServiceLayer/BusinessLayer rather than accessing storage from HTTP configuration.
- Business objects enforce company permissions, operational relationships and stock validity.
- PostgreSQL persistence retains SQL/ORM/locking details; the executor exclusively controls transaction lifecycle.
- API exposes ServiceLayer response records. Architecture rules cover catalog, operations and reporting dependencies in addition to identity.
- Only permitted ServiceLayer/DataAccess abstractions are mocked in unit tests.

## Verification results

Executed with the existing Java 25.0.5.1 JDK (`JAVA_HOME=/home/andrew/.cache/jdks/jdk-25.0.5.1+2`), Maven Wrapper 3.9.9, Node 25.2.1 and npm 11.6.2.

| Working directory | Command | Actual result |
|---|---|---|
| `backend/` | `WMS_POSTGRES_TESTS=true ./mvnw package` | **61 tests passed**, zero failures/errors/skips; executable JAR built |
| `PresentationLayer/` | `npm run lint` | Passed |
| `PresentationLayer/` | `npm run test` | 2 component tests passed |
| `PresentationLayer/` | `npm run build` | Passed; bundle-size advisory |
| `PresentationLayer/` | `npm run test:e2e` | 1 comprehensive browser scenario passed with real backend/database |
| `PresentationLayer/` | `npm audit` | Zero vulnerabilities reported |
| Repository root | `docker compose config --quiet` | Passed |

Backend totals include eight ArchUnit rules, six authorization-role tests, four PostgreSQL order-persistence tests and four real HTTP acceptance/security tests.

### Verified principal scenarios

- Fresh PostgreSQL migrations V1–V7, Hibernate validation and packaged startup/health.
- Administrator login, mandatory password change and CSRF enforcement.
- Purchase creation, partial/full reception, aggregate revisions and replay rejection.
- Sales creation, partial/full dispatch, aggregate revisions and replay rejection.
- Order-line ownership/quantity validation and transactional conflict rollback.
- Concurrent dispatch: one unit cannot be sold twice.
- Cross-company resource access/partner mismatch/transfer rejection.
- Viewer read-only permissions, member operation permission and immediate membership revocation.
- Browser resource/location creation, same-company transfer, reporting and CSV download.
- Company switching and UI cache/state reset.
- Browser user creation, membership assignment and viewer restrictions.

All test databases are disposable and separate from Compose. The browser runner cleans up its application/Vite processes and database container. Earlier browser failures exposed a database readiness race and a test-origin CORS mismatch; both were corrected and the scenario rerun successfully.

## Migrations

- V1–V3: identity, catalog and operations schemas.
- V4: initial demonstration data.
- V5: unit precision schema correction.
- V6: signed inventory movements and fulfillment quantity bounds.
- V7: same-company overflow warehouse and demonstration purchase/sales orders.

Applied migrations were preserved; corrections use new migrations.

## Documentation

README is the concise entry point: requirements, Docker installation by operating system, easy demo startup/login, container management, troubleshooting and links to project requirements. `docs/DEVELOPMENT.md` covers development-tool installation, Bash/PowerShell startup, environment variables, migrations, tests, builds and deployment limitations. Repeated implementation explanations and release narration were removed from README.

## Release preparation

- Release identifier: `v1.0.0` (local Git tag; no push authorized).
- Owner accepted the implemented portfolio scope and recorded verification.
- Reviewed startup/access/shutdown instructions and clarified automatic demonstration-data loading.
- Reviewed release file paths and credential-pattern matches: no apparent private credentials, temporary test data or generated build artifacts are included. Local database defaults and safe examples are intentional.
- Added root environment-file and temporary-file exclusions; backend build outputs and frontend dependencies/build/browser outputs remain ignored.
- Release preparation changes only documentation and ignore rules; the previously verified executable changes are included in the release commit. The full test suite was not repeated.
- Release checks: `git diff --check`, `docker compose config --quiet` and representative `git check-ignore` checks passed. Existing reports for current backend test classes total 61 passing tests; an obsolete report for the removed `WarehouseManagementApplicationTests` remains only in ignored `backend/target/`. The existing browser result records a pass.

## Post-release local setup improvement

- Owner requested simpler setup for nontechnical reviewers, with credentials directly in Compose.
- Compose now defines PostgreSQL, backend and frontend containers, public initial demo credentials, startup dependencies and readiness checks. Ports are exposed only on the local computer.
- Added backend/frontend Dockerfiles and restricted build contexts. The local demo uses the existing Vite development server; production hosting remains undecided.
- README now starts with a beginner-oriented setup path, sign-in details, container create/list/start/stop commands, data-preservation explanations and troubleshooting. Manual developer startup remains documented separately.
- Verified on Linux with an isolated `wms-setup-check` Compose project:
  - `docker compose -p wms-setup-check up -d --build --wait --wait-timeout 240`: both images built; all three containers healthy. The backend image build uses `-DskipTests`; it is not a new full test-suite run.
  - Real Chrome/Playwright smoke checks: public demo login, mandatory password change, dashboard, `PO-DEMO-001` and `SO-DEMO-001` passed.
  - `docker compose -p wms-setup-check stop`, `ps -a`, `start`, `down`, and `up -d --wait` succeeded. Browser login with the changed password and the preserved demo order passed after recreation.
  - `docker compose config --quiet` and `git diff --check` passed.
  - Removed the isolated test containers/network/volume after verification. No existing application database was used. Docker Desktop on Windows/macOS was not independently tested.

## Remaining limitations

- Excluded from this release: reservations, returns, cross-company transfers/advanced workflows, costing, variants, unit conversions and complex approvals.
- Resource/order lists are intended for modest portfolio datasets. Product/company/user tables are server-paginated; movement views/exports are capped at 50/500 rows.
- Reporting uses product/location identifiers and per-product quantities; it is not financial valuation.
- Historical pre-V6 adjustment direction cannot be recovered automatically from previously unsigned values.
- Bundle optimization, extensive browser/mobile/accessibility matrices, sustained load, distributed sessions and exhaustive production hardening are not acceptance claims.
- Production target, deployment, secret infrastructure, demo-seed selection, backups and rollback procedures remain unapproved and unverified.

The approved portfolio workflows are implemented and exercised. There are no remaining intermediate policy approvals blocking this release.
