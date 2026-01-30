# Module Impact Analysis
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive impact analysis for each module/component of the Online Banking System during the modernization effort. It identifies dependencies, risk levels, testing requirements, and migration complexity for each module to enable informed decision-making and prioritization.

---

## 1. Module Inventory

### 1.1 Module Overview

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           MODULE INVENTORY                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              PRESENTATION MODULES                                │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
    │  │ M-001       │  │ M-002       │  │ M-003       │  │ M-004       │            │
    │  │ Login UI    │  │ Dashboard   │  │ Account     │  │ Transaction │            │
    │  │             │  │ UI          │  │ Mgmt UI     │  │ UI          │            │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘            │
    └─────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              CONTROLLER MODULES                                  │
    │  ┌─────────────┐  ┌─────────────┐                                               │
    │  │ M-005       │  │ M-006       │                                               │
    │  │ Login       │  │ SignUp      │                                               │
    │  │ Servlet     │  │ Servlet     │                                               │
    │  └─────────────┘  └─────────────┘                                               │
    └─────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              BUSINESS LOGIC MODULES                              │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐            │
    │  │ M-007       │  │ M-008       │  │ M-009       │  │ M-010       │            │
    │  │ Account     │  │ Checking    │  │ Savings     │  │ Transaction │            │
    │  │ Management  │  │ Account     │  │ Account     │  │ Processing  │            │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘            │
    └─────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              DATA ACCESS MODULES                                 │
    │  ┌─────────────────────────────────────────────────────────────────────────────┐│
    │  │ M-011: Database Connection Module (DBConnection.java)                        ││
    │  └─────────────────────────────────────────────────────────────────────────────┘│
    └─────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                              INFRASTRUCTURE MODULES                              │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                             │
    │  │ M-012       │  │ M-013       │  │ M-014       │                             │
    │  │ Security    │  │ Session     │  │ Configuration│                            │
    │  │ (None)      │  │ (None)      │  │ (Hardcoded) │                             │
    │  └─────────────┘  └─────────────┘  └─────────────┘                             │
    └─────────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Module Summary Table

| Module ID | Module Name | Files | Lines of Code | Complexity | Risk Level |
|-----------|-------------|-------|---------------|------------|------------|
| M-001 | Login UI | login.html, SignUp.html | ~150 | LOW | MEDIUM |
| M-002 | Dashboard UI | afterlogin.jsp, index.html | ~100 | LOW | LOW |
| M-003 | Account Management UI | AccountOverview.jsp, OpenBankAccount.jsp | ~200 | MEDIUM | MEDIUM |
| M-004 | Transaction UI | Deposit.jsp, Withdraw.jsp, Transfer.jsp, InquireTransactions.jsp | ~400 | MEDIUM | HIGH |
| M-005 | Login Servlet | LoginServlet.java | ~80 | LOW | CRITICAL |
| M-006 | SignUp Servlet | SignUpServlet.java | ~100 | LOW | HIGH |
| M-007 | Account Management | Account.java | ~150 | MEDIUM | CRITICAL |
| M-008 | Checking Account | CheckingAccount.java | ~200 | MEDIUM | HIGH |
| M-009 | Savings Account | SavingsAccount.java | ~200 | MEDIUM | HIGH |
| M-010 | Transaction Processing | Transaction.java | ~150 | MEDIUM | HIGH |
| M-011 | Database Connection | DBConnection.java | ~100 | LOW | CRITICAL |
| M-012 | Security | (None - to be created) | 0 | HIGH | CRITICAL |
| M-013 | Session Management | (None - to be created) | 0 | HIGH | CRITICAL |
| M-014 | Configuration | (Hardcoded values) | N/A | LOW | HIGH |

---

## 2. Detailed Module Analysis

### 2.1 M-001: Login UI Module

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE: M-001 - LOGIN UI                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT STATE                                    TARGET STATE
    ═════════════                                    ════════════

    ┌─────────────────────┐                         ┌─────────────────────┐
    │     login.html      │                         │   login.html        │
    │  ┌───────────────┐  │                         │  (Thymeleaf)        │
    │  │ Username      │  │         ──────►         │  ┌───────────────┐  │
    │  │ Password      │  │                         │  │ CSRF Token    │  │
    │  │ [Login]       │  │                         │  │ Username      │  │
    │  └───────────────┘  │                         │  │ Password      │  │
    │                     │                         │  │ [Login]       │  │
    │  JavaScript:        │                         │  │ Error Display │  │
    │  checkInputs()      │                         │  └───────────────┘  │
    └─────────────────────┘                         └─────────────────────┘
