# Sprint Backlog
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Scrum Master:** Project Management Office  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This Sprint Backlog provides detailed sprint-by-sprint planning for the Online Banking System modernization initiative. The project spans 12 sprints over 24 weeks with a 7 FTE team delivering approximately 45-50 story points per sprint. Each sprint includes comprehensive Definition of Done (DoD) with compile and test case requirements.

---

## 1. Sprint Planning Overview

### 1.1 Sprint Configuration

| Parameter | Value |
|-----------|-------|
| Sprint Duration | 2 weeks |
| Total Sprints | 12 |
| Team Size | 7 FTE |
| Target Velocity | 45-50 story points/sprint |
| Total Story Points | 563 |
| Working Days/Sprint | 10 |
| Daily Standup | 15 minutes |
| Sprint Planning | 4 hours |
| Sprint Review | 2 hours |
| Sprint Retrospective | 1.5 hours |

### 1.2 Team Composition

| Role | Count | Allocation | Responsibilities |
|------|-------|------------|------------------|
| Tech Lead | 1 | 100% | Architecture, code review, technical decisions |
| Senior Developer | 2 | 100% | Complex features, mentoring, security fixes |
| Developer | 2 | 100% | Feature development, unit testing |
| QA Engineer | 1 | 100% | Test planning, automation, quality gates |
| DevOps Engineer | 0.5 | 50% | CI/CD, infrastructure, deployment |
| Scrum Master | 0.5 | 50% | Facilitation, impediment removal |

### 1.3 Sprint Calendar

```
Sprint Timeline (24 Weeks)
==========================

Week:  1   2   3   4   5   6   7   8   9  10  11  12  13  14  15  16  17  18  19  20  21  22  23  24
       |---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
       
       [  S0  ][  S1  ][  S2  ][  S3  ][  S4  ][  S5  ][  S6  ][  S7  ][  S8  ][  S9  ][ S10 ][ S11 ][ S12 ]
       
       Foundation  Security   Build    Java 11  Java 17  Java 21  Spring   Domain   Service  Control  UI      Infra    Final
                   Fixes      Infra    Migrate  Migrate  Migrate  Boot     Layer    Layer    Layer    Modern  Deploy   Release

Release Points:
       R1.0.0 ────────────────┘ (Week 4)
       R2.0.0 ────────────────────────┘ (Week 6)
       R3.0.0 ────────────────────────────────────────────────────┘ (Week 12)
       R4.0.0 ────────────────────────────────────────────────────────────────────────────────┘ (Week 18)
       R5.0.0 ────────────────────────────────────────────────────────────────────────────────────────────────┘ (Week 24)
```

---

## 2. Global Definition of Done (DoD)

### 2.1 Code Quality Requirements

Every sprint item must meet these criteria before being marked as "Done":

**Compilation Requirements:**
- [ ] Code compiles without errors: `mvn clean compile`
- [ ] No compilation warnings (or documented exceptions)
- [ ] All dependencies resolve successfully
- [ ] Build produces valid artifact (WAR/JAR)

**Test Case Requirements:**
- [ ] Unit tests written for all new/modified code
- [ ] Unit tests pass: `mvn test`
- [ ] Test coverage >= 50% for modified files
- [ ] Integration tests pass (where applicable)
- [ ] No test regressions

**Code Review Requirements:**
- [ ] Code reviewed by at least one other developer
- [ ] Review comments addressed
- [ ] No critical issues from static analysis
- [ ] Follows coding standards

**Documentation Requirements:**
- [ ] JavaDoc for public methods
- [ ] README updated (if applicable)
- [ ] API documentation updated (if applicable)

### 2.2 Sprint-Specific DoD Additions

Each sprint may have additional DoD criteria based on the work being done. These are documented in each sprint section below.

---

## 3. Sprint 0: Foundation & Setup (Weeks 1-2)

### 3.1 Sprint Goal

Establish project foundation including Maven build configuration, development environment setup, and initial CI/CD pipeline.

### 3.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S0-001 | Create Maven pom.xml with all dependencies | 5 | Must | Tech Lead |
| S0-002 | Restructure project to Maven standard layout | 5 | Must | Senior Dev 1 |
| S0-003 | Configure JUnit 5 testing framework | 3 | Must | QA Engineer |
| S0-004 | Set up GitHub Actions CI workflow | 5 | Must | DevOps |
| S0-005 | Configure Checkstyle and SpotBugs | 3 | Should | Senior Dev 2 |
| S0-006 | Create development environment documentation | 2 | Should | Developer 1 |
| S0-007 | Set up code coverage reporting (JaCoCo) | 2 | Should | QA Engineer |
| S0-008 | Configure branch protection rules | 1 | Must | Tech Lead |
| S0-009 | Create .gitignore and .editorconfig | 1 | Must | Developer 2 |

**Total Story Points:** 27

