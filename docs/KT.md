# Project Knowledge Transfer (KT) Document

This document serves as a comprehensive guide to understanding, running, and dealing with the Data Fulfillment Service (DFS) project. It is designed for developers new to the codebase and the technologies used.

## 1. Project Overview

The Data Fulfillment Service (DFS) is a microservices-based application designed to manage and provision data (Accounts, Credit Cards) based on inventory thresholds. It uses an event-driven architecture to decouple monitoring from provisioning.

### Core Architecture
-   **Microservices**: Java-based Spring Boot applications.
-   **Messaging**: Google Cloud Pub/Sub (emulated locally) for asynchronous communication.
-   **Database**: PostgreSQL with schema isolation (`dev`, `non_prod`, `prod`).
-   **Containerization**: Docker and Docker Compose for local orchestration.

### Directory Structure
```
DF/
├── pom.xml                 # Parent Maven POM (Dependencies management)
├── docker-compose.yml      # Orchestration for Services, DB, and Pub/Sub
├── init.sql                # Database schema initialization script
├── RUN.md                  # Quick start guide
├── account-provisioning/   # Service: Generates Checking/Savings accounts
├── card-provisioning/      # Service: Generates Credit Cards (Not active in Docker yet)
└── threshold-monitor/      # Service: Monitors inventory and triggers events
```

---

## 2. Technology Stack & Key Concepts

If you are new to these technologies, here is what `DF` uses and why:

-   **Java 17**: The core programming language.
-   **Spring Boot 3.2.3**: Framework for "stand-alone" applications. It handles configuration (`application.properties`), embedded servers (Tomcat), and dependency injection.
-   **Spring Cloud GCP**: Provides integration with Google Cloud services. In this project, it's used for **Pub/Sub** messaging.
-   **Maven**: Build automation tool. The parent `pom.xml` defines versions for all modules to ensure consistency.
-   **Docker**: Packages applications into containers (images) containing the OS, Java runtime, and the app JAR.
-   **PostgreSQL**: Relational database. Validates schemas using Hibernate (`ddl-auto=validate`) and is initialized via `init.sql`.

---

## 3. Configuration Deep Dive

How do these services know where to connect? The magic happens in two places: **application.properties** and **docker-compose.yml**.

### A. Internal Service Configuration (`application.properties`)
Located in `src/main/resources/` of each module.

**Example from `account-provisioning`:**
```properties
# Messaging Subscription Name (Pub/Sub)
dfs.pubsub.subscription=account-provisioning-sub

# Server Port (Service runs on this port inside the container)
server.port=8082

# Database Connection (Spring Datasource)
spring.profiles.active=dev
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=validate # Checks if DB schema matches Java Entities
```

### B. Environment Overrides (`docker-compose.yml`)
When running in Docker, we override these defaults to point to other containers.

**Example override:**
```yaml
environment:
  # Overrides local localhost DB URL to point to the 'postgres' container service
  SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/dfs?currentSchema=dev
  
  # Points to the local Pub/Sub emulator container
  SPRING_CLOUD_GCP_PUBSUB_EMULATOR_HOST: pubsub:8085
  
  # Required project ID for GCP client (can be arbitrary for emulator)
  SPRING_CLOUD_GCP_PROJECT_ID: dfs-project
```

**Minute Detail**: Notice `jdbc:postgresql://postgres...`? In Docker, the hostname is the *service name* defined in `docker-compose.yml`.

---

## 4. How the Data Flows (The "Minute Details")

1.  **Monitor**: `threshold-monitor` checks the configured thresholds in the `inventory_thresholds` table.
2.  **Trigger**: If records < threshold, it publishes a `LowInventoryEvent` to a Pub/Sub topic (e.g., `provisioning-topic` - *check `PubSubConfig.java` for exact channel names*).
3.  **Transport**: The Pub/Sub emulator receives this message.
4.  **Consume**: `account-provisioning` (listening on `account-provisioning-sub`) picks up the message via `AccountProvisioningEventListener`.
5.  **Action**: The listener calls `AccountGeneratorService` to insert new data into `chq_sav_cif` tables.
6.  **Loop**: The monitor sees the count increase and stops triggering.

---

## 5. Running and Maintaining

### Prerequisite Checks
Before running `docker-compose up`, ensure:
1.  **Ports are free**: 5432 (Postgres), 8085 (PubSub), 8091/8092 (Apps).
2.  **Build is fresh**: Always run `mvn clean install` after code changes. Docker won't see code changes unless you rebuild the JARs and then the Images.

### Common Maintenance Tasks
-   **Resetting Data**: `docker-compose down -v` removes the database volume. Next `up` will re-run `init.sql`.
-   **Viewing Logs**: `docker-compose logs -f [service_name]` is your best friend for debugging.
-   **Changing Thresholds**: Update `init.sql` for permanent changes or run a SQL `UPDATE` command against the running DB.

---

## 6. Expanding the Project: Adding a New Service

Scenario: You want to add `loan-provisioning`.

### Step 1: Create the Module
1.  Create a new folder `loan-provisioning`.
2.  Add a `pom.xml` referencing the parent.
    ```xml
    <parent>
        <groupId>com.example.dfs</groupId>
        <artifactId>data-fulfillment-service</artifactId>
        <version>0.0.1-SNAPSHOT</version>
    </parent>
    <artifactId>loan-provisioning</artifactId>
    ... dependencies (copy from account-provisioning) ...
    ```
3.  Add the module to the root `pom.xml` `<modules>` section.

### Step 2: Implement Logic
1.  **Domain**: Create JPA Entities (`Loan.java`) matching your DB table.
2.  **Repository**: Create `LoanRepository.java`.
3.  **Listener**: specific implementation of `handleMessage` receiving `LowInventoryEvent`.

### Step 3: Database Updates
1.  Edit `init.sql`.
2.  Add `CREATE TABLE ... loan_cif` in all schemas (`dev`, `non_prod`, `prod`).
3.  Add an initial threshold in `INSERT INTO ... inventory_thresholds`.

### Step 4: Containerize
1.  Copy `Dockerfile` from `account-provisioning` to `loan-provisioning`. The standard build usually works as-is if the JAR name pattern matches (`*-exec.jar`).

### Step 5: Orchestrate
1.  Open `docker-compose.yml`.
2.  Add the service:
    ```yaml
    loan-provisioning:
      build:
        context: ./loan-provisioning
      environment:
        SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/dfs?currentSchema=dev
        SPRING_CLOUD_GCP_PUBSUB_EMULATOR_HOST: pubsub:8085
        SPRING_CLOUD_GCP_PROJECT_ID: dfs-project
      ports:
        - "8093:8083" # Ensure unique host port
      depends_on:
        - postgres
        - pubsub
    ```

### Step 6: Config
1.  Add `src/main/resources/application.properties`.
2.  Set `server.port=8083` (match Docker internal port).
3.  Set `dfs.pubsub.subscription=loan-provisioning-sub`.

### Step 7: Run
1.  `mvn clean install`
2.  `docker-compose up -d --build`

---
