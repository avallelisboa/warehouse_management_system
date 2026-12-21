# Warehouse Management System

A portfolio application for managing products, warehouses, inventory, purchasing and sales. Includes users and company permissions, reports, CSV exports and sample data.

- **Try the application:** follow the guide below.
- **Work on the code:** see [Development setup](docs/DEVELOPMENT.md).
- **Project scope and verification:** see [PROJECT_STATUS.md](PROJECT_STATUS.md).

## Requirements

| To run the demo | To develop the application |
|---|---|
| Docker with Docker Compose, a web browser, and this project folder | Everything for the demo, plus Java JDK 25, Node.js 25 and npm 11 |
| Internet access for the first build | An editor; Git if cloning the repository |
| A computer meeting Docker's requirements for your operating system | Chrome/Chromium for browser tests |

The demo installs Java, Node.js and PostgreSQL inside Docker for you. You do not need to install them separately or create configuration files.

## Install Docker

Choose the instructions for your computer. If Docker is already installed and running, skip to **Check the installation**.

### Windows

1. Download Docker Desktop from the [official Windows installation page](https://docs.docker.com/desktop/setup/install/windows-install/). Check its system requirements.
2. Open the installer and follow the prompts. Choose the **WSL 2** backend when offered.
3. If WSL needs installing, open PowerShell as administrator, run `wsl --install`, and restart when requested. For an existing WSL installation, use `wsl --update`.
4. Open **Docker Desktop** from the Start menu, complete its first-run setup and wait until Docker is running. Use **Linux containers** for this application.

### macOS

1. Download Docker Desktop for your chip type (**Apple silicon** or **Intel**) from the [official Mac installation page](https://docs.docker.com/desktop/setup/install/mac-install/).
2. Open the downloaded `.dmg` file and drag Docker into **Applications**.
3. Open **Docker** from Applications, complete its first-run setup and wait until Docker is running.

### Linux

1. Follow the [Docker Desktop for Linux installation guide](https://docs.docker.com/desktop/setup/install/linux/) for your distribution: check prerequisites, download its package and install it using the linked distribution instructions.
2. Launch **Docker Desktop** from your applications menu and complete its first-run setup.

Developers using Docker Engine instead can follow the [official Engine installation guide](https://docs.docker.com/engine/install/) (for example, [Ubuntu](https://docs.docker.com/engine/install/ubuntu/)). Install both the **Buildx** and **Compose** plugins, start Docker, and complete the linked Linux post-installation steps so your development account can run Docker.

### Check the installation

Open a terminal — **PowerShell** on Windows or **Terminal** on macOS/Linux — and run each command:

```bash
docker version
docker compose version
docker run --rm hello-world
```

The first commands should show version information; the last should print **Hello from Docker!**. Docker Desktop includes Compose. On a managed work computer, your IT team can help with installation permissions.

## Run the application — easy setup

### 1. Open the project folder

Download and extract the project, or use the folder you were given. Open a terminal in the folder containing **`docker-compose.yml`**. Many file managers offer **Open in Terminal** when you right-click inside the folder.

### 2. Create and start the containers

Copy this command into the terminal and press Enter:

```bash
docker compose up -d --build --wait
```

Docker creates three **containers**: the database, application server and website. It loads the sample data automatically. The first build can take several minutes; wait for the command to finish successfully. The application keeps running if you close the terminal.

### 3. Sign in

Open **http://localhost:5173** in your browser.

| Field | Value |
|---|---|
| Username | `demo_admin` |
| Initial password | `WarehouseDemo2026!` |

These public demo credentials are included in `docker-compose.yml`. At first sign-in, enter that password as the **Current password** and choose a new password of at least 12 characters. Remember your new password: restarting does not reset it.

If you have used the database before, use your existing account and password.

### 4. Explore the sample data

Select **Acme Distribution**, then try:

- **Overview → Dashboard / Reports:** view stock summaries and download movement reports.
- **Operations → Purchasing:** open `PO-DEMO-001` and receive goods.
- **Operations → Sales:** open `SO-DEMO-001` and dispatch goods.
- **Operations → Inventory:** view or transfer stock between the company's locations.

No separate database setup or sample-data command is needed.

### 5. Stop, start and list containers

Run these commands from the project folder:

| Action | Command |
|---|---|
| List this application's containers | `docker compose ps -a` |
| Stop the application | `docker compose stop` |
| Start it again | `docker compose start` |
| Create missing containers and start | `docker compose up -d --wait` |
| Rebuild after updating the project | `docker compose up -d --build --wait` |
| Remove containers while keeping saved data | `docker compose down` |
| List all running Docker containers | `docker ps` |
| List all Docker containers, including stopped ones | `docker ps -a` |

**Up / healthy** means ready; **Exited** means stopped. After starting, allow a moment for the application to become ready. You can also view containers in Docker Desktop's **Containers** screen.

Stopping or removing containers with the commands above preserves your database. Do not add `--volumes` or `-v` to `down` unless you intend to erase your saved data.

## Troubleshooting

| Problem | What to do |
|---|---|
| Docker cannot connect / is not running | Open Docker Desktop and wait for startup to finish. |
| No configuration file found | Open the terminal in the folder containing `docker-compose.yml`. |
| A port is already in use | Stop another copy of the application. Ports 5173, 8080 and 5432 must be available. |
| Website does not open | Run `docker compose ps -a`, then `docker compose up -d --wait`. Open exactly `http://localhost:5173`. |
| Initial password is rejected | Use the password chosen at first sign-in. Startup credentials do not reset existing accounts. |
| Build fails or a container is unhealthy | Run `docker compose logs --tail=100` and share the output with the person helping you. Check your internet connection if downloads failed. |

## Development, testing and builds

Follow [Development setup](docs/DEVELOPMENT.md) to install the tools, start the database and run the backend/frontend from source. It also documents configuration variables, migrations and test prerequisites.

| Working directory | Command | Purpose |
|---|---|---|
| `backend/` | `./mvnw spring-boot:run` | Start the backend after configuring initial credentials |
| `PresentationLayer/` | `npm ci` then `npm run dev` | Install dependencies and start the frontend |
| `backend/` | `./mvnw test` | Unit and architecture tests |
| `backend/` | `WMS_POSTGRES_TESTS=true ./mvnw package` | Full backend tests and executable JAR |
| `PresentationLayer/` | `npm run lint`, `npm run test`, `npm run build` | Frontend checks and build |
| `PresentationLayer/` | `npm run test:e2e` | Browser acceptance tests |

Maven commands above use Bash syntax; Windows PowerShell equivalents are in the development guide.

## Project structure and requirements

The application uses Java/Spring Boot, PostgreSQL, JPA/Hibernate and Flyway, with React/JavaScript, Vite, Redux Toolkit, Material UI and Sass.

Its five-layer architecture is **PresentationLayer → API → ServiceLayer → BusinessLayer → DataAccessLayer contracts**. Companies are ordinary business entities sharing one database; access follows company relationships and authorization rules.

```text
backend/              Backend source, migrations, tests and Dockerfile
PresentationLayer/    React source, tests and Dockerfile
docs/DEVELOPMENT.md    Developer installation, configuration and verification
docker-compose.yml    Local demo services and credentials
.env.example          Example backend configuration for manual startup
```

Detailed requirements:

- [AGENTS.md](AGENTS.md): engineering rules.
- [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md): functional scope and business policies.
- [BACKEND_ARCHITECTURE.md](BACKEND_ARCHITECTURE.md): backend layers and dependency rules.
- [FRONTEND_REQUIREMENTS.md](FRONTEND_REQUIREMENTS.md): frontend stack and UI requirements.

## Deployment and limitations

Compose is for **local demonstrations**, with public credentials and Vite's development server. Production hosting, secrets, backup/restore and rollback procedures remain undecided; no production deployment has been performed.

Build outputs are `backend/target/warehouse-management-0.0.1-SNAPSHOT.jar` and `PresentationLayer/dist/`. See [Builds and deployment](docs/DEVELOPMENT.md#builds-and-deployment) for packaged startup and hosting requirements.

The portfolio scope excludes reservations, returns, cross-company transfers, costing, variants and unit conversions. Resource/order lists target modest datasets. Remaining limitations and verification results are recorded in [PROJECT_STATUS.md](PROJECT_STATUS.md).

The Compose demo was verified on Linux, including browser login and data preservation. Docker installation instructions follow the official guides; Windows/macOS setup has not been independently tested.
