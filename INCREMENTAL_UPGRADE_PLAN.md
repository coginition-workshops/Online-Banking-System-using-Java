# Incremental Upgrade Plan
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document defines the incremental upgrade strategy for modernizing the Online Banking System from its current legacy Java Servlet/JSP architecture to a modern Spring Boot 3.2.x platform. The upgrade is organized into five distinct waves, each with defined scope, risk assessment, rollback strategies, and success criteria. This phased approach minimizes risk while delivering incremental value throughout the modernization journey.

---

## 1. Upgrade Wave Overview

### 1.1 Wave Timeline Visualization

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        INCREMENTAL UPGRADE TIMELINE                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week:  1   2   3   4   5   6   7   8   9  10  11  12  13  14  15  16  17  18  19  20  21  22  23  24
           │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │   │
           ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼   ▼

    ┌─────────────────┐
    │    WAVE 1       │
    │   CRITICAL      │  Risk: CRITICAL
    │   SECURITY      │  Impact: HIGH
    │   Weeks 1-4     │  Rollback: LOW complexity
    └─────────────────┘
                      ├─ Checkpoint 1: Security Audit Pass

              ┌─────────────────┐
              │    WAVE 2       │
              │   BUILD &       │  Risk: LOW
              │   TEST INFRA    │  Impact: MEDIUM
              │   Weeks 3-6     │  Rollback: LOW complexity
              └─────────────────┘
                              ├─ Checkpoint 2: CI/CD Operational

                      ┌─────────────────────────────┐
                      │         WAVE 3              │
                      │   JAVA MODERNIZATION        │  Risk: HIGH
                      │   javax → jakarta           │  Impact: HIGH
                      │   Weeks 5-12                │  Rollback: MEDIUM complexity
                      └─────────────────────────────┘
                                                  ├─ Checkpoint 3: Framework Migration Complete

                                          ┌─────────────────────────────┐
                                          │         WAVE 4              │
                                          │   SPRING BOOT MIGRATION     │  Risk: HIGH
                                          │   Full Framework Adoption   │  Impact: HIGH
                                          │   Weeks 11-18               │  Rollback: HIGH complexity
                                          └─────────────────────────────┘
                                                                      ├─ Checkpoint 4: Spring Boot Live

                                                              ┌─────────────────────────────┐
                                                              │         WAVE 5              │
                                                              │   UI & INFRASTRUCTURE       │  Risk: MEDIUM
                                                              │   Modern Frontend + Cloud   │  Impact: HIGH
                                                              │   Weeks 17-24               │  Rollback: MEDIUM complexity
                                                              └─────────────────────────────┘
                                                                                          ├─ Checkpoint 5: Modernization Complete


    Legend:
    ═══════
    Risk Levels:     CRITICAL > HIGH > MEDIUM > LOW
    Impact Levels:   HIGH (core functionality) > MEDIUM (supporting) > LOW (peripheral)
    Rollback:        HIGH (complex data migration) > MEDIUM (code changes) > LOW (config only)
```

### 1.2 Wave Summary Table

| Wave | Name | Duration | Risk | Impact | Priority | Rollback Complexity |
|------|------|----------|------|--------|----------|---------------------|
| 1 | Critical Security | Weeks 1-4 | CRITICAL | HIGH | P0 | LOW |
| 2 | Build & Test Infrastructure | Weeks 3-6 | LOW | MEDIUM | P1 | LOW |
| 3 | Java Modernization | Weeks 5-12 | HIGH | HIGH | P1 | MEDIUM |
| 4 | Spring Boot Migration | Weeks 11-18 | HIGH | HIGH | P2 | HIGH |
| 5 | UI & Infrastructure | Weeks 17-24 | MEDIUM | HIGH | P2 | MEDIUM |

---

## 2. Risk/Impact Prioritization Matrix

### 2.1 Prioritization Framework

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      RISK/IMPACT PRIORITIZATION MATRIX                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

                                    IMPACT
                    LOW              MEDIUM              HIGH
                ┌─────────────────┬─────────────────┬─────────────────┐
                │                 │                 │                 │
           HIGH │   P2            │   P1            │   P0            │
                │   Schedule      │   Plan          │   IMMEDIATE     │
                │   for later     │   carefully     │   ACTION        │
                │                 │                 │                 │
    R    ───────┼─────────────────┼─────────────────┼─────────────────┤
    I          │                 │                 │                 │
    S   MEDIUM │   P3            │   P2            │   P1            │
    K          │   Backlog       │   Schedule      │   Plan          │
                │                 │   for later     │   carefully     │
                │                 │                 │                 │
         ───────┼─────────────────┼─────────────────┼─────────────────┤
                │                 │                 │                 │
           LOW  │   P4            │   P3            │   P2            │
                │   Optional      │   Backlog       │   Schedule      │
                │                 │                 │   for later     │
                │                 │                 │                 │
                └─────────────────┴─────────────────┴─────────────────┘

    Priority Definitions:
    ═════════════════════
    P0 - IMMEDIATE: Must be addressed before any other work. Security/compliance critical.
    P1 - PLAN CAREFULLY: High priority, requires careful planning and execution.
    P2 - SCHEDULE: Important but can be scheduled in upcoming sprints.
    P3 - BACKLOG: Add to backlog for future consideration.
    P4 - OPTIONAL: Nice to have, address if time permits.
```

