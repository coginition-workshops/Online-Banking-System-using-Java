# Online Banking System Migration Plan

## Executive Summary

This document outlines a comprehensive migration strategy for modernizing the legacy Online Banking System from its current Java Servlet/JSP architecture to a modern, cloud-ready microservices platform. The migration will transform the application into a scalable, secure, and maintainable system using Spring Boot microservices, PostgreSQL, and Next.js 15 with React.

**Estimated Timeline:** 16-20 weeks  
**Risk Level:** Medium-High (due to financial data sensitivity)

---

## 1. Current State Assessment

### 1.1 Technology Stack (Legacy)

| Component | Current Technology | Version/Era |
|-----------|-------------------|-------------|
| Backend | Java Servlets/JSP | Java 8 (2012-2018) |
| Database | Microsoft SQL Server | Local instance (127.0.0.1:1433) |
| Frontend | HTML Framesets + JSP | Pre-HTML5 |
| Authentication | Custom (plaintext passwords) | No session management |
| Build System | None | Manual compilation |
| Testing | None | No automated tests |

### 1.2 Application Components

**Java Classes (Business Logic):**
- `Account.java` - User authentication and registration
- `CheckingAccount.java` - Checking account operations (open, deposit, withdraw, balance)
- `SavingAccount.java` - Savings account operations (open, deposit, withdraw, balance)
- `Transaction.java` - Transaction recording and search
- `DBConnection.java` - Database connection utility
- `LoginServlet.java` - Authentication servlet
- `SignUpServlet.java` - User registration servlet
- `EnquireTransaction.java` - Transaction inquiry

**JSP/HTML Pages (Presentation):**
- `index.html` - Frameset container
- `login.html` - Login form
- `afterlogin.jsp` - Post-authentication navigation
- `AccountOverview.jsp` - Account balances display
- `Deposit.jsp`, `Withdraw.jsp`, `Transfer.jsp` - Transaction forms
- `OpenBankAccount.jsp` - Account creation
- `SignUp.html/jsp` - User registration

### 1.3 Critical Issues Identified

**Security Vulnerabilities:**
1. SQL Injection - All SQL queries use string concatenation
2. Plaintext password storage - No hashing or encryption
3. No session management - User context passed via URL parameters
4. Hardcoded database credentials in source code
5. No input validation or sanitization
6. No HTTPS enforcement

**Architecture Problems:**
1. Monolithic design with tight coupling
2. Business logic mixed with data access layer
3. Connection-per-operation pattern (no pooling)
4. No transaction management (ACID violations possible)
5. Deprecated HTML frameset architecture
6. No separation of concerns

**Code Quality Issues:**
1. No build system (Maven/Gradle)
2. No dependency management
3. No unit or integration tests
4. No CI/CD pipeline
5. Inconsistent coding standards
6. No logging framework
7. Poor error handling

### 1.4 Database Schema (Current - SQL Server)

```sql
-- Account Table (Users)
Account(
    Username VARCHAR(50) PRIMARY KEY,
    Password VARCHAR(50),
    Name VARCHAR(50)
)

-- CheckingAccount Table
CheckingAccount(
    CheckingAccountNumber VARCHAR(50) PRIMARY KEY,
    CustomerName VARCHAR(50),
    Balance FLOAT,
    CustomerID VARCHAR(50) -- FK to Account.Username
)

-- SavingsAccount Table
SavingsAccount(
    SavingsAccountNumber VARCHAR(50) PRIMARY KEY,
    CustomerName VARCHAR(50),
    Balance FLOAT,
    InterestRate FLOAT,
    CustomerID VARCHAR(50) -- FK to Account.Username
)

-- Transactions Table
Transactions(
    TransactionNumber VARCHAR(50) PRIMARY KEY,
    TransactionAmount FLOAT,
    TransactionType VARCHAR(50),
    TransactionTime VARCHAR(50),
    TransactionDate VARCHAR(50),
    FromAccount VARCHAR(50),
    ToAccount VARCHAR(50),
    CustomerID VARCHAR(50) -- FK to Account.Username
)
```

---

## 2. Target Architecture

### 2.1 Technology Stack (Modern)

| Component | Target Technology | Rationale |
|-----------|------------------|-----------|
| Backend | Java 21 + Spring Boot 3.x | Enterprise-grade, microservices support |
| Database | PostgreSQL 16 | ACID compliance, robust transactions, excellent for financial data |
| ORM | Spring Data JPA + Hibernate | Type-safe queries, connection pooling |
| Frontend | Next.js 15 + React 19 + TypeScript | Modern SPA, SSR support |
| Authentication | Google OAuth 2.0 + JWT | Industry-standard security |
| API | REST + OpenAPI 3.0 | Standardized, documented APIs |
| Build | Gradle 8.x | Modern build automation |
| Testing | JUnit 5, Jest, Cypress | Comprehensive test coverage |
| CI/CD | GitHub Actions | Automated pipelines |
| Containerization | Docker + Kubernetes | Cloud-native deployment |

