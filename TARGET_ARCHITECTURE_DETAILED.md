# Target Architecture - Detailed Design
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive target architecture design for the Online Banking System modernization. It covers the complete technical architecture including application layers, infrastructure components, security controls, integration patterns, and deployment topology. The target architecture is designed to support scalability, security, maintainability, and compliance requirements.

---

## 1. Architecture Vision

### 1.1 Architecture Principles

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ARCHITECTURE PRINCIPLES                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. Cloud-Native Design
       ────────────────────
       - Containerized deployment (Docker/Kubernetes)
       - Horizontal scalability
       - Infrastructure as Code
       - Immutable infrastructure
    
    2. Security by Design
       ───────────────────
       - Zero-trust architecture
       - Defense in depth
       - Encryption at rest and in transit
       - Principle of least privilege
    
    3. Domain-Driven Design
       ─────────────────────
       - Bounded contexts
       - Ubiquitous language
       - Aggregate roots
       - Domain events
    
    4. API-First Approach
       ───────────────────
       - RESTful APIs
       - OpenAPI specification
       - Versioned endpoints
       - Contract-first design
    
    5. Observability
       ──────────────
       - Structured logging
       - Distributed tracing
       - Metrics collection
       - Health monitoring
    
    6. Resilience
       ──────────────
       - Circuit breakers
       - Retry policies
       - Graceful degradation
       - Bulkhead isolation
```

### 1.2 Technology Stack Summary

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TARGET TECHNOLOGY STACK                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Layer               Technology                  Version
    ─────────────────────────────────────────────────────────────────
    Runtime             Java                        21 LTS
    Framework           Spring Boot                 3.2.x
    Web                 Spring WebMVC               6.1.x
    Security            Spring Security             6.2.x
    Data Access         Spring Data JPA             3.2.x
    ORM                 Hibernate                   6.4.x
    Database            SQL Server                  2022
    JDBC Driver         mssql-jdbc                  12.6.x
    Caching             Redis                       7.x
    Messaging           Apache Kafka                3.6.x (optional)
    API Documentation   SpringDoc OpenAPI           2.3.x
    Build Tool          Maven                       3.9.x
    Container           Docker                      24.x
    Orchestration       Kubernetes                  1.28.x
    CI/CD               GitHub Actions              Latest
    Monitoring          Prometheus + Grafana        Latest
    Logging             ELK Stack                   8.x
```

---

## 2. Logical Architecture

### 2.1 High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    HIGH-LEVEL ARCHITECTURE                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────┐
                              │   CDN / WAF     │
                              │   (CloudFlare)  │
                              └────────┬────────┘
                                       │
                              ┌────────▼────────┐
                              │  Load Balancer  │
                              │   (NGINX/ALB)   │
                              └────────┬────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
    ┌─────────▼─────────┐    ┌─────────▼─────────┐    ┌─────────▼─────────┐
    │   Web Frontend    │    │   API Gateway     │    │   Admin Portal    │
    │   (Thymeleaf/     │    │   (Spring Cloud   │    │   (Internal)      │
    │    React)         │    │    Gateway)       │    │                   │
    └─────────┬─────────┘    └─────────┬─────────┘    └─────────┬─────────┘
              │                        │                        │
              └────────────────────────┼────────────────────────┘
                                       │
                              ┌────────▼────────┐
                              │  Banking API    │
                              │  (Spring Boot)  │
                              └────────┬────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
    ┌─────────▼─────────┐    ┌─────────▼─────────┐    ┌─────────▼─────────┐
    │   SQL Server      │    │   Redis Cache    │    │   Message Queue   │
    │   (Primary DB)    │    │   (Session/Data) │    │   (Kafka/RabbitMQ)│
    └───────────────────┘    └───────────────────┘    └───────────────────┘
