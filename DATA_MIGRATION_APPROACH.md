# Data Migration Approach
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document outlines the comprehensive data migration strategy for the Online Banking System modernization. It covers schema migration, data transformation, validation procedures, and cutover planning to ensure zero-downtime migration with data integrity guarantees.

---

## 1. Data Migration Strategy Overview

### 1.1 Migration Principles

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DATA MIGRATION PRINCIPLES                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Core Principles:
    ────────────────
    
    1. ZERO DATA LOSS
       - Every record must be migrated or explicitly excluded with documentation
       - Checksums and row counts verified at each stage
       - Audit trail for all transformations
    
    2. ZERO DOWNTIME
       - Parallel run of legacy and new systems
       - Incremental migration with CDC (Change Data Capture)
       - Instant rollback capability
    
    3. DATA INTEGRITY
       - Referential integrity maintained throughout
       - Business rule validation on migrated data
       - Reconciliation reports at each checkpoint
    
    4. REVERSIBILITY
       - Ability to rollback to legacy at any point
       - Bi-directional sync during transition
       - Legacy system remains operational until cutover complete
    
    5. AUDITABILITY
       - Complete audit trail of migration activities
       - Before/after snapshots for compliance
       - Regulatory documentation maintained
```

### 1.2 Migration Approach

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PHASED MIGRATION APPROACH                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Phase 1: Schema Preparation (Week 1-2)
    ──────────────────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     ┌───────────────┐                      ┌───────────────┐                │
    │     │  Legacy DB    │                      │   New DB      │                │
    │     │  (SQL Server) │                      │ (SQL Server)  │                │
    │     │               │                      │               │                │
    │     │  - Account    │    Schema Design     │  - users      │                │
    │     │  - Checking   │ ─────────────────▶   │  - accounts   │                │
    │     │  - Savings    │                      │  - transactions│               │
    │     │  - Transaction│                      │  - audit_logs │                │
    │     └───────────────┘                      └───────────────┘                │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Phase 2: Initial Data Load (Week 3-4)
    ─────────────────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     ┌───────────────┐      ETL Process      ┌───────────────┐               │
    │     │  Legacy DB    │ ────────────────────▶ │   New DB      │               │
    │     │               │                       │               │               │
    │     │  Historical   │  - Extract           │  Migrated     │               │
    │     │  Data         │  - Transform         │  Data         │               │
    │     │               │  - Load              │               │               │
    │     └───────────────┘  - Validate          └───────────────┘               │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Phase 3: Incremental Sync (Week 5-8)
    ────────────────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     ┌───────────────┐                      ┌───────────────┐                │
    │     │  Legacy DB    │◀────────────────────▶│   New DB      │                │
    │     │  (Primary)    │    CDC Sync          │  (Secondary)  │                │
    │     │               │                      │               │                │
    │     │  Live         │  - Real-time sync    │  Synced       │                │
    │     │  Operations   │  - Bi-directional    │  Copy         │                │
    │     │               │  - Conflict resolve  │               │                │
    │     └───────────────┘                      └───────────────┘                │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Phase 4: Cutover (Week 9-10)
    ────────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     ┌───────────────┐                      ┌───────────────┐                │
    │     │  Legacy DB    │                      │   New DB      │                │
    │     │  (Read-only)  │◀─────────────────────│  (Primary)    │                │
    │     │               │    Reverse Sync      │               │                │
    │     │  Backup       │  - Rollback ready    │  Live         │                │
    │     │  Mode         │  - Audit trail       │  Operations   │                │
    │     │               │                      │               │                │
    │     └───────────────┘                      └───────────────┘                │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. Schema Migration

### 2.1 Current Schema Analysis

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LEGACY SCHEMA ANALYSIS                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Legacy Tables (Inferred from Code):
    ───────────────────────────────────
    
    Account Table:
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Column Name      │  Data Type       │  Constraints    │  Notes            │
    ├───────────────────┼──────────────────┼─────────────────┼───────────────────┤
    │  Username         │  VARCHAR(50)     │  PRIMARY KEY    │  User identifier  │
    │  Password         │  VARCHAR(50)     │  NOT NULL       │  PLAINTEXT!       │
    │  CustomerName     │  VARCHAR(100)    │  NOT NULL       │  Full name        │
    │  CustomerID       │  VARCHAR(50)     │  UNIQUE         │  Alt identifier   │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    CheckingAccount Table:
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Column Name              │  Data Type       │  Constraints    │  Notes    │
    ├───────────────────────────┼──────────────────┼─────────────────┼───────────┤
    │  CheckingAccountNumber    │  VARCHAR(50)     │  PRIMARY KEY    │  Acc num  │
    │  CustomerName             │  VARCHAR(100)    │  NOT NULL       │  Denorm   │
    │  Balance                  │  FLOAT           │  NOT NULL       │  Precision│
    │  CustomerID               │  VARCHAR(50)     │  FK to Account  │  Owner    │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    SavingsAccount Table:
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Column Name              │  Data Type       │  Constraints    │  Notes    │
    ├───────────────────────────┼──────────────────┼─────────────────┼───────────┤
    │  SavingsAccountNumber     │  VARCHAR(50)     │  PRIMARY KEY    │  Acc num  │
    │  CustomerName             │  VARCHAR(100)    │  NOT NULL       │  Denorm   │
    │  Balance                  │  FLOAT           │  NOT NULL       │  Precision│
    │  CustomerID               │  VARCHAR(50)     │  FK to Account  │  Owner    │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    Transaction Table (if exists):
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  Column Name      │  Data Type       │  Constraints    │  Notes            │
    ├───────────────────┼──────────────────┼─────────────────┼───────────────────┤
    │  TransactionID    │  INT             │  PRIMARY KEY    │  Auto-increment   │
    │  AccountNumber    │  VARCHAR(50)     │  FK             │  Account ref      │
    │  Type             │  VARCHAR(20)     │  NOT NULL       │  D/W/T            │
    │  Amount           │  FLOAT           │  NOT NULL       │  Precision issue  │
    │  Date             │  DATETIME        │  NOT NULL       │  Transaction time │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Schema Issues Identified:
    ─────────────────────────
    
    1. NO REFERENTIAL INTEGRITY
       - No foreign key constraints defined
       - Orphan records possible
    
    2. DATA TYPE ISSUES
       - FLOAT for monetary values (precision loss)
       - VARCHAR for passwords (no hashing)
       - No UUID/GUID for primary keys
    
    3. DENORMALIZATION
       - CustomerName duplicated across tables
       - No single source of truth
    
    4. MISSING AUDIT FIELDS
       - No created_at, updated_at
       - No version for optimistic locking
       - No audit trail
    
    5. NO INDEXES
       - Missing performance indexes
       - No covering indexes for common queries
```