### 2.2 Why PostgreSQL?

PostgreSQL is the ideal choice for a banking application due to:

1. **ACID Compliance** - Full transaction support ensures data integrity for financial operations
2. **Strong Data Types** - Native support for DECIMAL/NUMERIC for precise monetary calculations
3. **Referential Integrity** - Robust foreign key constraints prevent orphaned records
4. **Concurrent Access** - MVCC (Multi-Version Concurrency Control) handles high transaction volumes
5. **Audit Capabilities** - Built-in support for triggers and audit logging
6. **Enterprise Features** - Row-level security, partitioning, and replication
7. **Open Source** - No licensing costs with enterprise-grade reliability
8. **Spring Boot Integration** - Excellent support via Spring Data JPA and HikariCP

### 2.3 Microservices Architecture

```
                                    [API Gateway]
                                         |
                    +--------------------+--------------------+
                    |                    |                    |
            [Auth Service]      [Account Service]    [Transaction Service]
                    |                    |                    |
                    +--------------------+--------------------+
                                         |
                                   [PostgreSQL]
                                  (Primary + Replica)
```

**Microservices:**

1. **Auth Service** - User authentication, Google OAuth, JWT management
2. **Account Service** - Account management (checking, savings, user profiles)
3. **Transaction Service** - Deposits, withdrawals, transfers, transaction history
4. **Admin Service** - Configuration management, system settings
5. **Notification Service** - Email/SMS notifications (future enhancement)

### 2.4 Frontend Architecture

```
Next.js 15 Application
├── app/                    # App Router (Next.js 15)
│   ├── (auth)/            # Authentication routes
│   │   ├── login/
│   │   └── signup/
│   ├── (dashboard)/       # Protected routes
│   │   ├── overview/
│   │   ├── accounts/
│   │   ├── transactions/
│   │   └── transfer/
│   └── admin/             # Admin module
├── components/            # Reusable React components
├── lib/                   # Utilities and API clients
└── types/                 # TypeScript definitions
```

---

## 3. Migration Phases

### Phase 1: Foundation and Infrastructure (Weeks 1-2)

**Objectives:**
- Set up development environment
- Establish CI/CD pipeline
- Create project scaffolding

**Tasks:**

1.1 **Development Environment Setup**
- Install Java 21 JDK
- Install Node.js 20 LTS
- Install PostgreSQL 16
- Configure IDE (IntelliJ IDEA / VS Code)
- Set up Docker Desktop

1.2 **Repository Structure**
```
online-banking-system/
├── backend/
│   ├── auth-service/
│   ├── account-service/
│   ├── transaction-service/
│   └── admin-service/
├── frontend/
│   └── web-app/
├── infrastructure/
│   ├── docker/
│   ├── kubernetes/
│   └── database/
│       └── migrations/
└── docs/
```

1.3 **CI/CD Pipeline Setup**
- GitHub Actions workflows for:
  - Code linting (Checkstyle, ESLint, Prettier)
  - Unit tests
  - Integration tests
  - Build and package
  - Docker image creation
  - Deployment automation

1.4 **Linting Configuration**
- Backend: Checkstyle, SpotBugs, Error Prone
- Frontend: ESLint, Prettier, TypeScript strict mode
- Pre-commit hooks with Husky
- Automated lint error tracking and reporting

**Deliverables:**
- Configured development environment
- CI/CD pipeline operational
- Project scaffolding complete
- Linting rules established

---

### Phase 2: Backend Microservices Development (Weeks 3-8)

**Objectives:**
- Develop Spring Boot microservices
- Implement REST APIs
- Set up PostgreSQL database schema

#### 2.1 Auth Service (Week 3-4)

**Features:**
- Google OAuth 2.0 integration
- JWT token generation and validation
- User registration and profile management
- Password hashing (BCrypt)
- Session management with Redis

**API Endpoints:**
```
POST   /api/v1/auth/google          # Google OAuth callback
POST   /api/v1/auth/register        # User registration
POST   /api/v1/auth/login           # Email/password login
POST   /api/v1/auth/refresh         # Refresh JWT token
POST   /api/v1/auth/logout          # Invalidate session
GET    /api/v1/auth/profile         # Get user profile
PUT    /api/v1/auth/profile         # Update user profile
PUT    /api/v1/auth/password        # Change password
```