```

| Attribute | Value |
|-----------|-------|
| **Files** | login.html, SignUp.html |
| **Dependencies** | LoginServlet (M-005), SignUpServlet (M-006) |
| **Dependents** | None (entry point) |
| **Impact Level** | MEDIUM |
| **Migration Complexity** | LOW |
| **Security Issues** | No CSRF protection, plaintext password transmission |
| **Testing Required** | UI tests, security tests |

**Impact Analysis:**

| Change | Impact | Affected Components |
|--------|--------|---------------------|
| Add CSRF token | LOW | Form submission |
| Add error display | LOW | User feedback |
| Migrate to Thymeleaf | MEDIUM | Template engine |
| Add password strength indicator | LOW | UI enhancement |
| Add remember me | MEDIUM | Session management |

**Migration Tasks:**
1. Convert HTML to Thymeleaf template
2. Add CSRF token field
3. Integrate with Spring Security form login
4. Add error message display
5. Add client-side validation with modern JavaScript

---

### 2.2 M-005: Login Servlet Module

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE: M-005 - LOGIN SERVLET                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT FLOW                                     TARGET FLOW
    ════════════                                     ═══════════

    ┌─────────────┐                                 ┌─────────────┐
    │ HTTP POST   │                                 │ HTTP POST   │
    │ /login      │                                 │ /login      │
    └──────┬──────┘                                 └──────┬──────┘
           │                                               │
           ▼                                               ▼
    ┌─────────────┐                                 ┌─────────────┐
    │ LoginServlet│                                 │ Spring      │
    │ .doPost()   │                                 │ Security    │
    └──────┬──────┘                                 │ Filter      │
           │                                        └──────┬──────┘
           ▼                                               │
    ┌─────────────┐                                        ▼
    │ Account     │                                 ┌─────────────┐
    │ .signIn()   │                                 │ UserDetails │
    │ (plaintext) │                                 │ Service     │
    └──────┬──────┘                                 │ (BCrypt)    │
           │                                        └──────┬──────┘
           ▼                                               │
    ┌─────────────┐                                        ▼
    │ URL params  │                                 ┌─────────────┐
    │ redirect    │                                 │ HTTP Session│
    │ (INSECURE)  │                                 │ (Secure)    │
    └─────────────┘                                 └─────────────┘
```

| Attribute | Value |
|-----------|-------|
| **Files** | LoginServlet.java |
| **Dependencies** | Account.java (M-007), DBConnection.java (M-011) |
| **Dependents** | login.html (M-001), afterlogin.jsp (M-002) |
| **Impact Level** | CRITICAL |
| **Migration Complexity** | HIGH |
| **Security Issues** | Plaintext password comparison, URL parameter exposure, no session management |
| **Testing Required** | Security tests, integration tests, penetration tests |

**Impact Analysis:**

| Change | Impact | Affected Components |
|--------|--------|---------------------|
| Replace with Spring Security | HIGH | All authentication flows |
| Add BCrypt password hashing | HIGH | Account.java, database |
| Implement HTTP session | HIGH | All authenticated pages |
| Add CSRF protection | MEDIUM | All forms |
| Add rate limiting | MEDIUM | Security infrastructure |
| Add audit logging | LOW | Logging infrastructure |

**Migration Tasks:**
1. Remove LoginServlet.java (replaced by Spring Security)
2. Configure Spring Security authentication
3. Implement UserDetailsService
4. Migrate existing passwords to BCrypt (one-time migration)
5. Update all authenticated pages to use session
6. Add login attempt tracking

**Code Transformation:**

```java
// BEFORE: LoginServlet.java
@WebServlet("/OnlineLoginServlet")
public class LoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
        String username = request.getParameter("UsernameField");
        String password = request.getParameter("PasswordField");
        
        Account account = new Account();
        String customerName = account.signIn(username, password);
        
        if (customerName != null) {
            // INSECURE: Passing credentials in URL
            response.sendRedirect("/afterlogin.jsp?UserID=" + username + 
                                 "&CustomerName=" + customerName);
        }
    }
}

// AFTER: Spring Security Configuration
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(1)
            );
        return http.build();
    }
}
```

---