### 3.3 Sprint 0 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # Compiles without errors
mvn clean package -DskipTests        # Produces WAR file
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # JUnit 5 framework configured
mvn verify                           # Integration test phase works
```

**Additional Criteria:**
- [ ] Maven build succeeds on local machine
- [ ] Maven build succeeds in GitHub Actions
- [ ] Project structure follows Maven conventions:
  ```
  src/
    main/
      java/           # Java source files
      resources/      # Configuration files
      webapp/         # Web resources (JSP, HTML)
    test/
      java/           # Test source files
      resources/      # Test configuration
  ```
- [ ] CI pipeline triggers on push and PR
- [ ] Code quality tools report generated

### 3.4 Sprint 0 Acceptance Tests

| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S0-T001 | Run `mvn clean compile` | BUILD SUCCESS |
| S0-T002 | Run `mvn clean package` | WAR file created in target/ |
| S0-T003 | Run `mvn test` | 0 tests run (framework ready) |
| S0-T004 | Push to feature branch | CI workflow triggers |
| S0-T005 | Create PR | Quality checks run |

---

## 4. Sprint 1: Critical Security Fixes (Weeks 3-4)

### 4.1 Sprint Goal

Eliminate all SQL injection vulnerabilities and implement secure password hashing. This is the highest priority security work.

### 4.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S1-001 | US-001: Parameterized queries in Account.java | 8 | Must | Senior Dev 1 |
| S1-002 | US-001: Parameterized queries in CheckingAccount.java | 8 | Must | Senior Dev 2 |
| S1-003 | US-001: Parameterized queries in SavingsAccount.java | 8 | Must | Developer 1 |
| S1-004 | US-001: Parameterized queries in Transaction.java | 5 | Must | Developer 2 |
| S1-005 | US-002: SQL injection security tests | 5 | Must | QA Engineer |
| S1-006 | US-005: BCrypt password hashing implementation | 8 | Must | Senior Dev 1 |
| S1-007 | US-006: BCrypt cost factor configuration | 3 | Must | Senior Dev 2 |
| S1-008 | US-007: Password migration on first login | 3 | Should | Developer 1 |
| S1-009 | Security code review | 2 | Must | Tech Lead |

**Total Story Points:** 50

### 4.3 Sprint 1 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # No compilation errors
mvn clean compile -Xlint:all         # No warnings related to security
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*SQLInjection*       # SQL injection tests pass
mvn test -Dtest=*Password*           # Password tests pass
```

**Security Test Cases:**
| Test ID | Test Description | Input | Expected Result |
|---------|------------------|-------|-----------------|
| S1-T001 | SQL injection in login username | `' OR '1'='1` | Login fails, no data exposed |
| S1-T002 | SQL injection in login password | `' OR '1'='1` | Login fails |
| S1-T003 | SQL injection in account lookup | `1; DROP TABLE users;--` | Query fails safely |
| S1-T004 | SQL injection in transaction search | `' UNION SELECT * FROM users--` | Query fails safely |
| S1-T005 | Password hashing on signup | Valid password | BCrypt hash stored (starts with $2) |
| S1-T006 | Password verification | Correct password | Login succeeds |
| S1-T007 | Password verification | Incorrect password | Login fails |
| S1-T008 | Legacy password migration | Plaintext password | Hash stored after login |

**Additional Criteria:**
- [ ] Zero SQL string concatenation in database queries
- [ ] All passwords stored as BCrypt hashes
- [ ] BCrypt cost factor >= 12
- [ ] OWASP ZAP scan: 0 SQL injection findings
- [ ] Code coverage >= 60% for modified files

### 4.4 Sprint 1 Unit Test Requirements

```java
// Required test classes
AccountSecurityTest.java
  - testSignUpWithSQLInjectionAttempt()
  - testSignInWithSQLInjectionAttempt()
  - testPasswordHashedOnSignUp()
  - testPasswordVerification()
  - testLegacyPasswordMigration()

CheckingAccountSecurityTest.java
  - testOpenAccountWithSQLInjection()
  - testDepositWithSQLInjection()
  - testWithdrawWithSQLInjection()
  - testGetBalanceWithSQLInjection()

SavingsAccountSecurityTest.java
  - testOpenAccountWithSQLInjection()
  - testDepositWithSQLInjection()
  - testWithdrawWithSQLInjection()
  - testGetBalanceWithSQLInjection()

TransactionSecurityTest.java
  - testRecordTransactionWithSQLInjection()
  - testSearchTransactionWithSQLInjection()
```

---

## 5. Sprint 2: Session Management & Build Infrastructure (Weeks 5-6)

### 5.1 Sprint Goal

Implement secure HTTP session management and complete build infrastructure setup including CI/CD pipeline and code quality tools.

### 5.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S2-001 | US-009: HTTP session authentication | 8 | Must | Senior Dev 1 |
| S2-002 | US-010: Session timeout configuration | 5 | Must | Senior Dev 2 |
| S2-003 | US-011: Secure logout implementation | 3 | Must | Developer 1 |
| S2-004 | US-012: Session fixation protection | 5 | Must | Developer 2 |
| S2-005 | US-013: Environment variable credentials | 5 | Must | DevOps |
| S2-006 | US-014: Configuration file template | 3 | Should | Developer 1 |
| S2-007 | US-015: Secrets scanning in CI | 5 | Should | DevOps |
| S2-008 | Session management tests | 5 | Must | QA Engineer |
| S2-009 | Integration test setup | 5 | Should | QA Engineer |
| S2-010 | Security documentation | 3 | Should | Tech Lead |

