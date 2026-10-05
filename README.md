# Veltrix — Microservices E-Commerce Platform

Veltrix is a **Spring Boot-based microservices e-commerce backend** designed to demonstrate a production-oriented distributed architecture using **Spring Cloud, Eureka Service Discovery, Spring Cloud Gateway, JWT authentication, OpenFeign, Apache Kafka, PostgreSQL, and Resilience4j**.

The application is divided into independent services, where each service owns a specific business responsibility and communicates with other services through synchronous REST calls or asynchronous Kafka events.

---

## Architecture

```text
                         ┌──────────────────────┐
                         │        Client        │
                         └──────────┬───────────┘
                                    │
                                    │ HTTP
                                    ▼
                         ┌──────────────────────┐
                         │     API Gateway      │
                         │        :8080         │
                         └──────────┬───────────┘
                                    │
                                    │ Service Discovery
                                    ▼
                         ┌──────────────────────┐
                         │   Eureka Server      │
                         │        :8761         │
                         └──────────┬───────────┘
                                    │
              ┌─────────────────────┼─────────────────────┐
              │                     │                     │
              ▼                     ▼                     ▼
       ┌─────────────┐       ┌─────────────┐       ┌─────────────┐
       │ Auth Service│       │   Product   │       │    Order    │
       │    :8081    │       │   Service   │       │   Service   │
       │             │       │    :8083    │       │    :8087    │
       └──────┬──────┘       └──────┬──────┘       └──────┬──────┘
              │                     │                     │
              ▼                     ▼                     │
       ┌─────────────┐       ┌─────────────┐             │
       │ PostgreSQL  │       │ PostgreSQL  │             │
       │ Veltrix-auth│       │  product_db │             │
       └─────────────┘       └─────────────┘             │
                                                          │
                                             ┌────────────┴────────────┐
                                             │                         │
                                             ▼                         ▼
                                      ┌─────────────┐           ┌─────────────┐
                                      │   Payment   │           │    Kafka    │
                                      │   Service   │           │   :9092     │
                                      │    :8085    │           └──────┬──────┘
                                      └──────┬──────┘                  │
                                             │                         ▼
                                             │                 ┌──────────────┐
                                             │                 │ Notification │
                                             │                 │   Service    │
                                             │                 │    :8082     │
                                             │                 └──────┬───────┘
                                             │                        │
                                             ▼                        ▼
                                      ┌─────────────┐              Email
                                      │ PostgreSQL  │
                                      │  Payment DB │
                                      └─────────────┘
```

---

# Services

| Service | Port | Responsibility |
|---|---:|---|
| Eureka Server | `8761` | Service discovery and registration |
| API Gateway | `8080` | Single entry point and request routing |
| Auth Service | `8081` | Authentication, authorization and JWT |
| Notification Service | `8082` | Event-driven notifications/email |
| Product Service | `8083` | Product management |
| Payment Service | `8085` | Payment processing and resilience |
| Order Service | `8087` | Order management and orchestration |
| Common | — | Shared DTOs, exceptions, entities and constants |

> Ports above reflect the current service configuration files.

---

# Technology Stack

### Backend

- Java
- Spring Boot
- Spring MVC / WebFlux
- Spring Data JPA
- Hibernate
- Spring Security
- Spring Cloud

### Microservices

- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign
- Apache Kafka
- Resilience4j

### Database

- PostgreSQL

### Security

- JWT
- Spring Security
- Password encoding

### API Documentation

- Springdoc OpenAPI / Swagger

### Monitoring

- Spring Boot Actuator

---

# 1. Eureka Server

The Eureka Server acts as the **service registry** for the Veltrix ecosystem.

```text
                    Eureka Server
                       :8761
                          │
          ┌───────────────┼────────────────┐
          │               │                │
          ▼               ▼                ▼
      Auth Service   Product Service   Order Service
          │               │                │
          ▼               ▼                ▼
      Payment         Notification      Gateway
```

Instead of hardcoding service IP addresses and ports, services register themselves with Eureka.

For example:

```text
product-service
order-service
payment-service
auth-service
notification-service
```

The API Gateway can then discover these services dynamically.

### Benefits

- Service discovery
- Reduced hardcoded service URLs
- Easier horizontal scaling
- Dynamic service registration
- Better support for distributed deployments

---

# 2. API Gateway

The API Gateway runs on:

```text
http://localhost:8080
```

It provides a **single entry point** for clients.

Example routing:

```text
/api/v1/auth/**

        ↓

auth-service
```

