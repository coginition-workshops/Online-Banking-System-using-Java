# Module Boundaries and New Language Features Plan
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document defines the module boundaries for the modernized Online Banking System and outlines the plan for adopting Java 21 language features. Clear module boundaries ensure loose coupling and high cohesion, while new language features improve code quality, performance, and maintainability.

---

## 1. Module Boundaries

### 1.1 Module Overview

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE BOUNDARY ARCHITECTURE                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module Structure:
    ─────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         BANKING APPLICATION                                  │
    │                                                                              │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    PRESENTATION BOUNDARY                             │    │
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                  │    │
    │  │  │ REST API    │  │ Web UI      │  │ Admin UI    │                  │    │
    │  │  │ Controllers │  │ (Future)    │  │ (Future)    │                  │    │
    │  │  └─────────────┘  └─────────────┘  └─────────────┘                  │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │                                    ▼                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    APPLICATION BOUNDARY                              │    │
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                  │    │
    │  │  │ Auth        │  │ Account     │  │ Transaction │                  │    │
    │  │  │ Service     │  │ Service     │  │ Service     │                  │    │
    │  │  └─────────────┘  └─────────────┘  └─────────────┘                  │    │
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                  │    │
    │  │  │ User        │  │ Notification│  │ Audit       │                  │    │
    │  │  │ Service     │  │ Service     │  │ Service     │                  │    │
    │  │  └─────────────┘  └─────────────┘  └─────────────┘                  │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │                                    ▼                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    DOMAIN BOUNDARY                                   │    │
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                  │    │
    │  │  │ User        │  │ Account     │  │ Transaction │                  │    │
    │  │  │ Aggregate   │  │ Aggregate   │  │ Aggregate   │                  │    │
    │  │  └─────────────┘  └─────────────┘  └─────────────┘                  │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                    │                                         │
    │                                    ▼                                         │
    │  ┌─────────────────────────────────────────────────────────────────────┐    │
    │  │                    INFRASTRUCTURE BOUNDARY                           │    │
    │  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                  │    │
    │  │  │ Persistence │  │ Messaging   │  │ External    │                  │    │
    │  │  │ (JPA)       │  │ (Events)    │  │ Services    │                  │    │
    │  │  └─────────────┘  └─────────────┘  └─────────────┘                  │    │
    │  └─────────────────────────────────────────────────────────────────────┘    │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Bounded Contexts

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BOUNDED CONTEXTS                                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Context 1: Identity & Access Management
    ───────────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  IDENTITY CONTEXT                                                            │
    │                                                                              │
    │  Aggregates:                                                                 │
    │  - User (root)                                                               │
    │  - Credentials                                                               │
    │  - Session                                                                   │
    │                                                                              │
    │  Services:                                                                   │
    │  - AuthenticationService                                                     │
    │  - UserService                                                               │
    │  - TokenService                                                              │
    │                                                                              │
    │  Events Published:                                                           │
    │  - UserRegistered                                                            │
    │  - UserAuthenticated                                                         │
    │  - PasswordChanged                                                           │
    │  - SessionExpired                                                            │
    │                                                                              │
    │  External Dependencies:                                                      │
    │  - None (core context)                                                       │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Context 2: Account Management
    ─────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  ACCOUNT CONTEXT                                                             │
    │                                                                              │
    │  Aggregates:                                                                 │
    │  - Account (root)                                                            │
    │    - CheckingAccount                                                         │
    │    - SavingsAccount                                                          │
    │    - MoneyMarketAccount                                                      │
    │                                                                              │
    │  Services:                                                                   │
    │  - AccountService                                                            │
    │  - BalanceService                                                            │
    │  - InterestCalculationService                                                │
    │                                                                              │
    │  Events Published:                                                           │
    │  - AccountCreated                                                            │
    │  - AccountClosed                                                             │
    │  - BalanceUpdated                                                            │
    │  - AccountFrozen                                                             │
    │                                                                              │
    │  External Dependencies:                                                      │
    │  - Identity Context (user reference)                                         │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Context 3: Transaction Processing
    ─────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  TRANSACTION CONTEXT                                                         │
    │                                                                              │
    │  Aggregates:                                                                 │
    │  - Transaction (root)                                                        │
    │    - Deposit                                                                 │
    │    - Withdrawal                                                              │
    │    - Transfer                                                                │
    │                                                                              │
    │  Services:                                                                   │
    │  - TransactionService                                                        │
    │  - TransferService                                                           │
    │  - TransactionHistoryService                                                 │
    │                                                                              │
    │  Events Published:                                                           │
    │  - TransactionInitiated                                                      │
    │  - TransactionCompleted                                                      │
    │  - TransactionFailed                                                         │
    │  - TransactionReversed                                                       │
    │                                                                              │
    │  External Dependencies:                                                      │
    │  - Account Context (balance operations)                                      │
    │  - Notification Context (alerts)                                             │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Context 4: Notification
    ───────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  NOTIFICATION CONTEXT                                                        │
    │                                                                              │
    │  Aggregates:                                                                 │
    │  - Notification (root)                                                       │
    │  - NotificationPreference                                                    │
    │  - NotificationTemplate                                                      │
    │                                                                              │
    │  Services:                                                                   │
    │  - NotificationService                                                       │
    │  - EmailService                                                              │
    │  - SmsService                                                                │
    │                                                                              │
    │  Events Consumed:                                                            │
    │  - TransactionCompleted                                                      │
    │  - AccountCreated                                                            │
    │  - PasswordChanged                                                           │
    │                                                                              │
    │  External Dependencies:                                                      │
    │  - Email Provider (SMTP)                                                     │
    │  - SMS Provider (Twilio)                                                     │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
    
    
    Context 5: Audit & Compliance
    ─────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │  AUDIT CONTEXT                                                               │
    │                                                                              │
    │  Aggregates:                                                                 │
    │  - AuditLog (root)                                                           │
    │  - AuditTrail                                                                │
    │                                                                              │
    │  Services:                                                                   │
    │  - AuditService                                                              │
    │  - ComplianceReportService                                                   │
    │                                                                              │
    │  Events Consumed:                                                            │
    │  - All domain events (cross-cutting)                                         │
    │                                                                              │
    │  External Dependencies:                                                      │
    │  - None (receives events only)                                               │
    │                                                                              │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 1.3 Module Package Structure

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PACKAGE STRUCTURE                                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    com.bankofj.banking/
    │
    ├── common/                          # Shared Module
    │   ├── config/                      # Configuration classes
    │   │   ├── SecurityConfig.java
    │   │   ├── CacheConfig.java
    │   │   └── AsyncConfig.java
    │   ├── dto/                         # Shared DTOs
    │   │   ├── ApiResponse.java
    │   │   ├── ErrorResponse.java
    │   │   └── PagedResponse.java
    │   ├── exception/                   # Exception classes
    │   │   ├── BaseException.java
    │   │   ├── ResourceNotFoundException.java
    │   │   ├── ValidationException.java
    │   │   └── GlobalExceptionHandler.java
    │   ├── security/                    # Security utilities
    │   │   ├── JwtTokenProvider.java
    │   │   ├── JwtAuthenticationFilter.java
    │   │   └── SecurityUtils.java
    │   ├── util/                        # Utility classes
    │   │   ├── DateTimeUtils.java
    │   │   └── MoneyUtils.java
    │   └── validation/                  # Validation utilities
    │       └── ValidationUtils.java
    │
    ├── auth/                            # Authentication Module
    │   ├── api/                         # REST controllers
    │   │   └── AuthController.java
    │   ├── dto/                         # Auth-specific DTOs
    │   │   ├── LoginRequest.java
    │   │   ├── LoginResponse.java
    │   │   ├── RegisterRequest.java
    │   │   └── RefreshTokenRequest.java
    │   ├── service/                     # Auth services
    │   │   ├── AuthenticationService.java
    │   │   └── TokenService.java
    │   └── event/                       # Auth events
    │       ├── LoginSuccessEvent.java
    │       └── LoginFailureEvent.java
    │
    ├── user/                            # User Module
    │   ├── api/                         # REST controllers
    │   │   └── UserController.java
    │   ├── domain/                      # Domain entities
    │   │   ├── User.java
    │   │   ├── UserStatus.java
    │   │   └── Role.java
    │   ├── dto/                         # User DTOs
    │   │   ├── UserDto.java
    │   │   ├── CreateUserRequest.java
    │   │   └── UpdateUserRequest.java
    │   ├── repository/                  # Data access
    │   │   └── UserRepository.java
    │   ├── service/                     # User services
    │   │   ├── UserService.java
    │   │   └── UserServiceImpl.java
    │   └── event/                       # User events
    │       └── UserRegisteredEvent.java
    │
    ├── account/                         # Account Module
    │   ├── api/                         # REST controllers
    │   │   └── AccountController.java
    │   ├── domain/                      # Domain entities
    │   │   ├── Account.java
    │   │   ├── CheckingAccount.java
    │   │   ├── SavingsAccount.java
    │   │   ├── MoneyMarketAccount.java
    │   │   ├── AccountType.java
    │   │   ├── AccountStatus.java
    │   │   └── Currency.java
    │   ├── dto/                         # Account DTOs
    │   │   ├── AccountDto.java
    │   │   ├── CreateAccountRequest.java
    │   │   └── AccountSummaryDto.java
    │   ├── repository/                  # Data access
    │   │   └── AccountRepository.java
    │   ├── service/                     # Account services
    │   │   ├── AccountService.java
    │   │   └── AccountServiceImpl.java
    │   └── event/                       # Account events
    │       ├── AccountCreatedEvent.java
    │       └── BalanceUpdatedEvent.java
    │
    ├── transaction/                     # Transaction Module
    │   ├── api/                         # REST controllers
    │   │   └── TransactionController.java
    │   ├── domain/                      # Domain entities
    │   │   ├── Transaction.java
    │   │   ├── TransactionType.java
    │   │   └── TransactionStatus.java
    │   ├── dto/                         # Transaction DTOs
    │   │   ├── TransactionDto.java
    │   │   ├── DepositRequest.java
    │   │   ├── WithdrawRequest.java
    │   │   └── TransferRequest.java
    │   ├── repository/                  # Data access
    │   │   └── TransactionRepository.java
    │   ├── service/                     # Transaction services
    │   │   ├── TransactionService.java
    │   │   └── TransactionServiceImpl.java
    │   └── event/                       # Transaction events
    │       └── TransactionCompletedEvent.java
    │
    ├── notification/                    # Notification Module
    │   ├── domain/                      # Domain entities
    │   │   ├── Notification.java
    │   │   ├── NotificationType.java
    │   │   └── NotificationStatus.java
    │   ├── dto/                         # Notification DTOs
    │   │   └── NotificationDto.java
    │   ├── repository/                  # Data access
    │   │   └── NotificationRepository.java
    │   ├── service/                     # Notification services
    │   │   ├── NotificationService.java
    │   │   ├── EmailService.java
    │   │   └── SmsService.java
    │   └── listener/                    # Event listeners
    │       └── TransactionEventListener.java
    │
    └── audit/                           # Audit Module
        ├── domain/                      # Domain entities
        │   ├── AuditLog.java
        │   ├── AuditEventType.java
        │   └── AuditAction.java
        ├── repository/                  # Data access
        │   └── AuditLogRepository.java
        ├── service/                     # Audit services
        │   ├── AuditService.java
        │   └── AuditServiceImpl.java
        └── aspect/                      # AOP aspects
            └── AuditAspect.java