### 2.2 Target Schema Design

```sql
-- ============================================================================
-- TARGET SCHEMA: Online Banking System
-- Database: SQL Server 2022
-- ============================================================================

-- ----------------------------------------------------------------------------
-- Users Table
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id                  UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID(),
    username            NVARCHAR(50)        NOT NULL UNIQUE,
    password_hash       NVARCHAR(255)       NOT NULL,
    email               NVARCHAR(255)       NOT NULL UNIQUE,
    full_name           NVARCHAR(100)       NOT NULL,
    phone_number        NVARCHAR(20)        NULL,
    status              NVARCHAR(20)        NOT NULL DEFAULT 'ACTIVE'
                        CHECK (status IN ('ACTIVE', 'INACTIVE', 'LOCKED', 'PENDING_VERIFICATION')),
    failed_login_count  INT                 NOT NULL DEFAULT 0,
    last_login_at       DATETIME2           NULL,
    password_changed_at DATETIME2           NULL,
    created_at          DATETIME2           NOT NULL DEFAULT GETUTCDATE(),
    updated_at          DATETIME2           NOT NULL DEFAULT GETUTCDATE(),
    
    -- Migration tracking
    legacy_customer_id  NVARCHAR(50)        NULL,
    migrated_at         DATETIME2           NULL
);

-- User roles (many-to-many)
CREATE TABLE user_roles (
    user_id             UNIQUEIDENTIFIER    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role                NVARCHAR(20)        NOT NULL CHECK (role IN ('USER', 'ADMIN', 'TELLER')),
    PRIMARY KEY (user_id, role)
);

-- ----------------------------------------------------------------------------
-- Accounts Table (Single Table Inheritance)
-- ----------------------------------------------------------------------------
CREATE TABLE accounts (
    id                  UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID(),
    account_number      NVARCHAR(20)        NOT NULL UNIQUE,
    account_type        NVARCHAR(20)        NOT NULL 
                        CHECK (account_type IN ('CHECKING', 'SAVINGS', 'MONEY_MARKET')),
    balance             DECIMAL(19,4)       NOT NULL DEFAULT 0,
    currency            NVARCHAR(3)         NOT NULL DEFAULT 'USD',
    status              NVARCHAR(20)        NOT NULL DEFAULT 'ACTIVE'
                        CHECK (status IN ('ACTIVE', 'INACTIVE', 'FROZEN', 'CLOSED')),
    user_id             UNIQUEIDENTIFIER    NOT NULL REFERENCES users(id),
    
    -- Checking account specific
    overdraft_limit     DECIMAL(19,4)       NULL,
    
    -- Savings account specific
    interest_rate       DECIMAL(5,4)        NULL,
    minimum_balance     DECIMAL(19,4)       NULL,
    
    -- Optimistic locking
    version             BIGINT              NOT NULL DEFAULT 0,
    
    -- Audit fields
    created_at          DATETIME2           NOT NULL DEFAULT GETUTCDATE(),
    updated_at          DATETIME2           NOT NULL DEFAULT GETUTCDATE(),
    
    -- Migration tracking
    legacy_account_number NVARCHAR(50)      NULL,
    migrated_at         DATETIME2           NULL
);

-- ----------------------------------------------------------------------------
-- Transactions Table
-- ----------------------------------------------------------------------------
CREATE TABLE transactions (
    id                  UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID(),
    transaction_number  NVARCHAR(30)        NOT NULL UNIQUE,
    type                NVARCHAR(20)        NOT NULL
                        CHECK (type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER', 'INTEREST', 'FEE')),
    amount              DECIMAL(19,4)       NOT NULL,
    currency            NVARCHAR(3)         NOT NULL DEFAULT 'USD',
    from_account_id     UNIQUEIDENTIFIER    NULL REFERENCES accounts(id),
    to_account_id       UNIQUEIDENTIFIER    NULL REFERENCES accounts(id),
    status              NVARCHAR(20)        NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED')),
    timestamp           DATETIME2           NOT NULL,
    description         NVARCHAR(500)       NULL,
    reference_number    NVARCHAR(100)       NULL,
    balance_after_from  DECIMAL(19,4)       NULL,
    balance_after_to    DECIMAL(19,4)       NULL,
    created_at          DATETIME2           NOT NULL DEFAULT GETUTCDATE(),
    
    -- Migration tracking
    legacy_transaction_id INT               NULL,
    migrated_at         DATETIME2           NULL
);

-- ----------------------------------------------------------------------------
-- Audit Logs Table
-- ----------------------------------------------------------------------------
CREATE TABLE audit_logs (
    id                  UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID(),
    event_type          NVARCHAR(50)        NOT NULL,
    event_action        NVARCHAR(50)        NOT NULL,
    entity_type         NVARCHAR(50)        NULL,
    entity_id           NVARCHAR(100)       NULL,
    username            NVARCHAR(100)       NOT NULL,
    ip_address          NVARCHAR(45)        NULL,
    user_agent          NVARCHAR(500)       NULL,
    details             NVARCHAR(MAX)       NULL,
    old_value           NVARCHAR(MAX)       NULL,
    new_value           NVARCHAR(MAX)       NULL,
    timestamp           DATETIME2           NOT NULL DEFAULT GETUTCDATE(),
    success             BIT                 NOT NULL DEFAULT 1,
    error_message       NVARCHAR(1000)      NULL
);

-- ----------------------------------------------------------------------------
-- Indexes
-- ----------------------------------------------------------------------------

-- Users indexes
CREATE INDEX IX_users_username ON users(username);
CREATE INDEX IX_users_email ON users(email);
CREATE INDEX IX_users_status ON users(status) WHERE status = 'ACTIVE';
CREATE INDEX IX_users_legacy_id ON users(legacy_customer_id) WHERE legacy_customer_id IS NOT NULL;

-- Accounts indexes
CREATE INDEX IX_accounts_user_id ON accounts(user_id);
CREATE INDEX IX_accounts_account_number ON accounts(account_number);
CREATE INDEX IX_accounts_status ON accounts(status) WHERE status = 'ACTIVE';
CREATE INDEX IX_accounts_type_status ON accounts(account_type, status);
CREATE INDEX IX_accounts_legacy_number ON accounts(legacy_account_number) WHERE legacy_account_number IS NOT NULL;

-- Transactions indexes
CREATE INDEX IX_transactions_from_account ON transactions(from_account_id);
CREATE INDEX IX_transactions_to_account ON transactions(to_account_id);
CREATE INDEX IX_transactions_timestamp ON transactions(timestamp DESC);
CREATE INDEX IX_transactions_type_status ON transactions(type, status);
CREATE INDEX IX_transactions_reference ON transactions(reference_number) WHERE reference_number IS NOT NULL;

-- Audit logs indexes
CREATE INDEX IX_audit_logs_timestamp ON audit_logs(timestamp DESC);
CREATE INDEX IX_audit_logs_username ON audit_logs(username);
CREATE INDEX IX_audit_logs_entity ON audit_logs(entity_type, entity_id);

-- ----------------------------------------------------------------------------
-- Triggers for updated_at
-- ----------------------------------------------------------------------------
CREATE TRIGGER TR_users_updated_at
ON users
AFTER UPDATE
AS
BEGIN
    UPDATE users
    SET updated_at = GETUTCDATE()
    FROM users u
    INNER JOIN inserted i ON u.id = i.id;
END;

CREATE TRIGGER TR_accounts_updated_at
ON accounts
AFTER UPDATE
AS
BEGIN
    UPDATE accounts
    SET updated_at = GETUTCDATE()
    FROM accounts a
    INNER JOIN inserted i ON a.id = i.id;
END;
```

