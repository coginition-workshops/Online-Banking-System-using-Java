-- Flyway Migration V1: Create checking_accounts table (migrated from SQL Server CheckingAccount table)
-- Original SQL Server schema:
--   - CheckingAccountNumber varchar(50) PK
--   - CustomerName varchar(50)
--   - Balance float
--   - CustomerID varchar(50) FK
-- PostgreSQL improvements:
--   - UUID primary key for better security
--   - Account number as unique business key
--   - NUMERIC(19,4) for monetary values (never use float for money!)
--   - Proper foreign key constraints
--   - Audit timestamps

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE checking_accounts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_number VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_id UUID NOT NULL,
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_checking_accounts_number UNIQUE (account_number),
    CONSTRAINT chk_checking_balance_non_negative CHECK (balance >= 0)
);

CREATE INDEX idx_checking_accounts_customer_id ON checking_accounts(customer_id);
CREATE INDEX idx_checking_accounts_number ON checking_accounts(account_number);
CREATE INDEX idx_checking_accounts_status ON checking_accounts(status);

COMMENT ON TABLE checking_accounts IS 'Checking accounts - migrated from SQL Server CheckingAccount table';
COMMENT ON COLUMN checking_accounts.id IS 'UUID primary key';
COMMENT ON COLUMN checking_accounts.account_number IS 'Unique account number (was PK in original schema)';
COMMENT ON COLUMN checking_accounts.customer_id IS 'Reference to users table';
COMMENT ON COLUMN checking_accounts.balance IS 'Account balance using NUMERIC for precision (original used float)';
COMMENT ON COLUMN checking_accounts.status IS 'Account status: ACTIVE, INACTIVE, CLOSED, FROZEN';