```

### 1.4 Module Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE DEPENDENCY RULES                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Dependency Matrix:
    ──────────────────
    
                    common  auth  user  account  transaction  notification  audit
    common            -      -     -      -          -            -           -
    auth              Y      -     Y      -          -            -           -
    user              Y      -     -      -          -            -           -
    account           Y      -     Y      -          -            -           Y
    transaction       Y      -     -      Y          -            Y           Y
    notification      Y      -     Y      -          -            -           -
    audit             Y      -     -      -          -            -           -
    
    
    Dependency Rules:
    ─────────────────
    
    Rule 1: No Circular Dependencies
    ────────────────────────────────
    - Modules must not have circular dependencies
    - Use events for reverse communication
    - Example: transaction → account (direct), account → transaction (via event)
    
    Rule 2: Common Module is Foundation
    ───────────────────────────────────
    - All modules may depend on common
    - Common depends on nothing
    - Shared utilities, exceptions, DTOs in common
    
    Rule 3: Domain Isolation
    ────────────────────────
    - Domain entities are module-private
    - Cross-module communication via DTOs
    - No direct entity references across modules
    
    Rule 4: Event-Driven Decoupling
    ───────────────────────────────
    - Notification module receives events only
    - Audit module receives events only
    - No direct service calls to these modules
    
    
    Enforcement via ArchUnit:
    ─────────────────────────
    
    ```java
    @AnalyzeClasses(packages = "com.bankofj.banking")
    public class ModuleDependencyRulesTest {
        
        @ArchTest
        static final ArchRule common_should_not_depend_on_other_modules =
            noClasses()
                .that().resideInAPackage("..common..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                    "..auth..", "..user..", "..account..", 
                    "..transaction..", "..notification..", "..audit.."
                );
        
        @ArchTest
        static final ArchRule no_circular_dependencies =
            slices()
                .matching("com.bankofj.banking.(*)..")
                .should().beFreeOfCycles();
        
        @ArchTest
        static final ArchRule domain_entities_should_not_be_accessed_directly =
            noClasses()
                .that().resideInAPackage("..account.domain..")
                .should().beAccessedByClassesThat()
                .resideOutsideOfPackage("..account..");
        
        @ArchTest
        static final ArchRule notification_should_only_receive_events =
            noClasses()
                .that().resideInAPackage("..notification..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("..account.service..", "..transaction.service..");
    }
    ```
```

### 1.5 Anti-Corruption Layers

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ANTI-CORRUPTION LAYERS                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Purpose:
    ────────
    Protect module boundaries from external system changes and legacy code pollution.
    
    
    ACL 1: Legacy System Adapter
    ────────────────────────────
    
    ```java
    package com.bankofj.banking.account.adapter;
    
    /**
     * Anti-Corruption Layer for legacy account system.
     * Translates between legacy data formats and modern domain model.
     */
    @Component
    public class LegacyAccountAdapter {
        
        /**
         * Translates legacy CheckingAccount to modern Account entity.
         */
        public Account fromLegacy(LegacyCheckingAccount legacy) {
            CheckingAccount account = new CheckingAccount();
            account.setAccountNumber(normalizeAccountNumber(legacy.getAccno()));
            account.setBalance(toBigDecimal(legacy.getBalance()));
            account.setOverdraftLimit(BigDecimal.ZERO);
            account.setStatus(determineStatus(legacy));
            return account;
        }
        
        /**
         * Translates modern Account to legacy format for backward compatibility.
         */
        public LegacyCheckingAccount toLegacy(Account account) {
            if (!(account instanceof CheckingAccount checking)) {
                throw new IllegalArgumentException("Expected CheckingAccount");
            }
            
            LegacyCheckingAccount legacy = new LegacyCheckingAccount();
            legacy.setAccno(extractLegacyAccountNumber(account.getAccountNumber()));
            legacy.setBalance(account.getBalance().doubleValue());
            legacy.setCustomerID(account.getOwner().getUsername());
            legacy.setCustomerName(account.getOwner().getFullName());
            return legacy;
        }
        
        private String normalizeAccountNumber(String legacyNumber) {
            // Legacy: "12345" -> Modern: "US0000000000012345"
            return String.format("US%016d", Long.parseLong(legacyNumber));
        }
        
        private String extractLegacyAccountNumber(String modernNumber) {
            // Modern: "US0000000000012345" -> Legacy: "12345"
            return String.valueOf(Long.parseLong(modernNumber.substring(2)));
        }
        
        private BigDecimal toBigDecimal(double value) {
            return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
        }
        
        private AccountStatus determineStatus(LegacyCheckingAccount legacy) {
            return legacy.getBalance() >= 0 ? AccountStatus.ACTIVE : AccountStatus.FROZEN;
        }
    }
    ```
    
    
    ACL 2: External Service Adapter
    ───────────────────────────────
    
    ```java
    package com.bankofj.banking.notification.adapter;
    
    /**
     * Anti-Corruption Layer for external email service.
     * Isolates domain from external API changes.
     */
    @Component
    public class EmailServiceAdapter {
        
        private final ExternalEmailClient emailClient;
        
        /**
         * Sends notification using external email service.
         * Translates domain notification to external API format.
         */
        public void sendEmail(Notification notification) {
            ExternalEmailRequest request = translateToExternalFormat(notification);
            
            try {
                ExternalEmailResponse response = emailClient.send(request);
                handleResponse(notification, response);
            } catch (ExternalServiceException e) {
                // Translate external exception to domain exception
                throw new NotificationDeliveryException(
                    "Failed to send email notification",
                    notification.getId(),
                    e
                );
            }
        }
        
        private ExternalEmailRequest translateToExternalFormat(Notification notification) {
            return ExternalEmailRequest.builder()
                .to(notification.getRecipient().getEmail())
                .subject(notification.getSubject())
                .body(notification.getBody())
                .templateId(mapTemplateId(notification.getType()))
                .build();
        }
        
        private String mapTemplateId(NotificationType type) {
            return switch (type) {
                case TRANSACTION_ALERT -> "txn-alert-v2";
                case ACCOUNT_CREATED -> "account-welcome-v1";
                case PASSWORD_CHANGED -> "security-alert-v1";
                default -> "generic-v1";
            };
        }
    }
    ```
```

---

## 2. New Language Features Plan

### 2.1 Java 21 Features Overview

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 21 FEATURES ADOPTION PLAN                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Feature Categories:
    ───────────────────
    
    Category 1: Syntax Improvements (Low Risk)
    ──────────────────────────────────────────
    - Records (Java 16+)
    - Pattern Matching for instanceof (Java 16+)
    - Switch Expressions (Java 14+)
    - Text Blocks (Java 15+)
    - Sealed Classes (Java 17+)
    
    Category 2: API Enhancements (Medium Risk)
    ──────────────────────────────────────────
    - Pattern Matching for switch (Java 21)
    - Record Patterns (Java 21)
    - Sequenced Collections (Java 21)
    - String Templates (Preview in Java 21)
    
    Category 3: Performance Features (Higher Risk)
    ──────────────────────────────────────────────
    - Virtual Threads (Java 21)
    - Structured Concurrency (Preview in Java 21)
    - Scoped Values (Preview in Java 21)
    
    
    Adoption Timeline:
    ──────────────────
    
    Phase 1 (Week 1-4): Syntax Improvements
    ───────────────────────────────────────
    - Convert DTOs to Records
    - Apply Pattern Matching for instanceof
    - Convert switch statements to expressions
    - Use Text Blocks for SQL/JSON
    
    Phase 2 (Week 5-8): API Enhancements
    ────────────────────────────────────
    - Apply Pattern Matching for switch
    - Use Record Patterns
    - Adopt Sequenced Collections
    
    Phase 3 (Week 9-12): Performance Features
    ─────────────────────────────────────────
    - Evaluate Virtual Threads for I/O operations
    - Pilot Structured Concurrency
    - Performance testing and tuning
```

### 2.2 Records for DTOs

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    RECORDS FOR DTOs                                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before (Traditional POJO):
    ──────────────────────────
    
    ```java
    public class LoginRequest {
        private String username;
        private String password;
        
        public LoginRequest() {}
        
        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            LoginRequest that = (LoginRequest) o;
            return Objects.equals(username, that.username) &&
                   Objects.equals(password, that.password);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(username, password);
        }
        
        @Override
        public String toString() {
            return "LoginRequest{username='" + username + "'}";
        }
    }
    ```
    
    
    After (Record):
    ───────────────
    
    ```java
    /**
     * Login request DTO.
     * Records provide immutability, equals/hashCode, and toString automatically.
     */
    public record LoginRequest(
        @NotBlank(message = "Username is required")
        String username,
        
        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password
    ) {
        // Compact constructor for validation
        public LoginRequest {
            username = username != null ? username.trim() : null;
        }
        
        // Custom toString to hide password
        @Override
        public String toString() {
            return "LoginRequest[username=" + username + "]";
        }
    }
    ```
    
    
    Record DTOs to Create:
    ──────────────────────
    
    Authentication Module:
    - LoginRequest(username, password)
    - LoginResponse(accessToken, refreshToken, expiresIn, tokenType)
    - RegisterRequest(username, password, email, fullName)
    - RefreshTokenRequest(refreshToken)
    - ChangePasswordRequest(currentPassword, newPassword)
    
    User Module:
    - UserDto(id, username, email, fullName, status, roles, createdAt)
    - CreateUserRequest(username, password, email, fullName)
    - UpdateUserRequest(email, fullName, phoneNumber)
    
    Account Module:
    - AccountDto(id, accountNumber, accountType, balance, currency, status)
    - CreateAccountRequest(accountType, initialDeposit, currency)
    - AccountSummaryDto(accountNumber, accountType, balance, availableBalance)
    
    Transaction Module:
    - TransactionDto(id, transactionNumber, type, amount, status, timestamp)
    - DepositRequest(accountId, amount, description)
    - WithdrawRequest(accountId, amount, description)
    - TransferRequest(fromAccountId, toAccountId, amount, description)
    
    Common Module:
    - ApiResponse<T>(status, data, meta)
    - ErrorResponse(code, message, details)
    - PagedResponse<T>(content, page, size, totalElements, totalPages)
```

### 2.3 Pattern Matching

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PATTERN MATCHING ADOPTION                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Feature 1: Pattern Matching for instanceof
    ──────────────────────────────────────────
    
    Before:
    ```java
    public BigDecimal calculateFee(Account account) {
        if (account instanceof CheckingAccount) {
            CheckingAccount checking = (CheckingAccount) account;
            if (checking.getBalance().compareTo(MINIMUM_BALANCE) < 0) {
                return CHECKING_FEE;
            }
        } else if (account instanceof SavingsAccount) {
            SavingsAccount savings = (SavingsAccount) account;
            if (savings.getBalance().compareTo(savings.getMinimumBalance()) < 0) {
                return SAVINGS_FEE;
            }
        }
        return BigDecimal.ZERO;
    }
    ```
    
    After:
    ```java
    public BigDecimal calculateFee(Account account) {
        if (account instanceof CheckingAccount checking 
                && checking.getBalance().compareTo(MINIMUM_BALANCE) < 0) {
            return CHECKING_FEE;
        }
        if (account instanceof SavingsAccount savings 
                && savings.getBalance().compareTo(savings.getMinimumBalance()) < 0) {
            return SAVINGS_FEE;
        }
        return BigDecimal.ZERO;
    }
    ```
    
    
    Feature 2: Pattern Matching for switch (Java 21)
    ────────────────────────────────────────────────
    
    Before:
    ```java
    public String getAccountDescription(Account account) {
        if (account == null) {
            return "No account";
        }
        if (account instanceof CheckingAccount) {
            CheckingAccount checking = (CheckingAccount) account;
            return "Checking: " + checking.getAccountNumber() + 
                   " (Overdraft: " + checking.getOverdraftLimit() + ")";
        } else if (account instanceof SavingsAccount) {
            SavingsAccount savings = (SavingsAccount) account;
            return "Savings: " + savings.getAccountNumber() + 
                   " (Interest: " + savings.getInterestRate() + "%)";
        } else if (account instanceof MoneyMarketAccount) {
            MoneyMarketAccount mm = (MoneyMarketAccount) account;
            return "Money Market: " + mm.getAccountNumber() + 
                   " (Tier: " + mm.getTier() + ")";
        }
        return "Unknown account type";
    }
    ```
    
    After:
    ```java
    public String getAccountDescription(Account account) {
        return switch (account) {
            case null -> "No account";
            case CheckingAccount checking -> 
                "Checking: %s (Overdraft: %s)".formatted(
                    checking.getAccountNumber(), 
                    checking.getOverdraftLimit()
                );
            case SavingsAccount savings -> 
                "Savings: %s (Interest: %s%%)".formatted(
                    savings.getAccountNumber(), 
                    savings.getInterestRate()
                );
            case MoneyMarketAccount mm -> 
                "Money Market: %s (Tier: %s)".formatted(
                    mm.getAccountNumber(), 
                    mm.getTier()
                );
            default -> "Unknown account type";
        };
    }
    ```
    
    
    Feature 3: Record Patterns (Java 21)
    ────────────────────────────────────
    
    ```java
    // Define records
    public record TransactionResult(
        Transaction transaction,
        Account fromAccount,
        Account toAccount,
        TransactionStatus status
    ) {}
    
    public record TransferDetails(
        BigDecimal amount,
        String description,
        Instant timestamp
    ) {}
    
    // Using record patterns
    public void processResult(Object result) {
        switch (result) {
            case TransactionResult(
                    Transaction txn, 
                    CheckingAccount from, 
                    SavingsAccount to,
                    TransactionStatus status
                ) when status == TransactionStatus.COMPLETED -> {
                log.info("Transfer from checking {} to savings {} completed: {}",
                    from.getAccountNumber(), to.getAccountNumber(), txn.getAmount());
                notificationService.sendTransferConfirmation(txn);
            }
            case TransactionResult(Transaction txn, _, _, TransactionStatus.FAILED) -> {
                log.warn("Transaction {} failed", txn.getTransactionNumber());
                notificationService.sendTransferFailure(txn);
            }
            case TransactionResult(Transaction txn, _, _, _) -> {
                log.info("Transaction {} status: {}", 
                    txn.getTransactionNumber(), txn.getStatus());
            }
            default -> log.warn("Unknown result type: {}", result.getClass());
        }
    }
    ```
```

### 2.4 Sealed Classes

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SEALED CLASSES FOR DOMAIN MODEL                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Purpose:
    ────────
    Restrict which classes can extend Account hierarchy.
    Enable exhaustive pattern matching in switch expressions.
    
    
    Implementation:
    ───────────────
    
    ```java
    /**
     * Base account class - sealed to restrict inheritance.
     * Only CheckingAccount, SavingsAccount, and MoneyMarketAccount can extend.
     */
    @Entity
    @Table(name = "accounts")
    @Inheritance(strategy = InheritanceType.SINGLE_TABLE)
    @DiscriminatorColumn(name = "account_type")
    public sealed abstract class Account 
            permits CheckingAccount, SavingsAccount, MoneyMarketAccount {
        
        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;
        
        @Column(name = "account_number", unique = true, nullable = false)
        private String accountNumber;
        
        @Column(nullable = false, precision = 19, scale = 4)
        private BigDecimal balance = BigDecimal.ZERO;
        
        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private AccountStatus status = AccountStatus.ACTIVE;
        
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id", nullable = false)
        private User owner;
        
        @Version
        private Long version;
        
        // Abstract methods that subclasses must implement
        public abstract AccountType getAccountType();
        public abstract boolean canWithdraw(BigDecimal amount);
        public abstract BigDecimal getAvailableBalance();
        
        // Common methods
        public void credit(BigDecimal amount) {
            validatePositiveAmount(amount);
            this.balance = this.balance.add(amount);
        }
        
        public void debit(BigDecimal amount) {
            validatePositiveAmount(amount);
            if (!canWithdraw(amount)) {
                throw new InsufficientFundsException(
                    "Insufficient funds", getAvailableBalance(), amount);
            }
            this.balance = this.balance.subtract(amount);
        }
        
        private void validatePositiveAmount(BigDecimal amount) {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }
        }
    }
    
    /**
     * Checking account - final class, no further inheritance.
     */
    @Entity
    @DiscriminatorValue("CHECKING")
    public final class CheckingAccount extends Account {
        
        @Column(name = "overdraft_limit", precision = 19, scale = 4)
        private BigDecimal overdraftLimit = BigDecimal.ZERO;
        
        @Override
        public AccountType getAccountType() {
            return AccountType.CHECKING;
        }
        
        @Override
        public boolean canWithdraw(BigDecimal amount) {
            return getBalance().add(overdraftLimit).compareTo(amount) >= 0;
        }
        
        @Override
        public BigDecimal getAvailableBalance() {
            return getBalance().add(overdraftLimit);
        }
    }
    
    /**
     * Savings account - final class, no further inheritance.
     */
    @Entity
    @DiscriminatorValue("SAVINGS")
    public final class SavingsAccount extends Account {
        
        @Column(name = "interest_rate", precision = 5, scale = 4)
        private BigDecimal interestRate = new BigDecimal("0.0250");
        
        @Column(name = "minimum_balance", precision = 19, scale = 4)
        private BigDecimal minimumBalance = new BigDecimal("100.00");
        
        @Override
        public AccountType getAccountType() {
            return AccountType.SAVINGS;
        }
        
        @Override
        public boolean canWithdraw(BigDecimal amount) {
            return getBalance().subtract(amount).compareTo(minimumBalance) >= 0;
        }
        
        @Override
        public BigDecimal getAvailableBalance() {
            return getBalance().subtract(minimumBalance).max(BigDecimal.ZERO);
        }
    }
    
    /**
     * Money market account - final class, no further inheritance.
     */
    @Entity
    @DiscriminatorValue("MONEY_MARKET")
    public final class MoneyMarketAccount extends Account {
        
        @Column(name = "interest_rate", precision = 5, scale = 4)
        private BigDecimal interestRate = new BigDecimal("0.0400");
        
        @Column(name = "minimum_balance", precision = 19, scale = 4)
        private BigDecimal minimumBalance = new BigDecimal("2500.00");
        
        @Column(name = "monthly_withdrawal_limit")
        private Integer monthlyWithdrawalLimit = 6;
        
        @Column(name = "withdrawals_this_month")
        private Integer withdrawalsThisMonth = 0;
        
        @Override
        public AccountType getAccountType() {
            return AccountType.MONEY_MARKET;
        }
        
        @Override
        public boolean canWithdraw(BigDecimal amount) {
            return getBalance().subtract(amount).compareTo(minimumBalance) >= 0
                && withdrawalsThisMonth < monthlyWithdrawalLimit;
        }
        
        @Override
        public BigDecimal getAvailableBalance() {
            if (withdrawalsThisMonth >= monthlyWithdrawalLimit) {
                return BigDecimal.ZERO;
            }
            return getBalance().subtract(minimumBalance).max(BigDecimal.ZERO);
        }
    }
    ```
    
    
    Benefits of Sealed Classes:
    ──────────────────────────
    
    1. Exhaustive Pattern Matching:
    ```java
    // Compiler ensures all cases are covered
    public BigDecimal calculateInterest(Account account) {
        return switch (account) {
            case CheckingAccount c -> BigDecimal.ZERO; // No interest
            case SavingsAccount s -> s.getBalance()
                .multiply(s.getInterestRate())
                .divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
            case MoneyMarketAccount m -> m.getBalance()
                .multiply(m.getInterestRate())
                .divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP);
            // No default needed - compiler knows all subtypes
        };
    }
    ```
    
    2. Domain Model Protection:
    - Prevents unauthorized subclasses
    - Maintains invariants across hierarchy
    - Clear documentation of allowed types
```

### 2.5 Virtual Threads

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    VIRTUAL THREADS ADOPTION                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Overview:
    ─────────
    Virtual threads (Project Loom) enable high-throughput concurrent applications
    with simple thread-per-request model without the overhead of platform threads.
    
    
    Use Cases in Banking Application:
    ─────────────────────────────────
    
    1. HTTP Request Handling
    2. Database Operations
    3. External Service Calls
    4. Notification Sending
    5. Batch Processing
    
    
    Configuration:
    ──────────────
    
    ```yaml
    # application.yml
    spring:
      threads:
        virtual:
          enabled: true  # Enable virtual threads for Spring Boot 3.2+
      
      datasource:
        hikari:
          maximum-pool-size: 50  # Can be smaller with virtual threads
          minimum-idle: 10
    ```
    
    
    Implementation Examples:
    ────────────────────────
    
    Example 1: Async Notification Service
    ─────────────────────────────────────
    
    ```java
    @Service
    @Slf4j
    public class NotificationServiceImpl implements NotificationService {
        
        private final ExecutorService virtualThreadExecutor;
        private final EmailService emailService;
        private final SmsService smsService;
        
        public NotificationServiceImpl(EmailService emailService, SmsService smsService) {
            this.emailService = emailService;
            this.smsService = smsService;
            // Create virtual thread executor
            this.virtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();
        }
        
        @Override
        public void sendNotificationAsync(Notification notification) {
            virtualThreadExecutor.submit(() -> {
                try {
                    switch (notification.getChannel()) {
                        case EMAIL -> emailService.send(notification);
                        case SMS -> smsService.send(notification);
                        case BOTH -> {
                            // Send both in parallel using virtual threads
                            try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
                                scope.fork(() -> { emailService.send(notification); return null; });
                                scope.fork(() -> { smsService.send(notification); return null; });
                                scope.join();
                                scope.throwIfFailed();
                            }
                        }
                    }
                    log.info("Notification sent: {}", notification.getId());
                } catch (Exception e) {
                    log.error("Failed to send notification: {}", notification.getId(), e);
                }
            });
        }
    }
    ```
    
    
    Example 2: Parallel Account Balance Check
    ─────────────────────────────────────────
    
    ```java
    @Service
    public class AccountServiceImpl implements AccountService {
        
        @Override
        public List<AccountSummaryDto> getAccountSummaries(UUID userId) {
            List<Account> accounts = accountRepository.findByOwnerId(userId);
            
            // Process accounts in parallel using virtual threads
            try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
                List<Future<AccountSummaryDto>> futures = accounts.stream()
                    .map(account -> executor.submit(() -> createSummary(account)))
                    .toList();
                
                return futures.stream()
                    .map(this::getFutureResult)
                    .toList();
            }
        }
        
        private AccountSummaryDto createSummary(Account account) {
            // This may involve I/O (cache lookup, external service call)
            BigDecimal pendingTransactions = transactionService
                .getPendingTransactionTotal(account.getId());
            
            return new AccountSummaryDto(
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getAvailableBalance().subtract(pendingTransactions)
            );
        }
        
        private <T> T getFutureResult(Future<T> future) {
            try {
                return future.get();
            } catch (InterruptedException | ExecutionException e) {
                throw new ServiceException("Failed to get account summary", e);
            }
        }
    }
    ```
    
    
    Example 3: Structured Concurrency for Transfers
    ───────────────────────────────────────────────
    
    ```java
    @Service
    public class TransferServiceImpl implements TransferService {
        
        @Override
        @Transactional
        public TransactionDto executeTransfer(TransferRequest request) {
            // Use structured concurrency to validate both accounts in parallel
            try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
                
                Subtask<Account> fromAccountTask = scope.fork(() -> 
                    accountRepository.findByIdWithLock(request.fromAccountId())
                        .orElseThrow(() -> new ResourceNotFoundException("From account not found"))
                );
                
                Subtask<Account> toAccountTask = scope.fork(() -> 
                    accountRepository.findByIdWithLock(request.toAccountId())
                        .orElseThrow(() -> new ResourceNotFoundException("To account not found"))
                );
                
                scope.join();
                scope.throwIfFailed();
                
                Account fromAccount = fromAccountTask.get();
                Account toAccount = toAccountTask.get();
                
                // Execute transfer
                return executeTransferInternal(fromAccount, toAccount, request);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ServiceException("Transfer interrupted", e);
            }
        }
    }
    ```
    
    
    Performance Considerations:
    ──────────────────────────
    
    Virtual Threads Best Practices:
    - Use for I/O-bound operations (DB, HTTP, file)
    - Avoid for CPU-bound operations
    - Don't pool virtual threads (create new ones)
    - Be careful with synchronized blocks (can pin carrier thread)
    - Use ReentrantLock instead of synchronized when possible
    
    Monitoring:
    ```java
    @Component
    public class VirtualThreadMetrics {
        
        private final MeterRegistry meterRegistry;
        
        @Scheduled(fixedRate = 60000)
        public void recordMetrics() {
            // Record virtual thread count
            long virtualThreadCount = Thread.getAllStackTraces().keySet().stream()
                .filter(Thread::isVirtual)
                .count();
            
            meterRegistry.gauge("jvm.threads.virtual", virtualThreadCount);
        }
    }
    ```
```