```text
/api/v1/products/**

        ↓

product-service
```

```text
/api/v1/orders/**

        ↓

order-service
```

```text
/api/v1/payments/**

        ↓

payment-service
```

```text
/api/v1/notifications/**

        ↓

notification-service
```

The gateway uses service names such as:

```text
lb://auth-service
lb://product-service
lb://order-service
```

The `lb://` prefix allows routing through service discovery/load balancing instead of directly referencing a fixed host and port.

---

# 3. Authentication Service

**Port:** `8081`

The Auth Service manages user authentication and JWT-based security.

### Responsibilities

- User registration
- User authentication
- Password validation
- JWT generation
- Refresh token handling
- User persistence
- Authentication-related validation

### Technologies

```text
Spring Boot
Spring Security
Spring Data JPA
PostgreSQL
JWT
Eureka Client
OpenFeign
```

### Authentication Flow

```text
Client
   │
   │ Login
   ▼
API Gateway
   │
   ▼
Auth Service
   │
   ├── Validate credentials
   │
   ├── Load user from PostgreSQL
   │
   ├── Verify password
   │
   └── Generate JWT
   │
   ▼
Client
```

The client subsequently sends:

```http
Authorization: Bearer <JWT>
```

with protected requests.

The configured JWT expiration is:

```text
Access Token  → 1 hour
Refresh Token → 7 days
```

---

# 4. Product Service

**Port:** `8083`

The Product Service owns product-related functionality.

### Responsibilities

- Product creation
- Product retrieval
- Product updates
- Product deletion
- Product validation
- Product persistence

### Architecture

```text
Client
   │
   ▼
API Gateway
   │
   ▼
Product Service
   │
   ├── Controller
   │
   ├── Service
   │
   ├── Repository
   │
   └── Entity
          │
          ▼
     PostgreSQL
```

The Product Service has its own database:

```text
product_db
```

This follows the microservices principle of **database ownership by service**.

The service also includes Caffeine caching support for local in-memory caching.

---

# 5. Order Service

**Port:** `8087`

The Order Service manages the order lifecycle and acts as one of the main orchestration components.

### Responsibilities

- Create orders
- Retrieve orders
- Update order state
- Validate order information
- Coordinate with other services
- Publish/consume asynchronous events

### Technologies

```text
Spring Boot
Spring Data JPA
PostgreSQL
OpenFeign
Apache Kafka
JWT
Eureka
```

The service uses both:

### Synchronous communication

```text
Order Service
      │
      │ OpenFeign
      ▼
Other Microservice
      │
      ▼
Response
```

### Asynchronous communication

```text
Order Service
      │
      │ Kafka Event
      ▼
    Kafka
      │
      ▼
Event Consumer
```

This combination allows Veltrix to use synchronous communication when an immediate response is required and asynchronous messaging when services can process events independently.

---

# 6. Payment Service

**Port:** `8085`

The Payment Service handles payment-related operations.

### Technologies

```text
Spring Boot
Spring Data JPA
PostgreSQL
Kafka
Eureka
Resilience4j
```

### Payment Architecture

```text
Order Service
      │
      │ Payment request
      ▼
Payment Service
      │
      ├── Payment processing
      │
      ├── Database operation
      │
      └── Publish event
              │
              ▼
            Kafka
```

---

# Resilience4j Circuit Breaker

Payment Service uses **Resilience4j Circuit Breaker** configuration.

The configured circuit breaker includes:

```text
Sliding Window Size              : 10
Minimum Number of Calls          : 5
Failure Rate Threshold           : 50%
Wait Duration in OPEN State      : 30 seconds
Half-Open Permitted Calls        : 3
```

### Circuit Breaker Lifecycle

```text
             ┌───────────┐
             │  CLOSED   │
             └─────┬─────┘
                   │
             failures exceed
              configured limit
                   │
                   ▼
             ┌───────────┐
             │   OPEN    │
             └─────┬─────┘
                   │
              wait 30 sec
                   │
                   ▼
             ┌───────────┐
             │ HALF-OPEN │
             └─────┬─────┘
                   │
          ┌────────┴────────┐
          │                 │
       success           failure
          │                 │
          ▼                 ▼
       CLOSED             OPEN
```

The purpose is to prevent continuous requests to an unhealthy dependency and allow the system to fail fast.

---

# 7. Notification Service

**Port:** `8082`

The Notification Service handles event-driven notifications.

### Technologies

```text
Spring Boot
Spring Kafka
Spring Mail
Spring Data JPA
PostgreSQL
Eureka
```

