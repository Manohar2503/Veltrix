-- Run this in PostgreSQL to create the payment database
-- Connect as postgres superuser first

CREATE DATABASE payment_db;

-- Optional: Create dedicated user (if you want to use paymentuser/password123 instead of postgres/0000)
-- CREATE USER paymentuser WITH PASSWORD 'password123';
-- GRANT ALL PRIVILEGES ON DATABASE payment_db TO paymentuser;