### 2.3 M-007: Account Management Module

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE: M-007 - ACCOUNT MANAGEMENT                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT IMPLEMENTATION                           TARGET IMPLEMENTATION
    ══════════════════════                           ═════════════════════

    ┌─────────────────────────────┐                 ┌─────────────────────────────┐
    │        Account.java         │                 │         User.java           │
    │  ┌───────────────────────┐  │                 │  ┌───────────────────────┐  │
    │  │ signUp()              │  │                 │  │ @Entity               │  │
    │  │ signIn()              │  │     ──────►     │  │ @Table("Account")     │  │
    │  │ changePassword()      │  │                 │  │                       │  │
    │  │                       │  │                 │  │ - username (PK)       │  │
    │  │ Direct JDBC:          │  │                 │  │ - password (BCrypt)   │  │
    │  │ - SQL concatenation   │  │                 │  │ - name                │  │
    │  │ - No validation       │  │                 │  │                       │  │
    │  │ - Plaintext passwords │  │                 │  │ + @OneToMany accounts │  │
    │  └───────────────────────┘  │                 │  └───────────────────────┘  │
    └─────────────────────────────┘                 └─────────────────────────────┘
                                                              │
                                                              ▼
                                                    ┌─────────────────────────────┐
                                                    │      UserService.java       │
                                                    │  ┌───────────────────────┐  │
                                                    │  │ registerUser()        │  │
                                                    │  │ findByUsername()      │  │
                                                    │  │ changePassword()      │  │
                                                    │  │                       │  │
                                                    │  │ + PasswordEncoder     │  │
                                                    │  │ + Validation          │  │
                                                    │  │ + Audit logging       │  │
                                                    │  └───────────────────────┘  │
                                                    └─────────────────────────────┘
```

| Attribute | Value |
|-----------|-------|
| **Files** | Account.java |
| **Dependencies** | DBConnection.java (M-011) |
| **Dependents** | LoginServlet (M-005), SignUpServlet (M-006), all JSP pages |
| **Impact Level** | CRITICAL |
| **Migration Complexity** | HIGH |
| **Security Issues** | SQL injection, plaintext passwords, no input validation |
| **Testing Required** | Unit tests, integration tests, security tests |

**Impact Analysis:**

| Change | Impact | Affected Components |
|--------|--------|---------------------|
| Convert to JPA Entity | HIGH | All data access code |
| Add BCrypt hashing | HIGH | signUp(), signIn(), changePassword() |
| Add input validation | MEDIUM | All input handling |
| Use PreparedStatement | HIGH | All SQL queries |
| Add service layer | MEDIUM | Controller layer |

**Vulnerability Remediation:**

```java
// BEFORE: SQL Injection Vulnerable
public String signIn(String username, String password) {
    String query = "SELECT * FROM Account WHERE Username = '" + username + 
                   "' AND Password = '" + password + "'";
    // Vulnerable to: ' OR '1'='1
}

// AFTER: Secure with JPA
@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
}

@Service
public class UserService {
    private final PasswordEncoder passwordEncoder;
    
    public boolean authenticate(String username, String password) {
        return userRepository.findByUsername(username)
            .map(user -> passwordEncoder.matches(password, user.getPassword()))
            .orElse(false);
    }
}
```

---

### 2.4 M-008: Checking Account Module

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE: M-008 - CHECKING ACCOUNT                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    METHODS & IMPACT
    ════════════════

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Method              │ Current Issues           │ Migration Impact              │
    ├─────────────────────┼──────────────────────────┼───────────────────────────────┤
    │ openAcct()          │ SQL injection            │ HIGH - JPA conversion         │
    │                     │ No validation            │                               │
    ├─────────────────────┼──────────────────────────┼───────────────────────────────┤
    │ deposit()           │ SQL injection            │ HIGH - JPA conversion         │
    │                     │ No transaction mgmt      │ Add @Transactional            │
    │                     │ Float precision issues   │ Use BigDecimal                │
    ├─────────────────────┼──────────────────────────┼───────────────────────────────┤
    │ Withdraw()          │ SQL injection            │ HIGH - JPA conversion         │
    │                     │ Race condition risk      │ Add optimistic locking        │
    │                     │ Float precision issues   │ Use BigDecimal                │
    ├─────────────────────┼──────────────────────────┼───────────────────────────────┤
    │ getBalance()        │ SQL injection            │ MEDIUM - JPA conversion       │
    ├─────────────────────┼──────────────────────────┼───────────────────────────────┤
    │ getAccno()          │ SQL injection            │ MEDIUM - JPA conversion       │
    └─────────────────────┴──────────────────────────┴───────────────────────────────┘
```