### 2.3 Schema Migration Scripts

```sql
-- ============================================================================
-- MIGRATION SCRIPT: Legacy to Modern Schema
-- Execute in order: V1, V2, V3, V4
-- ============================================================================

-- ----------------------------------------------------------------------------
-- V1__Create_Base_Schema.sql
-- ----------------------------------------------------------------------------
-- Creates all tables, indexes, and constraints
-- (See Target Schema Design above)

-- ----------------------------------------------------------------------------
-- V2__Migrate_Users.sql
-- ----------------------------------------------------------------------------
-- Migrate Account table to users table

INSERT INTO users (
    id,
    username,
    password_hash,
    email,
    full_name,
    status,
    legacy_customer_id,
    migrated_at,
    created_at,
    updated_at
)
SELECT 
    NEWID() as id,
    Username as username,
    -- Hash the plaintext password with BCrypt marker for re-hashing on first login
    CONCAT('$LEGACY$', Password) as password_hash,
    -- Generate email if not exists
    CONCAT(LOWER(REPLACE(Username, ' ', '.')), '@migrated.bankofj.com') as email,
    CustomerName as full_name,
    'ACTIVE' as status,
    CustomerID as legacy_customer_id,
    GETUTCDATE() as migrated_at,
    GETUTCDATE() as created_at,
    GETUTCDATE() as updated_at
FROM Account
WHERE Username IS NOT NULL;

-- Add default USER role to all migrated users
INSERT INTO user_roles (user_id, role)
SELECT id, 'USER'
FROM users
WHERE migrated_at IS NOT NULL;

-- Log migration
INSERT INTO audit_logs (event_type, event_action, entity_type, username, details, timestamp)
SELECT 
    'MIGRATION', 
    'USER_MIGRATED', 
    'User',
    'SYSTEM',
    CONCAT('Migrated user: ', username, ' from legacy CustomerID: ', legacy_customer_id),
    GETUTCDATE()
FROM users
WHERE migrated_at IS NOT NULL;

-- ----------------------------------------------------------------------------
-- V3__Migrate_Accounts.sql
-- ----------------------------------------------------------------------------
-- Migrate CheckingAccount and SavingsAccount to unified accounts table

-- Migrate Checking Accounts
INSERT INTO accounts (
    id,
    account_number,
    account_type,
    balance,
    currency,
    status,
    user_id,
    overdraft_limit,
    legacy_account_number,
    migrated_at,
    created_at,
    updated_at
)
SELECT 
    NEWID() as id,
    -- Generate modern account number format
    CONCAT('US', RIGHT('0000000000000000' + CAST(ABS(CHECKSUM(CheckingAccountNumber)) AS VARCHAR), 16)) as account_number,
    'CHECKING' as account_type,
    -- Convert FLOAT to DECIMAL with proper rounding
    CAST(ROUND(Balance, 4) AS DECIMAL(19,4)) as balance,
    'USD' as currency,
    CASE 
        WHEN Balance < 0 THEN 'FROZEN'
        ELSE 'ACTIVE'
    END as status,
    u.id as user_id,
    CAST(0 AS DECIMAL(19,4)) as overdraft_limit,
    CheckingAccountNumber as legacy_account_number,
    GETUTCDATE() as migrated_at,
    GETUTCDATE() as created_at,
    GETUTCDATE() as updated_at
FROM CheckingAccount ca
INNER JOIN users u ON u.legacy_customer_id = ca.CustomerID;

-- Migrate Savings Accounts
INSERT INTO accounts (
    id,
    account_number,
    account_type,
    balance,
    currency,
    status,
    user_id,
    interest_rate,
    minimum_balance,
    legacy_account_number,
    migrated_at,
    created_at,
    updated_at
)
SELECT 
    NEWID() as id,
    CONCAT('US', RIGHT('0000000000000000' + CAST(ABS(CHECKSUM(SavingsAccountNumber)) AS VARCHAR), 16)) as account_number,
    'SAVINGS' as account_type,
    CAST(ROUND(Balance, 4) AS DECIMAL(19,4)) as balance,
    'USD' as currency,
    CASE 
        WHEN Balance < 100 THEN 'FROZEN'
        ELSE 'ACTIVE'
    END as status,
    u.id as user_id,
    CAST(0.0250 AS DECIMAL(5,4)) as interest_rate,
    CAST(100.00 AS DECIMAL(19,4)) as minimum_balance,
    SavingsAccountNumber as legacy_account_number,
    GETUTCDATE() as migrated_at,
    GETUTCDATE() as created_at,
    GETUTCDATE() as updated_at
FROM SavingsAccount sa
INNER JOIN users u ON u.legacy_customer_id = sa.CustomerID;

-- Log account migrations
INSERT INTO audit_logs (event_type, event_action, entity_type, entity_id, username, details, timestamp)
SELECT 
    'MIGRATION', 
    'ACCOUNT_MIGRATED', 
    'Account',
    CAST(id AS NVARCHAR(100)),
    'SYSTEM',
    CONCAT('Migrated ', account_type, ' account: ', account_number, 
           ' from legacy: ', legacy_account_number,
           ' with balance: ', balance),
    GETUTCDATE()
FROM accounts
WHERE migrated_at IS NOT NULL;

-- ----------------------------------------------------------------------------
-- V4__Migrate_Transactions.sql
-- ----------------------------------------------------------------------------
-- Migrate Transaction table if exists

-- Check if legacy Transaction table exists and migrate
IF OBJECT_ID('Transaction', 'U') IS NOT NULL
BEGIN
    INSERT INTO transactions (
        id,
        transaction_number,
        type,
        amount,
        currency,
        from_account_id,
        to_account_id,
        status,
        timestamp,
        description,
        legacy_transaction_id,
        migrated_at,
        created_at
    )
    SELECT 
        NEWID() as id,
        CONCAT('TXN', RIGHT('00000000000000000000' + CAST(TransactionID AS VARCHAR), 20)) as transaction_number,
        CASE Type
            WHEN 'D' THEN 'DEPOSIT'
            WHEN 'W' THEN 'WITHDRAWAL'
            WHEN 'T' THEN 'TRANSFER'
            ELSE 'DEPOSIT'
        END as type,
        CAST(ROUND(ABS(Amount), 4) AS DECIMAL(19,4)) as amount,
        'USD' as currency,
        CASE WHEN Type IN ('W', 'T') THEN a.id ELSE NULL END as from_account_id,
        CASE WHEN Type IN ('D', 'T') THEN a.id ELSE NULL END as to_account_id,
        'COMPLETED' as status,
        CAST(Date AS DATETIME2) as timestamp,
        'Migrated from legacy system' as description,
        TransactionID as legacy_transaction_id,
        GETUTCDATE() as migrated_at,
        GETUTCDATE() as created_at
    FROM [Transaction] t
    INNER JOIN accounts a ON a.legacy_account_number = t.AccountNumber;
END;
```

