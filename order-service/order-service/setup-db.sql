-- PostgreSQL Setup Script for Order Service
-- Run this script using: psql -U postgres -f setup-db.sql

-- Create the order_db database
CREATE DATABASE order_db OWNER postgres;

-- Grant privileges on the database
GRANT ALL PRIVILEGES ON DATABASE order_db TO postgres;

-- Connect to order_db to set schema privileges
\c order_db

-- Grant schema privileges
GRANT ALL PRIVILEGES ON SCHEMA public TO postgres;
ALTER ROLE postgres SET search_path = public;

-- Alter default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE ON TYPES TO postgres;

-- Display results
\echo 'PostgreSQL setup complete for Order Service!'
\echo 'User: postgres'
\echo 'Database: order_db'
\echo 'Password: 0000'