```

### 2.2 Layered Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LAYERED ARCHITECTURE                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         PRESENTATION LAYER                                   │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │ Controllers │  │  Thymeleaf  │  │  REST API   │  │  WebSocket  │        │
    │  │             │  │  Templates  │  │  Endpoints  │  │  Handlers   │        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         APPLICATION LAYER                                    │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │  Services   │  │    DTOs     │  │  Mappers    │  │  Validators │        │
    │  │             │  │             │  │             │  │             │        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         DOMAIN LAYER                                         │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │  Entities   │  │  Value      │  │  Domain     │  │  Domain     │        │
    │  │             │  │  Objects    │  │  Services   │  │  Events     │        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         INFRASTRUCTURE LAYER                                 │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │ Repositories│  │  External   │  │  Messaging  │  │  Caching    │        │
    │  │             │  │  Services   │  │             │  │             │        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 2.3 Component Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    COMPONENT ARCHITECTURE                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Banking Application Components:
    ────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         BANKING APPLICATION                                  │
    │                                                                              │
    │  ┌───────────────────────────────────────────────────────────────────────┐  │
    │  │                    PRESENTATION COMPONENTS                             │  │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                 │  │
    │  │  │ AuthController│  │AccountController│ │TransactionController│        │  │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘                 │  │
    │  └───────────────────────────────────────────────────────────────────────┘  │
    │                                                                              │
    │  ┌───────────────────────────────────────────────────────────────────────┐  │
    │  │                    SERVICE COMPONENTS                                  │  │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                 │  │
    │  │  │ AuthService  │  │AccountService │  │TransactionService│            │  │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘                 │  │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                 │  │
    │  │  │ UserService  │  │ AuditService │  │NotificationService│            │  │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘                 │  │
    │  └───────────────────────────────────────────────────────────────────────┘  │
    │                                                                              │
    │  ┌───────────────────────────────────────────────────────────────────────┐  │
    │  │                    DOMAIN COMPONENTS                                   │  │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                 │  │
    │  │  │ User Entity  │  │Account Entity│  │Transaction Entity│             │  │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘                 │  │
    │  │  ┌──────────────┐  ┌──────────────┐                                   │  │
    │  │  │CheckingAccount│ │SavingsAccount│                                   │  │
    │  │  └──────────────┘  └──────────────┘                                   │  │
    │  └───────────────────────────────────────────────────────────────────────┘  │
    │                                                                              │
    │  ┌───────────────────────────────────────────────────────────────────────┐  │
    │  │                    INFRASTRUCTURE COMPONENTS                           │  │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                 │  │
    │  │  │UserRepository│  │AccountRepository│ │TransactionRepository│        │  │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘                 │  │
    │  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐                 │  │
    │  │  │ CacheManager │  │ EmailClient  │  │ AuditLogger  │                 │  │
    │  │  └──────────────┘  └──────────────┘  └──────────────┘                 │  │
    │  └───────────────────────────────────────────────────────────────────────┘  │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Domain Model

### 3.1 Domain Entities

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DOMAIN MODEL                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Entity Relationship Diagram:
    ────────────────────────────
    
    ┌─────────────────────┐
    │       User          │
    ├─────────────────────┤
    │ id: UUID            │
    │ username: String    │
    │ passwordHash: String│
    │ email: String       │
    │ fullName: String    │
    │ status: UserStatus  │
    │ createdAt: Instant  │
    │ updatedAt: Instant  │
    └─────────┬───────────┘
              │ 1
              │
              │ *
    ┌─────────▼───────────┐
    │      Account        │
    ├─────────────────────┤
    │ id: UUID            │
    │ accountNumber: String│
    │ accountType: Type   │
    │ balance: BigDecimal │
    │ currency: Currency  │
    │ status: AcctStatus  │
    │ createdAt: Instant  │
    │ updatedAt: Instant  │
    └─────────┬───────────┘
              │ 1
              │
              │ *
    ┌─────────▼───────────┐
    │    Transaction      │
    ├─────────────────────┤
    │ id: UUID            │
    │ transactionNumber: String│
    │ type: TransactionType│
    │ amount: BigDecimal  │
    │ currency: Currency  │
    │ fromAccount: Account│
    │ toAccount: Account  │
    │ status: TxnStatus   │
    │ timestamp: Instant  │
    │ description: String │
    └─────────────────────┘
    
    
    Inheritance Hierarchy:
    ──────────────────────
    
                    ┌─────────────────────┐
                    │      Account        │
                    │    (Abstract)       │
                    └─────────┬───────────┘
                              │
              ┌───────────────┼───────────────┐
              │               │               │
    ┌─────────▼─────┐ ┌───────▼───────┐ ┌─────▼─────────┐
    │CheckingAccount│ │SavingsAccount │ │MoneyMarket    │
    │               │ │               │ │Account        │
    │ overdraftLimit│ │ interestRate  │ │ interestRate  │
    │               │ │ minBalance    │ │ minBalance    │
    │               │ │               │ │ withdrawLimit │
    └───────────────┘ └───────────────┘ └───────────────┘
```

### 3.2 Entity Classes