### 2.6 Text Blocks

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TEXT BLOCKS FOR SQL AND JSON                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Before (String Concatenation):
    ──────────────────────────────
    
    ```java
    String sql = "SELECT a.id, a.account_number, a.balance, " +
                 "       a.account_type, a.status, " +
                 "       u.username, u.full_name " +
                 "FROM accounts a " +
                 "JOIN users u ON a.user_id = u.id " +
                 "WHERE a.status = 'ACTIVE' " +
                 "  AND a.balance > :minBalance " +
                 "ORDER BY a.balance DESC";
    ```
    
    
    After (Text Block):
    ───────────────────
    
    ```java
    String sql = """
        SELECT a.id, a.account_number, a.balance,
               a.account_type, a.status,
               u.username, u.full_name
        FROM accounts a
        JOIN users u ON a.user_id = u.id
        WHERE a.status = 'ACTIVE'
          AND a.balance > :minBalance
        ORDER BY a.balance DESC
        """;
    ```
    
    
    JSON Response Templates:
    ────────────────────────
    
    ```java
    public class JsonTemplates {
        
        public static final String ERROR_RESPONSE = """
            {
                "status": "error",
                "error": {
                    "code": "%s",
                    "message": "%s",
                    "timestamp": "%s",
                    "path": "%s"
                }
            }
            """;
        
        public static final String HEALTH_CHECK = """
            {
                "status": "%s",
                "components": {
                    "database": {"status": "%s"},
                    "cache": {"status": "%s"},
                    "messaging": {"status": "%s"}
                },
                "timestamp": "%s"
            }
            """;
        
        public static String formatError(String code, String message, 
                                         Instant timestamp, String path) {
            return ERROR_RESPONSE.formatted(code, message, timestamp, path);
        }
    }
    ```
    
    
    Native Query Examples:
    ──────────────────────
    
    ```java
    @Repository
    public interface AccountRepository extends JpaRepository<Account, UUID> {
        
        @Query(value = """
            SELECT a.*, u.username, u.full_name
            FROM accounts a
            JOIN users u ON a.user_id = u.id
            WHERE a.account_type = :accountType
              AND a.status = 'ACTIVE'
              AND a.balance BETWEEN :minBalance AND :maxBalance
            ORDER BY a.created_at DESC
            OFFSET :offset ROWS
            FETCH NEXT :limit ROWS ONLY
            """, nativeQuery = true)
        List<Account> findActiveAccountsByTypeAndBalanceRange(
            @Param("accountType") String accountType,
            @Param("minBalance") BigDecimal minBalance,
            @Param("maxBalance") BigDecimal maxBalance,
            @Param("offset") int offset,
            @Param("limit") int limit
        );
        
        @Modifying
        @Query(value = """
            UPDATE accounts
            SET balance = balance + :amount,
                version = version + 1,
                updated_at = GETUTCDATE()
            WHERE id = :accountId
              AND version = :expectedVersion
              AND status = 'ACTIVE'
            """, nativeQuery = true)
        int creditWithOptimisticLock(
            @Param("accountId") UUID accountId,
            @Param("amount") BigDecimal amount,
            @Param("expectedVersion") Long expectedVersion
        );
    }
    ```