**PostgreSQL Schema (Users Table):**
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255),
    name VARCHAR(100) NOT NULL,
    google_id VARCHAR(255) UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_google_id ON users(google_id) WHERE google_id IS NOT NULL;
```

**JPA Entity:**
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "password_hash")
    private String passwordHash;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "google_id", unique = true)
    private String googleId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;
    
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
    
    @Column(name = "last_login_at")
    private Instant lastLoginAt;
}
```

#### 2.2 Account Service (Week 4-5)

**Features:**
- Checking account management
- Savings account management
- Balance inquiries
- Interest calculation for savings
- Account statements

**API Endpoints:**
```
POST   /api/v1/accounts/checking           # Open checking account
POST   /api/v1/accounts/savings            # Open savings account
GET    /api/v1/accounts                    # List all accounts
GET    /api/v1/accounts/{id}               # Get account details
GET    /api/v1/accounts/{id}/balance       # Get account balance
GET    /api/v1/accounts/{id}/statement     # Get account statement
PUT    /api/v1/accounts/{id}               # Update account
DELETE /api/v1/accounts/{id}               # Close account
```

**PostgreSQL Schema (Accounts Table):**
```sql
CREATE TABLE accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) UNIQUE NOT NULL,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    customer_name VARCHAR(100) NOT NULL,
    balance DECIMAL(19, 4) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
    interest_rate DECIMAL(5, 4) DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CLOSED', 'FROZEN')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_accounts_user_id ON accounts(user_id);
CREATE INDEX idx_accounts_account_number ON accounts(account_number);
CREATE INDEX idx_accounts_type_status ON accounts(account_type, status);
```

**JPA Entity:**
```java
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "account_number", unique = true, nullable = false, length = 20)
    private String accountNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private AccountType accountType;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "customer_name", nullable = false)
    private String customerName;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Column(name = "interest_rate", precision = 5, scale = 4)
    private BigDecimal interestRate = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
```

#### 2.3 Transaction Service (Week 5-7)

**Features:**
- Deposit processing
- Withdrawal processing
- Fund transfers (internal)
- Transaction history
- Transaction search by date range

**API Endpoints:**
```
POST   /api/v1/transactions/deposit        # Make deposit
POST   /api/v1/transactions/withdraw       # Make withdrawal
POST   /api/v1/transactions/transfer       # Transfer funds
GET    /api/v1/transactions                # List transactions
GET    /api/v1/transactions/{id}           # Get transaction details
GET    /api/v1/transactions/search         # Search by date range
GET    /api/v1/transactions/account/{id}   # Transactions by account
```

**PostgreSQL Schema (Transactions Table):**
```sql
CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_number VARCHAR(50) UNIQUE NOT NULL,
    transaction_type VARCHAR(20) NOT NULL CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    amount DECIMAL(19, 4) NOT NULL CHECK (amount > 0),
    from_account_id UUID REFERENCES accounts(id) ON DELETE RESTRICT,
    to_account_id UUID REFERENCES accounts(id) ON DELETE RESTRICT,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    description VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT chk_transfer_accounts CHECK (
        (transaction_type = 'TRANSFER' AND from_account_id IS NOT NULL AND to_account_id IS NOT NULL) OR
        (transaction_type = 'DEPOSIT' AND to_account_id IS NOT NULL) OR
        (transaction_type = 'WITHDRAWAL' AND from_account_id IS NOT NULL)
    )
);

CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_from_account ON transactions(from_account_id) WHERE from_account_id IS NOT NULL;
CREATE INDEX idx_transactions_to_account ON transactions(to_account_id) WHERE to_account_id IS NOT NULL;
CREATE INDEX idx_transactions_created_at ON transactions(created_at DESC);
CREATE INDEX idx_transactions_type_status ON transactions(transaction_type, status);
```

**JPA Entity:**
```java
@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "transaction_number", unique = true, nullable = false)
    private String transactionNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(length = 500)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.PENDING;
    
    @CreationTimestamp
    @Column(name = "created_at")
    private Instant createdAt;
    
    @Column(name = "completed_at")
    private Instant completedAt;
}
```

**Transaction Service with ACID Guarantees:**
```java
@Service
@Transactional
public class TransactionService {
    
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Transaction transfer(UUID fromAccountId, UUID toAccountId, BigDecimal amount) {
        // Lock accounts in consistent order to prevent deadlocks
        Account fromAccount = accountRepository.findByIdWithLock(
            fromAccountId.compareTo(toAccountId) < 0 ? fromAccountId : toAccountId);
        Account toAccount = accountRepository.findByIdWithLock(
            fromAccountId.compareTo(toAccountId) < 0 ? toAccountId : fromAccountId);
        
        // Validate sufficient balance
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient balance");
        }
        
        // Perform transfer atomically
        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));
        
        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setAmount(amount);
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCompletedAt(Instant.now());
        
        return transactionRepository.save(transaction);
    }
}
```