### 2.2 Upgrade Items Prioritization

| ID | Upgrade Item | Risk | Impact | Priority | Wave | Rationale |
|----|--------------|------|--------|----------|------|-----------|
| SEC-001 | SQL Injection Fix | CRITICAL | HIGH | P0 | 1 | Active exploit vector, data breach risk |
| SEC-002 | Password Hashing (BCrypt) | CRITICAL | HIGH | P0 | 1 | Plaintext passwords, compliance violation |
| SEC-003 | Session Management | HIGH | HIGH | P0 | 1 | Credentials in URL, session hijacking |
| SEC-004 | Credential Externalization | HIGH | HIGH | P0 | 1 | Hardcoded DB credentials |
| SEC-005 | Input Validation | HIGH | HIGH | P0 | 1 | XSS and injection prevention |
| BLD-001 | Maven Build Setup | LOW | MEDIUM | P1 | 2 | Enables dependency management |
| BLD-002 | JUnit Test Framework | LOW | MEDIUM | P1 | 2 | Enables automated testing |
| BLD-003 | CI/CD Pipeline | LOW | MEDIUM | P1 | 2 | Enables continuous integration |
| JVM-001 | Java 21 Upgrade | MEDIUM | HIGH | P1 | 3 | LTS version, security patches |
| JVM-002 | javax → jakarta Migration | HIGH | HIGH | P1 | 3 | Namespace migration required |
| JVM-003 | Deprecated API Replacement | MEDIUM | MEDIUM | P2 | 3 | Code modernization |
| FRM-001 | Spring Boot Integration | HIGH | HIGH | P2 | 4 | Framework modernization |
| FRM-002 | Spring Security Setup | HIGH | HIGH | P2 | 4 | Security framework |
| FRM-003 | Spring Data JPA | MEDIUM | HIGH | P2 | 4 | ORM implementation |
| FRM-004 | Connection Pooling | MEDIUM | MEDIUM | P2 | 4 | Performance improvement |
| UI-001 | Frameset Removal | LOW | HIGH | P2 | 5 | Modern UI architecture |
| UI-002 | Responsive Design | LOW | HIGH | P2 | 5 | Mobile support |
| INF-001 | Docker Containerization | MEDIUM | MEDIUM | P2 | 5 | Deployment standardization |
| INF-002 | Monitoring Setup | LOW | MEDIUM | P3 | 5 | Observability |

### 2.3 Risk Categories

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           RISK CATEGORY BREAKDOWN                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ SECURITY RISKS (P0 - Immediate)                                                      │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │ SQL Injection (CWE-89)                                                      │   │
│   │ • All database queries use string concatenation                             │   │
│   │ • Every file with SQL is vulnerable                                         │   │
│   │ • Potential for complete database compromise                                │   │
│   │ • CVSS Score: 9.8 (Critical)                                                │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │ Plaintext Passwords (CWE-256)                                               │   │
│   │ • Passwords stored without hashing                                          │   │
│   │ • Direct comparison in authentication                                       │   │
│   │ • PCI-DSS and GDPR non-compliance                                           │   │
│   │ • CVSS Score: 9.1 (Critical)                                                │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │ Broken Session Management (CWE-384)                                         │   │
│   │ • Credentials passed via URL parameters                                     │   │
│   │ • No HTTP session usage                                                     │   │
│   │ • Session hijacking vulnerability                                           │   │
│   │ • CVSS Score: 8.1 (High)                                                    │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ TECHNICAL RISKS (P1 - Plan Carefully)                                                │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   • javax.servlet namespace deprecated (Jakarta EE 9+)                              │
│   • No build tool (manual compilation)                                              │
│   • No automated testing (0% coverage)                                              │
│   • Deprecated Java APIs (boxed type constructors)                                  │
│   • Raw JDBC without connection pooling                                             │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ OPERATIONAL RISKS (P2 - Schedule)                                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│   • No logging framework (System.out only)                                          │
│   • No monitoring or alerting                                                       │
│   • Manual deployment process                                                       │
│   • HTML Framesets (deprecated since HTML5)                                         │
│   • No responsive design (desktop only)                                             │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Wave 1: Critical Security (Weeks 1-4)

### 3.1 Scope and Objectives

**Primary Goal:** Eliminate critical security vulnerabilities that pose immediate risk of data breach or compliance violation.

| Objective | Description | Success Metric |
|-----------|-------------|----------------|
| SQL Injection Prevention | Replace all string concatenation with PreparedStatement | 0 SQL injection vulnerabilities |
| Password Security | Implement BCrypt hashing for all passwords | All passwords hashed with cost factor 12 |
| Session Management | Implement HTTP session-based authentication | No credentials in URLs |
| Credential Security | Externalize database credentials | No hardcoded credentials in source |
| Input Validation | Add validation for all user inputs | All inputs validated before processing |

### 3.2 Detailed Task Breakdown

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          WAVE 1: TASK BREAKDOWN                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