| Attribute | Value |
|-----------|-------|
| **Files** | CheckingAccount.java |
| **Dependencies** | DBConnection.java (M-011), Transaction.java (M-010) |
| **Dependents** | Deposit.jsp, Withdraw.jsp, Transfer.jsp, AccountOverview.jsp |
| **Impact Level** | HIGH |
| **Migration Complexity** | MEDIUM |
| **Security Issues** | SQL injection in all methods |
| **Testing Required** | Unit tests, integration tests, concurrency tests |

**Data Type Migration:**

```java
// BEFORE: Using float (precision issues)
private float balance;

public void deposit(String C_ID) {
    float currentBalance = getBalance(C_ID);
    float newBalance = currentBalance + depositAmount;
    // 0.1 + 0.2 = 0.30000000000000004 (floating point error)
}

// AFTER: Using BigDecimal (precise)
@Column(precision = 19, scale = 4)
private BigDecimal balance = BigDecimal.ZERO;

public void deposit(BigDecimal amount) {
    this.balance = this.balance.add(amount);
    // 0.1 + 0.2 = 0.3 (exact)
}
```

---

### 2.5 M-011: Database Connection Module

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE: M-011 - DATABASE CONNECTION                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT STATE                                    TARGET STATE
    ═════════════                                    ════════════

    ┌─────────────────────────────┐                 ┌─────────────────────────────┐
    │    DBConnection.java        │                 │    Spring Data JPA          │
    │  ┌───────────────────────┐  │                 │  ┌───────────────────────┐  │
    │  │ Hardcoded credentials │  │                 │  │ application.yml       │  │
    │  │ - url                 │  │                 │  │ - ${DB_URL}           │  │
    │  │ - user                │  │     ──────►     │  │ - ${DB_USERNAME}      │  │
    │  │ - password            │  │                 │  │ - ${DB_PASSWORD}      │  │
    │  │                       │  │                 │  └───────────────────────┘  │
    │  │ Connection-per-op     │  │                 │                             │
    │  │ No pooling            │  │                 │  ┌───────────────────────┐  │
    │  │ Manual close          │  │                 │  │ HikariCP Pool         │  │
    │  └───────────────────────┘  │                 │  │ - max-pool-size: 10   │  │
    └─────────────────────────────┘                 │  │ - min-idle: 5         │  │
                                                    │  │ - Auto management     │  │
                                                    │  └───────────────────────┘  │
                                                    └─────────────────────────────┘
```

| Attribute | Value |
|-----------|-------|
| **Files** | DBConnection.java |
| **Dependencies** | SQL Server JDBC Driver |
| **Dependents** | ALL business logic modules (M-007, M-008, M-009, M-010) |
| **Impact Level** | CRITICAL |
| **Migration Complexity** | HIGH |
| **Security Issues** | Hardcoded credentials, no connection pooling |
| **Testing Required** | Integration tests, performance tests |

**Impact Analysis:**

| Change | Impact | Affected Components |
|--------|--------|---------------------|
| Remove DBConnection.java | HIGH | All modules using it |
| Add Spring Data JPA | HIGH | All data access code |
| Externalize credentials | MEDIUM | Configuration |
| Add HikariCP pooling | MEDIUM | Performance |
| Add connection health checks | LOW | Monitoring |

**Migration Path:**

```
Step 1: Create application.yml with externalized config
Step 2: Add Spring Data JPA dependencies
Step 3: Create JPA entities for all tables
Step 4: Create Repository interfaces
Step 5: Update all business logic to use repositories
Step 6: Remove DBConnection.java
Step 7: Test all data access operations
```

---

## 3. Dependency Matrix

### 3.1 Module Dependency Graph

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE DEPENDENCY GRAPH                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────┐
                              │   M-001/M-002   │
                              │   Login/Dash UI │
                              └────────┬────────┘
                                       │
                                       ▼
                    ┌──────────────────┴──────────────────┐
                    │                                     │
                    ▼                                     ▼
           ┌───────────────┐                     ┌───────────────┐
           │    M-005      │                     │    M-006      │
           │ LoginServlet  │                     │ SignUpServlet │
           └───────┬───────┘                     └───────┬───────┘
                   │                                     │
                   └──────────────┬──────────────────────┘
                                  │
                                  ▼
                         ┌───────────────┐
                         │    M-007      │
                         │   Account     │
                         └───────┬───────┘
                                 │
           ┌─────────────────────┼─────────────────────┐
           │                     │                     │
           ▼                     ▼                     ▼
    ┌───────────────┐    ┌───────────────┐    ┌───────────────┐
    │    M-008      │    │    M-009      │    │    M-010      │
    │   Checking    │    │   Savings     │    │  Transaction  │
    └───────┬───────┘    └───────┬───────┘    └───────┬───────┘
            │                    │                    │
            └────────────────────┼────────────────────┘
                                 │
                                 ▼
                        ┌───────────────┐
                        │    M-011      │
                        │ DBConnection  │
                        └───────────────┘
                                 │
                                 ▼
                        ┌───────────────┐
                        │  SQL Server   │
                        │   Database    │
                        └───────────────┘
```