#### 2.4 Admin Service (Week 7-8)

**Features:**
- System configuration management
- User management (admin functions)
- UI content management (labels, static content)
- Audit logging
- System health monitoring

**API Endpoints:**
```
GET    /api/v1/admin/config                # Get all configurations
PUT    /api/v1/admin/config/{key}          # Update configuration
GET    /api/v1/admin/users                 # List all users
PUT    /api/v1/admin/users/{id}/status     # Enable/disable user
GET    /api/v1/admin/ui-content            # Get UI content
PUT    /api/v1/admin/ui-content/{key}      # Update UI content
GET    /api/v1/admin/audit-logs            # Get audit logs
GET    /api/v1/admin/health                # System health check
```

**PostgreSQL Schema (Configurations & Audit Tables):**
```sql
-- System Configurations
CREATE TABLE configurations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    key VARCHAR(100) UNIQUE NOT NULL,
    value JSONB NOT NULL,
    category VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    is_editable BOOLEAN NOT NULL DEFAULT TRUE,
    updated_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_configurations_key ON configurations(key);
CREATE INDEX idx_configurations_category ON configurations(category);

-- UI Content for Editable Labels
CREATE TABLE ui_content (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content_key VARCHAR(100) UNIQUE NOT NULL,
    content_value TEXT NOT NULL,
    page VARCHAR(100),
    component VARCHAR(100),
    updated_by UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ui_content_key ON ui_content(content_key);
CREATE INDEX idx_ui_content_page ON ui_content(page);

-- Audit Logs
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID,
    old_value JSONB,
    new_value JSONB,
    ip_address INET,
    user_agent VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);
```

**Deliverables:**
- Four operational microservices
- REST APIs with OpenAPI documentation
- PostgreSQL database schema with migrations
- Unit tests with 80%+ coverage
- Integration tests

---

### Phase 3: Data Migration (Weeks 8-10)

**Objectives:**
- Migrate data from SQL Server to PostgreSQL
- Ensure data integrity
- Implement rollback capability

#### 3.1 Data Migration Strategy

**Approach:** Parallel Run with Incremental Migration

```
Phase 3.1: Schema Mapping
├── Map SQL Server tables to PostgreSQL tables
├── Define data transformation rules
└── Create Flyway migration scripts

Phase 3.2: Initial Data Load
├── Export data from SQL Server
├── Transform data format
├── Load into PostgreSQL
└── Validate data integrity

Phase 3.3: Incremental Sync
├── Set up change data capture
├── Sync new transactions
└── Monitor for discrepancies

Phase 3.4: Cutover
├── Final sync
├── Switch application to PostgreSQL
└── Decommission SQL Server connection
```

#### 3.2 Data Transformation Rules

| SQL Server | PostgreSQL | Transformation |
|------------|------------|----------------|
| Account.Username | users.email | Direct mapping |
| Account.Password | users.password_hash | Hash with BCrypt |
| Account.Name | users.name | Direct mapping |
| CheckingAccount | accounts (type: CHECKING) | Merge with type field |
| SavingsAccount | accounts (type: SAVINGS) | Merge with type field |
| Transactions | transactions | Date format conversion, UUID generation |
| FLOAT | DECIMAL(19,4) | Precision improvement for monetary values |
| VARCHAR dates | TIMESTAMP WITH TIME ZONE | Proper date/time handling |

#### 3.3 Flyway Migration Scripts

**V1__Create_users_table.sql:**
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255),
    name VARCHAR(100) NOT NULL,
    google_id VARCHAR(255) UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP WITH TIME ZONE
);
```

**V2__Create_accounts_table.sql:**
```sql
CREATE TABLE accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(20) UNIQUE NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    user_id UUID NOT NULL REFERENCES users(id),
    customer_name VARCHAR(100) NOT NULL,
    balance DECIMAL(19, 4) NOT NULL DEFAULT 0.00,
    interest_rate DECIMAL(5, 4) DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
```

#### 3.4 Migration Script (Java)

```java
@Component
public class DataMigrationService {
    
    private final JdbcTemplate sqlServerJdbc;
    private final JdbcTemplate postgresJdbc;
    private final PasswordEncoder passwordEncoder;
    
