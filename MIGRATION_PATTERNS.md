# Migration Patterns
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document defines the migration patterns for the Online Banking System modernization, covering integration patterns, architecture patterns, compatibility design, and pattern matching refactoring strategies. These patterns provide a structured approach to migrating from the legacy Servlet/JSP architecture to a modern Spring Boot application.

---

## 1. Integration Patterns

### 1.1 Strangler Fig Pattern

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    STRANGLER FIG PATTERN                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Overview:
    ─────────
    Gradually replace legacy components with new implementations while maintaining
    system functionality. The legacy system is "strangled" over time as more
    functionality moves to the new system.
    
    
    Implementation Strategy:
    ────────────────────────
    
    Phase 1: Facade Introduction
    ────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              CLIENTS                                         │
    │                                 │                                            │
    │                                 ▼                                            │
    │                        ┌───────────────┐                                     │
    │                        │   API Gateway │                                     │
    │                        │   (Facade)    │                                     │
    │                        └───────┬───────┘                                     │
    │                                │                                             │
    │              ┌─────────────────┼─────────────────┐                           │
    │              │                 │                 │                           │
    │              ▼                 ▼                 ▼                           │
    │     ┌───────────────┐ ┌───────────────┐ ┌───────────────┐                   │
    │     │ Legacy Auth   │ │ Legacy Account│ │ Legacy Txn    │                   │
    │     │ (Servlet)     │ │ (Servlet)     │ │ (Servlet)     │                   │
    │     └───────────────┘ └───────────────┘ └───────────────┘                   │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Phase 2: Incremental Migration
    ──────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              CLIENTS                                         │
    │                                 │                                            │
    │                                 ▼                                            │
    │                        ┌───────────────┐                                     │
    │                        │   API Gateway │                                     │
    │                        │   (Router)    │                                     │
    │                        └───────┬───────┘                                     │
    │                                │                                             │
    │              ┌─────────────────┼─────────────────┐                           │
    │              │                 │                 │                           │
    │              ▼                 ▼                 ▼                           │
    │     ┌───────────────┐ ┌───────────────┐ ┌───────────────┐                   │
    │     │ NEW Auth      │ │ Legacy Account│ │ Legacy Txn    │                   │
    │     │ (Spring Boot) │ │ (Servlet)     │ │ (Servlet)     │                   │
    │     └───────────────┘ └───────────────┘ └───────────────┘                   │
    │            ✓                                                                 │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Phase 3: Complete Migration
    ───────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              CLIENTS                                         │
    │                                 │                                            │
    │                                 ▼                                            │
    │                        ┌───────────────┐                                     │
    │                        │   API Gateway │                                     │
    │                        └───────┬───────┘                                     │
    │                                │                                             │
    │              ┌─────────────────┼─────────────────┐                           │
    │              │                 │                 │                           │
    │              ▼                 ▼                 ▼                           │
    │     ┌───────────────┐ ┌───────────────┐ ┌───────────────┐                   │
    │     │ NEW Auth      │ │ NEW Account   │ │ NEW Txn       │                   │
    │     │ (Spring Boot) │ │ (Spring Boot) │ │ (Spring Boot) │                   │
    │     └───────────────┘ └───────────────┘ └───────────────┘                   │
    │            ✓                  ✓                  ✓                           │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Anti-Corruption Layer Pattern

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ANTI-CORRUPTION LAYER PATTERN                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Purpose:
    ────────
    Isolate the new system from legacy system's domain model and data formats.
    Translate between legacy and modern representations.
    
    
    Architecture:
    ─────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         NEW SYSTEM (Spring Boot)                             │
    │                                                                              │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    Domain Layer                                      │    │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │    │
    │  │  │ User Entity  │  │Account Entity│  │Transaction   │               │    │
    │  │  │ (Modern)     │  │ (Modern)     │  │Entity (Modern)│              │    │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘               │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │                                    ▼                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │              ANTI-CORRUPTION LAYER                                   │    │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐               │    │
    │  │  │ UserAdapter  │  │AccountAdapter│  │ TxnAdapter   │               │    │
    │  │  │              │  │              │  │              │               │    │
    │  │  │ - translate()│  │ - translate()│  │ - translate()│               │    │
    │  │  │ - validate() │  │ - validate() │  │ - validate() │               │    │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘               │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    └────────────────────────────────────┼─────────────────────────────────────────┘
                                         │
                                         ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         LEGACY SYSTEM (Servlet/JSP)                          │
    │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                       │
    │  │ Account.java │  │CheckingAccount│ │Transaction   │                       │
    │  │ (Legacy)     │  │ (Legacy)     │  │ (Legacy)     │                       │
    │  └──────────────┘  └──────────────┘  └──────────────┘                       │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Implementation Example:
    ───────────────────────
    
    ```java
    // Anti-Corruption Layer - Account Adapter
    @Component
    public class LegacyAccountAdapter {
        
        private final LegacyAccountRepository legacyRepo;
        
        /**
         * Translates legacy Account to modern Account entity
         */
        public Account translateToModern(LegacyAccount legacy) {
            if (legacy == null) return null;
            
            Account modern = new Account();
            modern.setAccountNumber(normalizeAccountNumber(legacy.getAccno()));
            modern.setBalance(toBigDecimal(legacy.getBalance()));
            modern.setOwner(translateUser(legacy.getCustomerID()));
            modern.setStatus(mapStatus(legacy));
            modern.setCurrency(Currency.USD); // Legacy didn't support multi-currency
            
            return modern;
        }
        
        /**
         * Translates modern Account to legacy format for backward compatibility
         */
        public LegacyAccount translateToLegacy(Account modern) {
            LegacyAccount legacy = new LegacyAccount();
            legacy.setAccno(modern.getAccountNumber());
            legacy.setBalance(modern.getBalance().doubleValue());
            legacy.setCustomerID(modern.getOwner().getUsername());
            legacy.setCustomerName(modern.getOwner().getFullName());
            
            return legacy;
        }
        
        private BigDecimal toBigDecimal(double value) {
            return BigDecimal.valueOf(value)
                .setScale(4, RoundingMode.HALF_UP);
        }
        
        private String normalizeAccountNumber(String legacyAccno) {
            // Legacy format: "12345"
            // Modern format: "US0000000000012345"
            return String.format("US%016d", Long.parseLong(legacyAccno));
        }
        
        private AccountStatus mapStatus(LegacyAccount legacy) {
            // Legacy didn't have explicit status
            return legacy.getBalance() >= 0 ? 
                AccountStatus.ACTIVE : AccountStatus.FROZEN;
        }
    }
    ```
