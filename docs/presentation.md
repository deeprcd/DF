# Data Fulfillment Service - System Architecture

This document contains the content for a PowerPoint presentation. Each "Slide" section corresponds to a single slide.

---

## Slide 1: Title Slide

**Title:** Data Fulfillment Service (DFS) Architecture
**Subtitle:** Automated Test Data Management System
**Footer:** [Your Name/Team Name]

---

## Slide 2: Executive Summary

**Title:** System Overview

**Bullet Points:**
*   **Purpose:** Automated generation and management of test data (Accounts, Credit Cards) to ensure continuous availability for testing environments.
*   **Key Feature:** "Just-in-Time" provisioning based on real-time inventory levels.
*   **Architecture:** Event-Driven Microservices utilizing Google Cloud Pub/Sub.
*   **Tech Stack:** Java Spring Boot, PostgreSQL, Docker, GCP Pub/Sub.

---

## Slide 3: High-Level Architecture

**Title:** Architecture Diagram

**Content:**
*(Insert the Mermaid Diagram from architecture.md here)*

**Speaker Notes:**
*   The system comprises three main microservices: Threshold Monitor, Account Provisioning, and Card Provisioning.
*   They communicate asynchronously via Pub/Sub topics.
*   All services share a central PostgreSQL database for state management.

---

## Slide 4: Core Components - Threshold Monitor

**Title:** Threshold Monitor Service

**Bullet Points:**
*   **Role:** The "Brain" or Orchestrator of the system.
*   **Function:**
    *   Continuously monitors the PostgreSQL database.
    *   Counts available records in 'NEW' state.
    *   Compares counts against predefined thresholds.
*   **Action:**
    *   Examples: "If account inventory < 100, trigger alert."
    *   Publishes `LowInventoryEvent` to Pub/Sub when thresholds are breached.

---

## Slide 5: Core Components - Provisioning & Serving

**Title:** Provisioning Workers & Data Serving

**Bullet Points:**
*   **Worker Services (GKE Pods):**
    *   **Account Service:** Provisions Checking/Savings/CIFs.
    *   **Card Service:** Provisions Credit Cards.
*   **Dual Responsibility:**
    1.  **Provisioning (Async):** Listens to Pub/Sub -> **Calls Engine APIs** -> Saves to DB.
    2.  **Serving (Sync):** Exposes REST APIs -> Serves `NEW` data to consumers.

---

## Slide 6: Data Flow - Auto-Provisioning

**Title:** The Auto-Provisioning Flow

**Step-by-Step:**
1.  **Monitor:** Threshold Monitor detects low inventory.
2.  **Publish:** Monitor publishes `LowInventoryEvent`.
3.  **Consume:** Provisioning Service receives the message.
4.  **External Call:** Service calls **Engine API** (Core Banking System) to create real entities.
5.  **Persist:** Returned data is saved to PostgreSQL DB.

---

## Slide 7: Data Flow - Recycling (Future/Advanced)

**Title:** Data Recycling Mechanism

**Bullet Points:**
*   **Goal:** Reuse data entities to minimize database growth and maintain performance.
*   **Process:**
    *   Monitor identifies 'USED' or 'EXPIRED' data candidates for recycling.
    *   Publishes `DataRecycleEvent` to `recycle-requests` topic.
    *   Provisioning services reset the data state from 'USED' back to 'NEW'.

---

## Slide 8: Technical Implementation Details

**Title:** Technical Stack & Infrastructure

**Bullet Points:**
*   **Language:** Java 17 (Spring Boot 3.x)
*   **Containerization:** Docker & Docker Compose
*   **Cloud Native:** Google Cloud Platform (GCP)
    *   **Runtime:** Google Kubernetes Engine (GKE) - Services run as pods.
    *   **Messaging:** Cloud Pub/Sub (decoupled architecture)
    *   **Database:** PostgreSQL 15 (Relational Data)

---

## Slide 9: Scalability & Benefits

**Title:** Why This Architecture?

**Bullet Points:**
*   **GKE Scalability:** Services can be auto-scaled on Kubernetes based on CPU or metric load (e.g., Queue depth).
*   **Decoupling:** Services don't know about each other; they only know about *events*. Adding a new data type (e.g., Loans) requires no changes to existing services.
*   **Resilience:** If a worker is down, messages persist in Pub/Sub until it recovers.