    @Transactional
    public void migrateUsers() {
        // 1. Read from SQL Server
        List<Map<String, Object>> legacyUsers = sqlServerJdbc.queryForList(
            "SELECT Username, Password, Name FROM Account"
        );
        
        // 2. Transform and insert into PostgreSQL
        for (Map<String, Object> user : legacyUsers) {
            String email = (String) user.get("Username");
            String hashedPassword = passwordEncoder.encode((String) user.get("Password"));
            String name = (String) user.get("Name");
            
            postgresJdbc.update(
                "INSERT INTO users (email, password_hash, name) VALUES (?, ?, ?)",
                email, hashedPassword, name
            );
        }
        
        log.info("Migrated {} users", legacyUsers.size());
    }
    
    @Transactional
    public void migrateAccounts() {
        // Migrate Checking Accounts
        List<Map<String, Object>> checkingAccounts = sqlServerJdbc.queryForList(
            "SELECT CheckingAccountNumber, CustomerName, Balance, CustomerID FROM CheckingAccount"
        );
        
        for (Map<String, Object> account : checkingAccounts) {
            UUID userId = getUserIdByEmail((String) account.get("CustomerID"));
            postgresJdbc.update(
                "INSERT INTO accounts (account_number, account_type, user_id, customer_name, balance) " +
                "VALUES (?, 'CHECKING', ?, ?, ?)",
                account.get("CheckingAccountNumber"),
                userId,
                account.get("CustomerName"),
                new BigDecimal(account.get("Balance").toString())
            );
        }
        
        // Migrate Savings Accounts (similar pattern)
        // ...
    }
    
    @Transactional
    public void migrateTransactions() {
        List<Map<String, Object>> transactions = sqlServerJdbc.queryForList(
            "SELECT * FROM Transactions"
        );
        
        for (Map<String, Object> txn : transactions) {
            // Convert date strings to timestamps
            String dateStr = (String) txn.get("TransactionDate");
            String timeStr = (String) txn.get("TransactionTime");
            Instant createdAt = parseDateTime(dateStr, timeStr);
            
            // Map account IDs
            UUID fromAccountId = getAccountIdByNumber((String) txn.get("FromAccount"));
            UUID toAccountId = getAccountIdByNumber((String) txn.get("ToAccount"));
            
            postgresJdbc.update(
                "INSERT INTO transactions (transaction_number, transaction_type, amount, " +
                "from_account_id, to_account_id, user_id, status, created_at, completed_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'COMPLETED', ?, ?)",
                txn.get("TransactionNumber"),
                txn.get("TransactionType"),
                new BigDecimal(txn.get("TransactionAmount").toString()),
                fromAccountId,
                toAccountId,
                getUserIdByEmail((String) txn.get("CustomerID")),
                createdAt,
                createdAt
            );
        }
    }
}
```

**Deliverables:**
- Flyway migration scripts
- Data migration service
- Data validation reports
- Rollback procedures documented
- Zero data loss verification

---

### Phase 4: Frontend Development (Weeks 9-14)

**Objectives:**
- Build Next.js 15 application
- Implement responsive UI
- Create admin module
- Enable content editing

#### 4.1 Project Setup (Week 9)

```bash
npx create-next-app@latest web-app --typescript --tailwind --eslint --app
cd web-app
npm install @tanstack/react-query axios zustand
npm install @auth/nextjs next-auth
npm install lucide-react @radix-ui/react-*
npm install @prisma/client prisma  # For type-safe DB access if needed
```

#### 4.2 Core Pages (Weeks 10-12)

**Authentication Pages:**
- `/login` - Google OAuth + email/password login
- `/signup` - User registration
- `/forgot-password` - Password recovery

**Dashboard Pages:**
- `/dashboard` - Account overview with balances
- `/accounts` - List of all accounts
- `/accounts/[id]` - Account details and statement
- `/transactions` - Transaction history
- `/transactions/new` - New transaction (deposit/withdraw/transfer)
- `/transfer` - Fund transfer form
- `/profile` - User profile management

**Admin Pages:**
- `/admin` - Admin dashboard
- `/admin/users` - User management
- `/admin/config` - System configuration
- `/admin/content` - UI content editor

#### 4.3 Editable UI Components (Week 13)

**Implementation:**
```typescript
// components/EditableText.tsx
interface EditableTextProps {
  contentKey: string;
  defaultValue: string;
  isAdmin: boolean;
}