Week 1: SQL Injection Remediation
─────────────────────────────────
├── Day 1-2: Audit all SQL queries in codebase
│   ├── Account.java (signUp, signIn, changePassword)
│   ├── CheckingAccount.java (openAcct, deposit, Withdraw, getBalance)
│   ├── SavingsAccount.java (openAcct, deposit, Withdraw, getBalance)
│   └── Transaction.java (recordTransaction, searchTransaction)
│
├── Day 3-4: Convert to PreparedStatement
│   ├── Create parameterized query templates
│   ├── Replace string concatenation with parameter binding
│   └── Test each converted query
│
└── Day 5: Security testing
    ├── SQL injection penetration testing
    └── Code review for missed vulnerabilities

Week 2: Password Security Implementation
────────────────────────────────────────
├── Day 1: Add BCrypt dependency
│   └── org.mindrot:jbcrypt:0.4 (or Spring Security Crypto)
│
├── Day 2-3: Implement password hashing
│   ├── Modify Account.signUp() to hash passwords
│   ├── Modify Account.signIn() to verify hashed passwords
│   └── Modify Account.changePassword() for hash comparison
│
├── Day 4: Password migration strategy
│   ├── Create migration script for existing passwords
│   └── Implement "hash on first login" fallback
│
└── Day 5: Testing and validation
    ├── Unit tests for password hashing
    └── Integration tests for authentication flow

Week 3: Session Management
──────────────────────────
├── Day 1-2: Implement HTTP session handling
│   ├── Modify LoginServlet to create HttpSession
│   ├── Store user context in session attributes
│   └── Remove URL parameter passing
│
├── Day 3: Update all JSP pages
│   ├── Replace URL parameters with session.getAttribute()
│   ├── Add session validation checks
│   └── Implement session timeout handling
│
├── Day 4: Implement logout functionality
│   ├── Create LogoutServlet
│   ├── Invalidate session on logout
│   └── Clear session cookies
│
└── Day 5: Security testing
    ├── Session fixation testing
    └── Session hijacking testing

Week 4: Credential Externalization & Input Validation
─────────────────────────────────────────────────────
├── Day 1-2: Externalize credentials
│   ├── Create configuration file (outside webroot)
│   ├── Modify DBConnection to read from config
│   └── Document deployment configuration
│
├── Day 3-4: Input validation
│   ├── Add validation for all form inputs
│   ├── Implement whitelist validation for account types
│   ├── Add numeric validation for amounts
│   └── Sanitize all user inputs
│
└── Day 5: Final security audit
    ├── OWASP ZAP scan
    ├── Code review
    └── Documentation update
```

### 3.3 Risk Assessment

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| Breaking existing functionality | Medium | High | Comprehensive testing before deployment |
| Password migration issues | Medium | High | Implement "hash on first login" fallback |
| Session timeout issues | Low | Medium | Configure appropriate timeout values |
| Configuration errors | Medium | High | Environment-specific testing |

### 3.4 Rollback Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      WAVE 1: ROLLBACK STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

Rollback Complexity: LOW
Rollback Time: < 30 minutes

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK TRIGGERS                                                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│ • Authentication failures > 10% of login attempts                                   │
│ • Database errors > 5% of transactions                                              │
│ • Session management failures affecting > 5% of users                               │
│ • Critical functionality broken (deposits, withdrawals, transfers)                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK PROCEDURE                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ Step 1: Immediate Actions (< 5 minutes)                                             │
│ ────────────────────────────────────────                                            │
│ • Stop new deployments                                                              │
│ • Alert operations team                                                             │
│ • Begin incident documentation                                                      │
│                                                                                      │
│ Step 2: Code Rollback (< 10 minutes)                                                │
│ ────────────────────────────────────                                                │
│ • Git: git revert HEAD~n (revert Wave 1 commits)                                    │
│ • Redeploy previous WAR file from artifact repository                               │
│ • Verify application starts successfully                                            │
│                                                                                      │
│ Step 3: Database Rollback (if needed) (< 15 minutes)                                │
│ ─────────────────────────────────────────────────────                               │
│ • Password rollback: Restore from backup (passwords unchanged in Wave 1)            │
│ • Schema rollback: No schema changes in Wave 1                                      │
│                                                                                      │
│ Step 4: Verification (< 10 minutes)                                                 │
│ ─────────────────────────────────────                                               │
│ • Smoke test critical paths (login, deposit, withdraw, transfer)                    │
│ • Verify error rates return to baseline                                             │
│ • Confirm user sessions restored                                                    │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK ARTIFACTS                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ Pre-Deployment Checklist:                                                           │
│ ☐ Backup current WAR file                                                           │
│ ☐ Tag current commit as "pre-wave1-{date}"                                          │
│ ☐ Document current configuration                                                    │
│ ☐ Verify rollback scripts tested                                                    │
│                                                                                      │
│ Rollback Scripts:                                                                   │
│ • rollback-wave1.sh - Automated rollback script                                     │
│ • verify-rollback.sh - Post-rollback verification                                   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 3.5 Success Criteria

| Criterion | Measurement | Target |
|-----------|-------------|--------|
| SQL Injection Vulnerabilities | OWASP ZAP scan | 0 findings |
| Password Security | Code review | 100% passwords hashed |
| Session Security | Penetration test | No session vulnerabilities |
| Credential Security | Code scan | 0 hardcoded credentials |
| Functionality | Regression tests | 100% pass rate |

---

## 4. Wave 2: Build & Test Infrastructure (Weeks 3-6)

### 4.1 Scope and Objectives

**Primary Goal:** Establish modern build tooling and automated testing infrastructure to support ongoing development and future waves.

| Objective | Description | Success Metric |
|-----------|-------------|----------------|
| Maven Build | Create pom.xml with all dependencies | Successful mvn clean install |
| Unit Testing | Implement JUnit 5 test framework | > 50% code coverage |
| CI/CD Pipeline | Set up GitHub Actions workflow | Automated build on push |
| Code Quality | Integrate static analysis tools | SonarQube quality gate pass |

### 4.2 Detailed Task Breakdown

```
Week 3-4: Maven Build Setup
───────────────────────────
├── Create pom.xml with:
│   ├── Java 17 compiler target (interim before Java 21)
│   ├── Servlet API dependency
│   ├── JDBC driver dependency
│   ├── BCrypt dependency (from Wave 1)
│   ├── JUnit 5 test dependencies
│   └── Maven plugins (compiler, war, surefire)
│
├── Restructure project to Maven standard layout:
│   ├── src/main/java - Java source files
│   ├── src/main/webapp - JSP, HTML, web.xml
│   ├── src/main/resources - Configuration files
│   └── src/test/java - Test classes
│
└── Verify build:
    ├── mvn clean compile
    ├── mvn package
    └── Deploy WAR to Tomcat