```java
// User Entity
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    @Column(nullable = false)
    private String passwordHash;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String fullName;
    
    @Enumerated(EnumType.STRING)
    private UserStatus status = UserStatus.ACTIVE;
    
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Account> accounts = new ArrayList<>();
    
    @CreationTimestamp
    private Instant createdAt;
    
    @UpdateTimestamp
    private Instant updatedAt;
    
    // Getters, setters, equals, hashCode
}

// Account Entity (Abstract)
@Entity
@Table(name = "accounts")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "account_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false, length = 20)
    private String accountNumber;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    private Currency currency = Currency.USD;
    
    @Enumerated(EnumType.STRING)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;
    
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();
    
    @CreationTimestamp
    private Instant createdAt;
    
    @UpdateTimestamp
    private Instant updatedAt;
    
    @Version
    private Long version; // Optimistic locking
    
    // Abstract methods
    public abstract boolean canWithdraw(BigDecimal amount);
    public abstract BigDecimal getAvailableBalance();
}

// CheckingAccount Entity
@Entity
@DiscriminatorValue("CHECKING")
public class CheckingAccount extends Account {
    @Column(precision = 19, scale = 4)
    private BigDecimal overdraftLimit = BigDecimal.ZERO;
    
    @Override
    public boolean canWithdraw(BigDecimal amount) {
        return getBalance().add(overdraftLimit).compareTo(amount) >= 0;
    }
    
    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance().add(overdraftLimit);
    }
}

// SavingsAccount Entity
@Entity
@DiscriminatorValue("SAVINGS")
public class SavingsAccount extends Account {
    @Column(precision = 5, scale = 4)
    private BigDecimal interestRate = new BigDecimal("0.0250"); // 2.5%
    
    @Column(precision = 19, scale = 4)
    private BigDecimal minimumBalance = new BigDecimal("100.00");
    
    @Override
    public boolean canWithdraw(BigDecimal amount) {
        return getBalance().subtract(amount).compareTo(minimumBalance) >= 0;
    }
    
    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance().subtract(minimumBalance).max(BigDecimal.ZERO);
    }
}

// Transaction Entity
@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(unique = true, nullable = false, length = 30)
    private String transactionNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;
    
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    private Currency currency = Currency.USD;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id")
    private Account fromAccount;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id")
    private Account toAccount;
    
    @Enumerated(EnumType.STRING)
    private TransactionStatus status = TransactionStatus.PENDING;
    
    @Column(nullable = false)
    private Instant timestamp;
    
    @Column(length = 500)
    private String description;
    
    @Column(length = 100)
    private String referenceNumber;
    
    // Audit fields
    @CreationTimestamp
    private Instant createdAt;
}
```

### 3.3 Value Objects and Enums

```java
// Enums
public enum UserStatus {
    ACTIVE, INACTIVE, LOCKED, PENDING_VERIFICATION
}

public enum AccountStatus {
    ACTIVE, INACTIVE, FROZEN, CLOSED
}

public enum TransactionType {
    DEPOSIT, WITHDRAWAL, TRANSFER, INTEREST, FEE
}

public enum TransactionStatus {
    PENDING, COMPLETED, FAILED, REVERSED
}

public enum Currency {
    USD, EUR, GBP, CAD
}

// Value Objects
public record Money(BigDecimal amount, Currency currency) {
    public Money {
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
    }
    
    public Money add(Money other) {
        validateSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }
    
    public Money subtract(Money other) {
        validateSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }
    
    private void validateSameCurrency(Money other) {
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException("Currency mismatch");
        }
    }
}

public record AccountNumber(String value) {
    private static final Pattern PATTERN = Pattern.compile("^[A-Z]{2}\\d{16}$");
    
    public AccountNumber {
        Objects.requireNonNull(value, "Account number cannot be null");
        if (!PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Invalid account number format");
        }
    }
}
```

---

## 4. API Architecture

### 4.1 REST API Design

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    REST API DESIGN                                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    API Versioning Strategy: URI Path Versioning
    ─────────────────────────────────────────────
    
    Base URL: /api/v1
    
    
    Authentication Endpoints:
    ─────────────────────────
    
    POST   /api/v1/auth/login           Login user
    POST   /api/v1/auth/logout          Logout user
    POST   /api/v1/auth/register        Register new user
    POST   /api/v1/auth/refresh         Refresh access token
    POST   /api/v1/auth/password/reset  Request password reset
    PUT    /api/v1/auth/password        Change password
    
    
    User Endpoints:
    ───────────────
    
    GET    /api/v1/users/me             Get current user profile
    PUT    /api/v1/users/me             Update current user profile
    GET    /api/v1/users/{id}           Get user by ID (admin)
    GET    /api/v1/users                List users (admin)
    
    
    Account Endpoints:
    ──────────────────
    
    GET    /api/v1/accounts             List user's accounts
    GET    /api/v1/accounts/{id}        Get account details
    POST   /api/v1/accounts             Create new account
    PUT    /api/v1/accounts/{id}        Update account
    DELETE /api/v1/accounts/{id}        Close account
    GET    /api/v1/accounts/{id}/balance Get account balance
    
    
    Transaction Endpoints:
    ──────────────────────
    
    GET    /api/v1/transactions                    List transactions
    GET    /api/v1/transactions/{id}               Get transaction details
    POST   /api/v1/transactions/deposit            Make deposit
    POST   /api/v1/transactions/withdraw           Make withdrawal
    POST   /api/v1/transactions/transfer           Make transfer
    GET    /api/v1/accounts/{id}/transactions      Get account transactions
    
    
    Query Parameters (Pagination & Filtering):
    ──────────────────────────────────────────
    
    ?page=0&size=20&sort=timestamp,desc
    ?fromDate=2026-01-01&toDate=2026-01-31
    ?type=DEPOSIT,WITHDRAWAL
    ?minAmount=100&maxAmount=1000