---

## 3. Data Transformation Rules

### 3.1 Field Mapping

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DATA TRANSFORMATION RULES                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    User Data Transformation:
    ─────────────────────────
    
    Legacy Field          Target Field          Transformation Rule
    ─────────────────────────────────────────────────────────────────────────────────
    Username          →   username              Direct copy, trim whitespace
    Password          →   password_hash         Prefix with $LEGACY$ for re-hash
    CustomerName      →   full_name             Direct copy, trim whitespace
    CustomerID        →   legacy_customer_id    Direct copy for reference
    (generated)       →   id                    NEWID() UUID
    (generated)       →   email                 username@migrated.bankofj.com
    (default)         →   status                'ACTIVE'
    (default)         →   failed_login_count    0
    
    
    Account Data Transformation:
    ────────────────────────────
    
    Legacy Field              Target Field          Transformation Rule
    ─────────────────────────────────────────────────────────────────────────────────
    CheckingAccountNumber →   legacy_account_number Direct copy
    (generated)           →   account_number        US + 16-digit hash
    (literal)             →   account_type          'CHECKING' or 'SAVINGS'
    Balance (FLOAT)       →   balance (DECIMAL)     ROUND(Balance, 4)
    (default)             →   currency              'USD'
    CustomerID            →   user_id               Lookup from users table
    (default)             →   overdraft_limit       0.00 for checking
    (default)             →   interest_rate         0.0250 for savings
    (default)             →   minimum_balance       100.00 for savings
    (conditional)         →   status                'FROZEN' if balance < 0
    
    
    Balance Transformation:
    ───────────────────────
    
    ```java
    // Java transformation code
    public BigDecimal transformBalance(double legacyBalance) {
        // Convert FLOAT to BigDecimal with proper precision
        BigDecimal balance = BigDecimal.valueOf(legacyBalance)
            .setScale(4, RoundingMode.HALF_UP);
        
        // Validate range
        if (balance.compareTo(BigDecimal.valueOf(-1_000_000_000)) < 0 ||
            balance.compareTo(BigDecimal.valueOf(1_000_000_000)) > 0) {
            throw new DataMigrationException("Balance out of range: " + balance);
        }
        
        return balance;
    }
    ```
    
    
    Account Number Generation:
    ──────────────────────────
    
    ```java
    // Generate modern account number from legacy
    public String generateModernAccountNumber(String legacyAccountNumber) {
        // Create deterministic hash for consistency
        long hash = Math.abs(legacyAccountNumber.hashCode());
        
        // Format: US + 16 digits (zero-padded)
        return String.format("US%016d", hash % 10_000_000_000_000_000L);
    }
    ```
    
    
    Password Migration Strategy:
    ────────────────────────────
    
    ```java
    // Password migration - mark for re-hash on first login
    public String migratePassword(String legacyPlaintextPassword) {
        // Prefix with marker to identify legacy passwords
        // On first login, system will:
        // 1. Verify against legacy password
        // 2. Hash with BCrypt
        // 3. Update password_hash
        // 4. Remove $LEGACY$ prefix
        return "$LEGACY$" + legacyPlaintextPassword;
    }
    
    // Login service handles legacy password migration
    public boolean authenticateAndMigrate(String username, String password) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AuthenticationException("User not found"));
        
        String storedHash = user.getPasswordHash();
        
        if (storedHash.startsWith("$LEGACY$")) {
            // Legacy password - verify plaintext match
            String legacyPassword = storedHash.substring(8);
            if (password.equals(legacyPassword)) {
                // Migrate to BCrypt
                String newHash = passwordEncoder.encode(password);
                user.setPasswordHash(newHash);
                user.setPasswordChangedAt(Instant.now());
                userRepository.save(user);
                
                auditService.log("PASSWORD_MIGRATED", user.getUsername());
                return true;
            }
            return false;
        } else {
            // Modern BCrypt password
            return passwordEncoder.matches(password, storedHash);
        }
    }
    ```
