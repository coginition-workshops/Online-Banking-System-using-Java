# Online Banking System - Functional Specification

## Document Information

| Item | Details |
|------|---------|
| Project Name | Online Banking System |
| Version | 2.0 |
| Date | January 2026 |
| Status | Draft |

---

## 1. Executive Summary

The Online Banking System is a web-based application that enables bank customers to manage their financial accounts through a secure browser interface. This document describes the functional requirements for the modernized system built with a Next.js 15 frontend and Spring Boot backend using PostgreSQL database.

---

## 2. System Overview

### 2.1 Purpose

The system provides a secure, user-friendly platform for customers to perform common banking operations including account management, fund transfers, deposits, withdrawals, and transaction history inquiries.

### 2.2 Target Users

**Primary Users:**
- Bank customers who need to manage checking and savings accounts
- New users registering for banking services

### 2.3 System Architecture

The application follows a modern three-tier architecture:

- **Presentation Layer:** Next.js 15 with React, TypeScript, and Tailwind CSS
- **Business Logic Layer:** Spring Boot 3.2 REST API with Java 17
- **Data Layer:** PostgreSQL relational database

---

## 3. Functional Requirements

### 3.1 User Authentication Module

#### 3.1.1 User Registration (FR-AUTH-001)

**Description:** New users can create an account to access the banking system.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| Full Name | String | Required, non-empty |
| Username | String | Required, 3-50 characters, unique |
| Password | String | Required, minimum 6 characters |
| Confirm Password | String | Required, must match Password |

**Process:**
1. System validates all input fields
2. System checks if username already exists
3. Password is encrypted using BCrypt
4. User record is created in the database
5. JWT token is generated and returned

**Outputs:**
- Success: JWT token, username, and user name
- Failure: Error message describing the issue

**Business Rules:**
- Username must be unique across the system
- Password and Confirm Password must match
- All fields are mandatory

---

#### 3.1.2 User Login (FR-AUTH-002)

**Description:** Registered users can authenticate to access their accounts.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| Username | String | Required |
| Password | String | Required |

**Process:**
1. System validates credentials against stored records
2. Password is verified using BCrypt comparison
3. JWT token is generated upon successful authentication

**Outputs:**
- Success: JWT token, username, and user name
- Failure: "Invalid username or password" error

**Business Rules:**
- Maximum login attempts may be implemented (future enhancement)
- JWT token expires after 24 hours

---

#### 3.1.3 User Logout (FR-AUTH-003)

**Description:** Users can securely log out of the system.

**Process:**
1. Client removes JWT token from local storage
2. User is redirected to the login page

---

### 3.2 Account Management Module

#### 3.2.1 Account Overview (FR-ACCT-001)

**Description:** Users can view a summary of all their accounts and balances.

**Inputs:**
- Authenticated user session (JWT token)

**Outputs:**
| Field | Description |
|-------|-------------|
| Customer Name | User's full name |
| Checking Account Number | Masked account number (last 4 digits visible) |
| Checking Balance | Current balance in checking account |
| Savings Account Number | Masked account number (last 4 digits visible) |
| Savings Balance | Current balance in savings account |
| Interest Rate | Annual interest rate for savings account |

**Business Rules:**
- Accounts not yet opened display as "No account opened"
- Balances are displayed with 2 decimal places
- Account numbers are partially masked for security

---

#### 3.2.2 Open New Account (FR-ACCT-002)

**Description:** Users can open new checking and/or savings accounts.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| Open Checking | Boolean | At least one account type required |
| Open Savings | Boolean | At least one account type required |
| Initial Deposit | Decimal | Required, must be greater than $0.00 |

**Process:**
1. System validates at least one account type is selected
2. System checks user doesn't already have the selected account type(s)
3. Unique account number is generated (format: CHK-XXXXXXXX or SAV-XXXXXXXX)
4. Account is created with initial deposit as balance
5. Initial deposit is recorded as a transaction

**Outputs:**
- Success: Updated account overview with new account(s)
- Failure: Error message (e.g., "Checking account already exists")

**Business Rules:**
- Each user can have only one checking account
- Each user can have only one savings account
- Savings accounts are created with a default 2.5% interest rate
- Initial deposit must be positive

---

### 3.3 Transaction Module

#### 3.3.1 Deposit Funds (FR-TXN-001)

**Description:** Users can deposit funds into their checking or savings account.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| Account Type | Enum | "CHECKING" or "SAVINGS" |
| Amount | Decimal | Required, must be greater than $0.00 |

**Process:**
1. System validates the amount is positive
2. System retrieves the specified account
3. Account balance is increased by deposit amount
4. Transaction record is created with type "DEPOSIT"

**Outputs:**
- Success: Updated account overview, success message
- Failure: Error message (e.g., "Checking account not found")

**Business Rules:**
- No maximum deposit limit (may be added as future enhancement)
- Transaction is recorded with timestamp

---

#### 3.3.2 Withdraw Funds (FR-TXN-002)

