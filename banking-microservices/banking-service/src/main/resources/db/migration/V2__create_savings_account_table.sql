-- Flyway Migration V2: Create savings_accounts table (migrated from SQL Server SavingAccount table)
-- Original SQL Server schema:
--   - SavingAccountNumber varchar(50) PK
--   - CustomerName varchar(50)
--   - Balance float
--   - InterestRate float
--   - CustomerID varchar(50) FK
-- PostgreSQL improvements:
--   - UUID primary key for better security
--   - Account number as unique business key
--   - NUMERIC(19,4) for monetary values
--   - NUMERIC(5,4) for interest rate (supports up to 99.9999%)
--   - Proper constraints and indexes
--   - Audit timestamps

CREATE TABLE savings_accounts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_number VARCHAR(20) NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_id UUID NOT NULL,
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    interest_rate NUMERIC(5, 4) NOT NULL DEFAULT 0.0250,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_savings_accounts_number UNIQUE (account_number),
    CONSTRAINT chk_savings_balance_non_negative CHECK (balance >= 0),
    CONSTRAINT chk_savings_interest_rate_valid CHECK (interest_rate >= 0 AND interest_rate <= 1)
);

CREATE INDEX idx_savings_accounts_customer_id ON savings_accounts(customer_id);
CREATE INDEX idx_savings_accounts_number ON savings_accounts(account_number);
CREATE INDEX idx_savings_accounts_status ON savings_accounts(status);

COMMENT ON TABLE savings_accounts IS 'Savings accounts - migrated from SQL Server SavingAccount table';
COMMENT ON COLUMN savings_accounts.id IS 'UUID primary key';
COMMENT ON COLUMN savings_accounts.account_number IS 'Unique account number (was PK in original schema)';
COMMENT ON COLUMN savings_accounts.customer_id IS 'Reference to users table';
COMMENT ON COLUMN savings_accounts.balance IS 'Account balance using NUMERIC for precision (original used float)';
COMMENT ON COLUMN savings_accounts.interest_rate IS 'Annual interest rate as decimal (e.g., 0.025 = 2.5%)';
COMMENT ON COLUMN savings_accounts.status IS 'Account status: ACTIVE, INACTIVE, CLOSED, FROZEN';