### 3.2 Dependency Impact Matrix

| Module | Depends On | Depended By | Change Impact |
|--------|------------|-------------|---------------|
| M-001 | M-005 | None | LOW |
| M-002 | M-003, M-004 | M-001 | LOW |
| M-003 | M-007, M-008, M-009 | M-002 | MEDIUM |
| M-004 | M-008, M-009, M-010 | M-002 | MEDIUM |
| M-005 | M-007, M-011 | M-001 | HIGH |
| M-006 | M-007, M-011 | M-001 | HIGH |
| M-007 | M-011 | M-005, M-006, M-008, M-009 | CRITICAL |
| M-008 | M-010, M-011 | M-003, M-004 | HIGH |
| M-009 | M-010, M-011 | M-003, M-004 | HIGH |
| M-010 | M-011 | M-008, M-009 | HIGH |
| M-011 | JDBC Driver | ALL | CRITICAL |

---

## 4. Impact by Upgrade Wave

### 4.1 Wave 1: Security Hardening (Weeks 1-4)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 1 MODULE IMPACT                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Modules Affected:
    ─────────────────
    ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
    │   M-007     │  │   M-008     │  │   M-009     │  │   M-010     │
    │  Account    │  │  Checking   │  │  Savings    │  │ Transaction │
    │             │  │             │  │             │  │             │
    │ CRITICAL    │  │ HIGH        │  │ HIGH        │  │ HIGH        │
    │ SQL Inject  │  │ SQL Inject  │  │ SQL Inject  │  │ SQL Inject  │
    │ Passwords   │  │ Float→BD    │  │ Float→BD    │  │             │
    └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘

    Changes Required:
    ─────────────────
    1. Replace all SQL concatenation with PreparedStatement
    2. Implement BCrypt password hashing in M-007
    3. Add input validation to all modules
    4. Convert float to BigDecimal in M-008, M-009
```

| Module | Changes | Effort (hours) | Risk |
|--------|---------|----------------|------|
| M-007 | PreparedStatement, BCrypt | 16 | HIGH |
| M-008 | PreparedStatement, BigDecimal | 12 | MEDIUM |
| M-009 | PreparedStatement, BigDecimal | 12 | MEDIUM |
| M-010 | PreparedStatement | 8 | MEDIUM |
| **Total** | | **48** | |

### 4.2 Wave 2: Build & Test Infrastructure (Weeks 3-6)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 2 MODULE IMPACT                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Modules Affected:
    ─────────────────
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                         ALL MODULES                                              │
    │                                                                                  │
    │  Impact: Build configuration, test infrastructure, CI/CD pipeline               │
    │                                                                                  │
    │  No code changes to modules, but all modules will be:                           │
    │  - Compiled with Maven                                                          │
    │  - Tested with JUnit                                                            │
    │  - Analyzed with SonarQube                                                      │
    │  - Packaged as WAR/JAR                                                          │
    └─────────────────────────────────────────────────────────────────────────────────┘
```

| Module | Changes | Effort (hours) | Risk |
|--------|---------|----------------|------|
| All | Maven structure, test classes | 24 | LOW |
| **Total** | | **24** | |

