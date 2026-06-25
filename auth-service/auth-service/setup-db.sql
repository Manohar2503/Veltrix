-- PostgreSQL Setup Script for Auth Service
-- Run this script using: psql -U postgres -f setup-db.sql

-- Create the authuser role with password
CREATE USER authuser WITH PASSWORD 'password123';

-- Create the auth_db database
CREATE DATABASE auth_db OWNER authuser;

-- Grant privileges on the database
GRANT ALL PRIVILEGES ON DATABASE auth_db TO authuser;

-- Connect to auth_db to set schema privileges
\c auth_db

-- Grant schema privileges
GRANT ALL PRIVILEGES ON SCHEMA public TO authuser;
ALTER ROLE authuser SET search_path = public;

-- Alter default privileges for future objects
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON TABLES TO authuser;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL PRIVILEGES ON SEQUENCES TO authuser;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE ON TYPES TO authuser;

-- Display results
\echo 'PostgreSQL setup complete!'
\echo 'User: authuser'
\echo 'Database: auth_db'
\echo 'Password: password123'