**Description:** Users can withdraw funds from their checking or savings account.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| Account Type | Enum | "CHECKING" or "SAVINGS" |
| Amount | Decimal | Required, must be greater than $0.00 |

**Process:**
1. System validates the amount is positive
2. System retrieves the specified account
3. System verifies sufficient funds are available
4. Account balance is decreased by withdrawal amount
5. Transaction record is created with type "WITHDRAW"

**Outputs:**
- Success: Updated account overview, success message
- Failure: Error message (e.g., "Insufficient funds in checking account")

**Business Rules:**
- Withdrawal amount cannot exceed current balance
- No overdraft protection (balance cannot go negative)

---

#### 3.3.3 Transfer Funds (FR-TXN-003)

**Description:** Users can transfer funds between their checking and savings accounts.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| From Account Type | Enum | "CHECKING" or "SAVINGS" |
| To Account Type | Enum | "CHECKING" or "SAVINGS" |
| Amount | Decimal | Required, must be greater than $0.00 |

**Process:**
1. System validates source and destination are different
2. System validates the amount is positive
3. System verifies sufficient funds in source account
4. Source account balance is decreased
5. Destination account balance is increased
6. Transaction record is created with type "TRANSFER"

**Outputs:**
- Success: Updated account overview, success message
- Failure: Error message (e.g., "Cannot transfer to the same account")

**Business Rules:**
- Cannot transfer to the same account
- Transfer amount cannot exceed source account balance
- Both accounts must exist

---

#### 3.3.4 View Transaction History (FR-TXN-004)

**Description:** Users can view their complete transaction history.

**Inputs:**
- Authenticated user session (JWT token)