The service is designed to consume events from Kafka and perform notification-related processing.

```text
Producer Service
      │
      │ Kafka Event
      ▼
    Kafka
      │
      ▼
Notification Service
      │
      ├── Consume event
      │
      ├── Process notification
      │
      └── Send email
```

This keeps notification processing decoupled from the service that generated the business event.

For example, an order/payment event can be published without requiring the originating request to wait for email delivery.

---

# 8. Apache Kafka

Kafka provides asynchronous communication between services.

Instead of:

```text
Service A
   │
   │ HTTP request
   ▼
Service B
   │
   ▼
Response
```

Kafka allows:

```text
Service A
   │
   │ Publish Event
   ▼
 Kafka Topic
   │
   ├───────────────┐
   ▼               ▼
Service B       Service C
```

### Why Kafka?

- Asynchronous communication
- Loose coupling
- Event-driven architecture
- Better scalability
- Independent consumers
- Decoupling of notification processing

Kafka is configured on:

```text
localhost:9092
```

---

# 9. OpenFeign

Veltrix uses OpenFeign for synchronous service-to-service communication.

Instead of manually writing HTTP clients:

```java
RestTemplate
WebClient
HttpClient
```

a Feign client can represent another service as an interface.

Conceptually:

```java
@FeignClient(name = "payment-service")
public interface PaymentClient {

    // service-to-service operation
}
```

The important advantage is that the application communicates using the **service name registered with Eureka** rather than relying on a fixed IP address.

---

# 10. Database Architecture

Each major service maintains its own persistence boundary.

```text
Auth Service
     │
     ▼
Veltrix-auth


Product Service
     │
     ▼
product_db


Order Service
     │
     ▼
Order Database


Payment Service
     │
     ▼
Payment Database
```

This avoids creating a single shared database for every service.

### Advantages

- Service ownership
- Independent schema evolution
- Reduced coupling
- Independent scaling
- Better separation of business responsibilities

---

# 11. End-to-End Order Flow

A typical order workflow can be represented as:

```text
Client
   │
   │ Create Order
   ▼
API Gateway :8080
   │
   ▼
Order Service :8087
   │
   ├── Validate request
   │
   ├── Process order
   │
   ├── Persist order
   │
   ├── Communicate with required services
   │
   └── Publish event
            │
            ▼
          Kafka
            │
      ┌─────┴─────┐
      ▼           ▼
 Payment      Notification
 Service       Service
```

The exact event/topic sequence depends on the corresponding Kafka producer and consumer implementations.

---

# 12. Security Flow

```text
                    Client
                      │
                      │ JWT
                      ▼
                API Gateway
                      │
                 Validate JWT
                      │
                      ▼
              Protected Service
                      │
                      ▼
                  Business Logic
```

JWT allows the system to authenticate requests without maintaining traditional server-side session state for every request.

---

# 13. Service Communication

Veltrix uses two major communication patterns.

### Synchronous

```text
OpenFeign
    │
    ▼
HTTP
    │
    ▼
Another Microservice
```

Used when the caller needs an immediate response.

### Asynchronous

```text
Kafka Producer
      │
      ▼
   Kafka
      │
      ▼
Kafka Consumer
```

Used when processing can happen independently.

---

# 14. Fault Tolerance

Resilience4j is used to make service communication more resilient.

The architecture can prevent cascading failures by using mechanisms such as:

```text
Circuit Breaker
     │
     ├── CLOSED
     ├── OPEN
     └── HALF-OPEN
```

When a dependency becomes unhealthy, the circuit can open and prevent repeated failing calls.

---

# 15. Shared Common Module

The project contains a shared `common` module.

It is used by multiple services for reusable components such as:

```text
DTOs
Exceptions
Entities
Constants
Shared Models
```

This reduces duplication between services.

However, business-specific logic should remain inside the owning service to prevent excessive coupling between microservices.

---

# 16. Project Structure

```text
Veltrix/
│
├── api-gateway/
│   └── src/
│
├── eureka-server/
│   └── src/
│
├── auth-service/
│   └── auth-service/
│       └── src/
│
├── product-service/
│   └── product-service/
│       └── src/
│
├── order-service/
│   └── order-service/
│       └── src/
│
├── payment-service/
│   └── payment-service/
│       └── src/
│
├── notification-service/
│   └── notification-service/
│       └── src/
│
├── common/
│   └── common/
│       └── src/
│
└── README.md
```

---

# 17. Local Infrastructure

The current configuration expects services such as:

```text
PostgreSQL
Kafka
Eureka
```