export function EditableText({ contentKey, defaultValue, isAdmin }: EditableTextProps) {
  const [isEditing, setIsEditing] = useState(false);
  const [value, setValue] = useState(defaultValue);
  
  const handleSave = async () => {
    await updateUIContent(contentKey, value);
    setIsEditing(false);
  };
  
  if (isAdmin && isEditing) {
    return (
      <div className="flex gap-2">
        <input value={value} onChange={(e) => setValue(e.target.value)} />
        <button onClick={handleSave}>Save</button>
        <button onClick={() => setIsEditing(false)}>Cancel</button>
      </div>
    );
  }
  
  return (
    <span onClick={() => isAdmin && setIsEditing(true)}>
      {value}
      {isAdmin && <EditIcon className="ml-2 h-4 w-4" />}
    </span>
  );
}
```

#### 4.4 State Management

**Zustand Store:**
```typescript
// stores/authStore.ts
interface AuthState {
  user: User | null;
  isAuthenticated: boolean;
  login: (credentials: LoginCredentials) => Promise<void>;
  logout: () => void;
  googleLogin: () => Promise<void>;
}

// stores/accountStore.ts
interface AccountState {
  accounts: Account[];
  selectedAccount: Account | null;
  fetchAccounts: () => Promise<void>;
  selectAccount: (id: string) => void;
}
```

**Deliverables:**
- Fully functional Next.js application
- Responsive design (mobile-first)
- Admin module with content editing
- Component library documentation

---

### Phase 5: Security Implementation (Weeks 13-15)

**Objectives:**
- Implement comprehensive security measures
- Pass security audit
- Achieve compliance requirements

#### 5.1 Authentication Security

- Google OAuth 2.0 with PKCE
- JWT tokens with short expiry (15 minutes)
- Refresh tokens with rotation
- Secure HTTP-only cookies
- CSRF protection

#### 5.2 API Security

- Rate limiting (100 requests/minute per user)
- Input validation with Bean Validation
- Output encoding
- SQL injection prevention (parameterized queries via JPA)
- XSS protection headers

#### 5.3 Data Security

- Encryption at rest (PostgreSQL TDE or pgcrypto)
- Encryption in transit (TLS 1.3)
- Password hashing (BCrypt, cost factor 12)
- PII data masking in logs
- Audit logging for sensitive operations

#### 5.4 PostgreSQL Security

```sql
-- Row Level Security for multi-tenant isolation
ALTER TABLE accounts ENABLE ROW LEVEL SECURITY;

CREATE POLICY account_isolation ON accounts
    USING (user_id = current_setting('app.current_user_id')::UUID);

-- Encrypted columns for sensitive data
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Audit trigger
CREATE OR REPLACE FUNCTION audit_trigger_func()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO audit_logs (user_id, action, entity_type, entity_id, old_value, new_value)
    VALUES (
        current_setting('app.current_user_id', true)::UUID,
        TG_OP,
        TG_TABLE_NAME,
        COALESCE(NEW.id, OLD.id),
        row_to_json(OLD),
        row_to_json(NEW)
    );
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER accounts_audit
    AFTER INSERT OR UPDATE OR DELETE ON accounts
    FOR EACH ROW EXECUTE FUNCTION audit_trigger_func();
```

#### 5.5 Infrastructure Security

- HTTPS enforcement
- Security headers (HSTS, CSP, X-Frame-Options)
- Secrets management (HashiCorp Vault or AWS Secrets Manager)
- Network segmentation
- WAF configuration

**Deliverables:**
- Security implementation complete
- Penetration test report
- Compliance checklist verified

---

### Phase 6: Testing and Quality Assurance (Weeks 14-16)

**Objectives:**
- Achieve comprehensive test coverage
- Performance testing
- User acceptance testing

#### 6.1 Testing Strategy

| Test Type | Tool | Coverage Target |
|-----------|------|-----------------|
| Unit Tests (Backend) | JUnit 5, Mockito | 80% |
| Unit Tests (Frontend) | Jest, React Testing Library | 80% |
| Integration Tests | Spring Boot Test, Testcontainers | 70% |
| E2E Tests | Cypress | Critical paths |
| Performance Tests | JMeter, k6 | Load scenarios |
| Security Tests | OWASP ZAP | OWASP Top 10 |

#### 6.2 Linting and Code Quality

**Backend Linting (Gradle):**
```groovy
plugins {
    id 'checkstyle'
    id 'com.github.spotbugs' version '6.0.0'
    id 'net.ltgt.errorprone' version '3.1.0'
}

checkstyle {
    toolVersion = '10.12.0'
    configFile = file("${rootDir}/config/checkstyle/checkstyle.xml")
}

spotbugs {
    toolVersion = '4.8.0'
    effort = 'max'
    reportLevel = 'medium'
}
```

**Frontend Linting (ESLint):**
```json
{
  "extends": [
    "next/core-web-vitals",
    "plugin:@typescript-eslint/recommended",
    "prettier"
  ],
  "rules": {
    "@typescript-eslint/no-explicit-any": "error",
    "@typescript-eslint/explicit-function-return-type": "warn"
  }
}
```

**Common Lint Issues Tracking:**
```markdown
## Historical Lint Issues Log