**Total Story Points:** 47

### 5.3 Sprint 2 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # No compilation errors
mvn clean package                    # WAR file created
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*Session*            # Session tests pass
mvn verify                           # Integration tests pass
```

**Session Management Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S2-T001 | Login creates session | Session ID generated |
| S2-T002 | Session stores user info | User ID in session attributes |
| S2-T003 | No credentials in URL | URL contains no password |
| S2-T004 | Session timeout after 30 min | Session invalidated |
| S2-T005 | Logout invalidates session | Session no longer valid |
| S2-T006 | Session fixation protection | New session ID after login |
| S2-T007 | Protected page without session | Redirect to login |
| S2-T008 | Environment credentials | App starts with env vars |
| S2-T009 | Missing credentials | App fails with clear error |

**Additional Criteria:**
- [ ] No credentials in URL parameters
- [ ] Session timeout configured (30 minutes)
- [ ] Session ID regenerated after login
- [ ] No hardcoded credentials in source code
- [ ] Secrets scanning enabled in CI
- [ ] Code coverage >= 55% overall

### 5.4 Sprint 2 Unit Test Requirements

```java
// Required test classes
SessionManagementTest.java
  - testSessionCreatedOnLogin()
  - testSessionStoresUserInfo()
  - testNoCredentialsInURL()
  - testSessionTimeout()
  - testLogoutInvalidatesSession()
  - testSessionFixationProtection()
  - testProtectedPageRequiresSession()

CredentialSecurityTest.java
  - testEnvironmentVariableCredentials()
  - testMissingCredentialsFails()
  - testNoHardcodedCredentials()
```

---

## 6. Sprint 3: Input Validation & Java 11 Preparation (Weeks 7-8)

### 6.1 Sprint Goal

Complete input validation implementation and prepare codebase for Java 11 migration including deprecated API identification and replacement planning.

### 6.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S3-001 | US-016: User-friendly validation messages | 5 | Must | Developer 1 |
| S3-002 | US-017: Whitelist validation for account types | 3 | Must | Developer 2 |
| S3-003 | US-018: Validation utility library | 5 | Should | Senior Dev 1 |
| S3-004 | US-019: Currency amount validation | 3 | Must | Developer 1 |
| S3-005 | Input validation tests | 5 | Must | QA Engineer |
| S3-006 | Identify Java 8 deprecated APIs | 3 | Must | Tech Lead |
| S3-007 | Replace deprecated boxed type constructors | 5 | Must | Senior Dev 2 |
| S3-008 | Add generics to raw type usages | 3 | Should | Developer 2 |
| S3-009 | Update JDBC driver loading | 2 | Should | Senior Dev 1 |
| S3-010 | Java 11 compatibility testing | 3 | Must | QA Engineer |

**Total Story Points:** 37

### 6.3 Sprint 3 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # No compilation errors
mvn clean compile -Xlint:deprecation # Document deprecation warnings
mvn clean compile -Xlint:unchecked   # No unchecked warnings
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*Validation*         # Validation tests pass
mvn test -Djava.version=11           # Tests pass on Java 11
```

**Input Validation Test Cases:**
| Test ID | Test Description | Input | Expected Result |
|---------|------------------|-------|-----------------|
| S3-T001 | Empty username | "" | Validation error message |
| S3-T002 | Invalid account type | "INVALID" | Validation error message |
| S3-T003 | Negative amount | -100.00 | Validation error message |
| S3-T004 | Invalid currency format | "abc" | Validation error message |
| S3-T005 | Valid account type | "CHECKING" | Validation passes |
| S3-T006 | Valid amount | 100.00 | Validation passes |
| S3-T007 | XSS attempt in input | `<script>` | Input sanitized |

**Additional Criteria:**
- [ ] All user inputs validated before processing
- [ ] Clear error messages for validation failures
- [ ] No raw type warnings
- [ ] No deprecated API usage (or documented plan)
- [ ] Code compiles on Java 11
- [ ] Code coverage >= 55% overall

### 6.4 Sprint 3 Unit Test Requirements

```java
// Required test classes
InputValidationTest.java
  - testEmptyUsernameValidation()
  - testInvalidAccountTypeValidation()
  - testNegativeAmountValidation()
  - testInvalidCurrencyFormatValidation()
  - testValidAccountTypeValidation()
  - testValidAmountValidation()
  - testXSSAttemptSanitized()

ValidationUtilityTest.java
  - testUsernameValidator()
  - testPasswordValidator()
  - testAmountValidator()
  - testAccountTypeValidator()

Java11CompatibilityTest.java
  - testNoDeprecatedAPIs()
  - testGenericsUsage()
  - testJDBCDriverLoading()
```

---

## 7. Sprint 4: Java 11 Migration (Weeks 9-10)

### 7.1 Sprint Goal

Complete migration to Java 11 LTS including all code changes, dependency updates, and verification testing.

