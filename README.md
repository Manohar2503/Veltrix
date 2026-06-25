# Veltrix

A microservices-based e-commerce platform built with Spring Boot and Spring Cloud.

## Overview

Veltrix is a distributed e-commerce system designed with a microservices architecture. It provides core e-commerce functionality including user authentication, product catalog management, order processing, payment handling, and notifications.

## Architecture

```
┌─────────────┐     ┌──────────────┐     ┌────────────────┐
│   Client    │────▶│  API Gateway │────▶│  Eureka Server │
└─────────────┘     └──────────────┘     └────────────────┘
                           │
           ┌───────────────┼───────────────┐
           ▼               ▼               ▼
      ┌──────────┐   ┌───────────┐   ┌───────────┐
      │  Auth    │   │  Product  │   │  Order    │
      │ Service  │   │  Service  │   │  Service  │
      └──────────┘   └───────────┘   └───────────┘
                           │               │
                           ▼               ▼
                      ┌───────────┐   ┌───────────┐
                      │ Payment   │   │Notification│
                      │ Service   │   │ Service   │
                      └───────────┘   └───────────┘
```

## Services

| Service | Port | Description |
|---------|------|-------------|
| **Eureka Server** | 8761 | Service discovery and registration |
| **API Gateway** | 8080 | Entry point, routing, JWT validation |
| **Auth Service** | 8081 | Authentication, authorization, JWT tokens |
| **Product Service** | 8082 | Product catalog, inventory management |
| **Order Service** | 8083 | Order creation, management, orchestration |
| **Payment Service** | 8084 | Payment processing, idempotency, retries |
| **Notification Service** | 8085 | Email notifications via Kafka events |
| **Common Module** | - | Shared DTOs, exceptions, entities, constants |

## Tech Stack

- **Language**: Java 17 / 21
- **Framework**: Spring Boot 3.x
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway (WebFlux)
- **Inter-service Communication**: OpenFeign, Apache Kafka
- **Security**: Spring Security, JWT (jjwt)
- **Database**: PostgreSQL
- **Resilience**: Resilience4j (Circuit Breaker, Retry)
- **Build**: Maven
- **Documentation**: SpringDoc OpenAPI (Swagger UI)

## Getting Started

### Prerequisites

- Java 17 or 21
- Maven 3.9+
- PostgreSQL 14+
- Apache Kafka 3.x
- Docker (optional, for containerized deployment)

### Local Development

1. **Start Infrastructure**
   ```bash
   # Start PostgreSQL and Kafka (using Docker Compose if available)
   docker-compose up -d postgres kafka zookeeper
   ```

2. **Build Common Module**
   ```bash
   cd common/common
   mvn clean install -DskipTests
   ```

3. **Start Services** (in separate terminals)
   ```bash
   # 1. Eureka Server
   cd eureka-server/eureka-server
   mvn spring-boot:run

   # 2. API Gateway
   cd api-gateway
   mvn spring-boot:run

   # 3. Auth Service
   cd auth-service/auth-service
   mvn spring-boot:run

   # 4. Product Service
   cd product-service/product-service
   mvn spring-boot:run

   # 5. Order Service
   cd order-service/order-service
   mvn spring-boot:run

   # 6. Payment Service
   cd payment-service/payment-service
   mvn spring-boot:run

   # 7. Notification Service
   cd notification-service/notification-service
   mvn spring-boot:run
   ```

### Configuration

Each service has its own `application.properties` or `application.yml` in `src/main/resources`. Key configurations:

- **Database**: Update PostgreSQL connection details
- **Kafka**: Configure bootstrap servers
- **Eureka**: Set Eureka server URL (default: http://localhost:8761/eureka)
- **JWT**: Configure secret key and expiration in Auth Service and API Gateway

## API Documentation

Swagger UI is available for each service once running:

- API Gateway: http://localhost:8080/swagger-ui.html
- Auth Service: http://localhost:8081/swagger-ui.html
- Product Service: http://localhost:8082/swagger-ui.html
- Order Service: http://localhost:8083/swagger-ui.html
- Payment Service: http://localhost:8084/swagger-ui.html
- Notification Service: http://localhost:8085/swagger-ui.html

## Key Features

- **Service Discovery**: Automatic registration and discovery via Eureka
- **Centralized Gateway**: Single entry point with JWT authentication
- **Event-Driven**: Kafka for async communication between services
- **Resilience**: Circuit breakers and retry logic on critical paths
- **Idempotency**: Payment processing with duplicate protection
- **Shared Library**: Common module for consistent DTOs and exceptions
- **Observability**: Actuator endpoints for health checks and metrics

## Project Structure

```
Veltrix/
├── common/                 # Shared library
├── eureka-server/          # Service registry
├── api-gateway/            # Gateway & routing
├── auth-service/           # Authentication & authorization
├── product-service/        # Product & inventory
├── order-service/          # Order management
├── payment-service/        # Payment processing
└── notification-service/   # Email notifications
```

## License

This project is for demonstration purposes.