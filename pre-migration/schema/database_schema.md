# Legacy Database Schema Documentation

## Database Information

- **Database Type:** Microsoft SQL Server
- **Connection URL:** jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass
- **Authentication:** Integrated Security (Windows Authentication)

## Tables

### 1. Account Table

Stores user authentication and profile information.

| Column Name | Data Type | Constraints | Description |
|-------------|-----------|-------------|-------------|
| Username | VARCHAR(50) | PRIMARY KEY | Unique user identifier |
| Password | VARCHAR(50) | NOT NULL | User password (stored in plaintext - SECURITY ISSUE) |
| Name | VARCHAR(50) | | Customer's full name |

**Issues Identified:**
- Password stored in plaintext (critical security vulnerability)
- No email field for password recovery
- No account status field
- No audit timestamps (created_at, updated_at)

### 2. CheckingAccount Table

Stores checking account information.

| Column Name | Data Type | Constraints | Description |
|-------------|-----------|-------------|-------------|
| CheckingAccountNumber | VARCHAR(50) | PRIMARY KEY | Unique account number |
| CustomerName | VARCHAR(50) | | Customer's name (redundant with Account.Name) |
| Balance | FLOAT | | Current account balance |
| CustomerID | VARCHAR(50) | FOREIGN KEY -> Account.Username | Links to user account |

**Issues Identified:**
- FLOAT used for currency (should be DECIMAL for precision)
- CustomerName is redundant data
- No account status field
- No audit timestamps

### 3. SavingsAccount Table

Stores savings account information.

| Column Name | Data Type | Constraints | Description |
|-------------|-----------|-------------|-------------|
| SavingsAccountNumber | VARCHAR(50) | PRIMARY KEY | Unique account number |
| CustomerName | VARCHAR(50) | | Customer's name (redundant) |
| Balance | FLOAT | | Current account balance |
| InterestRate | FLOAT | | Interest rate for the account |
| CustomerID | VARCHAR(50) | FOREIGN KEY -> Account.Username | Links to user account |

**Issues Identified:**
- Same issues as CheckingAccount
- InterestRate should be DECIMAL for precision

### 4. Transactions Table

Stores all financial transaction records.

| Column Name | Data Type | Constraints | Description |
|-------------|-----------|-------------|-------------|
| TransactionNumber | VARCHAR(50) | PRIMARY KEY | Unique transaction identifier |
| TransactionAmount | FLOAT | | Amount of the transaction |
| TransactionType | VARCHAR(50) | | Type: Deposit, Withdraw, Transfer |
| TransactionTime | VARCHAR(50) | | Time of transaction (stored as string) |
| TransactionDate | VARCHAR(50) | | Date of transaction (stored as string) |
| FromAccount | VARCHAR(50) | | Source account for transfers |
| ToAccount | VARCHAR(50) | | Destination account |
| CustomerID | VARCHAR(50) | FOREIGN KEY -> Account.Username | Links to user |

**Issues Identified:**
- FLOAT used for currency amounts
- Date/Time stored as strings instead of proper datetime types
- No transaction status field
- No proper foreign key constraints to account tables

## Entity Relationships

```
Account (1) -----> (0..1) CheckingAccount
   |
   +-------------> (0..1) SavingsAccount
   |
   +-------------> (0..*) Transactions
```

## Data Integrity Concerns

1. **No Foreign Key Enforcement:** The legacy schema relies on application-level integrity
2. **No Constraints:** Missing CHECK constraints for balance >= 0
3. **No Indexes:** Performance may degrade with large datasets
4. **String-based Dates:** Makes date range queries inefficient

## Migration Recommendations

1. Convert FLOAT to DECIMAL(15,2) for all monetary values
2. Convert VARCHAR dates to TIMESTAMP WITH TIME ZONE
3. Add proper foreign key constraints
4. Add indexes on frequently queried columns
5. Add audit columns (created_at, updated_at)
6. Add status columns for soft deletes
7. Use UUID for primary keys instead of VARCHAR