```

---

## 3. Migration Checklist

### 3.1 Language Feature Migration Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION CHECKLIST                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Phase 1: Records (Week 1-2)
    ───────────────────────────
    [ ] Identify all DTO classes
    [ ] Convert request DTOs to records
    [ ] Convert response DTOs to records
    [ ] Update Jackson configuration for records
    [ ] Update validation annotations
    [ ] Run unit tests
    [ ] Update API documentation
    
    Phase 2: Pattern Matching (Week 3-4)
    ────────────────────────────────────
    [ ] Identify instanceof checks
    [ ] Apply pattern matching for instanceof
    [ ] Identify switch statements
    [ ] Convert to switch expressions
    [ ] Apply pattern matching for switch
    [ ] Run unit tests
    [ ] Code review
    
    Phase 3: Sealed Classes (Week 5-6)
    ──────────────────────────────────
    [ ] Identify class hierarchies
    [ ] Apply sealed modifier to base classes
    [ ] Apply final/non-sealed to subclasses
    [ ] Update pattern matching for exhaustiveness
    [ ] Run unit tests
    [ ] Update documentation
    
    Phase 4: Text Blocks (Week 7-8)
    ───────────────────────────────
    [ ] Identify multi-line strings
    [ ] Convert SQL queries to text blocks
    [ ] Convert JSON templates to text blocks
    [ ] Convert log messages to text blocks
    [ ] Run unit tests
    [ ] Verify query execution
    
    Phase 5: Virtual Threads (Week 9-12)
    ────────────────────────────────────
    [ ] Enable virtual threads in Spring Boot
    [ ] Identify I/O-bound operations
    [ ] Replace thread pools with virtual thread executors
    [ ] Implement structured concurrency
    [ ] Performance testing
    [ ] Load testing
    [ ] Monitor and tune
```

---

## 4. Related Documents

| Document | Purpose |
|----------|---------|
| TARGET_ARCHITECTURE_DETAILED.md | Target architecture design |
| MODULE_DESIGN.md | Module specifications |
| MIGRATION_PATTERNS.md | Migration patterns |
| REFACTORING_GUIDELINES.md | Refactoring guidelines |

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 2 completion  
**Status:** Approved