```

### 4.2 API Response Format

```json
// Success Response
{
    "status": "success",
    "data": {
        "id": "550e8400-e29b-41d4-a716-446655440000",
        "accountNumber": "US1234567890123456",
        "accountType": "CHECKING",
        "balance": 5000.00,
        "currency": "USD",
        "status": "ACTIVE"
    },
    "meta": {
        "timestamp": "2026-01-30T10:30:00Z",
        "requestId": "req-abc123"
    }
}

// Paginated Response
{
    "status": "success",
    "data": [
        { "id": "...", "transactionNumber": "TXN001", ... },
        { "id": "...", "transactionNumber": "TXN002", ... }
    ],
    "pagination": {
        "page": 0,
        "size": 20,
        "totalElements": 150,
        "totalPages": 8,
        "hasNext": true,
        "hasPrevious": false
    },
    "meta": {
        "timestamp": "2026-01-30T10:30:00Z",
        "requestId": "req-abc123"
    }
}

// Error Response
{
    "status": "error",
    "error": {
        "code": "INSUFFICIENT_FUNDS",
        "message": "Insufficient funds for withdrawal",
        "details": {
            "availableBalance": 500.00,
            "requestedAmount": 1000.00
        }
    },
    "meta": {
        "timestamp": "2026-01-30T10:30:00Z",
        "requestId": "req-abc123"
    }
}
```

### 4.3 OpenAPI Specification

```yaml
openapi: 3.0.3
info:
  title: Online Banking API
  description: RESTful API for Online Banking System
  version: 1.0.0
  contact:
    name: API Support
    email: api-support@bankofj.com

servers:
  - url: https://api.bankofj.com/api/v1
    description: Production
  - url: https://api-staging.bankofj.com/api/v1
    description: Staging

security:
  - bearerAuth: []

paths:
  /accounts:
    get:
      summary: List user accounts
      operationId: listAccounts
      tags:
        - Accounts
      responses:
        '200':
          description: List of accounts
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/AccountListResponse'
    post:
      summary: Create new account
      operationId: createAccount
      tags:
        - Accounts
      requestBody:
        required: true
        content:
          application/json:
            schema:
              $ref: '#/components/schemas/CreateAccountRequest'
      responses:
        '201':
          description: Account created
          content:
            application/json:
              schema:
                $ref: '#/components/schemas/AccountResponse'

components:
  securitySchemes:
    bearerAuth:
      type: http
      scheme: bearer
      bearerFormat: JWT

  schemas:
    Account:
      type: object
      properties:
        id:
          type: string
          format: uuid
        accountNumber:
          type: string
        accountType:
          type: string
          enum: [CHECKING, SAVINGS]
        balance:
          type: number
          format: decimal
        currency:
          type: string
          enum: [USD, EUR, GBP, CAD]
        status:
          type: string
          enum: [ACTIVE, INACTIVE, FROZEN, CLOSED]