### 7.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S4-001 | Update Maven compiler to Java 11 | 3 | Must | Tech Lead |
| S4-002 | Update all dependencies for Java 11 | 5 | Must | Senior Dev 1 |
| S4-003 | Fix Java 11 compilation issues | 8 | Must | Senior Dev 2 |
| S4-004 | Update JDBC driver to Java 11 compatible | 3 | Must | Developer 1 |
| S4-005 | Update servlet container configuration | 3 | Must | DevOps |
| S4-006 | Java 11 feature adoption (var keyword) | 5 | Should | Developer 2 |
| S4-007 | Performance baseline on Java 11 | 3 | Must | QA Engineer |
| S4-008 | Full regression testing on Java 11 | 5 | Must | QA Engineer |
| S4-009 | Update CI/CD for Java 11 | 3 | Must | DevOps |

**Total Story Points:** 38

### 7.3 Sprint 4 Definition of Done

**Compilation Criteria:**
```bash
# All must pass with Java 11
export JAVA_HOME=/path/to/java11
mvn clean compile                    # Compiles on Java 11
mvn clean package                    # WAR file created
java -version                        # Confirms Java 11
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass on Java 11
mvn verify                           # Integration tests pass
mvn test -Dtest=*Performance*        # Performance within baseline
```

**Java 11 Migration Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S4-T001 | Compile on Java 11 | BUILD SUCCESS |
| S4-T002 | All unit tests pass | 100% pass rate |
| S4-T003 | All integration tests pass | 100% pass rate |
| S4-T004 | Application starts on Java 11 | Successful startup |
| S4-T005 | Login functionality | Works correctly |
| S4-T006 | Account operations | Work correctly |
| S4-T007 | Transaction operations | Work correctly |
| S4-T008 | Performance comparison | Within 10% of baseline |

**Additional Criteria:**
- [ ] Application runs on Java 11 LTS
- [ ] All dependencies compatible with Java 11
- [ ] No Java 8 specific code remaining
- [ ] CI/CD pipeline uses Java 11
- [ ] Performance within 10% of Java 8 baseline
- [ ] Code coverage >= 55% overall

---

## 8. Sprint 5: Java 17 Migration (Weeks 11-12)

### 8.1 Sprint Goal

Migrate from Java 11 to Java 17 LTS, adopting new language features and ensuring compatibility.

### 8.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S5-001 | Update Maven compiler to Java 17 | 3 | Must | Tech Lead |
| S5-002 | Update dependencies for Java 17 | 5 | Must | Senior Dev 1 |
| S5-003 | Fix Java 17 compilation issues | 5 | Must | Senior Dev 2 |
| S5-004 | Adopt Java 17 features (Records) | 5 | Should | Developer 1 |
| S5-005 | Adopt Java 17 features (Sealed Classes) | 3 | Could | Developer 2 |
| S5-006 | Adopt Java 17 features (Pattern Matching) | 5 | Should | Senior Dev 1 |
| S5-007 | Update servlet container for Java 17 | 3 | Must | DevOps |
| S5-008 | Full regression testing on Java 17 | 5 | Must | QA Engineer |
| S5-009 | Performance testing on Java 17 | 3 | Must | QA Engineer |

**Total Story Points:** 37

### 8.3 Sprint 5 Definition of Done

**Compilation Criteria:**
```bash
# All must pass with Java 17
export JAVA_HOME=/path/to/java17
mvn clean compile                    # Compiles on Java 17
mvn clean package                    # WAR file created
java -version                        # Confirms Java 17
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass on Java 17
mvn verify                           # Integration tests pass
```

**Java 17 Migration Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S5-T001 | Compile on Java 17 | BUILD SUCCESS |
| S5-T002 | All unit tests pass | 100% pass rate |
| S5-T003 | All integration tests pass | 100% pass rate |
| S5-T004 | Records compile correctly | No errors |
| S5-T005 | Pattern matching works | No errors |
| S5-T006 | Application starts on Java 17 | Successful startup |
| S5-T007 | Full functionality test | All features work |
| S5-T008 | Performance comparison | Within 10% of Java 11 |

**Additional Criteria:**
- [ ] Application runs on Java 17 LTS
- [ ] Java 17 language features adopted where appropriate
- [ ] All dependencies compatible with Java 17
- [ ] CI/CD pipeline uses Java 17
- [ ] Performance within 10% of Java 11 baseline
- [ ] Code coverage >= 55% overall

---

## 9. Sprint 6: Java 21 Migration & Spring Boot Foundation (Weeks 13-14)

### 9.1 Sprint Goal

Complete migration to Java 21 LTS and establish Spring Boot 3.2.x foundation.

### 9.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S6-001 | Update Maven compiler to Java 21 | 3 | Must | Tech Lead |
| S6-002 | Update dependencies for Java 21 | 5 | Must | Senior Dev 1 |
| S6-003 | Adopt Java 21 features (Virtual Threads) | 5 | Should | Senior Dev 2 |
| S6-004 | Create Spring Boot project structure | 8 | Must | Tech Lead |
| S6-005 | Configure Spring Boot dependencies | 5 | Must | Senior Dev 1 |
| S6-006 | Set up Spring Boot application class | 3 | Must | Developer 1 |
| S6-007 | Configure application.properties | 3 | Must | Developer 2 |
| S6-008 | Spring Boot startup tests | 5 | Must | QA Engineer |
| S6-009 | Update CI/CD for Java 21 + Spring Boot | 5 | Must | DevOps |
| S6-010 | Jakarta namespace migration planning | 2 | Must | Tech Lead |