Week 5-6: Testing & CI/CD
─────────────────────────
├── Unit Tests:
│   ├── AccountTest.java - Authentication tests
│   ├── CheckingAccountTest.java - Account operation tests
│   ├── SavingsAccountTest.java - Account operation tests
│   ├── TransactionTest.java - Transaction tests
│   └── DBConnectionTest.java - Database connection tests
│
├── Integration Tests:
│   ├── LoginIntegrationTest.java
│   └── TransactionIntegrationTest.java
│
├── CI/CD Pipeline (GitHub Actions):
│   ├── Build on push/PR
│   ├── Run unit tests
│   ├── Run integration tests
│   ├── Static analysis (SpotBugs, PMD)
│   └── Security scan (OWASP Dependency-Check)
│
└── Code Quality:
    ├── JaCoCo coverage reports
    └── SonarQube integration
```

### 4.3 Rollback Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      WAVE 2: ROLLBACK STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

Rollback Complexity: LOW
Rollback Time: < 15 minutes

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK TRIGGERS                                                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│ • Build failures blocking development                                               │
│ • CI/CD pipeline causing deployment issues                                          │
│ • Test framework conflicts with production code                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK PROCEDURE                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ Wave 2 changes are primarily additive (build config, tests, CI/CD).                 │
│ Rollback involves reverting to manual build process:                                │
│                                                                                      │
│ Step 1: Disable CI/CD                                                               │
│ • Disable GitHub Actions workflows                                                  │
│ • Revert to manual deployment process                                               │
│                                                                                      │
│ Step 2: Build Rollback                                                              │
│ • Use previous manual compilation scripts                                           │
│ • Deploy pre-Maven WAR file                                                         │
│                                                                                      │
│ Note: Wave 2 does not modify production code, so application                        │
│ functionality is unaffected by rollback.                                            │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 4.4 Success Criteria

| Criterion | Measurement | Target |
|-----------|-------------|--------|
| Build Success | mvn clean install | 100% success |
| Test Coverage | JaCoCo report | > 50% |
| CI/CD Pipeline | GitHub Actions | Green builds |
| Code Quality | SonarQube | Quality gate pass |

---

## 5. Wave 3: Java Modernization (Weeks 5-12)

### 5.1 Scope and Objectives

**Primary Goal:** Upgrade Java version and migrate from javax to jakarta namespace to ensure long-term supportability.

| Objective | Description | Success Metric |
|-----------|-------------|----------------|
| Java 21 Upgrade | Upgrade from Java 8/17 to Java 21 LTS | Compile and run on Java 21 |
| Namespace Migration | javax.servlet → jakarta.servlet | All imports updated |
| Deprecated API Removal | Replace deprecated Java APIs | 0 deprecation warnings |
| Modern Java Features | Adopt records, pattern matching, etc. | Code modernized |

### 5.2 Detailed Task Breakdown

```
Week 5-6: Java Version Upgrade
──────────────────────────────
├── Environment Setup:
│   ├── Install OpenJDK 21 LTS
│   ├── Update JAVA_HOME
│   └── Verify java -version
│
├── Build Configuration:
│   ├── Update pom.xml to Java 21
│   │   <maven.compiler.source>21</maven.compiler.source>
│   │   <maven.compiler.target>21</maven.compiler.target>
│   └── Update CI/CD to use Java 21
│
└── Compile and Test:
    ├── Fix any compilation errors
    ├── Run all unit tests
    └── Verify application functionality