| Date | Issue | File | Resolution |
|------|-------|------|------------|
| YYYY-MM-DD | Unused import | Example.java | Removed import |
| YYYY-MM-DD | Missing null check | Service.java | Added Optional |
```

#### 6.3 Performance Benchmarks

| Metric | Target | Current |
|--------|--------|---------|
| API Response Time (p95) | < 200ms | TBD |
| Page Load Time | < 2s | TBD |
| Concurrent Users | 1000 | TBD |
| Database Query Time | < 50ms | TBD |

**Deliverables:**
- Test reports
- Code coverage reports
- Performance test results
- Lint error history log

---

### Phase 7: Deployment and Go-Live (Weeks 16-18)

**Objectives:**
- Deploy to production
- Execute cutover plan
- Monitor system health

#### 7.1 Deployment Architecture

```
                    [Load Balancer]
                          |
            +-------------+-------------+
            |             |             |
      [Web Server 1] [Web Server 2] [Web Server 3]
            |             |             |
            +-------------+-------------+
                          |
                    [API Gateway]
                          |
            +-------------+-------------+
            |             |             |
      [Auth Service] [Account Svc] [Transaction Svc]
            |             |             |
            +-------------+-------------+
                          |
                  [PostgreSQL Cluster]
                  (Primary + Replicas)
```

#### 7.2 PostgreSQL High Availability Setup

```yaml
# docker-compose.yml for PostgreSQL cluster
services:
  postgres-primary:
    image: postgres:16
    environment:
      POSTGRES_DB: banking
      POSTGRES_USER: banking_app
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_primary_data:/var/lib/postgresql/data
    command: |
      postgres
      -c wal_level=replica
      -c max_wal_senders=3
      -c max_replication_slots=3
      -c hot_standby=on

  postgres-replica:
    image: postgres:16
    environment:
      POSTGRES_PRIMARY_HOST: postgres-primary
      POSTGRES_REPLICATION_USER: replicator
      POSTGRES_REPLICATION_PASSWORD: ${REPL_PASSWORD}
    depends_on:
      - postgres-primary
