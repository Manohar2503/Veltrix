# Auth Service (Local)

This module is set up for local development on Windows with PostgreSQL and Eureka.

## Prerequisites

- Java 21
- PostgreSQL running locally
- Eureka server running on `http://localhost:8761`

## Create the database

Open `psql` as a PostgreSQL admin user and run:

```sql
CREATE USER authuser WITH PASSWORD 'password123';
CREATE DATABASE auth_db OWNER authuser;
GRANT ALL PRIVILEGES ON DATABASE auth_db TO authuser;
```

If you want different credentials, update `src/main/resources/application.properties` or set:

- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

## Build order

1. Install the shared `common` module:

```powershell
Set-Location 'D:\All Projects\Veltrix\common\common'
.\mvnw.cmd -DskipTests clean install
```

2. Start Eureka server:

```powershell
Set-Location 'D:\All Projects\Veltrix\eureka-server\eureka-server'
.\mvnw.cmd spring-boot:run
```

3. Start auth service:

```powershell
Set-Location 'D:\All Projects\Veltrix\auth-service\auth-service'
.\mvnw.cmd spring-boot:run
```

## Useful endpoints

- `GET http://localhost:8082/actuator/health`
- `POST http://localhost:8082/api/v1/auth/register`
- `POST http://localhost:8082/api/v1/auth/login`
- `POST http://localhost:8082/api/v1/auth/validate`
- `GET http://localhost:8082/api/v1/auth/me`
- Swagger UI: `http://localhost:8082/swagger-ui.html`

