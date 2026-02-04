-- Flyway Migration V1: Create users table (migrated from SQL Server Account table)
-- Original SQL Server schema used varchar(50) for all fields with plaintext passwords
-- PostgreSQL improvements:
--   - UUID primary key for better security and distribution
--   - VARCHAR(255) for password to accommodate BCrypt hashes (60 chars)
--   - Proper constraints and indexes
--   - Audit timestamps

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);

COMMENT ON TABLE users IS 'User accounts for authentication - migrated from SQL Server Account table';
COMMENT ON COLUMN users.id IS 'UUID primary key for better security';
COMMENT ON COLUMN users.username IS 'Unique username for login (was PK in original schema)';
COMMENT ON COLUMN users.password IS 'BCrypt hashed password (original stored plaintext)';
COMMENT ON COLUMN users.name IS 'Customer full name';