### 4.3 Wave 3: Java Modernization (Weeks 5-12)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 3 MODULE IMPACT                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Modules Affected:
    ─────────────────
    ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
    │   M-005     │  │   M-006     │  │   M-011     │
    │ LoginServlet│  │SignUpServlet│  │DBConnection │
    │             │  │             │  │             │
    │ HIGH        │  │ HIGH        │  │ CRITICAL    │
    │ javax→      │  │ javax→      │  │ JDBC driver │
    │ jakarta     │  │ jakarta     │  │ upgrade     │
    └─────────────┘  └─────────────┘  └─────────────┘

    ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
    │   M-007     │  │   M-008     │  │   M-009     │  │   M-010     │
    │  Account    │  │  Checking   │  │  Savings    │  │ Transaction │
    │             │  │             │  │             │  │             │
    │ MEDIUM      │  │ MEDIUM      │  │ MEDIUM      │  │ MEDIUM      │
    │ Deprecated  │  │ Deprecated  │  │ Deprecated  │  │ Deprecated  │
    │ API removal │  │ API removal │  │ API removal │  │ API removal │
    └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘

    Changes Required:
    ─────────────────
    1. Update javax.servlet → jakarta.servlet in M-005, M-006
    2. Update JDBC driver in M-011
    3. Replace deprecated APIs (new Long() → Long.valueOf()) in all modules
    4. Add generics to raw types (Vector → Vector<Object>)
```

| Module | Changes | Effort (hours) | Risk |
|--------|---------|----------------|------|
| M-005 | javax→jakarta | 4 | MEDIUM |
| M-006 | javax→jakarta | 4 | MEDIUM |
| M-011 | JDBC driver update | 8 | HIGH |
| M-007 | Deprecated API removal | 4 | LOW |
| M-008 | Deprecated API removal | 4 | LOW |
| M-009 | Deprecated API removal | 4 | LOW |
| M-010 | Deprecated API removal | 4 | LOW |
| **Total** | | **32** | |

### 4.4 Wave 4: Spring Boot Migration (Weeks 11-18)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 4 MODULE IMPACT                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Modules Affected:
    ─────────────────
    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                         ALL MODULES - COMPLETE REWRITE                           │
    └─────────────────────────────────────────────────────────────────────────────────┘

    BEFORE                              AFTER
    ══════                              ═════

    M-005 LoginServlet      ──────►     Spring Security (removed)
    M-006 SignUpServlet     ──────►     AuthController
    M-007 Account           ──────►     User Entity + UserService
    M-008 CheckingAccount   ──────►     CheckingAccount Entity + AccountService
    M-009 SavingsAccount    ──────►     SavingsAccount Entity + AccountService
    M-010 Transaction       ──────►     Transaction Entity + TransactionService
    M-011 DBConnection      ──────►     Spring Data JPA (removed)

    NEW MODULES CREATED:
    ────────────────────
    ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
    │ Security    │  │ Session     │  │ Config      │  │ Exception   │
    │ Config      │  │ Management  │  │ Management  │  │ Handling    │
    │ (M-012)     │  │ (M-013)     │  │ (M-014)     │  │ (M-015)     │
    └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘
```

| Module | Changes | Effort (hours) | Risk |
|--------|---------|----------------|------|
| M-005 | Remove, replace with Spring Security | 16 | HIGH |
| M-006 | Convert to Spring Controller | 8 | MEDIUM |
| M-007 | Convert to JPA Entity + Service | 16 | HIGH |
| M-008 | Convert to JPA Entity + Service | 12 | MEDIUM |
| M-009 | Convert to JPA Entity + Service | 12 | MEDIUM |
| M-010 | Convert to JPA Entity + Service | 12 | MEDIUM |
| M-011 | Remove, replace with Spring Data | 8 | HIGH |
| M-012 | Create Security Config | 16 | HIGH |
| M-013 | Create Session Management | 8 | MEDIUM |
| M-014 | Create Config Management | 8 | LOW |
| M-015 | Create Exception Handling | 8 | LOW |
| **Total** | | **124** | |

### 4.5 Wave 5: UI & Infrastructure (Weeks 17-24)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    WAVE 5 MODULE IMPACT                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Modules Affected:
    ─────────────────
    ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
    │   M-001     │  │   M-002     │  │   M-003     │  │   M-004     │
    │  Login UI   │  │ Dashboard   │  │ Account UI  │  │Transaction  │
    │             │  │             │  │             │  │    UI       │
    │ HIGH        │  │ MEDIUM      │  │ MEDIUM      │  │ MEDIUM      │
    │ HTML→       │  │ JSP→        │  │ JSP→        │  │ JSP→        │
    │ Thymeleaf   │  │ Thymeleaf   │  │ Thymeleaf   │  │ Thymeleaf   │
    └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘

    Changes Required:
    ─────────────────
    1. Convert all HTML/JSP to Thymeleaf templates
    2. Remove HTML Framesets, implement modern layout
    3. Add responsive design with Bootstrap
    4. Implement AJAX for dynamic updates
    5. Add client-side validation
