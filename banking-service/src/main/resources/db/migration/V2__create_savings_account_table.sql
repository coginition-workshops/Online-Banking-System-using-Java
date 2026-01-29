-- V2: Create savings_accounts table
-- Migrated from legacy SavingAccount table (SQL Server)

CREATE TABLE IF NOT EXISTS savings_accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    interest_rate NUMERIC(5, 4) NOT NULL DEFAULT 0.0250,
    user_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_savings_accounts_user_id ON savings_accounts(user_id);
CREATE INDEX idx_savings_accounts_account_number ON savings_accounts(account_number);