**Total Story Points:** 44

### 9.3 Sprint 6 Definition of Done

**Compilation Criteria:**
```bash
# All must pass with Java 21
export JAVA_HOME=/path/to/java21
mvn clean compile                    # Compiles on Java 21
mvn clean package                    # JAR file created (Spring Boot)
java -version                        # Confirms Java 21
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn spring-boot:run                  # Application starts
curl http://localhost:8080/actuator/health  # Health check passes
```

**Spring Boot Foundation Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S6-T001 | Compile on Java 21 | BUILD SUCCESS |
| S6-T002 | Spring Boot application starts | Started in < 30s |
| S6-T003 | Health endpoint responds | {"status":"UP"} |
| S6-T004 | Info endpoint responds | Application info |
| S6-T005 | All unit tests pass | 100% pass rate |
| S6-T006 | Virtual threads enabled | Configured correctly |

**Additional Criteria:**
- [ ] Application runs on Java 21 LTS
- [ ] Spring Boot 3.2.x application starts
- [ ] Actuator endpoints available
- [ ] Jakarta namespace used (not javax)
- [ ] CI/CD pipeline uses Java 21
- [ ] Code coverage >= 55% overall

---

## 10. Sprint 7: Domain Layer Migration (Weeks 15-16)

### 10.1 Sprint Goal

Migrate domain entities to JPA and implement Spring Data repositories.

### 10.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S7-001 | Create User JPA entity | 5 | Must | Senior Dev 1 |
| S7-002 | Create Account JPA entity | 5 | Must | Senior Dev 2 |
| S7-003 | Create Transaction JPA entity | 5 | Must | Developer 1 |
| S7-004 | Create CheckingAccount JPA entity | 3 | Must | Developer 2 |
| S7-005 | Create SavingsAccount JPA entity | 3 | Must | Developer 1 |
| S7-006 | Implement UserRepository | 5 | Must | Senior Dev 1 |
| S7-007 | Implement AccountRepository | 5 | Must | Senior Dev 2 |
| S7-008 | Implement TransactionRepository | 5 | Must | Developer 2 |
| S7-009 | Configure JPA/Hibernate | 5 | Must | Tech Lead |
| S7-010 | Repository integration tests | 8 | Must | QA Engineer |
| S7-011 | Data migration scripts | 2 | Should | DevOps |

**Total Story Points:** 51

### 10.3 Sprint 7 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # Compiles without errors
mvn clean package                    # JAR file created
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*Repository*         # Repository tests pass
mvn test -Dtest=*Entity*             # Entity tests pass
```

**Domain Layer Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S7-T001 | User entity persists | Saved to database |
| S7-T002 | Account entity persists | Saved to database |
| S7-T003 | Transaction entity persists | Saved to database |
| S7-T004 | UserRepository.findByUsername | Returns user |
| S7-T005 | AccountRepository.findByUserId | Returns accounts |
| S7-T006 | TransactionRepository.findByAccountId | Returns transactions |
| S7-T007 | Entity relationships work | Foreign keys valid |
| S7-T008 | Cascade operations work | Related entities updated |

**Additional Criteria:**
- [ ] All entities mapped to database tables
- [ ] All repositories implement CRUD operations
- [ ] JPA/Hibernate configured correctly
- [ ] Database schema matches entities
- [ ] Integration tests pass with test database
- [ ] Code coverage >= 60% overall

### 10.4 Sprint 7 Unit Test Requirements

```java
// Required test classes
UserEntityTest.java
  - testUserCreation()
  - testUserValidation()
  - testUserPasswordEncryption()

AccountEntityTest.java
  - testAccountCreation()
  - testAccountTypeValidation()
  - testAccountBalanceOperations()

TransactionEntityTest.java
  - testTransactionCreation()
  - testTransactionTypeValidation()
  - testTransactionAmountValidation()

UserRepositoryTest.java
  - testSaveUser()
  - testFindByUsername()
  - testFindByEmail()
  - testUpdateUser()
  - testDeleteUser()

AccountRepositoryTest.java
  - testSaveAccount()
  - testFindByUserId()
  - testFindByAccountNumber()
  - testUpdateBalance()

TransactionRepositoryTest.java
  - testSaveTransaction()
  - testFindByAccountId()
  - testFindByDateRange()
  - testFindByType()
```

---

## 11. Sprint 8: Service Layer Migration (Weeks 17-18)

### 11.1 Sprint Goal

Migrate business logic to Spring services with proper transaction management.

### 11.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S8-001 | Create UserService | 5 | Must | Senior Dev 1 |
| S8-002 | Create AccountService | 8 | Must | Senior Dev 2 |
| S8-003 | Create TransactionService | 8 | Must | Developer 1 |
| S8-004 | Create AuthenticationService | 8 | Must | Developer 2 |
| S8-005 | Implement transaction management | 5 | Must | Tech Lead |
| S8-006 | Migrate business logic from legacy classes | 5 | Must | Senior Dev 1 |
| S8-007 | Service layer unit tests | 5 | Must | QA Engineer |
| S8-008 | Service layer integration tests | 5 | Must | QA Engineer |

**Total Story Points:** 49

### 11.3 Sprint 8 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # Compiles without errors
mvn clean package                    # JAR file created
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*Service*            # Service tests pass
mvn verify                           # Integration tests pass
```