```

### 1.3 Database Integration Patterns

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DATABASE INTEGRATION PATTERNS                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Pattern 1: Shared Database (Transition Phase)
    ─────────────────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     ┌───────────────┐              ┌───────────────┐                        │
    │     │ Legacy System │              │ New System    │                        │
    │     │ (Servlet)     │              │ (Spring Boot) │                        │
    │     └───────┬───────┘              └───────┬───────┘                        │
    │             │                              │                                 │
    │             │      ┌───────────────┐       │                                 │
    │             └─────▶│   Shared DB   │◀──────┘                                 │
    │                    │  (SQL Server) │                                         │
    │                    └───────────────┘                                         │
    │                                                                              │
    │     Considerations:                                                          │
    │     - Both systems read/write same tables                                    │
    │     - Schema changes must be backward compatible                             │
    │     - Use database views for abstraction                                     │
    │     - Implement optimistic locking                                           │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Pattern 2: Database Views for Compatibility
    ───────────────────────────────────────────
    
    ```sql
    -- Create view for legacy system compatibility
    CREATE VIEW legacy_account_view AS
    SELECT 
        CAST(SUBSTRING(account_number, 3, 16) AS VARCHAR(50)) AS CheckingAccountNumber,
        full_name AS CustomerName,
        CAST(balance AS FLOAT) AS Balance,
        username AS CustomerID
    FROM accounts a
    JOIN users u ON a.user_id = u.id
    WHERE account_type = 'CHECKING';
    
    -- Create view for modern system
    CREATE VIEW modern_account_view AS
    SELECT 
        id,
        account_number,
        account_type,
        balance,
        currency,
        status,
        user_id,
        version,
        created_at,
        updated_at
    FROM accounts;
    ```
    
    
    Pattern 3: Change Data Capture (CDC)
    ────────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                                                                              │
    │     ┌───────────────┐                      ┌───────────────┐                │
    │     │ Legacy System │                      │ New System    │                │
    │     └───────┬───────┘                      └───────┬───────┘                │
    │             │                                      │                         │
    │             ▼                                      ▼                         │
    │     ┌───────────────┐                      ┌───────────────┐                │
    │     │  Legacy DB    │                      │   New DB      │                │
    │     └───────┬───────┘                      └───────▲───────┘                │
    │             │                                      │                         │
    │             │      ┌───────────────┐               │                         │
    │             └─────▶│  CDC Service  │───────────────┘                         │
    │                    │  (Debezium)   │                                         │
    │                    └───────────────┘                                         │
    │                                                                              │
    │     Benefits:                                                                │
    │     - Real-time data synchronization                                         │
    │     - No changes to legacy system                                            │
    │     - Eventual consistency                                                   │
    │     - Audit trail of changes                                                 │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 1.4 API Gateway Pattern

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    API GATEWAY PATTERN                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Purpose:
    ────────
    Single entry point for all clients. Routes requests to appropriate backend
    (legacy or new) based on feature flags and migration status.
    
    
    Architecture:
    ─────────────
    
                              ┌─────────────────┐
                              │     Clients     │
                              │  (Web/Mobile)   │
                              └────────┬────────┘
                                       │
                              ┌────────▼────────┐
                              │   API Gateway   │
                              │ (Spring Cloud   │
                              │    Gateway)     │
                              └────────┬────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
              ▼                        ▼                        ▼
    ┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
    │  Auth Service   │      │ Account Service │      │  Txn Service    │
    │  (New)          │      │ (Routing)       │      │  (Routing)      │
    └─────────────────┘      └────────┬────────┘      └────────┬────────┘
                                      │                        │
                            ┌─────────┴─────────┐    ┌─────────┴─────────┐
                            │                   │    │                   │
                            ▼                   ▼    ▼                   ▼
                    ┌───────────┐       ┌───────────┐   ┌───────────┐
                    │  Legacy   │       │    New    │   │  Legacy   │
                    │  Account  │       │  Account  │   │   Txn     │
                    └───────────┘       └───────────┘   └───────────┘
    
    
    Gateway Configuration:
    ──────────────────────
    
    ```yaml
    # application.yml
    spring:
      cloud:
        gateway:
          routes:
            # Auth routes - always to new system
            - id: auth-service
              uri: lb://auth-service
              predicates:
                - Path=/api/v1/auth/**
              filters:
                - StripPrefix=0
            
            # Account routes - feature flag based
            - id: account-service-new
              uri: lb://account-service
              predicates:
                - Path=/api/v1/accounts/**
                - Header=X-Feature-Flag, new-account-service
              filters:
                - StripPrefix=0
            
            - id: account-service-legacy
              uri: http://legacy-app:8080
              predicates:
                - Path=/api/v1/accounts/**
              filters:
                - RewritePath=/api/v1/accounts/(?<segment>.*), /CSCI6810/Account/$\{segment}
            
            # Transaction routes
            - id: transaction-service
              uri: lb://transaction-service
              predicates:
                - Path=/api/v1/transactions/**
              filters:
                - StripPrefix=0
    ```
    
    
    Feature Flag Router:
    ────────────────────
    
    ```java
    @Component
    public class FeatureFlagRoutePredicateFactory 
            extends AbstractRoutePredicateFactory<FeatureFlagRoutePredicateFactory.Config> {
        
        private final FeatureFlagService featureFlagService;
        
        @Override
        public Predicate<ServerWebExchange> apply(Config config) {
            return exchange -> {
                String userId = extractUserId(exchange);
                return featureFlagService.isEnabled(config.getFeatureName(), userId);
            };
        }
        
        @Data
        public static class Config {
            private String featureName;
        }
    }
    ```
```

---

## 2. Architecture Patterns

### 2.1 Layered Architecture Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LAYERED ARCHITECTURE MIGRATION                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State (Monolithic):
    ───────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         SERVLET/JSP APPLICATION                              │
    │                                                                              │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    JSP Pages (Mixed Concerns)                        │    │
    │  │  - Presentation logic                                                │    │
    │  │  - Business logic                                                    │    │
    │  │  - Data access (embedded SQL)                                        │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    Java Classes (Mixed Concerns)                     │    │
    │  │  - Account.java: Auth + Business + Data Access                       │    │
    │  │  - CheckingAccount.java: Business + Data Access                      │    │
    │  │  - Transaction.java: Business + Data Access                          │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    DBConnection (Data Access)                        │    │
    │  │  - Direct JDBC                                                       │    │
    │  │  - Connection per operation                                          │    │
    │  │  - No pooling                                                        │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Target State (Clean Architecture):
    ──────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         SPRING BOOT APPLICATION                              │
    │                                                                              │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    PRESENTATION LAYER                                │    │
    │  │  - REST Controllers                                                  │    │
    │  │  - Request/Response DTOs                                             │    │
    │  │  - Input Validation                                                  │    │
    │  │  - Exception Handling                                                │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    APPLICATION LAYER                                 │    │
    │  │  - Service Interfaces                                                │    │
    │  │  - Service Implementations                                           │    │
    │  │  - Transaction Management                                            │    │
    │  │  - Security/Authorization                                            │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    DOMAIN LAYER                                      │    │
    │  │  - Entity Classes                                                    │    │
    │  │  - Value Objects                                                     │    │
    │  │  - Domain Services                                                   │    │
    │  │  - Domain Events                                                     │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    INFRASTRUCTURE LAYER                              │    │
    │  │  - JPA Repositories                                                  │    │
    │  │  - External Service Clients                                          │    │
    │  │  - Caching Implementation                                            │    │
    │  │  - Messaging Implementation                                          │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Migration Steps:
    ────────────────
    
    Step 1: Extract Domain Layer
    ────────────────────────────
    - Identify domain entities from legacy classes
    - Create clean entity classes with JPA annotations
    - Define value objects for complex types
    - Establish entity relationships
    
    Step 2: Create Repository Layer
    ───────────────────────────────
    - Create Spring Data JPA repositories
    - Migrate SQL queries to JPQL/Criteria API
    - Implement custom repository methods
    - Add caching annotations
    
    Step 3: Build Service Layer
    ───────────────────────────
    - Extract business logic from legacy classes
    - Create service interfaces
    - Implement services with proper transaction boundaries
    - Add security annotations
    
    Step 4: Implement Presentation Layer
    ────────────────────────────────────
    - Create REST controllers
    - Define DTOs for API contracts
    - Implement input validation
    - Add OpenAPI documentation
```

### 2.2 Repository Pattern Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    REPOSITORY PATTERN MIGRATION                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Legacy Pattern (Direct JDBC):
    ─────────────────────────────
    
    ```java
    // Legacy: CheckingAccount.java
    public class CheckingAccount {
        private String C_ID;
        private String C_Name;
        private String Accno;
        private double Balance;
        
        public boolean deposit(String C_ID) {
            boolean done = true;
            try {
                DBConnection ToDB = new DBConnection();
                Connection Conn = ToDB.openConn();
                Statement Stmt = Conn.createStatement();
                
                // SQL Injection vulnerability!
                String SQL = "SELECT Balance FROM CheckingAccount " +
                             "WHERE CustomerID = '" + C_ID + "'";
                ResultSet rs = Stmt.executeQuery(SQL);
                
                if (rs.next()) {
                    double currentBalance = rs.getDouble("Balance");
                    double newBalance = currentBalance + this.Balance;
                    
                    String updateSQL = "UPDATE CheckingAccount " +
                                       "SET Balance = " + newBalance +
                                       " WHERE CustomerID = '" + C_ID + "'";
                    Stmt.executeUpdate(updateSQL);
                }
                
                Stmt.close();
                ToDB.closeConn();
            } catch (SQLException e) {
                done = false;
            }
            return done;
        }
    }
    ```
    
    
    Modern Pattern (Spring Data JPA):
    ──────────────────────────────────
    
    ```java
    // Modern: AccountRepository.java
    @Repository
    public interface AccountRepository extends JpaRepository<Account, UUID>,
                                               JpaSpecificationExecutor<Account> {
        
        @Query("SELECT a FROM Account a WHERE a.owner.id = :userId AND a.status = :status")
        List<Account> findByOwnerIdAndStatus(
            @Param("userId") UUID userId, 
            @Param("status") AccountStatus status
        );
        
        Optional<Account> findByAccountNumber(String accountNumber);
        
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT a FROM Account a WHERE a.id = :id")
        Optional<Account> findByIdWithLock(@Param("id") UUID id);
        
        @Modifying
        @Query("UPDATE Account a SET a.balance = :balance, a.version = a.version + 1 " +
               "WHERE a.id = :id AND a.version = :version")
        int updateBalanceWithOptimisticLock(
            @Param("id") UUID id,
            @Param("balance") BigDecimal balance,
            @Param("version") Long version
        );
    }
    
    // Modern: AccountService.java
    @Service
    @RequiredArgsConstructor
    @Transactional
    public class AccountServiceImpl implements AccountService {
        
        private final AccountRepository accountRepository;
        
        @Override
        public void deposit(UUID accountId, BigDecimal amount) {
            Account account = accountRepository.findByIdWithLock(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            
            account.credit(amount);
            accountRepository.save(account);
        }
    }
    ```
    
    
    Migration Mapping:
    ──────────────────
    
    Legacy Method                    Modern Method
    ─────────────────────────────────────────────────────────────────
    DBConnection.openConn()      →  DataSource (auto-managed)
    Statement.executeQuery()     →  JpaRepository.findBy*()
    Statement.executeUpdate()    →  JpaRepository.save()
    ResultSet iteration          →  Stream/List operations
    Manual connection close      →  @Transactional (auto-managed)
    String concatenation SQL     →  @Query with parameters
    No transaction management    →  @Transactional boundaries
```

### 2.3 Service Layer Pattern

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVICE LAYER PATTERN                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Legacy Pattern (Business Logic in Entity):
    ──────────────────────────────────────────
    
    ```java
    // Legacy: Account.java - Mixed responsibilities
    public class Account {
        // Authentication (should be separate)
        public String signIn(String Username, String Password) {
            DBConnection ToDB = new DBConnection();
            Connection Conn = ToDB.openConn();
            // Direct DB access for auth
            String SQL = "SELECT * FROM Account WHERE Username='" + Username + 
                         "' AND Password='" + Password + "'";
            // ... authentication logic mixed with data access
        }
        
        // Registration (should be separate)
        public boolean signUp() {
            // Direct DB access for registration
        }
        
        // Password management (should be separate)
        public boolean changePassword(String newPassword) {
            // Direct DB access for password change
        }
    }
    ```
    
    
    Modern Pattern (Separated Concerns):
    ────────────────────────────────────
    
    ```java
    // Modern: AuthenticationService.java - Single Responsibility
    public interface AuthenticationService {
        LoginResponse login(LoginRequest request);
        void logout(String token);
        LoginResponse refreshToken(RefreshTokenRequest request);
    }
    
    // Modern: UserService.java - Single Responsibility
    public interface UserService {
        UserDto register(RegisterRequest request);
        UserDto getCurrentUser();
        void changePassword(ChangePasswordRequest request);
    }
    
    // Modern: AccountService.java - Single Responsibility
    public interface AccountService {
        List<AccountDto> getAccountsForCurrentUser();
        AccountDto createAccount(CreateAccountRequest request);
        void deposit(UUID accountId, BigDecimal amount);
        void withdraw(UUID accountId, BigDecimal amount);
    }
    
    // Modern: TransactionService.java - Single Responsibility
    public interface TransactionService {
        TransactionDto deposit(DepositRequest request);
        TransactionDto withdraw(WithdrawRequest request);
        TransactionDto transfer(TransferRequest request);
    }
    
    
    // Implementation with proper transaction boundaries
    @Service
    @RequiredArgsConstructor
    @Slf4j
    public class TransactionServiceImpl implements TransactionService {
        
        private final AccountRepository accountRepository;
        private final TransactionRepository transactionRepository;
        private final ApplicationEventPublisher eventPublisher;
        
        @Override
        @Transactional
        public TransactionDto transfer(TransferRequest request) {
            // 1. Validate accounts
            Account fromAccount = accountRepository.findByIdWithLock(request.fromAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("From account not found"));
            Account toAccount = accountRepository.findByIdWithLock(request.toAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("To account not found"));
            
            // 2. Business validation
            validateTransfer(fromAccount, toAccount, request.amount());
            
            // 3. Execute transfer
            fromAccount.debit(request.amount());
            toAccount.credit(request.amount());
            
            // 4. Record transaction
            Transaction transaction = createTransaction(fromAccount, toAccount, request);
            Transaction saved = transactionRepository.save(transaction);
            
            // 5. Publish event (async notification)
            eventPublisher.publishEvent(new TransactionCompletedEvent(saved));
            
            return TransactionMapper.toDto(saved);
        }
    }
    ```
```

---

## 3. Compatibility Design Patterns

### 3.1 Namespace Migration (javax to jakarta)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    NAMESPACE MIGRATION PATTERN                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Migration Scope:
    ────────────────
    
    javax.servlet.*          →  jakarta.servlet.*
    javax.persistence.*      →  jakarta.persistence.*
    javax.validation.*       →  jakarta.validation.*
    javax.annotation.*       →  jakarta.annotation.*
    javax.transaction.*      →  jakarta.transaction.*
    javax.inject.*           →  jakarta.inject.*
    javax.ws.rs.*            →  jakarta.ws.rs.*
    
    
    Automated Migration Script:
    ───────────────────────────
    
    ```bash
    #!/bin/bash
    # migrate-javax-to-jakarta.sh
    
    # Find all Java files
    find src -name "*.java" -type f | while read file; do
        # Replace javax.servlet with jakarta.servlet
        sed -i 's/javax\.servlet/jakarta.servlet/g' "$file"
        
        # Replace javax.persistence with jakarta.persistence
        sed -i 's/javax\.persistence/jakarta.persistence/g' "$file"
        
        # Replace javax.validation with jakarta.validation
        sed -i 's/javax\.validation/jakarta.validation/g' "$file"
        
        # Replace javax.annotation with jakarta.annotation
        sed -i 's/javax\.annotation/jakarta.annotation/g' "$file"
        
        # Replace javax.transaction with jakarta.transaction
        sed -i 's/javax\.transaction/jakarta.transaction/g' "$file"
        
        echo "Migrated: $file"
    done
    ```
    
    
    Code Examples:
    ──────────────
    
    Before (Java EE / javax):
    ```java
    import javax.servlet.http.HttpServlet;
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    import javax.persistence.Entity;
    import javax.persistence.Id;
    import javax.validation.constraints.NotNull;
    
    @Entity
    public class Account {
        @Id
        private Long id;
        
        @NotNull
        private String accountNumber;
    }
    ```
    
    After (Jakarta EE):
    ```java
    import jakarta.servlet.http.HttpServlet;
    import jakarta.servlet.http.HttpServletRequest;
    import jakarta.servlet.http.HttpServletResponse;
    import jakarta.persistence.Entity;
    import jakarta.persistence.Id;
    import jakarta.validation.constraints.NotNull;
    
    @Entity
    public class Account {
        @Id
        private Long id;
        
        @NotNull
        private String accountNumber;
    }
    ```
    
    
    Maven Dependency Updates:
    ─────────────────────────
    
    Before:
    ```xml
    <dependency>
        <groupId>javax.servlet</groupId>
        <artifactId>javax.servlet-api</artifactId>
        <version>4.0.1</version>
    </dependency>
    <dependency>
        <groupId>javax.persistence</groupId>
        <artifactId>javax.persistence-api</artifactId>
        <version>2.2</version>
    </dependency>
    ```
    
    After:
    ```xml
    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>6.0.0</version>
    </dependency>
    <dependency>
        <groupId>jakarta.persistence</groupId>
        <artifactId>jakarta.persistence-api</artifactId>
        <version>3.1.0</version>
    </dependency>
    ```
```

### 3.2 Deprecated API Replacement

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPRECATED API REPLACEMENT PATTERNS                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Pattern 1: Boxed Type Constructor Replacement
    ─────────────────────────────────────────────
    
    Legacy (Deprecated since Java 9):
    ```java
    Long transactionId = new Long(12345);
    Double balance = new Double(1000.50);
    Float rate = new Float(0.025);
    Integer count = new Integer(10);
    Boolean active = new Boolean(true);
    ```
    
    Modern (valueOf or literals):
    ```java
    Long transactionId = Long.valueOf(12345);
    Double balance = Double.valueOf(1000.50);
    Float rate = Float.valueOf(0.025f);
    Integer count = Integer.valueOf(10);
    Boolean active = Boolean.TRUE;
    
    // Or use autoboxing
    Long transactionId = 12345L;
    Double balance = 1000.50;
    Float rate = 0.025f;
    Integer count = 10;
    Boolean active = true;
    ```
    
    
    Pattern 2: Date/Time API Migration
    ──────────────────────────────────
    
    Legacy (java.util.Date):
    ```java
    import java.util.Date;
    import java.text.SimpleDateFormat;
    
    Date transactionDate = new Date();
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    String formatted = sdf.format(transactionDate);
    
    // Parsing (not thread-safe!)
    Date parsed = sdf.parse("2026-01-30 10:30:00");
    ```
    
    Modern (java.time):
    ```java
    import java.time.Instant;
    import java.time.LocalDateTime;
    import java.time.ZonedDateTime;
    import java.time.format.DateTimeFormatter;
    
    Instant transactionTimestamp = Instant.now();
    LocalDateTime localDateTime = LocalDateTime.now();
    ZonedDateTime zonedDateTime = ZonedDateTime.now();
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String formatted = localDateTime.format(formatter);
    
    // Parsing (thread-safe)
    LocalDateTime parsed = LocalDateTime.parse("2026-01-30T10:30:00");
    ```
    
    
    Pattern 3: Collection API Updates
    ─────────────────────────────────
    
    Legacy (Raw Types):
    ```java
    Vector results = new Vector();
    results.add("item1");
    results.add("item2");
    
    Hashtable map = new Hashtable();
    map.put("key", "value");
    
    Enumeration e = results.elements();
    while (e.hasMoreElements()) {
        Object item = e.nextElement();
    }
    ```
    
    Modern (Generics + Modern Collections):
    ```java
    List<String> results = new ArrayList<>();
    results.add("item1");
    results.add("item2");
    
    Map<String, String> map = new ConcurrentHashMap<>();
    map.put("key", "value");
    
    // Using streams
    results.forEach(item -> System.out.println(item));
    
    // Or method reference
    results.forEach(System.out::println);
    
    // Immutable collections (Java 9+)
    List<String> immutableList = List.of("item1", "item2");
    Map<String, String> immutableMap = Map.of("key", "value");
    ```
    
    
    Pattern 4: JDBC Driver Loading
    ──────────────────────────────
    
    Legacy (Explicit driver loading):
    ```java
    // Unnecessary since JDBC 4.0 (Java 6)
    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    Connection conn = DriverManager.getConnection(url, user, password);
    ```
    
    Modern (Auto-discovery):
    ```java
    // Driver is auto-discovered via ServiceLoader
    Connection conn = DriverManager.getConnection(url, user, password);
    
    // Or better: Use DataSource with connection pooling
    @Configuration
    public class DataSourceConfig {
        @Bean
        @ConfigurationProperties("spring.datasource.hikari")
        public HikariDataSource dataSource() {
            return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .build();
        }
    }
    ```
    
    
    Pattern 5: String Operations
    ────────────────────────────
    
    Legacy:
    ```java
    String result = "";
    for (String item : items) {
        result += item + ", ";
    }
    result = result.substring(0, result.length() - 2);
    ```
    
    Modern:
    ```java
    // Using String.join
    String result = String.join(", ", items);
    
    // Using Collectors.joining
    String result = items.stream()
        .collect(Collectors.joining(", "));
    
    // Text blocks (Java 15+)
    String sql = """
        SELECT *
        FROM accounts
        WHERE status = 'ACTIVE'
        ORDER BY created_at DESC
        """;
    ```
```

### 3.3 Backward Compatibility Layer

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BACKWARD COMPATIBILITY LAYER                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Purpose:
    ────────
    Maintain compatibility with existing clients during migration.
    Support both legacy and modern API formats simultaneously.
    
    
    API Versioning Strategy:
    ────────────────────────
    
    ```java
    // Legacy API endpoint (maintained for backward compatibility)
    @RestController
    @RequestMapping("/CSCI6810")
    public class LegacyAccountController {
        
        private final AccountService accountService;
        private final LegacyAccountAdapter adapter;
        
        @GetMapping("/AccountOverview.jsp")
        public ResponseEntity<LegacyAccountResponse> getAccountOverview(
                @RequestParam("UserID") String userId,
                @RequestParam("CustomerName") String customerName) {
            
            // Translate legacy request to modern service call
            List<AccountDto> accounts = accountService.getAccountsByUsername(userId);
            
            // Translate modern response to legacy format
            LegacyAccountResponse response = adapter.toLegacyFormat(accounts, customerName);
            
            return ResponseEntity.ok(response);
        }
        
        @PostMapping("/Deposit.jsp")
        public ResponseEntity<LegacyTransactionResponse> deposit(
                @RequestParam("UserID") String userId,
                @RequestParam("AmountField") String amount,
                @RequestParam("CheckingOrSavings") String accountType) {
            
            // Translate legacy request
            DepositRequest request = adapter.toModernDepositRequest(
                userId, amount, accountType);
            
            // Call modern service
            TransactionDto result = transactionService.deposit(request);
            
            // Translate to legacy response
            return ResponseEntity.ok(adapter.toLegacyTransactionResponse(result));
        }
    }
    
    // Modern API endpoint
    @RestController
    @RequestMapping("/api/v1/accounts")
    public class AccountController {
        
        @GetMapping
        public ResponseEntity<ApiResponse<List<AccountDto>>> getAccounts() {
            List<AccountDto> accounts = accountService.getAccountsForCurrentUser();
            return ResponseEntity.ok(ApiResponse.success(accounts));
        }
        
        @PostMapping("/{id}/deposit")
        public ResponseEntity<ApiResponse<TransactionDto>> deposit(
                @PathVariable UUID id,
                @Valid @RequestBody DepositRequest request) {
            TransactionDto result = transactionService.deposit(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(result));
        }
    }
    ```
    
    
    Response Format Adapter:
    ────────────────────────
    
    ```java
    @Component
    public class LegacyAccountAdapter {
        
        public LegacyAccountResponse toLegacyFormat(
                List<AccountDto> accounts, 
                String customerName) {
            
            LegacyAccountResponse response = new LegacyAccountResponse();
            response.setCustomerName(customerName);
            
            for (AccountDto account : accounts) {
                if (account.accountType() == AccountType.CHECKING) {
                    response.setCheckingAccountNumber(
                        extractLegacyAccountNumber(account.accountNumber()));
                    response.setCheckingBalance(
                        account.balance().doubleValue());
                } else if (account.accountType() == AccountType.SAVINGS) {
                    response.setSavingsAccountNumber(
                        extractLegacyAccountNumber(account.accountNumber()));
                    response.setSavingsBalance(
                        account.balance().doubleValue());
                }
            }
            
            return response;
        }
        
        private String extractLegacyAccountNumber(String modernAccountNumber) {
            // Modern: "US0000000000012345" -> Legacy: "12345"
            return String.valueOf(Long.parseLong(
                modernAccountNumber.substring(2)));
        }
    }
    ```
```

---

## 4. Pattern Matching Refactoring

### 4.1 Java 21 Pattern Matching Features

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PATTERN MATCHING REFACTORING                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Feature 1: Pattern Matching for instanceof (Java 16+)
    ─────────────────────────────────────────────────────
    
    Legacy:
    ```java
    public void processAccount(Object obj) {
        if (obj instanceof CheckingAccount) {
            CheckingAccount checking = (CheckingAccount) obj;
            BigDecimal overdraft = checking.getOverdraftLimit();
            // Process checking account
        } else if (obj instanceof SavingsAccount) {
            SavingsAccount savings = (SavingsAccount) obj;
            BigDecimal interest = savings.getInterestRate();
            // Process savings account
        }
    }
    ```
    
    Modern (Pattern Matching):
    ```java
    public void processAccount(Object obj) {
        if (obj instanceof CheckingAccount checking) {
            BigDecimal overdraft = checking.getOverdraftLimit();
            // Process checking account
        } else if (obj instanceof SavingsAccount savings) {
            BigDecimal interest = savings.getInterestRate();
            // Process savings account
        }
    }
    ```
    
    
    Feature 2: Switch Expressions (Java 14+)
    ────────────────────────────────────────
    
    Legacy:
    ```java
    public String getAccountTypeDescription(AccountType type) {
        String description;
        switch (type) {
            case CHECKING:
                description = "Checking Account - Daily transactions";
                break;
            case SAVINGS:
                description = "Savings Account - Interest bearing";
                break;
            case MONEY_MARKET:
                description = "Money Market - Higher interest";
                break;
            default:
                description = "Unknown account type";
                break;
        }
        return description;
    }
    ```
    
    Modern (Switch Expression):
    ```java
    public String getAccountTypeDescription(AccountType type) {
        return switch (type) {
            case CHECKING -> "Checking Account - Daily transactions";
            case SAVINGS -> "Savings Account - Interest bearing";
            case MONEY_MARKET -> "Money Market - Higher interest";
        };
    }
    ```
    
    
    Feature 3: Pattern Matching for Switch (Java 21)
    ────────────────────────────────────────────────
    
    Legacy:
    ```java
    public BigDecimal calculateFee(Account account) {
        if (account instanceof CheckingAccount) {
            CheckingAccount checking = (CheckingAccount) account;
            if (checking.getBalance().compareTo(BigDecimal.valueOf(1000)) < 0) {
                return BigDecimal.valueOf(5.00);
            }
            return BigDecimal.ZERO;
        } else if (account instanceof SavingsAccount) {
            SavingsAccount savings = (SavingsAccount) account;
            if (savings.getBalance().compareTo(savings.getMinimumBalance()) < 0) {
                return BigDecimal.valueOf(10.00);
            }
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(15.00);
    }
    ```
    
    Modern (Pattern Matching for Switch):
    ```java
    public BigDecimal calculateFee(Account account) {
        return switch (account) {
            case CheckingAccount checking 
                    when checking.getBalance().compareTo(BigDecimal.valueOf(1000)) < 0 
                    -> BigDecimal.valueOf(5.00);
            case CheckingAccount checking 
                    -> BigDecimal.ZERO;
            case SavingsAccount savings 
                    when savings.getBalance().compareTo(savings.getMinimumBalance()) < 0 
                    -> BigDecimal.valueOf(10.00);
            case SavingsAccount savings 
                    -> BigDecimal.ZERO;
            case null 
                    -> throw new IllegalArgumentException("Account cannot be null");
            default 
                    -> BigDecimal.valueOf(15.00);
        };
    }
    ```
    
    
    Feature 4: Record Patterns (Java 21)
    ────────────────────────────────────
    
    ```java
    // Define records
    public record TransactionResult(
        Transaction transaction, 
        Account fromAccount, 
        Account toAccount
    ) {}
    
    public record TransferDetails(
        BigDecimal amount, 
        String description
    ) {}
    
    // Legacy nested access
    public void processResult(Object result) {
        if (result instanceof TransactionResult) {
            TransactionResult txnResult = (TransactionResult) result;
            Transaction txn = txnResult.transaction();
            if (txn != null) {
                BigDecimal amount = txn.getAmount();
                // Process
            }
        }
    }
    
    // Modern record patterns
    public void processResult(Object result) {
        if (result instanceof TransactionResult(
                Transaction txn, 
                Account from, 
                Account to) && txn != null) {
            BigDecimal amount = txn.getAmount();
            // Process with direct access to deconstructed components
        }
    }
    
    // With switch
    public String describeResult(Object result) {
        return switch (result) {
            case TransactionResult(Transaction txn, Account from, Account to) 
                    when txn.getStatus() == TransactionStatus.COMPLETED 
                    -> "Transfer of " + txn.getAmount() + " completed";
            case TransactionResult(Transaction txn, _, _) 
                    when txn.getStatus() == TransactionStatus.FAILED 
                    -> "Transfer failed: " + txn.getDescription();
            case TransactionResult(Transaction txn, _, _) 
                    -> "Transfer pending";
            case null, default 
                    -> "Unknown result";
        };
    }
    ```
```

### 4.2 Refactoring Plan

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PATTERN MATCHING REFACTORING PLAN                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Phase 1: instanceof Pattern Matching (Low Risk)
    ───────────────────────────────────────────────
    
    Files to Refactor:
    - All service implementations
    - Exception handlers
    - Type adapters
    
    Estimated Changes: 50+ locations
    Risk Level: LOW
    
    Search Pattern:
    ```regex
    if\s*\(\s*(\w+)\s+instanceof\s+(\w+)\s*\)\s*\{[^}]*\1\s*=\s*\(\2\)\s*\w+
    ```
    
    
    Phase 2: Switch Expressions (Medium Risk)
    ─────────────────────────────────────────
    
    Files to Refactor:
    - Enum-based switches
    - Status handlers
    - Type dispatchers
    
    Estimated Changes: 30+ locations
    Risk Level: MEDIUM
    
    Candidates:
    - AccountType switches
    - TransactionType switches
    - TransactionStatus switches
    - UserStatus switches
    
    
    Phase 3: Pattern Matching for Switch (Higher Risk)
    ──────────────────────────────────────────────────
    
    Files to Refactor:
    - Complex type hierarchies
    - Polymorphic dispatchers
    - Validation logic
    
    Estimated Changes: 15+ locations
    Risk Level: MEDIUM-HIGH
    
    Candidates:
    - Account fee calculation
    - Transaction processing
    - Notification routing
    
    
    Phase 4: Record Patterns (Requires Records First)
    ─────────────────────────────────────────────────
    
    Prerequisites:
    - Convert DTOs to records
    - Create result records
    
    Files to Refactor:
    - Result handlers
    - Event processors
    - Response builders
    
    Estimated Changes: 20+ locations
    Risk Level: MEDIUM
    
    
    Refactoring Checklist:
    ──────────────────────
    
    [ ] Identify all instanceof checks
    [ ] Identify all switch statements
    [ ] Categorize by risk level
    [ ] Create unit tests for each location
    [ ] Apply pattern matching incrementally
    [ ] Run tests after each change
    [ ] Review for null safety
    [ ] Update code style guidelines
```

### 4.3 Code Transformation Examples

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CODE TRANSFORMATION EXAMPLES                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Example 1: Exception Handler Refactoring
    ────────────────────────────────────────
    
    Before:
    ```java
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        if (ex instanceof ResourceNotFoundException) {
            ResourceNotFoundException notFound = (ResourceNotFoundException) ex;
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("NOT_FOUND", notFound.getMessage()));
        } else if (ex instanceof ValidationException) {
            ValidationException validation = (ValidationException) ex;
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDATION_ERROR", validation.getMessage()));
        } else if (ex instanceof InsufficientFundsException) {
            InsufficientFundsException funds = (InsufficientFundsException) ex;
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse("INSUFFICIENT_FUNDS", funds.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred"));
    }
    ```
    
    After:
    ```java
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        return switch (ex) {
            case ResourceNotFoundException notFound -> 
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("NOT_FOUND", notFound.getMessage()));
            case ValidationException validation -> 
                ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse("VALIDATION_ERROR", validation.getMessage()));
            case InsufficientFundsException funds -> 
                ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(new ErrorResponse("INSUFFICIENT_FUNDS", funds.getMessage()));
            default -> 
                ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred"));
        };
    }
    ```
    
    
    Example 2: Account Processing Refactoring
    ─────────────────────────────────────────
    
    Before:
    ```java
    public AccountSummary createSummary(Account account) {
        AccountSummary summary = new AccountSummary();
        summary.setAccountNumber(account.getAccountNumber());
        summary.setBalance(account.getBalance());
        
        if (account instanceof CheckingAccount) {
            CheckingAccount checking = (CheckingAccount) account;
            summary.setType("Checking");
            summary.setAvailableCredit(checking.getOverdraftLimit());
            summary.setInterestRate(BigDecimal.ZERO);
        } else if (account instanceof SavingsAccount) {
            SavingsAccount savings = (SavingsAccount) account;
            summary.setType("Savings");
            summary.setAvailableCredit(BigDecimal.ZERO);
            summary.setInterestRate(savings.getInterestRate());
        } else {
            summary.setType("Unknown");
            summary.setAvailableCredit(BigDecimal.ZERO);
            summary.setInterestRate(BigDecimal.ZERO);
        }
        
        return summary;
    }
    ```
    
    After:
    ```java
    public AccountSummary createSummary(Account account) {
        var base = new AccountSummary(
            account.getAccountNumber(),
            account.getBalance()
        );
        
        return switch (account) {
            case CheckingAccount checking -> base.withDetails(
                "Checking",
                checking.getOverdraftLimit(),
                BigDecimal.ZERO
            );
            case SavingsAccount savings -> base.withDetails(
                "Savings",
                BigDecimal.ZERO,
                savings.getInterestRate()
            );
            case null -> throw new IllegalArgumentException("Account cannot be null");
            default -> base.withDetails(
                "Unknown",
                BigDecimal.ZERO,
                BigDecimal.ZERO
            );
        };
    }
    ```
    
    
    Example 3: Transaction Type Handler
    ───────────────────────────────────
    
    Before:
    ```java
    public void processTransaction(Transaction txn) {
        TransactionType type = txn.getType();
        
        switch (type) {
            case DEPOSIT:
                processDeposit(txn);
                break;
            case WITHDRAWAL:
                processWithdrawal(txn);
                break;
            case TRANSFER:
                processTransfer(txn);
                break;
            case INTEREST:
                processInterest(txn);
                break;
            case FEE:
                processFee(txn);
                break;
            default:
                throw new IllegalArgumentException("Unknown transaction type: " + type);
        }
    }
    ```
    
    After:
    ```java
    public void processTransaction(Transaction txn) {
        switch (txn.getType()) {
            case DEPOSIT -> processDeposit(txn);
            case WITHDRAWAL -> processWithdrawal(txn);
            case TRANSFER -> processTransfer(txn);
            case INTEREST -> processInterest(txn);
            case FEE -> processFee(txn);
        }
        // No default needed - compiler ensures exhaustiveness for enums
    }
    ```
```

---

## 5. Migration Execution Strategy

### 5.1 Migration Sequence

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION EXECUTION SEQUENCE                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week 1-2: Foundation
    ────────────────────
    [ ] Set up Spring Boot project structure
    [ ] Configure build tools (Maven)
    [ ] Set up database connection with HikariCP
    [ ] Implement Anti-Corruption Layer adapters
    [ ] Create API Gateway routing
    
    Week 3-4: Domain Layer
    ──────────────────────
    [ ] Migrate entity classes with JPA annotations
    [ ] Apply pattern matching for instanceof
    [ ] Create repository interfaces
    [ ] Implement value objects
    
    Week 5-6: Service Layer
    ───────────────────────
    [ ] Extract business logic to services
    [ ] Apply switch expressions
    [ ] Implement transaction management
    [ ] Add security annotations
    
    Week 7-8: Presentation Layer
    ────────────────────────────
    [ ] Create REST controllers
    [ ] Implement DTOs with records
    [ ] Apply pattern matching for switch
    [ ] Add OpenAPI documentation
    
    Week 9-10: Integration
    ──────────────────────
    [ ] Configure Strangler Fig routing
    [ ] Implement feature flags
    [ ] Set up CDC for data sync
    [ ] Enable gradual traffic migration
    
    Week 11-12: Validation
    ──────────────────────
    [ ] Run parallel testing
    [ ] Validate data consistency
    [ ] Performance testing
    [ ] Security testing
```

### 5.2 Rollback Procedures

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ROLLBACK PROCEDURES                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Pattern-Level Rollback:
    ───────────────────────
    
    1. Feature Flag Rollback
       - Disable feature flag in configuration
       - Traffic automatically routes to legacy
       - No code deployment required
       - Immediate effect
    
    2. API Gateway Rollback
       - Update routing rules
       - Point all traffic to legacy endpoints
       - Requires gateway config update
       - Effect within seconds
    
    3. Database Rollback
       - Maintain backward-compatible schema
       - Use database views for abstraction
       - CDC can replay changes if needed
       - May require data reconciliation
    
    
    Rollback Decision Matrix:
    ─────────────────────────
    
    Issue Type              Rollback Level       Time to Rollback
    ─────────────────────────────────────────────────────────────
    Minor bug               None (fix forward)   N/A
    Performance issue       Feature flag         < 1 minute
    Data inconsistency      API Gateway          < 5 minutes
    Critical security       Full rollback        < 15 minutes
    Data corruption         Database restore     < 1 hour
```

---

## 6. Related Documents

| Document | Purpose |
|----------|---------|
| TARGET_ARCHITECTURE_DETAILED.md | Target architecture design |
| MODULE_DESIGN.md | Module specifications |
| DATA_MIGRATION_APPROACH.md | Data migration strategy |
| REFACTORING_GUIDELINES.md | Code refactoring guidelines |
| FEATURE_FLAG_STRATEGY.md | Feature flag implementation |

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 2 completion  
**Status:** Approved