```

### 3.2 Data Quality Rules

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DATA QUALITY VALIDATION RULES                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Pre-Migration Validation:
    ─────────────────────────
    
    Rule ID    Rule Description                      Action on Failure
    ─────────────────────────────────────────────────────────────────────────────────
    DQ-001     Username must not be null/empty       REJECT record
    DQ-002     Username must be unique               REJECT duplicate
    DQ-003     CustomerID must not be null           REJECT record
    DQ-004     Balance must be numeric               REJECT record
    DQ-005     Balance must be within range          FLAG for review
    DQ-006     Account number must not be null       REJECT record
    DQ-007     CustomerID must exist in Account      FLAG orphan record
    
    
    Post-Migration Validation:
    ──────────────────────────
    
    Rule ID    Rule Description                      Action on Failure
    ─────────────────────────────────────────────────────────────────────────────────
    DQ-101     All users have valid UUID             CRITICAL - halt migration
    DQ-102     All accounts linked to valid user     CRITICAL - halt migration
    DQ-103     Balance totals match legacy           CRITICAL - halt migration
    DQ-104     Record counts match (with exclusions) WARNING - review
    DQ-105     No orphan accounts                    CRITICAL - halt migration
    DQ-106     All legacy IDs preserved              WARNING - review
    
    
    Validation Queries:
    ───────────────────
    
    ```sql
    -- DQ-101: Verify all users have valid UUID
    SELECT COUNT(*) as invalid_users
    FROM users
    WHERE id IS NULL OR TRY_CAST(id AS UNIQUEIDENTIFIER) IS NULL;
    -- Expected: 0
    
    -- DQ-102: Verify all accounts linked to valid user
    SELECT COUNT(*) as orphan_accounts
    FROM accounts a
    LEFT JOIN users u ON a.user_id = u.id
    WHERE u.id IS NULL;
    -- Expected: 0
    
    -- DQ-103: Balance totals match
    SELECT 
        'CHECKING' as account_type,
        (SELECT SUM(Balance) FROM CheckingAccount) as legacy_total,
        (SELECT SUM(balance) FROM accounts WHERE account_type = 'CHECKING') as modern_total,
        ABS((SELECT SUM(Balance) FROM CheckingAccount) - 
            (SELECT SUM(balance) FROM accounts WHERE account_type = 'CHECKING')) as difference
    UNION ALL
    SELECT 
        'SAVINGS' as account_type,
        (SELECT SUM(Balance) FROM SavingsAccount) as legacy_total,
        (SELECT SUM(balance) FROM accounts WHERE account_type = 'SAVINGS') as modern_total,
        ABS((SELECT SUM(Balance) FROM SavingsAccount) - 
            (SELECT SUM(balance) FROM accounts WHERE account_type = 'SAVINGS')) as difference;
    -- Expected: difference < 0.01 (rounding tolerance)
    
    -- DQ-104: Record counts
    SELECT 
        (SELECT COUNT(*) FROM Account) as legacy_users,
        (SELECT COUNT(*) FROM users WHERE migrated_at IS NOT NULL) as migrated_users,
        (SELECT COUNT(*) FROM CheckingAccount) as legacy_checking,
        (SELECT COUNT(*) FROM accounts WHERE account_type = 'CHECKING' AND migrated_at IS NOT NULL) as migrated_checking,
        (SELECT COUNT(*) FROM SavingsAccount) as legacy_savings,
        (SELECT COUNT(*) FROM accounts WHERE account_type = 'SAVINGS' AND migrated_at IS NOT NULL) as migrated_savings;
    ```
```