```

---

## 5. Security Architecture

### 5.1 Security Layers

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SECURITY ARCHITECTURE                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Defense in Depth:
    ──────────────────
    
    Layer 1: Network Security
    ─────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - WAF (Web Application Firewall)                                           │
    │  - DDoS Protection                                                          │
    │  - TLS 1.3 Encryption                                                       │
    │  - IP Whitelisting (Admin)                                                  │
    │  - Rate Limiting                                                            │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
    Layer 2: Application Security
    ─────────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - JWT Authentication                                                       │
    │  - OAuth 2.0 / OIDC                                                         │
    │  - RBAC Authorization                                                       │
    │  - CSRF Protection                                                          │
    │  - Input Validation                                                         │
    │  - Output Encoding                                                          │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
    Layer 3: Data Security
    ──────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Encryption at Rest (AES-256)                                             │
    │  - Encryption in Transit (TLS)                                              │
    │  - Data Masking (PII)                                                       │
    │  - Secure Key Management                                                    │
    │  - Database Encryption                                                      │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         ▼
    Layer 4: Audit & Monitoring
    ───────────────────────────
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  - Audit Logging                                                            │
    │  - Security Event Monitoring                                                │
    │  - Intrusion Detection                                                      │
    │  - Anomaly Detection                                                        │
    │  - Compliance Reporting                                                     │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Authentication Flow

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JWT AUTHENTICATION FLOW                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Login Flow:
    ───────────
    
    ┌────────┐     1. POST /auth/login      ┌────────────┐
    │ Client │ ─────────────────────────────▶│ Auth Server│
    │        │     {username, password}      │            │
    └────────┘                               └─────┬──────┘
         │                                         │
         │                                         │ 2. Validate credentials
         │                                         │    Hash password (BCrypt)
         │                                         │    Check against DB
         │                                         │
         │     3. Return tokens                    │
         │◀────────────────────────────────────────┘
         │     {accessToken, refreshToken}
         │
         │
    ┌────────┐     4. GET /api/v1/accounts  ┌────────────┐
    │ Client │ ─────────────────────────────▶│ API Server │
    │        │     Authorization: Bearer xxx │            │
    └────────┘                               └─────┬──────┘
         │                                         │
         │                                         │ 5. Validate JWT
         │                                         │    Check signature
         │                                         │    Check expiration
         │                                         │    Extract claims
         │                                         │
         │     6. Return data                      │
         │◀────────────────────────────────────────┘
    
    
    Token Structure:
    ────────────────
    
    Access Token (JWT):
    {
        "header": {
            "alg": "RS256",
            "typ": "JWT"
        },
        "payload": {
            "sub": "user-uuid",
            "username": "john.doe",
            "roles": ["ROLE_USER"],
            "iat": 1706608200,
            "exp": 1706611800,  // 1 hour
            "iss": "bankofj.com"
        },
        "signature": "..."
    }
    
    Refresh Token:
    - Opaque token stored in Redis
    - 7-day expiration
    - Single use (rotated on refresh)
```

