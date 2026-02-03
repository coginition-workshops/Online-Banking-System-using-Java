-- Savings Account table
CREATE TABLE IF NOT EXISTS savings_accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    interest_rate NUMERIC(5, 4) DEFAULT 0.0200,
    customer_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_savings_customer FOREIGN KEY (customer_id) REFERENCES users(id)
);

-- Indexes for savings accounts
CREATE INDEX idx_savings_customer_id ON savings_accounts(customer_id);
CREATE INDEX idx_savings_account_number ON savings_accounts(account_number);