to be available locally.

Typical infrastructure:

```text
PostgreSQL
     │
     ├── Auth DB
     ├── Product DB
     ├── Order DB
     └── Payment DB

Kafka
  :9092

Eureka
  :8761
```

---

# 18. Service Startup Order

For local development, a practical startup order is:

```text
1. PostgreSQL
2. Kafka
3. Eureka Server
4. Auth Service
5. Product Service
6. Notification Service
7. Payment Service
8. Order Service
9. API Gateway
```

The key dependency is that Eureka should be available before services attempt to register themselves.

---

# 19. Key Microservices Concepts Demonstrated

Veltrix demonstrates several important backend concepts:

- Microservice decomposition
- Service discovery
- API Gateway
- JWT authentication
- Spring Security
- REST APIs
- PostgreSQL
- Spring Data JPA
- OpenFeign
- Event-driven architecture
- Apache Kafka
- Circuit Breaker
- Resilience4j
- Caching
- Service-to-service communication
- Asynchronous processing
- Centralized API entry point
- Database-per-service architecture
- Health monitoring with Actuator

---

# 20. Why These Technologies Were Used

| Technology | Purpose |
|---|---|
| Spring Boot | Build independent backend services |
| Spring Cloud Gateway | Central API entry point |
| Eureka | Service discovery |
| OpenFeign | Synchronous service-to-service calls |
| Kafka | Asynchronous event communication |
| PostgreSQL | Persistent storage |
| JPA/Hibernate | ORM and database access |
| Spring Security | Authentication/authorization |
| JWT | Stateless authentication |
| Resilience4j | Fault tolerance |
| Caffeine | Local application caching |
| Spring Mail | Email notifications |
| Actuator | Application monitoring |
| Swagger/OpenAPI | API documentation |

---

# 21. Interview Explanation

A concise explanation of Veltrix:

> "Veltrix is a Spring Boot-based e-commerce microservices application. I decomposed the backend into independent services for authentication, products, orders, payments, and notifications. I used Eureka for service discovery and Spring Cloud Gateway as the single entry point. For synchronous service-to-service communication I used OpenFeign, while Kafka handles asynchronous event-driven communication. Authentication is implemented using Spring Security and JWT. PostgreSQL is used for persistent storage, and Resilience4j provides circuit-breaker capabilities for fault tolerance. The notification service consumes events asynchronously and handles email notifications."

---

# 22. Architecture Highlights

The main architectural ideas are:

```text
                  ┌─────────────────┐
                  │   API Gateway   │
                  └────────┬────────┘
                           │
                     Service Discovery
                           │
                  ┌────────▼────────┐
                  │     Eureka      │
                  └────────┬────────┘
                           │
       ┌───────────────────┼───────────────────┐
       │                   │                   │
       ▼                   ▼                   ▼
     Auth               Product              Order
       │                   │                   │
       │                   │              ┌────┴────┐
       │                   │              │         │
       │                   │              ▼         ▼
       │                   │           Payment    Kafka
       │                   │              │         │
       │                   │              │         ▼
       │                   │              │    Notification
       │                   │              │
       └───────────────────┴──────────────┴────────────
```

The architecture combines:

```text
Request/Response
       +
Service Discovery
       +
Event-Driven Communication
       +
Fault Tolerance
       +
JWT Security
       +
Independent Data Ownership
```

---

# 23. Important Production Improvements

Before using Veltrix as a production deployment, the following areas should be improved:

### Secrets

Do not commit real database credentials or JWT secrets.

Use:

```text
Environment Variables
        or
Secret Management System
```

### Configuration

Centralize environment-specific configuration rather than keeping production configuration inside source code.

### Containerization

Run the complete system using Docker/Docker Compose or Kubernetes.

### Observability

Consider adding:

```text
Prometheus
Grafana
Distributed tracing
Centralized logging
```

### Database migrations

Use:

```text
Flyway
```

or:

```text
Liquibase
```

instead of relying on:

```text
hibernate.ddl-auto=update
```

for production schema management.

---

## Repository

**GitHub:**  
https://github.com/Manohar2503/Veltrix

---

## Project Summary

Veltrix demonstrates a distributed e-commerce backend using:

```text
Spring Boot
      +
Spring Cloud
      +
Eureka
      +
API Gateway
      +
OpenFeign
      +
Kafka
      +
PostgreSQL
      +
JWT
      +
Resilience4j
```

The architecture separates business responsibilities into independently deployable services while combining synchronous REST communication with asynchronous event-driven processing.