Week 7-8: Namespace Migration (javax → jakarta)
───────────────────────────────────────────────
├── Update Dependencies:
│   ├── jakarta.servlet-api:6.0.0 (replaces javax.servlet-api)
│   ├── Update Tomcat to 10.1.x (Jakarta EE 10)
│   └── Update any other javax dependencies
│
├── Code Migration:
│   ├── Replace all javax.servlet imports with jakarta.servlet
│   │   ├── LoginServlet.java
│   │   ├── SignUpServlet.java
│   │   └── All JSP pages
│   ├── Update web.xml namespace
│   └── Update any javax.* references
│
└── Testing:
    ├── Verify servlet functionality
    ├── Test all JSP pages
    └── Integration testing

Week 9-10: Deprecated API Replacement
─────────────────────────────────────
├── Boxed Type Constructors:
│   ├── new Long(x) → Long.valueOf(x)
│   ├── new Double(x) → Double.valueOf(x)
│   └── new Float(x) → Float.valueOf(x)
│
├── Raw Types:
│   ├── Vector → Vector<String> or ArrayList<String>
│   └── Add generics to all collections
│
├── JDBC Modernization:
│   ├── Remove Class.forName() driver loading
│   └── Use try-with-resources for connections
│
└── Date/Time API:
    ├── Replace java.util.Date with java.time
    └── Update Transaction date handling

Week 11-12: Modern Java Features
────────────────────────────────
├── Records (where applicable):
│   └── Consider DTOs as records
│
├── Pattern Matching:
│   └── instanceof pattern matching
│
├── Text Blocks:
│   └── Multi-line SQL queries
│
├── Switch Expressions:
│   └── Modernize switch statements
│
└── Final Testing:
    ├── Full regression testing
    ├── Performance testing
    └── Security scan
```

### 5.3 Rollback Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      WAVE 3: ROLLBACK STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

Rollback Complexity: MEDIUM
Rollback Time: < 1 hour

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK TRIGGERS                                                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│ • Java 21 runtime issues in production                                              │
│ • Jakarta namespace causing compatibility issues                                    │
│ • Performance degradation > 20%                                                     │
│ • Critical functionality failures                                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK PROCEDURE                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ Step 1: Environment Rollback (< 15 minutes)                                         │
│ ───────────────────────────────────────────                                         │
│ • Switch JAVA_HOME back to Java 17                                                  │
│ • Restart application server with Java 17                                           │
│                                                                                      │
│ Step 2: Code Rollback (< 30 minutes)                                                │
│ ────────────────────────────────────                                                │
│ • Git: git checkout pre-wave3-tag                                                   │
│ • Rebuild with Java 17 target                                                       │
│ • Deploy previous WAR file                                                          │
│                                                                                      │
│ Step 3: Tomcat Rollback (< 15 minutes)                                              │
│ ──────────────────────────────────────                                              │
│ • Switch back to Tomcat 9.x (javax.servlet)                                         │
│ • Redeploy application                                                              │
│                                                                                      │
│ Step 4: Verification                                                                │
│ ────────────────────                                                                │
│ • Smoke test all critical paths                                                     │
│ • Verify error rates                                                                │
│ • Confirm functionality restored                                                    │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK ARTIFACTS                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ Pre-Deployment Checklist:                                                           │
│ ☐ Backup Java 17 environment configuration                                          │
│ ☐ Tag current commit as "pre-wave3-{date}"                                          │
│ ☐ Backup Tomcat 9.x installation                                                    │
│ ☐ Document current dependency versions                                              │
│                                                                                      │
│ Rollback Scripts:                                                                   │
│ • rollback-java21.sh - Reverts Java version                                         │
│ • rollback-jakarta.sh - Reverts namespace changes                                   │
│ • rollback-tomcat.sh - Reverts Tomcat version                                       │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 5.4 Success Criteria

| Criterion | Measurement | Target |
|-----------|-------------|--------|
| Java Version | java -version | OpenJDK 21 |
| Namespace | Code scan | 0 javax.servlet references |
| Deprecations | Compiler warnings | 0 deprecation warnings |
| Functionality | Regression tests | 100% pass rate |
| Performance | Load test | No degradation > 10% |

---

## 6. Wave 4: Spring Boot Migration (Weeks 11-18)

### 6.1 Scope and Objectives

**Primary Goal:** Migrate from raw Servlet/JSP architecture to Spring Boot 3.2.x framework for improved maintainability, security, and developer productivity.

| Objective | Description | Success Metric |
|-----------|-------------|----------------|
| Spring Boot Setup | Initialize Spring Boot 3.2.x project | Application starts |
| Spring Security | Implement authentication/authorization | Secure endpoints |
| Spring Data JPA | Replace raw JDBC with JPA | All queries via JPA |
| REST API | Create RESTful API endpoints | API documentation |

### 6.2 Detailed Task Breakdown

```
Week 11-12: Spring Boot Foundation
──────────────────────────────────
├── Project Setup:
│   ├── Add Spring Boot parent POM
│   ├── Add Spring Boot starters:
│   │   ├── spring-boot-starter-web
│   │   ├── spring-boot-starter-data-jpa
│   │   ├── spring-boot-starter-security
│   │   ├── spring-boot-starter-validation
│   │   └── spring-boot-starter-thymeleaf
│   └── Configure application.yml
│
├── Entity Classes:
│   ├── User.java (JPA entity)
│   ├── Account.java (JPA entity)
│   ├── Transaction.java (JPA entity)
│   └── AuditEvent.java (JPA entity)
│
└── Repository Layer:
    ├── UserRepository.java
    ├── AccountRepository.java
    └── TransactionRepository.java

