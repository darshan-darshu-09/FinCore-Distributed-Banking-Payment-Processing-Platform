<<<<<<< HEAD
# FinCore — Distributed Banking & Payment Processing Platform

FinCore is an end-to-end distributed banking and payment processing application built with **Java 21, Spring Boot 3, Spring Cloud (Gateway & Eureka), MySQL, Apache Kafka, Redis, and React + Tailwind CSS**.

## Technology Stack

- **Backend:** Java 21, Spring Boot 3.3, Spring Security (JWT + BCrypt), Spring Data JPA / Hibernate, Spring Cloud Gateway, Spring Cloud Netflix Eureka, Spring Validation
- **Data & Messaging:** MySQL 8 (database-per-service), Redis 7 (account/balance caching), Apache Kafka 3.8 (KRaft mode)
- **Frontend:** React 18, Vite, Tailwind CSS, Axios, React Router, Lucide Icons
- **Tooling:** Maven Multi-Module, Docker Compose, Swagger / OpenAPI 3, Postman

---

## Architecture Diagram

```mermaid
flowchart LR
    UI[React + Tailwind Frontend :5173] --> GW[API Gateway :8080\nJWT Filter + Routing]
    GW --> EUREKA[Eureka Discovery :8761]

    GW --> AUTH[Auth Service :8081]
    GW --> USER[User Service :8082]
    GW --> ACC[Account Service :8083]
    GW --> PAY[Payment Service :8084]
    GW --> LED[Ledger Service :8085]
    GW --> FRD[Fraud Service :8086]
    GW --> NOTIF[Notification Service :8087]

    ACC <--> REDIS[(Redis Cache :6379)]
    PAY --> ACC
    PAY --> FRD
    PAY --> LED
    PAY -->|Kafka Topics| KAFKA[(Apache Kafka :9092)]
    KAFKA --> NOTIF

    AUTH --> DB1[(fincore_auth)]
    USER --> DB2[(fincore_user)]
    ACC --> DB3[(fincore_account)]
    PAY --> DB4[(fincore_payment)]
    LED --> DB5[(fincore_ledger)]
    FRD --> DB6[(fincore_fraud)]
    NOTIF --> DB7[(fincore_notification)]
=======
# FinCore-Distributed-Banking-Payment-Processing-Platform
>>>>>>> 1d714700ba666f23e647f5047a526272bc9a37b9