---

## 4. Migration Testing

### 4.1 Test Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION TEST STRATEGY                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Test Levels:
    ────────────
    
    Level 1: Unit Tests (Schema)
    ────────────────────────────
    - Table creation scripts execute without error
    - Constraints are properly defined
    - Indexes are created
    - Triggers function correctly
    
    Level 2: Integration Tests (ETL)
    ────────────────────────────────
    - Data extraction from legacy tables
    - Transformation rules applied correctly
    - Data loaded into target tables
    - Foreign key relationships maintained
    
    Level 3: Data Validation Tests
    ──────────────────────────────
    - Row counts match
    - Balance totals match
    - No orphan records
    - All required fields populated
    
    Level 4: Application Tests
    ──────────────────────────
    - Application can read migrated data
    - Authentication works with migrated users
    - Transactions process correctly
    - Reports generate accurately
    
    Level 5: Performance Tests
    ──────────────────────────
    - Query performance acceptable
    - Index usage verified
    - No table scans on common queries
    - Connection pool sizing adequate
```

### 4.2 Reconciliation Procedures

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    RECONCILIATION PROCEDURES                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Daily Reconciliation Report:
    ────────────────────────────
    
    ```sql
    -- Generate daily reconciliation report
    CREATE PROCEDURE sp_DailyReconciliation
    AS
    BEGIN
        SET NOCOUNT ON;
        
        DECLARE @ReportDate DATETIME2 = GETUTCDATE();
        DECLARE @ReconciliationId UNIQUEIDENTIFIER = NEWID();
        
        -- 1. User Count Reconciliation
        INSERT INTO reconciliation_results (
            reconciliation_id, report_date, check_name, 
            legacy_value, modern_value, difference, status
        )
        SELECT 
            @ReconciliationId,
            @ReportDate,
            'USER_COUNT',
            CAST((SELECT COUNT(*) FROM Account) AS NVARCHAR(50)),
            CAST((SELECT COUNT(*) FROM users) AS NVARCHAR(50)),
            CAST((SELECT COUNT(*) FROM Account) - (SELECT COUNT(*) FROM users) AS NVARCHAR(50)),
            CASE 
                WHEN (SELECT COUNT(*) FROM Account) = (SELECT COUNT(*) FROM users) 
                THEN 'PASS' 
                ELSE 'FAIL' 
            END;
        
        -- 2. Checking Account Balance Reconciliation
        INSERT INTO reconciliation_results (
            reconciliation_id, report_date, check_name, 
            legacy_value, modern_value, difference, status
        )
        SELECT 
            @ReconciliationId,
            @ReportDate,
            'CHECKING_BALANCE_TOTAL',
            CAST((SELECT ISNULL(SUM(Balance), 0) FROM CheckingAccount) AS NVARCHAR(50)),
            CAST((SELECT ISNULL(SUM(balance), 0) FROM accounts WHERE account_type = 'CHECKING') AS NVARCHAR(50)),
            CAST(ABS((SELECT ISNULL(SUM(Balance), 0) FROM CheckingAccount) - 
                     (SELECT ISNULL(SUM(balance), 0) FROM accounts WHERE account_type = 'CHECKING')) AS NVARCHAR(50)),
            CASE 
                WHEN ABS((SELECT ISNULL(SUM(Balance), 0) FROM CheckingAccount) - 
                         (SELECT ISNULL(SUM(balance), 0) FROM accounts WHERE account_type = 'CHECKING')) < 0.01
                THEN 'PASS' 
                ELSE 'FAIL' 
            END;
        
        -- 3. Savings Account Balance Reconciliation
        INSERT INTO reconciliation_results (
            reconciliation_id, report_date, check_name, 
            legacy_value, modern_value, difference, status
        )
        SELECT 
            @ReconciliationId,
            @ReportDate,
            'SAVINGS_BALANCE_TOTAL',
            CAST((SELECT ISNULL(SUM(Balance), 0) FROM SavingsAccount) AS NVARCHAR(50)),
            CAST((SELECT ISNULL(SUM(balance), 0) FROM accounts WHERE account_type = 'SAVINGS') AS NVARCHAR(50)),
            CAST(ABS((SELECT ISNULL(SUM(Balance), 0) FROM SavingsAccount) - 
                     (SELECT ISNULL(SUM(balance), 0) FROM accounts WHERE account_type = 'SAVINGS')) AS NVARCHAR(50)),
            CASE 
                WHEN ABS((SELECT ISNULL(SUM(Balance), 0) FROM SavingsAccount) - 
                         (SELECT ISNULL(SUM(balance), 0) FROM accounts WHERE account_type = 'SAVINGS')) < 0.01
                THEN 'PASS' 
                ELSE 'FAIL' 
            END;
        
        -- 4. Account Count Reconciliation
        INSERT INTO reconciliation_results (
            reconciliation_id, report_date, check_name, 
            legacy_value, modern_value, difference, status
        )
        SELECT 
            @ReconciliationId,
            @ReportDate,
            'ACCOUNT_COUNT',
            CAST((SELECT COUNT(*) FROM CheckingAccount) + (SELECT COUNT(*) FROM SavingsAccount) AS NVARCHAR(50)),
            CAST((SELECT COUNT(*) FROM accounts) AS NVARCHAR(50)),
            CAST(((SELECT COUNT(*) FROM CheckingAccount) + (SELECT COUNT(*) FROM SavingsAccount)) - 
                 (SELECT COUNT(*) FROM accounts) AS NVARCHAR(50)),
            CASE 
                WHEN ((SELECT COUNT(*) FROM CheckingAccount) + (SELECT COUNT(*) FROM SavingsAccount)) = 
                     (SELECT COUNT(*) FROM accounts)
                THEN 'PASS' 
                ELSE 'FAIL' 
            END;
        
        -- Return summary
        SELECT 
            check_name,
            legacy_value,
            modern_value,
            difference,
            status
        FROM reconciliation_results
        WHERE reconciliation_id = @ReconciliationId
        ORDER BY check_name;
        
        -- Return overall status
        SELECT 
            CASE 
                WHEN EXISTS (SELECT 1 FROM reconciliation_results 
                            WHERE reconciliation_id = @ReconciliationId AND status = 'FAIL')
                THEN 'RECONCILIATION FAILED'
                ELSE 'RECONCILIATION PASSED'
            END as overall_status;
    END;
    ```
```