Week 13-14: Service Layer Migration
───────────────────────────────────
├── Service Classes:
│   ├── AuthService.java
│   │   ├── authenticate()
│   │   ├── register()
│   │   └── changePassword()
│   ├── AccountService.java
│   │   ├── getAccounts()
│   │   ├── openAccount()
│   │   └── closeAccount()
│   └── TransactionService.java
│       ├── deposit()
│       ├── withdraw()
│       ├── transfer()
│       └── getHistory()
│
└── Business Logic Migration:
    ├── Move logic from old classes to services
    ├── Add @Transactional annotations
    └── Implement validation

Week 15-16: Spring Security Implementation
──────────────────────────────────────────
├── Security Configuration:
│   ├── SecurityConfig.java
│   ├── JWT token provider
│   ├── Authentication filter
│   └── Authorization rules
│
├── Security Features:
│   ├── BCrypt password encoding
│   ├── CSRF protection
│   ├── Session management (Redis)
│   ├── Rate limiting
│   └── Audit logging
│
└── Testing:
    ├── Security integration tests
    └── Penetration testing

Week 17-18: Controller Layer & API
──────────────────────────────────
├── REST Controllers:
│   ├── AuthController.java
│   ├── AccountController.java
│   ├── TransactionController.java
│   └── AdminController.java
│
├── API Documentation:
│   ├── OpenAPI/Swagger setup
│   └── API documentation
│
├── Error Handling:
│   ├── Global exception handler
│   └── Custom error responses
│
└── Final Integration:
    ├── Remove old Servlet/JSP code
    ├── Full regression testing
    └── Performance testing
```

### 6.3 Rollback Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      WAVE 4: ROLLBACK STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

Rollback Complexity: HIGH
Rollback Time: 2-4 hours

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK TRIGGERS                                                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│ • Spring Boot application fails to start                                            │
│ • Critical security vulnerabilities introduced                                      │
│ • Data integrity issues with JPA                                                    │
│ • Performance degradation > 30%                                                     │
│ • Multiple critical bugs in production                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK PROCEDURE                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ IMPORTANT: Wave 4 is a major architectural change. Rollback requires                │
│ maintaining parallel deployments during transition period.                          │
│                                                                                      │
│ Parallel Deployment Strategy:                                                       │
│ ─────────────────────────────                                                       │
│ • Run both old (Servlet/JSP) and new (Spring Boot) in parallel                      │
│ • Use feature flags to route traffic                                                │
│ • Gradually shift traffic to new system                                             │
│ • Maintain old system for 2 weeks after full cutover                                │
│                                                                                      │
│ Step 1: Traffic Routing (< 5 minutes)                                               │
│ ─────────────────────────────────────                                               │
│ • Switch load balancer to route 100% traffic to old system                          │
│ • Disable feature flags for new system                                              │
│                                                                                      │
│ Step 2: Verify Old System (< 15 minutes)                                            │
│ ────────────────────────────────────────                                            │
│ • Confirm old system handling all traffic                                           │
│ • Verify error rates return to baseline                                             │
│ • Check database consistency                                                        │
│                                                                                      │
│ Step 3: Data Reconciliation (if needed) (1-3 hours)                                 │
│ ───────────────────────────────────────────────────                                 │
│ • Compare data between old and new systems                                          │
│ • Reconcile any discrepancies                                                       │
│ • Restore from backup if necessary                                                  │
│                                                                                      │
│ Step 4: Post-Rollback Actions                                                       │
│ ─────────────────────────────                                                       │
│ • Document issues that triggered rollback                                           │
│ • Plan fixes before next deployment attempt                                         │
│ • Schedule post-mortem review                                                       │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK ARTIFACTS                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ Pre-Deployment Checklist:                                                           │
│ ☐ Old system deployed and running in parallel                                       │
│ ☐ Load balancer configured for traffic splitting                                    │
│ ☐ Feature flags configured and tested                                               │
│ ☐ Database backup taken                                                             │
│ ☐ Rollback runbook reviewed by team                                                 │
│ ☐ On-call team briefed on rollback procedure                                        │
│                                                                                      │
│ Rollback Scripts:                                                                   │
│ • switch-traffic.sh - Routes traffic to old system                                  │
│ • verify-old-system.sh - Health checks for old system                               │
│ • reconcile-data.sh - Data reconciliation script                                    │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 6.4 Success Criteria

| Criterion | Measurement | Target |
|-----------|-------------|--------|
| Application Startup | Spring Boot logs | Successful startup |
| Security | OWASP ZAP scan | 0 critical/high findings |
| API Functionality | Integration tests | 100% pass rate |
| Performance | Load test | Response time < 500ms P95 |
| Code Coverage | JaCoCo | > 80% |

---

## 7. Wave 5: UI & Infrastructure (Weeks 17-24)

### 7.1 Scope and Objectives

**Primary Goal:** Modernize the user interface and establish cloud-ready infrastructure for scalability and observability.

| Objective | Description | Success Metric |
|-----------|-------------|----------------|
| UI Modernization | Replace HTML Framesets with modern UI | Responsive design |
| Containerization | Docker images for deployment | Docker build success |
| Monitoring | Implement observability stack | Dashboards operational |
| Cloud Readiness | Prepare for cloud deployment | Cloud deployment guide |

### 7.2 Detailed Task Breakdown

```
Week 17-18: UI Modernization
────────────────────────────
├── Option A: Thymeleaf (Server-Side):
│   ├── Create Thymeleaf templates
│   ├── Implement responsive layout (Bootstrap 5)
│   ├── Replace all JSP pages
│   └── Add client-side validation
│
├── Option B: React/Next.js (Client-Side):
│   ├── Create Next.js 15 project
│   ├── Implement React components
│   ├── Connect to REST API
│   └── Add state management
│
└── Common:
    ├── Accessibility (WCAG 2.1 AA)
    ├── Mobile responsiveness
    └── Cross-browser testing

