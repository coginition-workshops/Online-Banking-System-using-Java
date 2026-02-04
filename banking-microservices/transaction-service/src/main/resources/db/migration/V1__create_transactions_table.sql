-- Flyway Migration V1: Create transactions table (migrated from SQL Server Transactions table)
-- Original SQL Server schema:
--   - TransactionNumber varchar(50) PK (randomly generated)
--   - TransactionType varchar(50)
--   - TransactionAmount float
--   - TransactionTime varchar(50)
--   - TransactionDate varchar(50)
--   - FromAccount varchar(50)
--   - ToAccount varchar(50)
--   - CustomerID varchar(50) FK
-- PostgreSQL improvements:
--   - UUID primary key for better security and uniqueness
--   - Transaction number as unique business key (sequence-based)
--   - NUMERIC(19,4) for monetary values
--   - Proper TIMESTAMP type instead of varchar for date/time
--   - Enum-like constraint for transaction types
--   - Proper indexes for common queries

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE SEQUENCE transaction_number_seq START WITH 100000;

CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transaction_number VARCHAR(20) NOT NULL DEFAULT 'TXN' || LPAD(nextval('transaction_number_seq')::TEXT, 10, '0'),
    transaction_type VARCHAR(20) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    from_account VARCHAR(20),
    to_account VARCHAR(20),
    customer_id UUID NOT NULL,
    description VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    transaction_time TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_transactions_number UNIQUE (transaction_number),
    CONSTRAINT chk_transaction_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_transaction_type_valid CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'INTEREST', 'FEE')),
    CONSTRAINT chk_transaction_status_valid CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED'))
);

CREATE INDEX idx_transactions_customer_id ON transactions(customer_id);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);
CREATE INDEX idx_transactions_time ON transactions(transaction_time);
CREATE INDEX idx_transactions_from_account ON transactions(from_account);
CREATE INDEX idx_transactions_to_account ON transactions(to_account);
CREATE INDEX idx_transactions_date_range ON transactions(transaction_time, customer_id);

COMMENT ON TABLE transactions IS 'Transaction history - migrated from SQL Server Transactions table';
COMMENT ON COLUMN transactions.id IS 'UUID primary key';
COMMENT ON COLUMN transactions.transaction_number IS 'Unique transaction reference number (was PK in original, randomly generated)';
COMMENT ON COLUMN transactions.transaction_type IS 'Type: DEPOSIT, WITHDRAWAL, TRANSFER, INTEREST, FEE';
COMMENT ON COLUMN transactions.amount IS 'Transaction amount using NUMERIC for precision (original used float)';
COMMENT ON COLUMN transactions.from_account IS 'Source account number for transfers/withdrawals';
COMMENT ON COLUMN transactions.to_account IS 'Destination account number for transfers/deposits';
COMMENT ON COLUMN transactions.customer_id IS 'Reference to users table';
COMMENT ON COLUMN transactions.transaction_time IS 'Timestamp of transaction (original used separate varchar date/time fields)';