---

## 5. Cutover Plan

### 5.1 Cutover Timeline

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CUTOVER TIMELINE                                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Pre-Cutover (T-7 days to T-1 day):
    ──────────────────────────────────
    
    T-7 days:
    [ ] Final reconciliation report generated
    [ ] All data quality issues resolved
    [ ] Rollback procedures tested
    [ ] Communication sent to stakeholders
    
    T-3 days:
    [ ] Final CDC sync verified
    [ ] Performance tests completed
    [ ] Security scan completed
    [ ] Runbook reviewed with operations team
    
    T-1 day:
    [ ] Final go/no-go decision
    [ ] On-call team confirmed
    [ ] Monitoring dashboards prepared
    [ ] Customer communication sent
    
    
    Cutover Day (T=0):
    ──────────────────
    
    Time          Activity                              Owner           Duration
    ─────────────────────────────────────────────────────────────────────────────────
    22:00         Begin maintenance window              Ops Lead        -
    22:05         Disable new transactions (legacy)     DBA             5 min
    22:10         Final CDC sync                        DBA             15 min
    22:25         Run final reconciliation              DBA             10 min
    22:35         Verify reconciliation PASS            Tech Lead       5 min
    22:40         Switch DNS/Load Balancer              Ops Lead        5 min
    22:45         Enable new system                     Ops Lead        5 min
    22:50         Smoke tests                           QA Lead         15 min
    23:05         Monitor for 30 minutes                All             30 min
    23:35         Declare cutover complete OR rollback  Tech Lead       -
    23:40         End maintenance window                Ops Lead        -
    
    
    Post-Cutover (T+1 to T+7):
    ──────────────────────────
    
    T+1 day:
    [ ] Morning reconciliation report
    [ ] Review overnight logs
    [ ] Address any issues
    [ ] Daily standup with extended team
    
    T+3 days:
    [ ] Disable legacy write access
    [ ] Archive legacy database
    [ ] Update documentation
    
    T+7 days:
    [ ] Final post-migration review
    [ ] Lessons learned session
    [ ] Close migration project
```

### 5.2 Rollback Procedures

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ROLLBACK PROCEDURES                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Rollback Decision Criteria:
    ───────────────────────────
    
    IMMEDIATE ROLLBACK (< 5 minutes):
    - Data corruption detected
    - Critical security vulnerability
    - Complete system unavailability
    
    CONSIDERED ROLLBACK (5-30 minutes):
    - Performance degradation > 50%
    - Error rate > 5%
    - Multiple critical bugs
    
    NO ROLLBACK (fix forward):
    - Minor bugs
    - Performance within tolerance
    - Isolated issues
    
    
    Rollback Procedure:
    ───────────────────
    
    Step 1: Announce Rollback (2 minutes)
    ─────────────────────────────────────
    - Notify all stakeholders via Slack/PagerDuty
    - Update status page
    - Begin recording all actions
    
    Step 2: Stop New System Traffic (3 minutes)
    ───────────────────────────────────────────
    ```bash
    # Disable new system in load balancer
    kubectl scale deployment banking-api --replicas=0 -n banking-prod
    
    # Or via feature flag
    curl -X POST https://config.bankofj.com/api/flags/new-system-enabled \
         -H "Authorization: Bearer $TOKEN" \
         -d '{"enabled": false}'
    ```
    
    Step 3: Sync Changes Back to Legacy (10 minutes)
    ────────────────────────────────────────────────
    ```sql
    -- Sync any new transactions back to legacy
    INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID)
    SELECT 
        legacy_account_number,
        u.full_name,
        a.balance,
        u.legacy_customer_id
    FROM accounts a
    JOIN users u ON a.user_id = u.id
    WHERE a.account_type = 'CHECKING'
      AND a.updated_at > @CutoverTime
      AND NOT EXISTS (
          SELECT 1 FROM CheckingAccount ca 
          WHERE ca.CheckingAccountNumber = a.legacy_account_number
      );
    
    -- Update existing records
    UPDATE ca
    SET Balance = a.balance
    FROM CheckingAccount ca
    JOIN accounts a ON ca.CheckingAccountNumber = a.legacy_account_number
    WHERE a.updated_at > @CutoverTime;
    ```
    
    Step 4: Enable Legacy System (2 minutes)
    ────────────────────────────────────────
    ```bash
    # Re-enable legacy system
    kubectl scale deployment legacy-banking --replicas=3 -n banking-prod
    
    # Update DNS/Load Balancer
    aws route53 change-resource-record-sets \
        --hosted-zone-id $ZONE_ID \
        --change-batch file://rollback-dns.json
    ```
    
    Step 5: Verify Legacy System (5 minutes)
    ────────────────────────────────────────
    - Run smoke tests against legacy
    - Verify login works
    - Verify balance display
    - Verify transactions
    
    Step 6: Post-Rollback Actions
    ─────────────────────────────
    - Document all issues encountered
    - Schedule post-mortem
    - Plan remediation
    - Communicate to stakeholders
    
    
    Rollback Verification Checklist:
    ────────────────────────────────
    
    [ ] Legacy system responding
    [ ] Users can log in
    [ ] Account balances correct
    [ ] Transactions processing
    [ ] No data loss confirmed
    [ ] Monitoring shows healthy metrics
    [ ] Customer support notified
    [ ] Status page updated
```

