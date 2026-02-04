-- Checking Account table
CREATE TABLE IF NOT EXISTS checking_accounts (
    id BIGSERIAL PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    customer_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_checking_customer FOREIGN KEY (customer_id) REFERENCES users(id)
);

-- Indexes for checking accounts
CREATE INDEX idx_checking_customer_id ON checking_accounts(customer_id);
CREATE INDEX idx_checking_account_number ON checking_accounts(account_number);