**Service Layer Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S8-T001 | UserService.createUser | User created |
| S8-T002 | UserService.authenticate | Returns user on valid credentials |
| S8-T003 | AccountService.openAccount | Account created |
| S8-T004 | AccountService.deposit | Balance increased |
| S8-T005 | AccountService.withdraw | Balance decreased |
| S8-T006 | TransactionService.transfer | Both accounts updated |
| S8-T007 | Transaction rollback on error | No partial updates |
| S8-T008 | Service validation | Invalid input rejected |

**Additional Criteria:**
- [ ] All business logic in service layer
- [ ] Transaction management configured
- [ ] Services use dependency injection
- [ ] No direct database access outside repositories
- [ ] Unit tests mock dependencies
- [ ] Code coverage >= 65% overall

### 11.4 Sprint 8 Unit Test Requirements

```java
// Required test classes
UserServiceTest.java
  - testCreateUser()
  - testCreateUserWithDuplicateUsername()
  - testAuthenticate()
  - testAuthenticateWithInvalidPassword()
  - testUpdateUser()
  - testDeleteUser()

AccountServiceTest.java
  - testOpenCheckingAccount()
  - testOpenSavingsAccount()
  - testDeposit()
  - testDepositNegativeAmount()
  - testWithdraw()
  - testWithdrawInsufficientFunds()
  - testGetBalance()
  - testCloseAccount()

TransactionServiceTest.java
  - testRecordDeposit()
  - testRecordWithdrawal()
  - testTransfer()
  - testTransferInsufficientFunds()
  - testTransactionRollback()
  - testGetTransactionHistory()

AuthenticationServiceTest.java
  - testLogin()
  - testLoginInvalidCredentials()
  - testLogout()
  - testSessionManagement()
```

---

## 12. Sprint 9: Controller Layer & Spring Security (Weeks 19-20)

### 12.1 Sprint Goal

Implement REST controllers and Spring Security for authentication/authorization.

### 12.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S9-001 | Create AuthController | 5 | Must | Senior Dev 1 |
| S9-002 | Create AccountController | 5 | Must | Senior Dev 2 |
| S9-003 | Create TransactionController | 5 | Must | Developer 1 |
| S9-004 | Create UserController | 3 | Must | Developer 2 |
| S9-005 | Configure Spring Security | 8 | Must | Tech Lead |
| S9-006 | Implement JWT authentication | 8 | Must | Senior Dev 1 |
| S9-007 | Controller unit tests | 5 | Must | QA Engineer |
| S9-008 | API integration tests | 3 | Must | QA Engineer |

**Total Story Points:** 42

### 12.3 Sprint 9 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # Compiles without errors
mvn clean package                    # JAR file created
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*Controller*         # Controller tests pass
mvn verify                           # Integration tests pass
```

**Controller Layer Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S9-T001 | POST /api/auth/login | Returns JWT token |
| S9-T002 | POST /api/auth/logout | Session invalidated |
| S9-T003 | GET /api/accounts | Returns user accounts |
| S9-T004 | POST /api/accounts | Creates new account |
| S9-T005 | POST /api/transactions/deposit | Deposit processed |
| S9-T006 | POST /api/transactions/withdraw | Withdrawal processed |
| S9-T007 | Unauthorized request | 401 response |
| S9-T008 | Invalid JWT | 403 response |

**Additional Criteria:**
- [ ] All REST endpoints documented (OpenAPI)
- [ ] Spring Security configured
- [ ] JWT authentication working
- [ ] Role-based authorization implemented
- [ ] API tests pass
- [ ] Code coverage >= 65% overall

### 12.4 Sprint 9 Unit Test Requirements

```java
// Required test classes
AuthControllerTest.java
  - testLogin()
  - testLoginInvalidCredentials()
  - testLogout()
  - testRefreshToken()

AccountControllerTest.java
  - testGetAccounts()
  - testGetAccountById()
  - testCreateAccount()
  - testUpdateAccount()
  - testDeleteAccount()
  - testUnauthorizedAccess()

TransactionControllerTest.java
  - testDeposit()
  - testWithdraw()
  - testTransfer()
  - testGetTransactionHistory()
  - testUnauthorizedAccess()

SecurityConfigTest.java
  - testPublicEndpointsAccessible()
  - testProtectedEndpointsRequireAuth()
  - testJWTValidation()
  - testRoleBasedAccess()