---

## 6. CDC (Change Data Capture) Configuration

### 6.1 CDC Setup

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CDC CONFIGURATION                                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    SQL Server CDC Setup:
    ─────────────────────
    
    ```sql
    -- Enable CDC on database
    USE BankingDB;
    EXEC sys.sp_cdc_enable_db;
    
    -- Enable CDC on legacy tables
    EXEC sys.sp_cdc_enable_table
        @source_schema = N'dbo',
        @source_name = N'Account',
        @role_name = NULL,
        @capture_instance = N'dbo_Account',
        @supports_net_changes = 1;
    
    EXEC sys.sp_cdc_enable_table
        @source_schema = N'dbo',
        @source_name = N'CheckingAccount',
        @role_name = NULL,
        @capture_instance = N'dbo_CheckingAccount',
        @supports_net_changes = 1;
    
    EXEC sys.sp_cdc_enable_table
        @source_schema = N'dbo',
        @source_name = N'SavingsAccount',
        @role_name = NULL,
        @capture_instance = N'dbo_SavingsAccount',
        @supports_net_changes = 1;
    
    -- Verify CDC is enabled
    SELECT name, is_cdc_enabled
    FROM sys.databases
    WHERE name = 'BankingDB';
    
    SELECT name, is_tracked_by_cdc
    FROM sys.tables
    WHERE is_tracked_by_cdc = 1;
    ```
    
    
    Debezium Connector Configuration:
    ─────────────────────────────────
    
    ```json
    {
        "name": "banking-sqlserver-connector",
        "config": {
            "connector.class": "io.debezium.connector.sqlserver.SqlServerConnector",
            "database.hostname": "sqlserver.bankofj.internal",
            "database.port": "1433",
            "database.user": "cdc_user",
            "database.password": "${secrets:sqlserver/cdc_password}",
            "database.names": "BankingDB",
            "database.server.name": "banking",
            "table.include.list": "dbo.Account,dbo.CheckingAccount,dbo.SavingsAccount",
            "database.history.kafka.bootstrap.servers": "kafka:9092",
            "database.history.kafka.topic": "schema-changes.banking",
            "include.schema.changes": "true",
            "transforms": "route",
            "transforms.route.type": "org.apache.kafka.connect.transforms.RegexRouter",
            "transforms.route.regex": "banking.dbo.(.*)",
            "transforms.route.replacement": "banking.cdc.$1"
        }
    }
    ```
    
    
    CDC Consumer Service:
    ─────────────────────
    
    ```java
    @Service
    @Slf4j
    public class CdcConsumerService {
        
        private final UserRepository userRepository;
        private final AccountRepository accountRepository;
        private final LegacyAccountAdapter adapter;
        
        @KafkaListener(topics = "banking.cdc.Account")
        public void handleAccountChange(ConsumerRecord<String, String> record) {
            try {
                CdcEvent event = objectMapper.readValue(record.value(), CdcEvent.class);
                
                switch (event.getOperation()) {
                    case "c" -> handleCreate(event); // Create
                    case "u" -> handleUpdate(event); // Update
                    case "d" -> handleDelete(event); // Delete
                }
                
                log.info("Processed CDC event: {} for key: {}", 
                    event.getOperation(), record.key());
                    
            } catch (Exception e) {
                log.error("Failed to process CDC event: {}", e.getMessage());
                // Send to dead letter queue
                sendToDeadLetterQueue(record);
            }
        }
        
        private void handleUpdate(CdcEvent event) {
            String legacyCustomerId = event.getAfter().get("CustomerID").asText();
            
            userRepository.findByLegacyCustomerId(legacyCustomerId)
                .ifPresent(user -> {
                    // Update user from legacy data
                    user.setFullName(event.getAfter().get("CustomerName").asText());
                    userRepository.save(user);
                    
                    log.info("Synced user {} from legacy", user.getUsername());
                });
        }
    }
    ```
```

---

## 7. Related Documents

| Document | Purpose |
|----------|---------|
| TARGET_ARCHITECTURE_DETAILED.md | Target architecture design |
| MODULE_DESIGN.md | Module specifications |
| MIGRATION_PATTERNS.md | Migration patterns |
| PERFORMANCE_BASELINE.md | Performance requirements |

---

**Document Owner:** Data Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 2 completion  
**Status:** Approved