### 5.3 Spring Security Configuration

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/**").authenticated()
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                .accessDeniedHandler(new CustomAccessDeniedHandler())
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.deny())
                .contentSecurityPolicy(csp -> 
                    csp.policyDirectives("default-src 'self'"))
                .httpStrictTransportSecurity(hsts -> 
                    hsts.includeSubDomains(true).maxAgeInSeconds(31536000))
            )
            .build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("https://bankofj.com"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setExposedHeaders(List.of("X-Request-Id"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

---

## 6. Data Architecture

### 6.1 Database Schema

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DATABASE SCHEMA                                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Target Schema (SQL Server):
    ───────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              users                                           │
    ├─────────────────────────────────────────────────────────────────────────────┤
    │ id                 UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID()          │
    │ username           NVARCHAR(50)        NOT NULL UNIQUE                      │
    │ password_hash      NVARCHAR(255)       NOT NULL                             │
    │ email              NVARCHAR(255)       NOT NULL UNIQUE                      │
    │ full_name          NVARCHAR(100)       NOT NULL                             │
    │ status             NVARCHAR(20)        NOT NULL DEFAULT 'ACTIVE'            │
    │ failed_login_count INT                 NOT NULL DEFAULT 0                   │
    │ last_login_at      DATETIME2                                                │
    │ created_at         DATETIME2           NOT NULL DEFAULT GETUTCDATE()        │
    │ updated_at         DATETIME2           NOT NULL DEFAULT GETUTCDATE()        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         │ 1:N
                                         ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              accounts                                        │
    ├─────────────────────────────────────────────────────────────────────────────┤
    │ id                 UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID()          │
    │ account_number     NVARCHAR(20)        NOT NULL UNIQUE                      │
    │ account_type       NVARCHAR(20)        NOT NULL                             │
    │ balance            DECIMAL(19,4)       NOT NULL DEFAULT 0                   │
    │ currency           NVARCHAR(3)         NOT NULL DEFAULT 'USD'               │
    │ status             NVARCHAR(20)        NOT NULL DEFAULT 'ACTIVE'            │
    │ user_id            UNIQUEIDENTIFIER    NOT NULL REFERENCES users(id)        │
    │ overdraft_limit    DECIMAL(19,4)       NULL                                 │
    │ interest_rate      DECIMAL(5,4)        NULL                                 │
    │ minimum_balance    DECIMAL(19,4)       NULL                                 │
    │ version            BIGINT              NOT NULL DEFAULT 0                   │
    │ created_at         DATETIME2           NOT NULL DEFAULT GETUTCDATE()        │
    │ updated_at         DATETIME2           NOT NULL DEFAULT GETUTCDATE()        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                         │
                                         │ 1:N
                                         ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                            transactions                                      │
    ├─────────────────────────────────────────────────────────────────────────────┤
    │ id                 UNIQUEIDENTIFIER    PRIMARY KEY DEFAULT NEWID()          │
    │ transaction_number NVARCHAR(30)        NOT NULL UNIQUE                      │
    │ type               NVARCHAR(20)        NOT NULL                             │
    │ amount             DECIMAL(19,4)       NOT NULL                             │
    │ currency           NVARCHAR(3)         NOT NULL DEFAULT 'USD'               │
    │ from_account_id    UNIQUEIDENTIFIER    NULL REFERENCES accounts(id)         │
    │ to_account_id      UNIQUEIDENTIFIER    NULL REFERENCES accounts(id)         │
    │ status             NVARCHAR(20)        NOT NULL DEFAULT 'PENDING'           │
    │ timestamp          DATETIME2           NOT NULL                             │
    │ description        NVARCHAR(500)       NULL                                 │
    │ reference_number   NVARCHAR(100)       NULL                                 │
    │ created_at         DATETIME2           NOT NULL DEFAULT GETUTCDATE()        │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Indexes:
    ────────
    
    CREATE INDEX IX_accounts_user_id ON accounts(user_id);
    CREATE INDEX IX_accounts_status ON accounts(status) WHERE status = 'ACTIVE';
    CREATE INDEX IX_transactions_from_account ON transactions(from_account_id);
    CREATE INDEX IX_transactions_to_account ON transactions(to_account_id);
    CREATE INDEX IX_transactions_timestamp ON transactions(timestamp DESC);
    CREATE INDEX IX_transactions_type_status ON transactions(type, status);
```

### 6.2 Caching Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CACHING STRATEGY                                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Cache Layers:
    ─────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         APPLICATION                                          │
    │                                                                              │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    L1: Local Cache (Caffeine)                        │    │
    │  │  - User sessions                                                     │    │
    │  │  - Configuration                                                     │    │
    │  │  - Static reference data                                             │    │
    │  │  - TTL: 5 minutes                                                    │    │
    │  │  - Max size: 1000 entries                                            │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                              │                                               │
    │                              ▼                                               │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    L2: Distributed Cache (Redis)                     │    │
    │  │  - User profiles                                                     │    │
    │  │  - Account balances                                                  │    │
    │  │  - Session data                                                      │    │
    │  │  - Rate limiting counters                                            │    │
    │  │  - TTL: 15-60 minutes                                                │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                              │                                               │
    │                              ▼                                               │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    L3: Database (SQL Server)                         │    │
    │  │  - Source of truth                                                   │    │
    │  │  - Persistent storage                                                │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Cache Configuration:
    ────────────────────
    
    ```java
    @Configuration
    @EnableCaching
    public class CacheConfig {
        
        @Bean
        public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
            RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(15))
                .serializeKeysWith(
                    RedisSerializationContext.SerializationPair.fromSerializer(
                        new StringRedisSerializer()))
                .serializeValuesWith(
                    RedisSerializationContext.SerializationPair.fromSerializer(
                        new GenericJackson2JsonRedisSerializer()));
            
            Map<String, RedisCacheConfiguration> cacheConfigurations = Map.of(
                "users", config.entryTtl(Duration.ofMinutes(30)),
                "accounts", config.entryTtl(Duration.ofMinutes(5)),
                "balances", config.entryTtl(Duration.ofMinutes(1))
            );
            
            return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(config)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
        }
    }
    ```
    
    
    Cache Usage:
    ────────────
    
    ```java
    @Service
    public class AccountService {
        
        @Cacheable(value = "accounts", key = "#accountId")
        public Account getAccount(UUID accountId) {
            return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        }
        
        @CacheEvict(value = "accounts", key = "#account.id")
        @CachePut(value = "balances", key = "#account.id")
        public Account updateBalance(Account account, BigDecimal newBalance) {
            account.setBalance(newBalance);
            return accountRepository.save(account);
        }
        
        @CacheEvict(value = {"accounts", "balances"}, key = "#accountId")
        public void closeAccount(UUID accountId) {
            // Close account logic
        }
    }
    ```
```

---

## 7. Infrastructure Architecture

### 7.1 Deployment Topology

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPLOYMENT TOPOLOGY                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Production Environment:
    ───────────────────────
    
                              ┌─────────────────┐
                              │   CloudFlare    │
                              │   (CDN + WAF)   │
                              └────────┬────────┘
                                       │
                              ┌────────▼────────┐
                              │  AWS ALB        │
                              │  (Load Balancer)│
                              └────────┬────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
    ┌─────────▼─────────┐    ┌─────────▼─────────┐    ┌─────────▼─────────┐
    │   AZ-1            │    │   AZ-2            │    │   AZ-3            │
    │                   │    │                   │    │                   │
    │ ┌───────────────┐ │    │ ┌───────────────┐ │    │ ┌───────────────┐ │
    │ │ EKS Node      │ │    │ │ EKS Node      │ │    │ │ EKS Node      │ │
    │ │ ┌───────────┐ │ │    │ │ ┌───────────┐ │ │    │ │ ┌───────────┐ │ │
    │ │ │ Pod x 2   │ │ │    │ │ │ Pod x 2   │ │ │    │ │ │ Pod x 2   │ │ │
    │ │ │ Banking   │ │ │    │ │ │ Banking   │ │ │    │ │ │ Banking   │ │ │
    │ │ │ App       │ │ │    │ │ │ App       │ │ │    │ │ │ App       │ │ │
    │ │ └───────────┘ │ │    │ │ └───────────┘ │ │    │ │ └───────────┘ │ │
    │ └───────────────┘ │    │ └───────────────┘ │    │ └───────────────┘ │
    └───────────────────┘    └───────────────────┘    └───────────────────┘
              │                        │                        │
              └────────────────────────┼────────────────────────┘
                                       │
              ┌────────────────────────┼────────────────────────┐
              │                        │                        │
    ┌─────────▼─────────┐    ┌─────────▼─────────┐    ┌─────────▼─────────┐
    │   RDS SQL Server  │    │   ElastiCache     │    │   Amazon MSK      │
    │   (Multi-AZ)      │    │   (Redis Cluster) │    │   (Kafka)         │
    │                   │    │                   │    │                   │
    │   Primary + Read  │    │   3-node cluster  │    │   3-broker        │
    │   Replica         │    │                   │    │   cluster         │
    └───────────────────┘    └───────────────────┘    └───────────────────┘
    
    
    Kubernetes Resources:
    ─────────────────────
    
    Namespace: banking-prod
    
    Deployments:
    - banking-api (6 replicas, 3 AZs)
    - banking-worker (3 replicas)
    
    Services:
    - banking-api-svc (ClusterIP)
    - banking-api-external (LoadBalancer)
    
    ConfigMaps:
    - banking-config
    - banking-env
    
    Secrets:
    - banking-secrets (AWS Secrets Manager)
    - db-credentials
    - jwt-keys
    
    HPA:
    - Min: 6, Max: 20
    - CPU target: 70%
    - Memory target: 80%
```

### 7.2 Kubernetes Manifests

```yaml
# deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: banking-api
  namespace: banking-prod
  labels:
    app: banking-api
    version: v1
spec:
  replicas: 6
  selector:
    matchLabels:
      app: banking-api
  template:
    metadata:
      labels:
        app: banking-api
        version: v1
      annotations:
        prometheus.io/scrape: "true"
        prometheus.io/port: "8080"
        prometheus.io/path: "/actuator/prometheus"
    spec:
      serviceAccountName: banking-api
      topologySpreadConstraints:
        - maxSkew: 1
          topologyKey: topology.kubernetes.io/zone
          whenUnsatisfiable: DoNotSchedule
          labelSelector:
            matchLabels:
              app: banking-api
      containers:
        - name: banking-api
          image: banking-api:1.0.0
          ports:
            - containerPort: 8080
              name: http
          env:
            - name: SPRING_PROFILES_ACTIVE
              value: "prod"
            - name: JAVA_OPTS
              value: "-XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Xms512m -Xmx2g"
          envFrom:
            - configMapRef:
                name: banking-config
            - secretRef:
                name: banking-secrets
          resources:
            requests:
              cpu: "500m"
              memory: "1Gi"
            limits:
              cpu: "2000m"
              memory: "2Gi"
          livenessProbe:
            httpGet:
              path: /actuator/health/liveness
              port: 8080
            initialDelaySeconds: 60
            periodSeconds: 10
            failureThreshold: 3
          readinessProbe:
            httpGet:
              path: /actuator/health/readiness
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 5
            failureThreshold: 3
          volumeMounts:
            - name: tmp
              mountPath: /tmp
      volumes:
        - name: tmp
          emptyDir: {}

---
# service.yaml
apiVersion: v1
kind: Service
metadata:
  name: banking-api-svc
  namespace: banking-prod
spec:
  selector:
    app: banking-api
  ports:
    - port: 80
      targetPort: 8080
      protocol: TCP
  type: ClusterIP

---
# hpa.yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: banking-api-hpa
  namespace: banking-prod
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: banking-api
  minReplicas: 6
  maxReplicas: 20
  metrics:
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70
    - type: Resource
      resource:
        name: memory
        target:
          type: Utilization
          averageUtilization: 80
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 60
      policies:
        - type: Pods
          value: 2
          periodSeconds: 60
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
        - type: Pods
          value: 1
          periodSeconds: 120
```

---

## 8. Observability Architecture

### 8.1 Monitoring Stack

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    OBSERVABILITY ARCHITECTURE                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Three Pillars of Observability:
    ───────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              METRICS                                         │
    │                                                                              │
    │  Application ──▶ Micrometer ──▶ Prometheus ──▶ Grafana                      │
    │                                                                              │
    │  Key Metrics:                                                                │
    │  - Request rate, latency, error rate (RED)                                  │
    │  - JVM memory, GC, threads                                                  │
    │  - Database connection pool                                                 │
    │  - Cache hit/miss ratio                                                     │
    │  - Business metrics (transactions/min)                                      │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              LOGGING                                         │
    │                                                                              │
    │  Application ──▶ Logback ──▶ Filebeat ──▶ Elasticsearch ──▶ Kibana         │
    │                                                                              │
    │  Log Format (JSON):                                                          │
    │  {                                                                           │
    │    "timestamp": "2026-01-30T10:30:00Z",                                      │
    │    "level": "INFO",                                                          │
    │    "logger": "com.banking.service.AccountService",                          │
    │    "message": "Account created",                                             │
    │    "traceId": "abc123",                                                      │
    │    "spanId": "def456",                                                       │
    │    "userId": "user-uuid",                                                    │
    │    "accountId": "account-uuid"                                               │
    │  }                                                                           │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                              TRACING                                         │
    │                                                                              │
    │  Application ──▶ Micrometer Tracing ──▶ Zipkin/Jaeger                       │
    │                                                                              │
    │  Trace Flow:                                                                 │
    │  Client ──▶ API Gateway ──▶ Banking API ──▶ Database                        │
    │    │           │              │               │                              │
    │    └───────────┴──────────────┴───────────────┘                              │
    │              Distributed Trace (same traceId)                                │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 8.2 Alerting Rules

```yaml
# prometheus-alerts.yaml
groups:
  - name: banking-alerts
    rules:
      # High Error Rate
      - alert: HighErrorRate
        expr: |
          sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) 
          / sum(rate(http_server_requests_seconds_count[5m])) > 0.05
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected (> 5%)"
          description: "Error rate is {{ $value | humanizePercentage }}"
          
      # Slow Response Time
      - alert: SlowResponseTime
        expr: |
          histogram_quantile(0.99, 
            sum(rate(http_server_requests_seconds_bucket[5m])) by (le)
          ) > 2
        for: 5m
        labels:
          severity: warning
        annotations:
          summary: "P99 response time exceeds 2 seconds"
          
      # Database Connection Pool Exhaustion
      - alert: DBConnectionPoolExhausted
        expr: |
          hikaricp_connections_active / hikaricp_connections_max > 0.9
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "Database connection pool near exhaustion"
          
      # High Memory Usage
      - alert: HighMemoryUsage
        expr: |
          jvm_memory_used_bytes{area="heap"} 
          / jvm_memory_max_bytes{area="heap"} > 0.85
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "JVM heap memory usage above 85%"
          
      # Pod Restart
      - alert: PodRestarting
        expr: |
          increase(kube_pod_container_status_restarts_total{
            namespace="banking-prod"
          }[1h]) > 3
        labels:
          severity: warning
        annotations:
          summary: "Pod {{ $labels.pod }} restarting frequently"
```

---

## 9. Related Documents

| Document | Purpose |
|----------|---------|
| CURRENT_STATE_ARCHITECTURE.md | Current architecture analysis |
| MODULE_DESIGN.md | Detailed module specifications |
| MIGRATION_PATTERNS.md | Migration patterns and strategies |
| CONTAINER_STRATEGY.md | Container and orchestration details |
| DATA_MIGRATION_APPROACH.md | Data migration planning |

---

## 10. Appendix

### 10.1 Technology Decision Records

```
TDR-001: Java 21 LTS
────────────────────
Decision: Use Java 21 LTS as target runtime
Rationale: 
- Long-term support until 2031
- Virtual threads for improved concurrency
- Pattern matching and record patterns
- Improved performance
Alternatives Considered: Java 17 LTS (shorter support window)

TDR-002: Spring Boot 3.2.x
──────────────────────────
Decision: Use Spring Boot 3.2.x as application framework
Rationale:
- Native Jakarta EE 10 support
- Improved observability features
- GraalVM native image support
- Active community and support
Alternatives Considered: Quarkus, Micronaut

TDR-003: SQL Server (Retained)
──────────────────────────────
Decision: Retain SQL Server as primary database
Rationale:
- Existing data and schema
- Organizational expertise
- Licensing already in place
- Minimal migration risk
Alternatives Considered: PostgreSQL, MySQL

TDR-004: Redis for Caching
──────────────────────────
Decision: Use Redis for distributed caching
Rationale:
- Industry standard
- High performance
- Rich data structures
- Session management support
Alternatives Considered: Hazelcast, Memcached
```

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 1 completion  
**Status:** Approved
