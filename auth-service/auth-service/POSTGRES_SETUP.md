# PostgreSQL Setup Guide for Auth Service

## Prerequisites
- PostgreSQL must be installed on your machine
- PostgreSQL server must be running

## Steps to Set Up Database

### Option 1: Using SQL Script (Easiest)

1. Open PowerShell or Command Prompt
2. Make sure PostgreSQL is running (Windows Service)
3. Navigate to the auth-service directory
4. Run the setup script:

```powershell
# Using the setup-db.sql script
psql -U postgres -f setup-db.sql
```

If prompted for password, enter your PostgreSQL admin password (usually set during installation)

### Option 2: Manual Setup via psql

1. Open PowerShell and connect to PostgreSQL:
```powershell
psql -U postgres
```

2. Copy and paste these commands one by one:

```sql
CREATE USER authuser WITH PASSWORD 'password123';
CREATE DATABASE auth_db OWNER authuser;
GRANT ALL PRIVILEGES ON DATABASE auth_db TO authuser;
\c auth_db
GRANT ALL PRIVILEGES ON SCHEMA public TO authuser;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO authuser;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO authuser;
```

3. Exit with `\q`

## Verify Setup

To verify the database was created correctly:

```powershell
# Connect as authuser to auth_db
psql -U authuser -d auth_db -h localhost
```

If it connects without prompting for a password, the setup is correct.

## Troubleshooting

**Error: "psql command not found"**
- Add PostgreSQL bin directory to your PATH
- Usually at: `C:\Program Files\PostgreSQL\<version>\bin`

**Error: "role authuser already exists"**
- The user already exists, you can skip the CREATE USER step
- Or drop and recreate: `DROP USER IF EXISTS authuser;`

**Error: "database auth_db already exists"**
- Drop it first: `DROP DATABASE IF EXISTS auth_db;`
- Then re-run the setup

## After Setup

Once the database is created, run your Spring Boot application:
```powershell
cd D:\All Projects\Veltrix\auth-service\auth-service
.\mvnw.cmd spring-boot:run
```

The application will now connect to PostgreSQL automatically.