Week 19-20: Docker Containerization
───────────────────────────────────
├── Dockerfile:
│   ├── Multi-stage build
│   ├── Java 21 base image
│   ├── Security hardening
│   └── Health check endpoint
│
├── Docker Compose:
│   ├── Application container
│   ├── SQL Server container
│   ├── Redis container
│   └── Network configuration
│
└── Container Registry:
    ├── Push to registry
    └── Versioning strategy

Week 21-22: Monitoring & Observability
──────────────────────────────────────
├── Logging:
│   ├── Structured logging (JSON)
│   ├── Log aggregation (ELK/Loki)
│   └── Log retention policy
│
├── Metrics:
│   ├── Micrometer integration
│   ├── Prometheus scraping
│   └── Grafana dashboards
│
├── Tracing:
│   ├── Distributed tracing
│   └── Request correlation
│
└── Alerting:
    ├── Alert rules
    └── Notification channels

Week 23-24: Cloud Readiness & Documentation
───────────────────────────────────────────
├── Cloud Configuration:
│   ├── Environment-specific configs
│   ├── Secrets management
│   └── Health endpoints
│
├── Kubernetes (Optional):
│   ├── Deployment manifests
│   ├── Service definitions
│   ├── Ingress configuration
│   └── HPA for auto-scaling
│
├── Documentation:
│   ├── Deployment guide
│   ├── Operations runbook
│   ├── Architecture decision records
│   └── API documentation
│
└── Final Validation:
    ├── End-to-end testing
    ├── Performance testing
    ├── Security audit
    └── Compliance verification