```

---

## 13. Sprint 10: UI Modernization (Weeks 21-22)

### 13.1 Sprint Goal

Replace legacy JSP/Frameset UI with modern Thymeleaf templates and responsive design.

### 13.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S10-001 | Configure Thymeleaf templates | 5 | Must | Tech Lead |
| S10-002 | Create login page | 5 | Must | Developer 1 |
| S10-003 | Create dashboard page | 8 | Must | Developer 2 |
| S10-004 | Create account management pages | 8 | Must | Senior Dev 1 |
| S10-005 | Create transaction pages | 8 | Must | Senior Dev 2 |
| S10-006 | Implement responsive CSS | 5 | Should | Developer 1 |
| S10-007 | Implement accessibility (WCAG 2.1) | 5 | Should | Developer 2 |
| S10-008 | UI integration tests | 4 | Must | QA Engineer |

**Total Story Points:** 48

### 13.3 Sprint 10 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean compile                    # Compiles without errors
mvn clean package                    # JAR file created
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn test -Dtest=*UI*                 # UI tests pass
mvn verify                           # Integration tests pass
```

**UI Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S10-T001 | Login page renders | HTML valid |
| S10-T002 | Dashboard page renders | Shows account summary |
| S10-T003 | Account page renders | Shows account details |
| S10-T004 | Transaction page renders | Shows transaction form |
| S10-T005 | Mobile responsive | Layout adapts |
| S10-T006 | Accessibility check | WCAG 2.1 AA compliant |
| S10-T007 | Cross-browser test | Works in Chrome, Firefox, Safari |
| S10-T008 | Form validation | Client-side validation works |

**Additional Criteria:**
- [ ] All pages use Thymeleaf templates
- [ ] No HTML Framesets
- [ ] Responsive design works on mobile
- [ ] WCAG 2.1 AA compliance
- [ ] Cross-browser compatibility
- [ ] Code coverage >= 65% overall

---

## 14. Sprint 11: Infrastructure & Deployment (Weeks 23-24, Part 1)

### 14.1 Sprint Goal

Containerize application with Docker and set up monitoring/logging infrastructure.

### 14.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S11-001 | Create Dockerfile | 5 | Must | DevOps |
| S11-002 | Create docker-compose.yml | 5 | Must | DevOps |
| S11-003 | Configure health check endpoints | 3 | Must | Developer 1 |
| S11-004 | Set up Prometheus metrics | 5 | Should | Developer 2 |
| S11-005 | Set up Grafana dashboards | 5 | Should | DevOps |
| S11-006 | Configure structured logging | 5 | Must | Senior Dev 1 |
| S11-007 | Set up ELK stack (optional) | 8 | Could | DevOps |
| S11-008 | Create Kubernetes manifests | 8 | Could | DevOps |
| S11-009 | Infrastructure tests | 4 | Must | QA Engineer |

**Total Story Points:** 48

### 14.3 Sprint 11 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean package                    # JAR file created
docker build -t banking-app .        # Docker image builds
```

**Test Criteria:**
```bash
# All must pass
docker-compose up -d                 # Containers start
curl http://localhost:8080/actuator/health  # Health check passes
docker-compose down                  # Clean shutdown
```

**Infrastructure Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S11-T001 | Docker image builds | Image created |
| S11-T002 | Container starts | Application running |
| S11-T003 | Health endpoint | Returns UP |
| S11-T004 | Metrics endpoint | Prometheus metrics |
| S11-T005 | Logs structured | JSON format |
| S11-T006 | docker-compose up | All services start |
| S11-T007 | docker-compose down | Clean shutdown |
| S11-T008 | Container restart | Application recovers |

**Additional Criteria:**
- [ ] Docker image builds successfully
- [ ] docker-compose starts all services
- [ ] Health check endpoints available
- [ ] Metrics exposed for Prometheus
- [ ] Structured logging configured
- [ ] Code coverage >= 65% overall

---

## 15. Sprint 12: Final Integration & Release (Weeks 23-24, Part 2)

### 15.1 Sprint Goal

Complete final integration testing, performance validation, and production release preparation.

### 15.2 Sprint Backlog Items

| ID | User Story / Task | Story Points | Priority | Assignee |
|----|-------------------|--------------|----------|----------|
| S12-001 | End-to-end integration testing | 8 | Must | QA Engineer |
| S12-002 | Performance testing | 8 | Must | QA Engineer |
| S12-003 | Security penetration testing | 8 | Must | Tech Lead |
| S12-004 | Load testing | 5 | Should | DevOps |
| S12-005 | Documentation finalization | 5 | Must | Developer 1 |
| S12-006 | Runbook creation | 5 | Must | DevOps |
| S12-007 | Production deployment preparation | 5 | Must | DevOps |
| S12-008 | UAT support | 3 | Must | All |
| S12-009 | Release sign-off | 3 | Must | Tech Lead |

**Total Story Points:** 50

### 15.3 Sprint 12 Definition of Done

**Compilation Criteria:**
```bash
# All must pass
mvn clean package -Pprod             # Production build
docker build -t banking-app:release . # Release image
```

**Test Criteria:**
```bash
# All must pass
mvn test                             # All unit tests pass
mvn verify                           # All integration tests pass
mvn test -Dtest=*E2E*                # End-to-end tests pass
```

**Final Release Test Cases:**
| Test ID | Test Description | Expected Result |
|---------|------------------|-----------------|
| S12-T001 | Full regression test | All tests pass |
| S12-T002 | Performance test | Meets baseline |
| S12-T003 | Security scan | No critical findings |
| S12-T004 | Load test (100 users) | Response < 2s |
| S12-T005 | Load test (500 users) | Response < 5s |
| S12-T006 | Failover test | Recovery < 30s |
| S12-T007 | Rollback test | Successful rollback |
| S12-T008 | UAT sign-off | Approved |

**Additional Criteria:**
- [ ] All acceptance criteria met
- [ ] Performance within targets
- [ ] Security scan passed
- [ ] Documentation complete
- [ ] Runbook approved
- [ ] UAT sign-off obtained
- [ ] Release approved by steering committee
- [ ] Code coverage >= 70% overall

---

## 16. Sprint Velocity Tracking

### 16.1 Velocity Chart Template

```
Story Points Completed per Sprint
=================================