```

#### 7.3 Deployment Checklist

- [ ] Infrastructure provisioned
- [ ] SSL certificates installed
- [ ] PostgreSQL cluster configured with replication
- [ ] Connection pooling configured (HikariCP)
- [ ] Secrets configured
- [ ] Monitoring enabled (Prometheus + Grafana)
- [ ] Alerting configured
- [ ] Backup procedures tested (pg_dump, WAL archiving)
- [ ] Rollback procedures documented
- [ ] Load testing completed
- [ ] Security scan passed
- [ ] UAT sign-off obtained

#### 7.4 Cutover Plan

**T-7 Days:**
- Final code freeze
- Complete regression testing
- Prepare rollback scripts

**T-1 Day:**
- Final data sync
- Verify backup procedures
- Team standby assignments

**T-0 (Cutover):**
1. Enable maintenance mode on legacy system
2. Final data migration sync
3. Verify data integrity with checksums
4. Switch DNS to new system
5. Monitor for 4 hours
6. Declare go-live success or rollback

**Post Go-Live:**
- 24/7 monitoring for first week
- Daily health checks
- User feedback collection
- Performance optimization

**Deliverables:**
- Production deployment complete
- Monitoring dashboards
- Runbook documentation
- Post-implementation review

---

### Phase 8: Post-Migration Support (Weeks 18-20)

**Objectives:**
- Stabilize production
- Knowledge transfer
- Decommission legacy system

#### 8.1 Hypercare Period

- 24/7 support for first 2 weeks
- Daily standup meetings
- Rapid bug fixes
- Performance tuning

#### 8.2 Documentation

- System architecture documentation
- API documentation (OpenAPI/Swagger)
- Runbook for operations
- Troubleshooting guide
- User manual

#### 8.3 Legacy Decommissioning

- Archive legacy code
- Export final data backup
- Decommission SQL Server
- Remove legacy infrastructure
- Update DNS records

---

## 4. Risk Assessment and Mitigation

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Data loss during migration | High | Low | Multiple backups, validation scripts, PostgreSQL WAL |
| Security vulnerabilities | High | Medium | Security testing, code review |
| Performance degradation | Medium | Medium | Load testing, query optimization, connection pooling |
| User adoption issues | Medium | Low | Training, gradual rollout |
| Integration failures | Medium | Medium | Comprehensive testing |
| Timeline delays | Medium | Medium | Buffer time, agile approach |
| Database deadlocks | Medium | Low | Proper transaction isolation, lock ordering |

---

## 5. Resource Requirements

### 5.1 Team Composition

| Role | Count | Responsibilities |
|------|-------|------------------|
| Tech Lead | 1 | Architecture, code review |
| Backend Developer | 2 | Spring Boot microservices |
| Frontend Developer | 2 | Next.js application |
| DevOps Engineer | 1 | CI/CD, infrastructure |
| QA Engineer | 1 | Testing, automation |
| Database Administrator | 1 | PostgreSQL, data migration |

### 5.2 Infrastructure

| Component | Specification |
|-----------|---------------|
| Application Servers | 3x (4 vCPU, 8GB RAM) |
| PostgreSQL Primary | 1x (8 vCPU, 32GB RAM, SSD) |
| PostgreSQL Replica | 2x (4 vCPU, 16GB RAM, SSD) |
| Redis Cache | 2-node cluster |
| Load Balancer | Managed service |
| CDN | For static assets |

---

## 6. Success Criteria

| Metric | Target |
|--------|--------|
| System Availability | 99.9% |
| API Response Time (p95) | < 200ms |
| Zero Critical Security Vulnerabilities | Pass |
| Test Coverage | > 80% |
| User Satisfaction Score | > 4.0/5.0 |
| Data Migration Accuracy | 100% |
| Transaction Integrity | 100% ACID compliance |

---

## 7. Appendices

### Appendix A: Technology Comparison

| Aspect | Legacy | Modern |
|--------|--------|--------|
| Language | Java 8 | Java 21 |
| Framework | Servlets/JSP | Spring Boot 3.x |
| Database | SQL Server | PostgreSQL 16 |
| ORM | Raw JDBC | Spring Data JPA |
| Frontend | HTML Framesets | Next.js 15 + React |
| Auth | Custom (insecure) | Google OAuth + JWT |
| Build | Manual | Gradle + CI/CD |
| Testing | None | JUnit, Jest, Cypress |
| Deployment | Manual | Docker + Kubernetes |

### Appendix B: API Mapping (Legacy to Modern)

| Legacy Endpoint | Modern Endpoint |
|-----------------|-----------------|
| /OnlineLoginServlet | POST /api/v1/auth/login |
| /SignUpServlet | POST /api/v1/auth/register |
| /CSCI6810/Deposit.jsp | POST /api/v1/transactions/deposit |
| /CSCI6810/Withdraw.jsp | POST /api/v1/transactions/withdraw |
| /CSCI6810/Transfer.jsp | POST /api/v1/transactions/transfer |
| /CSCI6810/AccountOverview.jsp | GET /api/v1/accounts |

### Appendix C: PostgreSQL Index Strategy

```sql
-- Users Table Indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_google_id ON users(google_id) WHERE google_id IS NOT NULL;
CREATE INDEX idx_users_role ON users(role) WHERE role = 'ADMIN';

-- Accounts Table Indexes
CREATE INDEX idx_accounts_user_id ON accounts(user_id);
CREATE INDEX idx_accounts_account_number ON accounts(account_number);
CREATE INDEX idx_accounts_type_status ON accounts(account_type, status);
CREATE INDEX idx_accounts_balance ON accounts(balance) WHERE status = 'ACTIVE';

-- Transactions Table Indexes
CREATE INDEX idx_transactions_user_id ON transactions(user_id);
CREATE INDEX idx_transactions_from_account ON transactions(from_account_id) WHERE from_account_id IS NOT NULL;
CREATE INDEX idx_transactions_to_account ON transactions(to_account_id) WHERE to_account_id IS NOT NULL;
CREATE INDEX idx_transactions_created_at ON transactions(created_at DESC);
CREATE INDEX idx_transactions_type_status ON transactions(transaction_type, status);
CREATE INDEX idx_transactions_date_range ON transactions(created_at) 
    WHERE status = 'COMPLETED';

-- Partial indexes for common queries
CREATE INDEX idx_active_accounts ON accounts(user_id, account_type) 
    WHERE status = 'ACTIVE';
CREATE INDEX idx_pending_transactions ON transactions(created_at) 
    WHERE status = 'PENDING';
```

### Appendix D: Spring Boot Configuration

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST}:5432/banking
    username: ${DB_USER}
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        jdbc:
          batch_size: 50
        order_inserts: true
        order_updates: true
  
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
```

---

## Document Control

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2026-01-27 | Devin | Initial migration plan |
| 1.1 | 2026-01-27 | Devin | Updated to use PostgreSQL instead of MongoDB |

---

*This migration plan is a living document and will be updated as the project progresses.*
