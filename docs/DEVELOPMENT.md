# Development setup

[Back to README](../README.md)

This guide runs PostgreSQL in Docker and the backend/frontend directly on your computer. To simply try the application, use the [easy setup](../README.md#run-the-application--easy-setup).

## 1. Install the tools

| Tool | Required version / installation |
|---|---|
| Docker and Compose | Follow [Install Docker](../README.md#install-docker). Docker must be running. |
| Java JDK | Install **25**, for example [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). Set `JAVA_HOME` to the JDK directory and add its `bin` directory to `PATH`. |
| Node.js and npm | Install **Node.js 25** with **npm 11** from the [Node.js downloads](https://nodejs.org/en/download). These are the verified project versions. |
| Editor | Any Java/JavaScript-capable editor or IDE. Configure its Java SDK as JDK 25. |
| Git | Optional when using a project ZIP; needed to clone and contribute changes. |
| Chrome/Chromium | Required only for browser acceptance tests. |

For `JAVA_HOME`, use your operating system's environment-variable settings or your shell configuration. Point it to the JDK folder, not its `bin` subfolder. Open a new terminal after installing tools or changing `PATH`.

Check:

```bash
java -version
javac -version
node --version
npm --version
docker version
docker compose version
```

Java and `javac` should report 25, Node 25.x and npm 11.x. Maven **3.9.9** is supplied by the repository's wrapper; no separate Maven installation is required.

Download/extract or clone the project and open its root folder in your editor. The root contains `docker-compose.yml`, `backend/` and `PresentationLayer/`.

## 2. Start the database

From the repository root:

```bash
docker compose stop
docker compose up -d --wait postgres
```

The first command stops a previously running full demo, freeing the backend/frontend ports. Only PostgreSQL is needed in Docker for this workflow.

| Database setting | Local value |
|---|---|
| Host and port | `localhost:5432` |
| Database | `warehouse_management` |
| Username / password | `warehouse` / `warehouse` |

Data is stored in the Compose-managed `warehouse_postgres_data` volume. This workflow shares the same database as the full Compose demo when run from the same project folder.

## 3. Start the backend

In a terminal at the repository root, set the initial administrator credentials and start Spring Boot.

**Linux/macOS — Bash:**

```bash
export INITIAL_ADMIN_USERNAME=demo_admin
export INITIAL_ADMIN_EMAIL=demo@example.com
export INITIAL_ADMIN_PASSWORD='WarehouseDemo2026!'
cd backend
./mvnw spring-boot:run
```

**Windows — PowerShell:**

```powershell
$env:INITIAL_ADMIN_USERNAME = 'demo_admin'
$env:INITIAL_ADMIN_EMAIL = 'demo@example.com'
$env:INITIAL_ADMIN_PASSWORD = 'WarehouseDemo2026!'
cd backend
.\mvnw.cmd spring-boot:run
```

These are the same public local-demo credentials as Compose. Maven downloads dependencies on first use. The backend runs at **http://localhost:8080**; **http://localhost:8080/actuator/health** should report `UP`.

Flyway automatically applies pending migrations from `backend/src/main/resources/db/migration/` before schema validation. Migrations V1–V7 include sample data. Do not edit applied migrations; add a new migration for schema changes.

Administrator provisioning runs only when there are no users. Existing passwords and demo activity are preserved. New accounts must change the initial password at first login; passwords require at least 12 characters and at most 72 UTF-8 bytes.

## 4. Start the frontend

Open another terminal at the repository root:

```bash
cd PresentationLayer
npm ci
npm run dev
```

Open **http://localhost:5173**. Vite proxies `/api` to the backend. Use `npm ci` again after dependency changes; use `npm run dev` for normal restarts.

Stop the backend and frontend with **Ctrl+C** in their terminals. Stop PostgreSQL from the root with `docker compose stop postgres`. Repeat the startup commands to resume.

## Configuration

The full Compose demo gets its settings from `docker-compose.yml`. For direct backend startup, export environment variables or configure them in your IDE. Spring Boot does **not** automatically load the root `.env` or `.env.example` into the process environment.

Backend settings are in `backend/src/main/resources/application.properties`:

| Variable | Required? | Purpose / local value |
|---|---|---|
| `DATABASE_URL` | Optional locally | JDBC URL; default `jdbc:postgresql://localhost:5432/warehouse_management` |
| `DATABASE_USERNAME` | Optional locally | Database user; default `warehouse` |
| `DATABASE_PASSWORD` | Optional locally | Database password; default `warehouse` |
| `INITIAL_ADMIN_USERNAME` | For an empty user database | Initial login; `demo_admin` |
| `INITIAL_ADMIN_EMAIL` | For an empty user database | Initial email; `demo@example.com` |
| `INITIAL_ADMIN_PASSWORD` | For an empty user database | Initial password; public demo value `WarehouseDemo2026!` |
| `SESSION_COOKIE_SECURE` | Optional | Default `false` for local HTTP; `true` requires HTTPS |
| `CORS_ALLOWED_ORIGINS` | Optional | Exact allowed origins, comma-separated; default `http://localhost:5173` |

Factory providers are explicitly configured as `application.implementations.service=DEFAULT` and `application.implementations.data-access=POSTGRESQL`.

Frontend configuration:

| Variable | Required? | Purpose / default |
|---|---|---|
| `VITE_API_BASE_URL` | Optional | Browser API URL; `/api`. See `PresentationLayer/.env.example`. |
| `WMS_API_PROXY_TARGET` | Optional | Vite-process proxy target; `http://localhost:8080` outside Compose |

All `VITE_*` values are public. Keep private credentials out of frontend configuration; use process/IDE environment settings for backend secrets.

## Tests and builds

### Backend — from `backend/`

```bash
./mvnw test
WMS_POSTGRES_TESTS=true ./mvnw package
```

The first command runs unit/architecture tests and skips eight opt-in integration tests. The second requires Docker, runs all backend tests against disposable PostgreSQL databases and builds the JAR. It does not use the demo database.

PowerShell:

```powershell
.\mvnw.cmd test
$env:WMS_POSTGRES_TESTS = 'true'
.\mvnw.cmd package
```

### Frontend — from `PresentationLayer/`

```bash
npm run lint
npm run test
npm run build
npm audit
```

### Browser acceptance — from `PresentationLayer/`

After building the backend JAR:

```bash
npm run test:e2e
```

Requires Docker, Java 25 and Chrome/Chromium. Set `CHROME_PATH` to your installed browser executable if it is not `/usr/bin/google-chrome`. Use `export CHROME_PATH='/path/to/chrome'` in Bash or `$env:CHROME_PATH = 'C:\path\to\chrome.exe'` in PowerShell before the command.

The runner starts a disposable database, backend and frontend, exercises the real UI/API, then cleans up. Logs are in `backend/target/browser-*.log`; failure traces/screenshots are in `PresentationLayer/test-results/` and can contain temporary test data.

Recorded results and platform limitations: [PROJECT_STATUS.md](../PROJECT_STATUS.md). Compose image builds skip tests; use the commands above for verification.

## Builds and deployment

| Component | Output |
|---|---|
| Backend | `backend/target/warehouse-management-0.0.1-SNAPSHOT.jar` |
| Frontend | `PresentationLayer/dist/` |

With PostgreSQL running and the backend environment configured, start the packaged backend from the repository root:

```bash
java -jar backend/target/warehouse-management-0.0.1-SNAPSHOT.jar
```

Verify **http://localhost:8080/actuator/health**. Stop with Ctrl+C.

Production deployment is pending. A frontend host must support React Router history fallback and route `/api` to the backend; the Vite development proxy is not a production server. Production credentials must be injected separately from the public Compose defaults.

Migrations run automatically at backend startup. Production migration rollout, demo-seed selection, backups, restore and rollback procedures require a deployment decision and validation. No production deployment or recovery procedure has been tested.

## Developer troubleshooting

- **Wrong Java version / invalid `JAVA_HOME`:** select a JDK 25 installation in both your shell and IDE.
- **Docker permission denied on Linux:** complete Docker's official [post-installation setup](https://docs.docker.com/engine/install/linux-postinstall/) for your account.
- **Login/CSRF error:** use `http://localhost:5173`, check allowed origins and refresh the page. Secure cookies require HTTPS.
- **HTTP 403:** complete the initial password change and check account/company membership permissions.
- **HTTP 409 on fulfillment:** refresh the order before retrying; it may already have been processed.
- **Integration tests skipped:** set `WMS_POSTGRES_TESTS=true` and ensure Docker is accessible.
- **Browser not found:** set `CHROME_PATH` as described above.