**Outputs:**
| Field | Description |
|-------|-------------|
| Transaction Number | Unique identifier (format: TXN####) |
| Transaction Type | DEPOSIT, WITHDRAW, or TRANSFER |
| Amount | Transaction amount |
| From Account | Source account (masked, for transfers/withdrawals) |
| To Account | Destination account (masked, for transfers/deposits) |
| Date | Transaction date (YYYY-MM-DD) |
| Time | Transaction time (HH:MM:SS) |

**Business Rules:**
- Transactions are sorted by date and time (newest first)
- Account numbers are partially masked

---

#### 3.3.5 Search Transactions (FR-TXN-005)

**Description:** Users can search transactions within a specific date range.

**Inputs:**
| Field | Type | Validation |
|-------|------|------------|
| Start Date | Date | Required |
| End Date | Date | Required |

**Process:**
1. System validates both dates are provided
2. System queries transactions within the date range
3. Results are filtered by the authenticated user

**Outputs:**
- List of transactions matching the date range criteria
- Empty list if no transactions found

**Business Rules:**
- Both start and end dates are required
- Results include transactions on both boundary dates (inclusive)

---

## 4. Non-Functional Requirements

### 4.1 Security Requirements

| ID | Requirement |
|----|-------------|
| NFR-SEC-001 | All passwords must be encrypted using BCrypt |
| NFR-SEC-002 | API authentication uses JWT tokens |
| NFR-SEC-003 | JWT tokens expire after 24 hours |
| NFR-SEC-004 | CORS is configured to allow only trusted origins |
| NFR-SEC-005 | Account numbers are masked in UI (only last 4 digits shown) |

### 4.2 Performance Requirements

| ID | Requirement |
|----|-------------|
| NFR-PERF-001 | API response time should be under 500ms for standard operations |
| NFR-PERF-002 | System should support concurrent users |

### 4.3 Usability Requirements

| ID | Requirement |
|----|-------------|
| NFR-USE-001 | Responsive design supporting desktop and mobile browsers |
| NFR-USE-002 | Clear error messages for validation failures |
| NFR-USE-003 | Loading indicators for async operations |
| NFR-USE-004 | Intuitive navigation with tabbed dashboard interface |

---

## 5. Data Model

### 5.1 Entity Relationship Diagram

```
+----------------+       +--------------------+
|     User       |       |  CheckingAccount   |
+----------------+       +--------------------+
| id (PK)        |<----->| id (PK)            |
| username       |   1:1 | account_number     |
| password       |       | customer_name      |
| name           |       | balance            |
| created_at     |       | user_id (FK)       |
| updated_at     |       | created_at         |
+----------------+       | updated_at         |
        |                +--------------------+
        |
        |                +--------------------+
        |                |  SavingsAccount    |
        |                +--------------------+
        +--------------->| id (PK)            |
        |            1:1 | account_number     |
        |                | customer_name      |
        |                | balance            |
        |                | interest_rate      |
        |                | user_id (FK)       |
        |                | created_at         |
        |                | updated_at         |
        |                +--------------------+
        |
        |                +--------------------+
        |                |   Transaction      |
        |                +--------------------+
        +--------------->| id (PK)            |
                     1:N | transaction_number |
                         | transaction_type   |
                         | transaction_amount |
                         | transaction_time   |
                         | transaction_date   |
                         | from_account       |
                         | to_account         |
                         | user_id (FK)       |
                         +--------------------+
```

### 5.2 Table Specifications

#### Users Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| username | VARCHAR(50) | UNIQUE, NOT NULL |
| password | VARCHAR(255) | NOT NULL |
| name | VARCHAR(100) | NOT NULL |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

#### Checking Accounts Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| account_number | VARCHAR(50) | UNIQUE, NOT NULL |
| customer_name | VARCHAR(100) | NOT NULL |
| balance | DECIMAL(19,2) | NOT NULL, DEFAULT 0 |
| user_id | BIGINT | FOREIGN KEY (users.id), NOT NULL |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

#### Savings Accounts Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| account_number | VARCHAR(50) | UNIQUE, NOT NULL |
| customer_name | VARCHAR(100) | NOT NULL |
| balance | DECIMAL(19,2) | NOT NULL, DEFAULT 0 |
| interest_rate | DECIMAL(5,2) | DEFAULT 2.5 |
| user_id | BIGINT | FOREIGN KEY (users.id), NOT NULL |
| created_at | TIMESTAMP | |
| updated_at | TIMESTAMP | |

#### Transactions Table
| Column | Type | Constraints |
|--------|------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT |
| transaction_number | VARCHAR(50) | UNIQUE, NOT NULL |
| transaction_type | VARCHAR(20) | NOT NULL |
| transaction_amount | DECIMAL(19,2) | NOT NULL |
| transaction_time | TIME | |
| transaction_date | DATE | |
| from_account | VARCHAR(50) | |
| to_account | VARCHAR(50) | |
| user_id | BIGINT | FOREIGN KEY (users.id), NOT NULL |

---

## 6. API Specification

### 6.1 Authentication Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/signup | Register new user |
| POST | /api/auth/signin | Authenticate user |

### 6.2 Account Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/accounts/overview | Get account overview |
| POST | /api/accounts/open | Open new account(s) |
| POST | /api/accounts/deposit | Deposit funds |
| POST | /api/accounts/withdraw | Withdraw funds |
| POST | /api/accounts/transfer | Transfer funds |

### 6.3 Transaction Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/transactions | Get all transactions |
| POST | /api/transactions/search | Search transactions by date range |

### 6.4 Health Endpoint

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/health | System health check |

---

## 7. User Interface Specification

### 7.1 Page Structure

```
Home Page (/)
├── Login Page (/login)
├── Signup Page (/signup)
└── Dashboard (/dashboard) [Protected]
    ├── Account Overview (/dashboard)
    ├── Open Account (/dashboard/open-account)
    ├── Deposit (/dashboard/deposit)
    ├── Withdraw (/dashboard/withdraw)
    ├── Transfer (/dashboard/transfer)
    └── Transactions (/dashboard/transactions)
```

### 7.2 Navigation Flow

1. **Unauthenticated Users:**
   - Can access: Home, Login, Signup pages
   - Redirected to Login when accessing protected routes

2. **Authenticated Users:**
   - Can access: All pages
   - Dashboard displays tabbed navigation for banking operations
   - Logout returns to Home page

### 7.3 UI Components

| Component | Description |
|-----------|-------------|
| Navbar | Top navigation with logo, user name, and logout button |
| DashboardTabs | Horizontal tab navigation for dashboard sections |
| AccountCard | Displays account summary (number, balance, interest rate) |
| TransactionTable | Sortable table displaying transaction history |
| Forms | Input forms with validation and error display |

---

## 8. Error Handling

### 8.1 Error Response Format

```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

### 8.2 Common Error Messages

| Scenario | Error Message |
|----------|---------------|
| Invalid credentials | "Invalid username or password" |
| Username taken | "Username already exists" |
| Password mismatch | "Passwords do not match" |
| Insufficient funds | "Insufficient funds in [account type] account" |
| Account not found | "[Account type] account not found" |
| Same account transfer | "Cannot transfer to the same account" |
| Account exists | "[Account type] account already exists" |

---

## 9. Future Enhancements

The following features are identified for potential future development:

1. **Interest Calculation:** Automatic interest calculation for savings accounts
2. **Account Statements:** Generate and download PDF statements
3. **Bill Payments:** Pay bills to registered payees
4. **External Transfers:** Transfer to accounts at other banks
5. **Multi-factor Authentication:** SMS or email verification
6. **Account Alerts:** Email/SMS notifications for transactions
7. **Mobile Application:** Native iOS and Android apps
8. **Admin Portal:** Bank staff management interface

---

## 10. Glossary

| Term | Definition |
|------|------------|
| JWT | JSON Web Token - used for secure authentication |
| BCrypt | Password hashing algorithm |
| CORS | Cross-Origin Resource Sharing |
| REST | Representational State Transfer - API architecture style |
| JPA | Java Persistence API - database ORM |

---

## 11. Revision History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2018 | Kavita Mishra | Original JSP/Servlet implementation |
| 2.0 | 2026 | Devin AI | Modernized with Next.js and Spring Boot |
