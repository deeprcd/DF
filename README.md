# Data Fulfillment Service (DF)

The Data Fulfillment Service is a microservices-based application designed to manage the lifecycle of data provisioning for account and card systems. It monitors inventory levels, provisions new data when thresholds are breached, and recycles stale data.

## 🏗 Architecture

The system consists of three main microservices:

1.  **Threshold Monitor**: 
    -   Monitors the inventory of unused accounts (`CHQ_SAV_CIF`) and cards (`CC_CIF`).
    -   Triggers provisioning events via Pub/Sub when inventory drops below defined thresholds.
    -   Identifies and recycles stale data (records stuck in `IN_USE` state).

2.  **Account Provisioning Service**:
    -   Listens for provisioning events for accounts.
    -   Generates new Checking/Savings customer profiles by calling an external generator (mocked).
    -   Manages the `CHQ_SAV_CIF` database table.

3.  **Card Provisioning Service**:
    -   Listens for provisioning events for credit cards.
    -   Generates new Credit Card customer profiles.
    -   Manages the `CC_CIF` database table.

## 🚀 Tech Stack

-   **Language**: Java 17
-   **Framework**: Spring Boot 3.2.3
-   **Build Tool**: Maven
-   **Database**: PostgreSQL
-   **Messaging**: Google Cloud Pub/Sub (Emulated locally)
-   **Containerization**: Docker & Docker Compose

## 🛠 Prerequisites

-   Java 17+
-   Docker & Docker Compose
-   Maven 3.8+

## 🏁 Getting Started

### 1. Build the Project

```bash
mvn clean install -DskipTests
```

### 2. Run with Docker Compose

```bash
docker-compose up -d --build
```

This will start:
-   PostgreSQL (`localhost:5432`)
-   Pub/Sub Emulator (`localhost:8085`)
-   WireMock (`localhost:8089`)
-   Threshold Monitor
-   Account Provisioning Service
-   Card Provisioning Service

### 3. Verify Services

Check running containers:
```bash
docker-compose ps
```

Logs:
```bash
docker-compose logs -f
```

## ⚙️ Configuration

Environment variables can be configured in `docker-compose.yml` or the respective `application.properties` files.

Key properties:
-   `monitor.inventory.scan-rate`: Frequency of inventory checks (default: 30s).
-   `dfs.provisioning.concurrency`: Number of parallel threads for data generation.

## 🧪 Testing

Run unit tests across all modules:

```bash
mvn test
```

## 📦 Package Structure

The codebase follows the `com.tangerine.dfs` package structure.

```
com.tangerine.dfs
├── monitor            # Threshold Monitor logic
├── provisioning
│   ├── account        # Account Service logic
│   └── card           # Card Service logic
```

## 📝 License

Proprietary
