# Database Migration: SQL Server to PostgreSQL

## Overview

This document describes the migration of the Online Banking System database from Microsoft SQL Server to PostgreSQL. The migration includes schema improvements, data type optimizations, and modern best practices for banking applications.

## Original SQL Server Schema

### Account Table
```sql
Account Table:
├── Username (varchar(50)) PK
├── Password (varchar(50))  -- Plaintext passwords (security risk!)
└── Name (varchar(50))
```

### CheckingAccount Table
```sql
CheckingAccount Table:
├── CheckingAccountNumber (varchar(50)) PK
├── CustomerName (varchar(50))
├── Balance (float)  -- Precision issues with monetary values!
└── CustomerID (varchar(50)) FK → Account.Username
```

### SavingsAccount Table
```sql
SavingsAccount Table:
├── SavingsAccountNumber (varchar(50)) PK
├── CustomerName (varchar(50))
├── Balance (float)  -- Precision issues with monetary values!
├── InterestRate (float)
└── CustomerID (varchar(50)) FK → Account.Username
```

### Transactions Table
```sql
Transactions Table:
├── TransactionNumber (varchar(50)) PK  -- Randomly generated
├── TransactionAmount (float)
├── TransactionType (varchar(50))
├── TransactionTime (varchar(50))  -- String instead of timestamp!
├── TransactionDate (varchar(50))  -- String instead of date!
├── FromAccount (varchar(50))
├── ToAccount (varchar(50))
└── CustomerID (varchar(50)) FK → Account.Username
```

## PostgreSQL Schema (Migrated)

### Users Table (formerly Account)
```sql
users:
├── id (UUID) PK DEFAULT uuid_generate_v4()
├── username (VARCHAR(50)) UNIQUE NOT NULL
├── password (VARCHAR(255)) NOT NULL  -- BCrypt hashed
├── name (VARCHAR(100)) NOT NULL
├── email (VARCHAR(255)) UNIQUE
├── enabled (BOOLEAN) DEFAULT TRUE
├── account_non_expired (BOOLEAN) DEFAULT TRUE
├── account_non_locked (BOOLEAN) DEFAULT TRUE
├── credentials_non_expired (BOOLEAN) DEFAULT TRUE
├── created_at (TIMESTAMP WITH TIME ZONE)
└── updated_at (TIMESTAMP WITH TIME ZONE)
```

### Checking Accounts Table
```sql
checking_accounts:
├── id (UUID) PK DEFAULT uuid_generate_v4()
├── account_number (VARCHAR(20)) UNIQUE NOT NULL
├── customer_name (VARCHAR(100)) NOT NULL
├── customer_id (UUID) NOT NULL
├── balance (NUMERIC(19,4)) DEFAULT 0.0000  -- Precise monetary values
├── status (VARCHAR(20)) DEFAULT 'ACTIVE'
├── created_at (TIMESTAMP WITH TIME ZONE)
└── updated_at (TIMESTAMP WITH TIME ZONE)
```

### Savings Accounts Table
```sql
savings_accounts:
├── id (UUID) PK DEFAULT uuid_generate_v4()
├── account_number (VARCHAR(20)) UNIQUE NOT NULL
├── customer_name (VARCHAR(100)) NOT NULL
├── customer_id (UUID) NOT NULL
├── balance (NUMERIC(19,4)) DEFAULT 0.0000
├── interest_rate (NUMERIC(5,4)) DEFAULT 0.0250
├── status (VARCHAR(20)) DEFAULT 'ACTIVE'
├── created_at (TIMESTAMP WITH TIME ZONE)
└── updated_at (TIMESTAMP WITH TIME ZONE)
```

### Transactions Table
```sql
transactions:
├── id (UUID) PK DEFAULT uuid_generate_v4()
├── transaction_number (VARCHAR(20)) UNIQUE NOT NULL  -- Sequence-based
├── transaction_type (VARCHAR(20)) NOT NULL
├── amount (NUMERIC(19,4)) NOT NULL
├── from_account (VARCHAR(20))
├── to_account (VARCHAR(20))
├── customer_id (UUID) NOT NULL
├── description (VARCHAR(255))
├── status (VARCHAR(20)) DEFAULT 'COMPLETED'
├── transaction_time (TIMESTAMP WITH TIME ZONE)
└── created_at (TIMESTAMP WITH TIME ZONE)
```

## Key Improvements

### 1. Data Types
| Original (SQL Server) | New (PostgreSQL) | Reason |
|----------------------|------------------|--------|
| varchar(50) for PK | UUID | Better security, no collisions |
| float for money | NUMERIC(19,4) | Precise monetary calculations |
| varchar for dates | TIMESTAMP WITH TIME ZONE | Proper date/time handling |
| varchar(50) for password | VARCHAR(255) | Accommodate BCrypt hashes |

### 2. Security Improvements
- **Password Hashing**: Passwords are now stored as BCrypt hashes (60 characters) instead of plaintext
- **UUID Primary Keys**: Prevents enumeration attacks and provides better distribution
- **Account Status Tracking**: Added enabled/locked/expired flags for security controls

### 3. Data Integrity
- **CHECK Constraints**: Balance must be non-negative, interest rate must be valid
- **UNIQUE Constraints**: Proper unique constraints on business keys
- **Indexes**: Optimized indexes for common query patterns

### 4. Audit Trail
- **Timestamps**: All tables include created_at and updated_at columns
- **Transaction Status**: Track pending, completed, failed, or reversed transactions

## Flyway Migrations

The schema is managed using Flyway migrations located in:
- `account-service/src/main/resources/db/migration/V1__create_users_table.sql`
- `banking-service/src/main/resources/db/migration/V1__create_checking_account_table.sql`
- `banking-service/src/main/resources/db/migration/V2__create_savings_account_table.sql`
- `transaction-service/src/main/resources/db/migration/V1__create_transactions_table.sql`

## Running the Migration

### Prerequisites
- Docker and Docker Compose installed
- Java 21 JDK installed

### Steps

1. **Start PostgreSQL**:
   ```bash
   cd banking-microservices
   docker-compose up -d postgres
   ```

2. **Run Flyway Migrations**:
   Migrations run automatically when each service starts, or manually:
   ```bash
   ./mvnw flyway:migrate -pl account-service
   ./mvnw flyway:migrate -pl banking-service
   ./mvnw flyway:migrate -pl transaction-service
   ```

3. **Verify Schema**:
   ```bash
   docker exec -it banking-postgres psql -U banking_user -d online_banking -c "\dt"
   ```

## Data Migration (Optional)

If migrating existing data from SQL Server, use the following approach:

1. Export data from SQL Server to CSV
2. Transform data (hash passwords, convert types)
3. Import into PostgreSQL using COPY command

Example password migration script:
```sql
-- After importing users with plaintext passwords
-- Update to BCrypt hashes (done in application layer)
UPDATE users SET password = crypt(password, gen_salt('bf', 12));
```

## Connection Configuration

### Application Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/online_banking
    username: banking_user
    password: banking_password
    driver-class-name: org.postgresql.Driver
```

### Docker Environment
```yaml
environment:
  SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/online_banking
  SPRING_DATASOURCE_USERNAME: banking_user
  SPRING_DATASOURCE_PASSWORD: banking_password
```

## Validation

After migration, validate CRUD operations:

1. **Create User**: POST /api/v1/auth/register
2. **Read User**: GET /api/v1/users/{id}
3. **Update User**: PUT /api/v1/users/{id}
4. **Delete User**: DELETE /api/v1/users/{id}

Similar validation for accounts and transactions.