```

| Module | Changes | Effort (hours) | Risk |
|--------|---------|----------------|------|
| M-001 | HTML→Thymeleaf | 8 | MEDIUM |
| M-002 | JSP→Thymeleaf | 8 | MEDIUM |
| M-003 | JSP→Thymeleaf | 12 | MEDIUM |
| M-004 | JSP→Thymeleaf | 16 | MEDIUM |
| Layout | Create Thymeleaf layout | 8 | LOW |
| Static | CSS/JS modernization | 16 | LOW |
| **Total** | | **68** | |

---

## 5. Risk Assessment by Module

### 5.1 Risk Heat Map

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MODULE RISK HEAT MAP                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

                        IMPACT
                LOW         MEDIUM        HIGH          CRITICAL
            ┌───────────┬───────────┬───────────┬───────────┐
    HIGH    │           │           │  M-005    │  M-007    │
            │           │           │  M-006    │  M-011    │
            │           │           │           │  M-012    │
            ├───────────┼───────────┼───────────┼───────────┤
    MEDIUM  │           │  M-001    │  M-008    │           │
            │           │  M-002    │  M-009    │           │
 LIKELIHOOD │           │           │  M-010    │           │
            ├───────────┼───────────┼───────────┼───────────┤
    LOW     │  M-014    │  M-003    │           │           │
            │           │  M-004    │           │           │
            │           │  M-013    │           │           │
            └───────────┴───────────┴───────────┴───────────┘

    Legend:
    ────────
    CRITICAL RISK: M-007, M-011, M-012 (Security, Data Access)
    HIGH RISK: M-005, M-006, M-008, M-009, M-010 (Authentication, Business Logic)
    MEDIUM RISK: M-001, M-002, M-003, M-004, M-013 (UI, Session)
    LOW RISK: M-014 (Configuration)
```

### 5.2 Module Risk Details

| Module | Risk Score | Primary Risks | Mitigation |
|--------|------------|---------------|------------|
| M-007 | 9/10 | SQL injection, plaintext passwords | PreparedStatement, BCrypt |
| M-011 | 9/10 | Hardcoded credentials, no pooling | Spring Data JPA, HikariCP |
| M-012 | 8/10 | No security framework | Spring Security |
| M-005 | 7/10 | URL parameter exposure | HTTP session |
| M-006 | 7/10 | No input validation | Bean validation |
| M-008 | 6/10 | SQL injection, float precision | JPA, BigDecimal |
| M-009 | 6/10 | SQL injection, float precision | JPA, BigDecimal |
| M-010 | 6/10 | SQL injection | JPA |
| M-001 | 5/10 | No CSRF protection | Spring Security CSRF |
| M-002 | 4/10 | Deprecated framesets | Modern layout |
| M-003 | 4/10 | No input validation | Bean validation |
| M-004 | 4/10 | No input validation | Bean validation |
| M-013 | 4/10 | No session management | Spring Session |
| M-014 | 3/10 | Hardcoded config | Externalized config |

---

## 6. Testing Requirements by Module

### 6.1 Test Coverage Matrix

| Module | Unit Tests | Integration Tests | Security Tests | Performance Tests |
|--------|------------|-------------------|----------------|-------------------|
| M-001 | N/A | UI tests | CSRF, XSS | N/A |
| M-002 | N/A | UI tests | Session | N/A |
| M-003 | N/A | UI tests | Input validation | N/A |
| M-004 | N/A | UI tests | Input validation | N/A |
| M-005 | Required | Required | Penetration | N/A |
| M-006 | Required | Required | Input validation | N/A |
| M-007 | Required | Required | SQL injection, auth | N/A |
| M-008 | Required | Required | SQL injection | Concurrency |
| M-009 | Required | Required | SQL injection | Concurrency |
| M-010 | Required | Required | SQL injection | Volume |
| M-011 | Required | Required | Credentials | Connection pool |
| M-012 | Required | Required | All security | N/A |
| M-013 | Required | Required | Session hijacking | N/A |
| M-014 | Required | N/A | Secrets exposure | N/A |

### 6.2 Test Effort Estimation

