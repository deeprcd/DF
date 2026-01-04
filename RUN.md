# Local Development Guide

This guide details how to build and run the Data Fulfillment Service application locally using Docker Compose, including the Google Cloud Pub/Sub emulator and PostgreSQL.

## Prerequisites

Ensure you have the following installed on your local machine:

1.  **Docker Desktop** (or Docker Engine + Compose)
2.  **Java 17 SDK** (or higher)
3.  **Maven 3.8+**

## Project Architecture

The local stack consists of the following services:

| Service | Local Port | Docker Internal Port | Description |
| :--- | :--- | :--- | :--- |
| **PostgreSQL** | `5432` | `5432` | Main database (Schema: `dfs`, User: `postgres`) |
| **Pub/Sub Emulator** | `8085` | `8085` | Emulates Google Cloud Pub/Sub for local messaging |
| **Threshold Monitor** | `8091` | `8080` | Monitors inventory/data thresholds (Consumer) |
| **Account Provisioning** | `8092` | `8082` | Provisions bank accounts (Producer/Consumer) |

> **Note**: The `card-provisioning` service is available in the codebase but is not currently configured in the main `docker-compose.yml`.

## 1. Build the Application

Before running the services, you must build the Java artifacts (JARs). Run this command from the project root:

```bash
mvn clean install -DskipTests
```

This ensures all modules (`threshold-monitor`, `account-provisioning`, `card-provisioning`) are compiled and packaged.

## 2. Start the Local Stack

Start the infrastructure and services using Docker Compose:

```bash
docker-compose up -d --build
```

- The `--build` flag forces a rebuild of the Docker images using the fresh JARs.
- The `-d` flag runs the containers in detached mode (background).

### Check Status

Verify that all containers are running:

```bash
docker-compose ps
```

You should see `df-postgres-1`, `pubsub`, `threshold-monitor`, and `account-provisioning` in the `Up` state.

## 3. Verification

### View Logs

To monitor the logs of all services:
```bash
docker-compose logs -f
```

To view logs for a specific service:
```bash
docker-compose logs -f threshold-monitor
docker-compose logs -f account-provisioning
```

### Test Account Provisioning

You can verify the **Account Provisioning** service is active by triggering the checking/savings account creation endpoint.

**Using PowerShell (Windows):**

```powershell
Invoke-RestMethod -Method Post -Uri "http://localhost:8092/api/v1/chq-sav"
```

**Using curl (Linux/Mac/Git Bash):**

```bash
curl -X POST http://localhost:8092/api/v1/chq-sav
```

*Expected Output:* A JSON response containing account details (e.g., `checkingAccountNumber`, `savingsAccountNumber`).

### Database Inspection

You can connect to the local PostgreSQL instance to verify data persistence.

- **URL**: `jdbc:postgresql://localhost:5432/dfs`
- **Username**: `postgres`
- **Password**: `postgres`
- **Default Schema**: `public` (or `dfs` if configured)

## 4. Stopping the Environment

To stop and remove the containers:

```bash
docker-compose down
```

To stop and also **remove data volumes** (fresh database on next run):

```bash
docker-compose down -v
```
