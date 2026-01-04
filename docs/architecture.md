# Data Fulfillment Service Architecture

This document describes the high-level architecture of the Data Fulfillment Service (DFS).

## System Overview

The DFS is a microservices-based system designed to automatically provision and recycle test data (Accounts, Credit Cards) based on inventory thresholds.

![DFS Architecture Diagram](c:/Users/User/.gemini/antigravity/brain/ecb77651-ec99-4633-a7e8-fece54120616/dfs_architecture_v2_gke_serving_1765810711353.png)

```mermaid
graph TD
    subgraph "Infrastructure"
        DB[("PostgreSQL\n'dfs' Database")]
        PubSub{"GCP Pub/Sub"}
    end

    subgraph "GCP Infrastructure"
        subgraph "Google Kubernetes Engine (GKE)"
            TM[Threshold Monitor]
            AP[Account Provisioning]
            CP[Card Provisioning]
        end
        PubSub{"Google Cloud Pub/Sub"}
        DB[("PostgreSQL\n(Cloud SQL)")]
    end

    subgraph "External/On-Prem"
        Engine[Engine APIs\n(Legacy/Core Systems)]
        Consumers[Data Consumers\n(Test Automation)]
    end

    %% Database Interactions
    TM -->|Checks Inventory Levels| DB
    AP -->|Saves Provisioned Data| DB
    CP -->|Saves Provisioned Data| DB

    %% Engine API Interactions (Provisioning)
    AP -->|Request Account Creation| Engine
    CP -->|Request Card Creation| Engine
    Engine -->>|Return Account/Card Details| AP
    Engine -->>|Return Card Details| CP

    %% Data Serving (Consumption)
    Consumers -->|REST: Consume Account| AP
    Consumers -->|REST: Consume Card| CP
    TM -->|Publish LowInventoryEvent| PubSub
    PubSub -->|Topic: provisioning-requests| TopicProv["topic: provisioning-requests"]
    
    TopicProv -->|Sub: account-provisioning-sub| AP
    TopicProv -->|Sub: card-provisioning-sub| CP

    %% Pub/Sub Interactions - Recycle Flow
    TM -->|Publish DataRecycleEvent| PubSub
    PubSub -->|Topic: recycle-requests| TopicRec["topic: recycle-requests"]

    TopicRec -->|Sub: account-recycle-sub| AP
    TopicRec -->|Sub: card-recycle-sub| CP

    %% Logic Details
    note1["Event: LowInventoryEvent\nPayload: {category, deficit}"]
    note2["Event: DataRecycleEvent\nPayload: {id, category}"]

    TM -.-> note1
    TM -.-> note2
```

## System Process Flows

### Provisioning Sequence Diagram

This diagram illustrates the flow of events when inventory runs low.

```mermaid
sequenceDiagram
    autonumber
    participant TM as Threshold Monitor
    participant DB as PostgreSQL
    participant PS as GCP Pub/Sub
    participant AP as Account Provisioning
    participant CP as Card Provisioning

    loop Every Monitor Interval
        TM->>DB: Query Count (Status='NEW')
        DB-->>TM: Return Counts
        
        alt Count < Threshold
            TM->>TM: Create LowInventoryEvent
            TM->>PS: Publish to 'provisioning-requests'
            
                PS->>AP: Deliver Message (Sub: account-provisioning-sub)
                AP->>AP: Check Category (Expecting: CHQ_SAV_CIF)
                alt Category Matches
                    AP->>Engine: Call Engine API (Create Account)
                    Engine-->>AP: Return Account Data
                    AP->>DB: Insert Records (Status='NEW')
                end
            and Card Flow
                PS->>CP: Deliver Message (Sub: card-provisioning-sub)
                CP->>CP: Check Category (Expecting: CC_CIF)
                alt Category Matches
                    CP->>Engine: Call Engine API (Create Card)
                    Engine-->>CP: Return Card Data
                    CP->>DB: Insert Records (Status='NEW')
                end
            end
        end
    end
```

## Component Details

### 1. Threshold Monitor
*   **Role**: Orchestrator / Watchdog
*   **Responsibility**: Periodically queries the database to check the count of available data (Status: 'NEW').
*   **Logic**:
    *   If count < threshold, publishes `LowInventoryEvent` to `provisioning-requests`.
    *   If data needs cleanup, publishes `DataRecycleEvent` to `recycle-requests`.

### 2. Account Provisioning
*   **Role**: Worker Service
*   **Responsibility**: Orchestrates the creation of Bank Accounts.
*   **Flow**:
    1.  Receives provisioning trigger.
    2.  **Calls External Engine API** to generate the actual account numbers and CIFs on the core banking system.
    3.  Persists the returned details into the DFS Database.
*   **Triggers**:
    *   Listens to `provisioning-requests` for category `CHQ_SAV_CIF`.
*   **Serving**: Exposes REST endpoints for consuming account data.

### 3. Card Provisioning
*   **Role**: Worker Service
*   **Responsibility**: Orchestrates the creation of Credit Cards.
*   **Flow**:
    1.  Receives provisioning trigger.
    2.  **Calls External Engine API** to generate the credit card numbers.
    3.  Persists the returned details into the DFS Database.
*   **Triggers**:
    *   Listens to `provisioning-requests` for category `CC_CIF`.
*   **Serving**: Exposes REST endpoints for consuming card data.

### 4. Engine APIs (External)
*   **Role**: Core System / Data Provider
*   **Function**: The authoritative system for creating valid banking entities (Accounts, Cards).
*   **Interaction**: Called synchronously by Provisioning Services.

### 5. Data Serving Component (API Layer)
*   **Implementation**: Embedded within the Provisioning Services (`AccountConsumptionController`, `CardConsumptionController`).
*   **Function**: Allows external systems (test automation, developers) to "consume" or fetch test data.
*   **Mechanism**:
    *   **Fetch**: Returns the next available 'NEW' record.
    *   **State Change**: Updates the record status from 'NEW' to 'IN_USE' (or similar) to prevent double-booking.

### 5. Google Cloud Pub/Sub
*   **Role**: Asynchronous Messaging Bus
*   **Topics**:
    *   `provisioning-requests`: Broadcasts needs for new data.
    *   `recycle-requests`: Broadcasts requests to reset/recycle used data.
*   **Subscriptions**: Deduplicated subscriptions ensure each service instance processes relevant events.

### 5. PostgreSQL
*   **Role**: Persistent Storage
*   **Schema**: `dfs`
*   **Data**: Stores all inventory records (Accounts, Cards, Customers) and their states (NEW, USED).