| Module | Test Development (hours) | Test Execution (hours) | Total |
|--------|--------------------------|------------------------|-------|
| M-001 | 4 | 2 | 6 |
| M-002 | 4 | 2 | 6 |
| M-003 | 8 | 4 | 12 |
| M-004 | 12 | 6 | 18 |
| M-005 | 16 | 8 | 24 |
| M-006 | 8 | 4 | 12 |
| M-007 | 16 | 8 | 24 |
| M-008 | 12 | 6 | 18 |
| M-009 | 12 | 6 | 18 |
| M-010 | 12 | 6 | 18 |
| M-011 | 8 | 4 | 12 |
| M-012 | 16 | 8 | 24 |
| M-013 | 8 | 4 | 12 |
| M-014 | 4 | 2 | 6 |
| **Total** | **140** | **70** | **210** |

---

## 7. Migration Sequence Recommendation

### 7.1 Recommended Migration Order

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    RECOMMENDED MIGRATION SEQUENCE                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    PHASE 1: Foundation (Critical Security)
    ═══════════════════════════════════════
    
    Step 1: M-011 (DBConnection)
            │
            ▼
    Step 2: M-007 (Account) ──► Enables secure authentication
            │
            ▼
    Step 3: M-008, M-009 (Accounts) ──► Enables secure transactions
            │
            ▼
    Step 4: M-010 (Transaction) ──► Completes data layer security

    PHASE 2: Controller Layer
    ═════════════════════════
    
    Step 5: M-012 (Security Config) ──► Enables Spring Security
            │
            ▼
    Step 6: M-005 (LoginServlet) ──► Secure authentication
            │
            ▼
    Step 7: M-006 (SignUpServlet) ──► Secure registration
            │
            ▼
    Step 8: M-013 (Session Management) ──► Secure sessions

    PHASE 3: Presentation Layer
    ═══════════════════════════
    
    Step 9: M-001 (Login UI) ──► Modern login
            │
            ▼
    Step 10: M-002 (Dashboard) ──► Modern navigation
            │
            ▼
    Step 11: M-003 (Account UI) ──► Modern account management
            │
            ▼
    Step 12: M-004 (Transaction UI) ──► Modern transactions

    PHASE 4: Infrastructure
    ═══════════════════════
    
    Step 13: M-014 (Configuration) ──► Externalized config
```

### 7.2 Migration Dependencies

| Step | Module | Depends On | Blocks |
|------|--------|------------|--------|
| 1 | M-011 | None | M-007, M-008, M-009, M-010 |
| 2 | M-007 | M-011 | M-005, M-006 |
| 3 | M-008, M-009 | M-011 | M-003, M-004 |
| 4 | M-010 | M-011 | M-004 |
| 5 | M-012 | None | M-005, M-006, M-013 |
| 6 | M-005 | M-007, M-012 | M-001 |
| 7 | M-006 | M-007, M-012 | M-001 |
| 8 | M-013 | M-012 | M-002 |
| 9 | M-001 | M-005, M-006 | None |
| 10 | M-002 | M-013 | None |
| 11 | M-003 | M-008, M-009 | None |
| 12 | M-004 | M-008, M-009, M-010 | None |
| 13 | M-014 | None | None |

---

## 8. Appendix

### 8.1 Module File Mapping

| Module ID | Files |
|-----------|-------|
| M-001 | login.html, SignUp.html |
| M-002 | afterlogin.jsp, index.html, Display.html, Logo.html |
| M-003 | AccountOverview.jsp, OpenBankAccount.jsp |
| M-004 | Deposit.jsp, Withdraw.jsp, Transfer.jsp, InquireTransactions.jsp |
| M-005 | LoginServlet.java |
| M-006 | SignUpServlet.java |
| M-007 | Account.java |
| M-008 | CheckingAccount.java |
| M-009 | SavingsAccount.java |
| M-010 | Transaction.java, EnquireTransaction.java |
| M-011 | DBConnection.java |
| M-012 | (To be created: SecurityConfig.java) |
| M-013 | (To be created: SessionConfig.java) |
| M-014 | (To be created: application.yml) |

### 8.2 Related Documents

| Document | Purpose |
|----------|---------|
| JAVA_UPGRADE_PATH.md | Java version upgrade details |
| SPRING_BOOT_MIGRATION.md | Spring Boot migration details |
| CURRENT_STATE_ARCHITECTURE.md | Current architecture |
| TARGET_STATE_ARCHITECTURE.md | Target architecture |

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before each wave  
**Status:** Approved