Sprint:    S0   S1   S2   S3   S4   S5   S6   S7   S8   S9  S10  S11  S12
Planned:   27   50   47   37   38   37   44   51   49   42   48   48   50
Actual:    __   __   __   __   __   __   __   __   __   __   __   __   __
Velocity:  __   __   __   __   __   __   __   __   __   __   __   __   __

Target Velocity: 45-50 points/sprint
Total Planned: 568 story points
```

### 16.2 Velocity Calculation

```
Average Velocity = Sum of Completed Points / Number of Sprints

Rolling Average (last 3 sprints) = (Sprint N + Sprint N-1 + Sprint N-2) / 3

Velocity Trend:
- Increasing: Team improving
- Stable: Sustainable pace
- Decreasing: Investigate impediments
```

### 16.3 Velocity Adjustment Triggers

| Condition | Action |
|-----------|--------|
| Velocity < 40 for 2 sprints | Investigate impediments, reduce scope |
| Velocity > 55 for 2 sprints | Consider adding scope, validate quality |
| Velocity variance > 20% | Review estimation accuracy |
| Unplanned work > 20% | Improve backlog refinement |

---

## 17. Burndown Charts

### 17.1 Sprint Burndown Template

```
Sprint [N] Burndown
===================

Story Points Remaining
   |
50 |*
45 |  *
40 |    *
35 |      *
30 |        *
25 |          *
20 |            *
15 |              *
10 |                *
 5 |                  *
 0 |____________________*
   Day: 1  2  3  4  5  6  7  8  9  10

Legend:
* = Ideal burndown
o = Actual burndown
```

### 17.2 Release Burndown Template

```
Release Burndown (568 Story Points)
===================================

Story Points Remaining
    |
568 |*
500 |  *
450 |    *
400 |      *
350 |        *
300 |          *
250 |            *
200 |              *
150 |                *
100 |                  *
 50 |                    *
  0 |________________________*
    Sprint: 0  1  2  3  4  5  6  7  8  9  10 11 12
```

---

## 18. Sprint Retrospective Template

### 18.1 Retrospective Format

```
Sprint [N] Retrospective
========================

Date: [Date]
Attendees: [Team members]
Facilitator: [Scrum Master]

WHAT WENT WELL
--------------
1. 
2. 
3. 

WHAT COULD BE IMPROVED
----------------------
1. 
2. 
3. 

ACTION ITEMS
------------
| Action | Owner | Due Date |
|--------|-------|----------|
|        |       |          |

TEAM HEALTH METRICS
-------------------
| Metric | Score (1-5) |
|--------|-------------|
| Team morale |     |
| Collaboration |   |
| Technical quality | |
| Process efficiency | |
```

---

## 19. Appendices

### 19.1 Story Point Reference

| Points | Complexity | Effort | Risk | Example |
|--------|------------|--------|------|---------|
| 1 | Trivial | < 2 hours | None | Config change |
| 2 | Simple | 2-4 hours | Low | Bug fix |
| 3 | Moderate | 4-8 hours | Low | Small feature |
| 5 | Complex | 1-2 days | Medium | Medium feature |
| 8 | Very Complex | 2-3 days | Medium | Large feature |
| 13 | Highly Complex | 3-5 days | High | Epic-level work |
| 21 | Extremely Complex | > 1 week | Very High | Should be split |

### 19.2 Sprint Estimation Guidelines

1. **Use Planning Poker** - Team consensus on estimates
2. **Compare to Reference Stories** - Use completed stories as benchmarks
3. **Include Testing** - Estimates include unit tests
4. **Include Code Review** - Estimates include review time
5. **Account for Risk** - Higher risk = higher points
6. **Split Large Stories** - Stories > 13 points should be split

### 19.3 Sprint Ceremonies Schedule

| Ceremony | Duration | Timing | Attendees |
|----------|----------|--------|-----------|
| Sprint Planning | 4 hours | Day 1, 9:00 AM | Full team |
| Daily Standup | 15 min | Daily, 9:30 AM | Full team |
| Backlog Refinement | 2 hours | Day 5, 2:00 PM | Full team |
| Sprint Review | 2 hours | Day 10, 2:00 PM | Team + Stakeholders |
| Sprint Retrospective | 1.5 hours | Day 10, 4:00 PM | Full team |

---

## Document Control

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | January 30, 2026 | Project Team | Initial version |

---

*This Sprint Backlog is a living document and will be updated as the project progresses. All changes must be approved by the Scrum Master and Product Owner.*