```

### 7.3 Rollback Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      WAVE 5: ROLLBACK STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

Rollback Complexity: MEDIUM
Rollback Time: 1-2 hours

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK TRIGGERS                                                                    │
├─────────────────────────────────────────────────────────────────────────────────────┤
│ • UI rendering issues affecting > 10% of users                                      │
│ • Container orchestration failures                                                  │
│ • Monitoring causing performance issues                                             │
│ • Cloud deployment failures                                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ ROLLBACK PROCEDURE                                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ UI Rollback:                                                                        │
│ ────────────                                                                        │
│ • Switch to previous UI version via feature flag                                    │
│ • Redeploy previous frontend assets                                                 │
│ • Clear CDN cache                                                                   │
│                                                                                      │
│ Container Rollback:                                                                 │
│ ──────────────────                                                                  │
│ • Roll back to previous container image tag                                         │
│ • docker-compose down && docker-compose up (previous version)                       │
│ • Or: kubectl rollout undo deployment/banking-app                                   │
│                                                                                      │
│ Monitoring Rollback:                                                                │
│ ───────────────────                                                                 │
│ • Disable monitoring agents if causing issues                                       │
│ • Revert to basic logging                                                           │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 7.4 Success Criteria

| Criterion | Measurement | Target |
|-----------|-------------|--------|
| UI Responsiveness | Mobile testing | Works on all screen sizes |
| Container Build | Docker build | Successful build |
| Monitoring | Dashboard | All metrics visible |
| Documentation | Review | Complete and accurate |
| Performance | Load test | Handles 10x current load |

---

## 8. Checkpoint Gates

### 8.1 Gate Criteria

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          CHECKPOINT GATE CRITERIA                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ CHECKPOINT 1: Post-Wave 1 (Week 4)                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ MUST PASS:                                                                          │
│ ☐ Zero SQL injection vulnerabilities (OWASP ZAP scan)                               │
│ ☐ All passwords hashed with BCrypt                                                  │
│ ☐ HTTP session management implemented                                               │
│ ☐ No hardcoded credentials in source code                                           │
│ ☐ All regression tests passing                                                      │
│                                                                                      │
│ GATE DECISION: Proceed to Wave 2 only if ALL criteria met                           │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ CHECKPOINT 2: Post-Wave 2 (Week 6)                                                   │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ MUST PASS:                                                                          │
│ ☐ Maven build succeeds (mvn clean install)                                          │
│ ☐ Test coverage > 50%                                                               │
│ ☐ CI/CD pipeline operational                                                        │
│ ☐ All Wave 1 security fixes still in place                                          │
│                                                                                      │
│ GATE DECISION: Proceed to Wave 3 only if ALL criteria met                           │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ CHECKPOINT 3: Post-Wave 3 (Week 12)                                                  │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ MUST PASS:                                                                          │
│ ☐ Application runs on Java 21                                                       │
│ ☐ Zero javax.servlet references (all jakarta.servlet)                               │
│ ☐ Zero deprecation warnings                                                         │
│ ☐ Performance within 10% of baseline                                                │
│ ☐ All regression tests passing                                                      │
│                                                                                      │
│ GATE DECISION: Proceed to Wave 4 only if ALL criteria met                           │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ CHECKPOINT 4: Post-Wave 4 (Week 18)                                                  │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ MUST PASS:                                                                          │
│ ☐ Spring Boot application starts successfully                                       │
│ ☐ All API endpoints functional                                                      │
│ ☐ Spring Security configured and tested                                             │
│ ☐ Test coverage > 80%                                                               │
│ ☐ Performance within 20% of baseline                                                │
│ ☐ Security scan passes (0 critical/high)                                            │
│                                                                                      │
│ GATE DECISION: Proceed to Wave 5 only if ALL criteria met                           │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│ CHECKPOINT 5: Post-Wave 5 (Week 24)                                                  │
├─────────────────────────────────────────────────────────────────────────────────────┤
│                                                                                      │
│ MUST PASS:                                                                          │
│ ☐ Modern UI deployed and functional                                                 │
│ ☐ Docker containers building and running                                            │
│ ☐ Monitoring dashboards operational                                                 │
│ ☐ Documentation complete                                                            │
│ ☐ Final security audit passed                                                       │
│ ☐ Performance meets targets (< 500ms P95)                                           │
│ ☐ Compliance requirements met (PCI-DSS, GDPR)                                       │
│                                                                                      │
│ GATE DECISION: Modernization complete, enter maintenance mode                       │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 9. Contingency Plans

### 9.1 Risk Contingencies

| Risk | Probability | Contingency |
|------|-------------|-------------|
| Wave 1 security fixes break functionality | Medium | Extend Wave 1 by 1 week, add more testing |
| Java 21 compatibility issues | Low | Fall back to Java 17 LTS |
| Spring Boot migration complexity | Medium | Extend Wave 4, consider incremental migration |
| Team capacity constraints | Medium | Prioritize P0/P1 items, defer P2+ |
| Third-party dependency issues | Low | Identify alternative libraries |

### 9.2 Escalation Path

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          ESCALATION PATH                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

Level 1: Team Lead
──────────────────
• Minor issues (< 1 day delay)
• Technical decisions within scope
• Resource allocation within team

Level 2: Project Manager
────────────────────────
• Schedule impacts (1-5 days)
• Scope change requests
• Cross-team dependencies

Level 3: Steering Committee
───────────────────────────
• Major schedule impacts (> 1 week)
• Budget overruns
• Scope reduction decisions
• Go/No-Go for wave progression

Level 4: Executive Sponsor
──────────────────────────
• Project cancellation consideration
• Major strategic pivots
• Significant budget increases
```

---

## 10. Appendix

### 10.1 Rollback Script Templates

**rollback-wave1.sh**
```bash
#!/bin/bash
# Wave 1 Rollback Script

echo "Starting Wave 1 Rollback..."

# Stop current deployment
echo "Stopping current deployment..."
systemctl stop tomcat

# Restore previous WAR
echo "Restoring previous WAR file..."
cp /backup/banking-app-pre-wave1.war /opt/tomcat/webapps/banking-app.war

# Restart Tomcat
echo "Restarting Tomcat..."
systemctl start tomcat

# Verify
echo "Verifying rollback..."
curl -s http://localhost:8080/banking-app/health | grep "UP"

echo "Wave 1 Rollback Complete"
```

**rollback-wave4.sh**
```bash
#!/bin/bash
# Wave 4 Rollback Script (Traffic Switch)

echo "Starting Wave 4 Rollback..."

# Switch traffic to old system
echo "Switching traffic to legacy system..."
kubectl patch ingress banking-ingress -p '{"spec":{"rules":[{"host":"banking.example.com","http":{"paths":[{"path":"/","pathType":"Prefix","backend":{"service":{"name":"banking-legacy","port":{"number":8080}}}}]}}]}}'

# Disable feature flags
echo "Disabling feature flags..."
curl -X POST http://feature-flags/api/flags/spring-boot-enabled -d '{"enabled": false}'

# Verify old system
echo "Verifying legacy system..."
curl -s http://banking.example.com/health | grep "UP"

echo "Wave 4 Rollback Complete - Traffic routed to legacy system"
```

### 10.2 References

- UPGRADE_ASSESSMENT_REPORT.md - Original assessment
- TECH_DEBT_REGISTER.md - Technical debt inventory
- CVE_REPORT.md - Security vulnerabilities
- DEPENDENCY_INVENTORY.md - Dependency analysis
- TARGET_STATE_ARCHITECTURE.md - Target architecture
- BUSINESS_CASE.md - Financial justification

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After each wave completion  
**Status:** Approved for Execution
