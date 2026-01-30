# User Stories
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Product Owner:** Banking Product Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document contains detailed user stories for the Online Banking System modernization initiative. Each story includes acceptance criteria, technical notes, and testing requirements. Stories are organized by Epic and Feature for traceability.

---

## 1. User Story Format

All user stories follow the standard format:

```
As a [role],
I want [feature/capability],
So that [benefit/value].
```

Each story includes:
- **Story ID:** Unique identifier (US-XXX)
- **Priority:** Must/Should/Could/Won't
- **Story Points:** Effort estimate (1-21)
- **Acceptance Criteria:** Testable conditions for completion
- **Technical Notes:** Implementation guidance
- **Dependencies:** Related stories or prerequisites

---

## 2. Epic E-001: Security Hardening

### 2.1 Feature F-001: SQL Injection Prevention

---

#### US-001: Parameterized Database Queries

**As a** security engineer,  
**I want** all database queries to use PreparedStatement,  
**So that** SQL injection attacks are prevented.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 8 |
| Sprint | 1 |
| Wave | 1 |

**Acceptance Criteria:**
1. All SQL queries in Account.java use PreparedStatement with parameter binding
2. All SQL queries in CheckingAccount.java use PreparedStatement with parameter binding
3. All SQL queries in SavingsAccount.java use PreparedStatement with parameter binding
4. All SQL queries in Transaction.java use PreparedStatement with parameter binding
5. No string concatenation exists in any SQL query
6. OWASP ZAP SQL injection scan returns 0 findings

**Technical Notes:**
```java
// BEFORE (Vulnerable)
String query = "SELECT * FROM users WHERE username = '" + username + "'";
Statement stmt = conn.createStatement();
ResultSet rs = stmt.executeQuery(query);

// AFTER (Secure)
String query = "SELECT * FROM users WHERE username = ?";
PreparedStatement pstmt = conn.prepareStatement(query);
pstmt.setString(1, username);
ResultSet rs = pstmt.executeQuery();
```

**Files to Modify:**
- Account.java: signUp(), signIn(), changePassword()
- CheckingAccount.java: openAcct(), deposit(), Withdraw(), getBalance(), getAccno()
- SavingsAccount.java: openAcct(), deposit(), Withdraw(), getBalance(), getAccno()
- Transaction.java: recordTransaction(), searchTransaction()

**Dependencies:** None

---

#### US-002: SQL Injection Security Testing

**As a** QA engineer,  
**I want** SQL injection tests to pass,  
**So that** I can verify the application is secure.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 1 |
| Wave | 1 |

**Acceptance Criteria:**
1. OWASP ZAP automated scan completes with 0 SQL injection findings
2. Manual SQL injection test cases pass (minimum 10 test cases)
3. Test cases cover all input fields that interact with database
4. Test report documents all tested endpoints and results

**Test Cases:**
| Test ID | Input | Expected Result |
|---------|-------|-----------------|
| TC-001 | `' OR '1'='1` in username | Login fails, no data exposed |
| TC-002 | `'; DROP TABLE users;--` in username | Login fails, table intact |
| TC-003 | `1 UNION SELECT * FROM users` in account ID | Query fails, no data exposed |
| TC-004 | `' OR 1=1--` in password | Login fails |
| TC-005 | `admin'--` in username | Login fails |

**Dependencies:** US-001

---

#### US-003: Secure Query Helper Utility

**As a** developer,  
**I want** a secure query helper utility,  
**So that** I can write secure queries consistently.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 1 |
| Wave | 1 |

**Acceptance Criteria:**
1. QueryHelper class created with methods for common query patterns
2. All methods use PreparedStatement internally
3. Methods handle null parameters safely
4. Unit tests cover all QueryHelper methods
5. JavaDoc documentation for all public methods

**Technical Notes:**
```java
public class QueryHelper {
    public static PreparedStatement prepareSelect(Connection conn, 
            String table, String whereClause, Object... params) 
            throws SQLException {
        String query = "SELECT * FROM " + sanitizeTableName(table) + 
                       " WHERE " + whereClause;
        PreparedStatement pstmt = conn.prepareStatement(query);
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        return pstmt;
    }
}
```

**Dependencies:** US-001

---

#### US-004: SQL Injection Remediation Documentation

**As an** auditor,  
**I want** documentation of SQL injection remediation,  
**So that** I can verify compliance.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 3 |
| Sprint | 2 |
| Wave | 1 |

**Acceptance Criteria:**
1. Document lists all files that were modified
2. Document shows before/after code examples
3. Document includes test results from security scan
4. Document is signed off by security team

**Dependencies:** US-001, US-002

---

### 2.2 Feature F-002: Password Security

---

#### US-005: BCrypt Password Hashing

**As a** user,  
**I want** my password to be securely hashed,  
**So that** it cannot be stolen from the database.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 8 |
| Sprint | 2 |
| Wave | 1 |

**Acceptance Criteria:**
1. All new passwords are hashed using BCrypt before storage
2. BCrypt cost factor is set to 12 or higher
3. Password verification uses BCrypt.checkpw()
4. No plaintext passwords exist in database after migration
5. Password column size increased to accommodate hash (60+ characters)

**Technical Notes:**
```java
// Add dependency: org.mindrot:jbcrypt:0.4

// Hashing a password
String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));

// Verifying a password
boolean valid = BCrypt.checkpw(plainPassword, hashedPassword);
```

**Database Changes:**
```sql
ALTER TABLE users ALTER COLUMN password VARCHAR(60);
```

**Dependencies:** None

---

#### US-006: BCrypt Cost Factor Configuration

**As a** security engineer,  
**I want** BCrypt with cost factor 12+,  
**So that** passwords are resistant to brute force.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 2 |
| Wave | 1 |

**Acceptance Criteria:**
1. BCrypt cost factor is configurable via environment variable
2. Default cost factor is 12
3. Minimum allowed cost factor is 10
4. Cost factor change does not invalidate existing passwords
5. Performance test confirms login time < 500ms with cost factor 12

**Technical Notes:**
```java
public class PasswordService {
    private static final int MIN_COST = 10;
    private static final int DEFAULT_COST = 12;
    
    private int getCostFactor() {
        String cost = System.getenv("BCRYPT_COST");
        if (cost != null) {
            int c = Integer.parseInt(cost);
            return Math.max(c, MIN_COST);
        }
        return DEFAULT_COST;
    }
}
```

**Dependencies:** US-005

---

#### US-007: Password Migration on First Login

**As an** existing user,  
**I want** my password migrated to hashed format on first login,  
**So that** I don't need to reset.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 3 |
| Sprint | 2 |
| Wave | 1 |

**Acceptance Criteria:**
1. System detects if stored password is plaintext (not BCrypt hash)
2. On successful login with plaintext password, hash is computed and stored
3. User is not aware of migration (seamless experience)
4. Migration is logged for audit purposes
5. After migration, plaintext password is no longer valid

**Technical Notes:**
```java
public boolean authenticate(String username, String password) {
    String storedPassword = getStoredPassword(username);
    
    // Check if already hashed (BCrypt hashes start with $2)
    if (storedPassword.startsWith("$2")) {
        return BCrypt.checkpw(password, storedPassword);
    } else {
        // Legacy plaintext - migrate on successful login
        if (storedPassword.equals(password)) {
            String hashed = BCrypt.hashpw(password, BCrypt.gensalt(12));
            updatePassword(username, hashed);
            auditLog("Password migrated for user: " + username);
            return true;
        }
        return false;
    }
}
```

**Dependencies:** US-005, US-006

---

#### US-008: Password Policy Enforcement

**As an** admin,  
**I want** password policy enforcement,  
**So that** users create strong passwords.

| Attribute | Value |
|-----------|-------|
| Priority | Could Have |
| Story Points | 2 |
| Sprint | 3 |
| Wave | 1 |

**Acceptance Criteria:**
1. Minimum password length: 8 characters
2. Must contain at least one uppercase letter
3. Must contain at least one lowercase letter
4. Must contain at least one digit
5. Must contain at least one special character
6. Clear error messages for policy violations

**Technical Notes:**
```java
public class PasswordValidator {
    private static final String POLICY_REGEX = 
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
    
    public ValidationResult validate(String password) {
        if (password.length() < 8) {
            return ValidationResult.error("Password must be at least 8 characters");
        }
        // ... additional checks
    }
}
```

**Dependencies:** US-005

---

### 2.3 Feature F-003: Session Management

---

#### US-009: HTTP Session Authentication

**As a** user,  
**I want** my credentials stored in a secure session,  
**So that** they are not visible in the URL.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 8 |
| Sprint | 3 |
| Wave | 1 |

**Acceptance Criteria:**
1. User credentials are stored in HttpSession after successful login
2. No credentials appear in URL parameters
3. Session ID is regenerated after login (prevent session fixation)
4. Session attributes are not accessible to client-side JavaScript
5. All protected pages check for valid session before processing

**Technical Notes:**
```java
// After successful authentication
HttpSession session = request.getSession(true);
session.invalidate(); // Prevent session fixation
session = request.getSession(true);
session.setAttribute("userId", user.getId());
session.setAttribute("username", user.getUsername());
session.setMaxInactiveInterval(30 * 60); // 30 minutes

// Redirect without credentials in URL
response.sendRedirect("dashboard.jsp");
```

**Files to Modify:**
- LoginServlet.java
- All JSP files that currently read URL parameters

**Dependencies:** None

---

#### US-010: Session Timeout

**As a** user,  
**I want** my session to timeout after inactivity,  
**So that** my account is protected.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 3 |
| Wave | 1 |

**Acceptance Criteria:**
1. Session expires after 30 minutes of inactivity
2. User is redirected to login page when session expires
3. Clear message indicates session has expired
4. Session timeout is configurable via web.xml or environment variable
5. Activity (any request) resets the timeout counter

**Technical Notes:**
```xml
<!-- web.xml -->
<session-config>
    <session-timeout>30</session-timeout>
    <cookie-config>
        <http-only>true</http-only>
        <secure>true</secure>
    </cookie-config>
</session-config>
```

**Dependencies:** US-009

---

#### US-011: Secure Logout

**As a** user,  
**I want** to log out and have my session invalidated,  
**So that** no one can access my account.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 3 |
| Sprint | 3 |
| Wave | 1 |

**Acceptance Criteria:**
1. Logout button available on all authenticated pages
2. Clicking logout invalidates the session
3. User is redirected to login page after logout
4. Back button does not restore session after logout
5. Session cookie is cleared on logout

**Technical Notes:**
```java
// LogoutServlet.java
protected void doGet(HttpServletRequest request, HttpServletResponse response) {
    HttpSession session = request.getSession(false);
    if (session != null) {
        session.invalidate();
    }
    // Clear session cookie
    Cookie cookie = new Cookie("JSESSIONID", "");
    cookie.setMaxAge(0);
    cookie.setPath("/");
    response.addCookie(cookie);
    
    response.sendRedirect("login.jsp?logout=true");
}
```

**Dependencies:** US-009

---

#### US-012: Session Fixation Protection

**As a** security engineer,  
**I want** session fixation protection,  
**So that** session hijacking is prevented.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 3 |
| Wave | 1 |

**Acceptance Criteria:**
1. Session ID is regenerated after successful authentication
2. Old session ID is invalidated immediately
3. Session attributes are migrated to new session
4. Test confirms old session ID cannot be used after login
5. Session ID is not exposed in URLs

**Technical Notes:**
```java
// Secure session creation after login
public void createSecureSession(HttpServletRequest request, User user) {
    // Invalidate any existing session
    HttpSession oldSession = request.getSession(false);
    if (oldSession != null) {
        oldSession.invalidate();
    }
    
    // Create new session with new ID
    HttpSession newSession = request.getSession(true);
    newSession.setAttribute("user", user);
    newSession.setAttribute("loginTime", System.currentTimeMillis());
}
```

**Dependencies:** US-009

---

### 2.4 Feature F-004: Credential Security

---

#### US-013: Environment Variable Credentials

**As a** DevOps engineer,  
**I want** database credentials in environment variables,  
**So that** they are not in source code.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. Database URL read from DB_URL environment variable
2. Database username read from DB_USERNAME environment variable
3. Database password read from DB_PASSWORD environment variable
4. Application fails to start with clear error if credentials missing
5. No hardcoded credentials remain in source code
6. Git history does not contain credentials (or .gitignore updated)

**Technical Notes:**
```java
public class DBConnection {
    private static final String DB_URL = System.getenv("DB_URL");
    private static final String DB_USER = System.getenv("DB_USERNAME");
    private static final String DB_PASS = System.getenv("DB_PASSWORD");
    
    static {
        if (DB_URL == null || DB_USER == null || DB_PASS == null) {
            throw new IllegalStateException(
                "Database credentials not configured. " +
                "Set DB_URL, DB_USERNAME, and DB_PASSWORD environment variables."
            );
        }
    }
}
```

**Dependencies:** None

---

#### US-014: Configuration File Template

**As a** developer,  
**I want** a configuration file template,  
**So that** I know what credentials are needed.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 3 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. .env.example file created with all required variables
2. README updated with configuration instructions
3. .env added to .gitignore
4. Template includes comments explaining each variable

**Template:**
```bash
# .env.example
# Database Configuration
DB_URL=jdbc:sqlserver://localhost:1433;databaseName=banking
DB_USERNAME=your_username
DB_PASSWORD=your_password

# Session Configuration
SESSION_TIMEOUT_MINUTES=30

# Security Configuration
BCRYPT_COST=12
```

**Dependencies:** US-013

---

#### US-015: Secrets Scanning in CI

**As a** security engineer,  
**I want** secrets scanning in CI,  
**So that** hardcoded credentials are detected.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. GitHub Actions workflow includes secrets scanning step
2. Scan detects common credential patterns (passwords, API keys, tokens)
3. Build fails if secrets are detected
4. False positives can be whitelisted with justification
5. Scan covers all file types (Java, properties, XML, YAML)

**Technical Notes:**
```yaml
# .github/workflows/security.yml
- name: Scan for secrets
  uses: trufflesecurity/trufflehog@main
  with:
    path: ./
    base: main
    head: HEAD
```

**Dependencies:** US-013, F-008 (CI/CD Pipeline)

---

### 2.5 Feature F-005: Input Validation

---

#### US-016: User-Friendly Validation Messages

**As a** user,  
**I want** clear error messages when I enter invalid data,  
**So that** I can correct my input.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. All input fields display specific error messages
2. Error messages are displayed near the relevant field
3. Messages are user-friendly (not technical jargon)
4. Multiple errors can be displayed simultaneously
5. Valid fields retain their values after validation failure

**Examples:**
| Field | Invalid Input | Error Message |
|-------|---------------|---------------|
| Username | Empty | "Username is required" |
| Username | "ab" | "Username must be at least 3 characters" |
| Amount | "-100" | "Amount must be a positive number" |
| Amount | "abc" | "Please enter a valid amount" |
| Account Type | "invalid" | "Please select a valid account type" |

**Dependencies:** None

---

#### US-017: Account Type Whitelist Validation

**As a** security engineer,  
**I want** whitelist validation for account types,  
**So that** only valid values are accepted.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 3 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. Account type validated against whitelist: ["CHECKING", "SAVINGS"]
2. Invalid account types rejected with clear error
3. Validation is case-insensitive
4. Whitelist is configurable (not hardcoded in multiple places)

**Technical Notes:**
```java
public enum AccountType {
    CHECKING, SAVINGS;
    
    public static AccountType fromString(String type) {
        if (type == null) {
            throw new ValidationException("Account type is required");
        }
        try {
            return AccountType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidationException(
                "Invalid account type. Must be CHECKING or SAVINGS"
            );
        }
    }
}
```

**Dependencies:** None

---

#### US-018: Validation Utility Library

**As a** developer,  
**I want** a validation utility library,  
**So that** I can validate inputs consistently.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. ValidationUtils class with common validation methods
2. Methods for: required, minLength, maxLength, pattern, range
3. Composable validators for complex rules
4. Unit tests for all validation methods
5. JavaDoc documentation

**Technical Notes:**
```java
public class ValidationUtils {
    public static void required(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required");
        }
    }
    
    public static void minLength(String value, int min, String fieldName) {
        if (value != null && value.length() < min) {
            throw new ValidationException(
                fieldName + " must be at least " + min + " characters"
            );
        }
    }
    
    public static void positiveAmount(double amount, String fieldName) {
        if (amount <= 0) {
            throw new ValidationException(
                fieldName + " must be a positive number"
            );
        }
    }
}
```

**Dependencies:** None

---

#### US-019: Currency Amount Validation

**As a** user,  
**I want** amount fields to only accept valid currency values,  
**So that** transactions are accurate.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 3 |
| Sprint | 4 |
| Wave | 1 |

**Acceptance Criteria:**
1. Amount must be a positive number
2. Amount allows up to 2 decimal places
3. Amount has maximum value limit (e.g., $1,000,000)
4. Amount has minimum value limit (e.g., $0.01)
5. Non-numeric input rejected with clear error

**Technical Notes:**
```java
public class AmountValidator {
    private static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");
    
    public static BigDecimal validate(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new ValidationException("Amount is required");
        }
        
        BigDecimal amount;
        try {
            amount = new BigDecimal(input).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new ValidationException("Please enter a valid amount");
        }
        
        if (amount.compareTo(MIN_AMOUNT) < 0) {
            throw new ValidationException("Minimum amount is $0.01");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ValidationException("Maximum amount is $1,000,000.00");
        }
        
        return amount;
    }
}
```

**Dependencies:** US-018

---

## 3. Epic E-002: Build & Test Infrastructure

### 3.1 Feature F-006: Maven Build Setup

---

#### US-020: Maven POM Configuration

**As a** developer,  
**I want** a pom.xml with all dependencies,  
**So that** I can build the project with Maven.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 5 |
| Wave | 2 |

**Acceptance Criteria:**
1. pom.xml created with correct groupId, artifactId, version
2. All current dependencies declared (Servlet API, JDBC driver)
3. Java version set to 21
4. WAR packaging configured
5. `mvn clean install` succeeds

**Dependencies:** None

---

#### US-021: Maven Standard Directory Layout

**As a** developer,  
**I want** the project restructured to Maven standard layout,  
**So that** it follows conventions.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 5 |
| Wave | 2 |

**Acceptance Criteria:**
1. Java sources in src/main/java
2. Resources in src/main/resources
3. Web content in src/main/webapp
4. Test sources in src/test/java
5. Test resources in src/test/resources
6. Build output in target/

**Dependencies:** US-020

---

#### US-022: Maven Environment Profiles

**As a** developer,  
**I want** Maven profiles for different environments,  
**So that** I can build for dev/test/prod.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 3 |
| Sprint | 5 |
| Wave | 2 |

**Acceptance Criteria:**
1. Profile for development (dev) with debug settings
2. Profile for testing (test) with test database
3. Profile for production (prod) with optimizations
4. Default profile is dev
5. Profile can be selected with `-P` flag

**Dependencies:** US-020

---

### 3.2 Feature F-007: Unit Testing Framework

---

#### US-023: JUnit 5 Configuration

**As a** developer,  
**I want** JUnit 5 configured,  
**So that** I can write unit tests.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 3 |
| Sprint | 5 |
| Wave | 2 |

**Acceptance Criteria:**
1. JUnit 5 dependencies added to pom.xml
2. Mockito added for mocking
3. Maven Surefire plugin configured
4. Sample test class runs successfully
5. Test reports generated in target/surefire-reports

**Dependencies:** US-020

---

#### US-024: Account Class Unit Tests

**As a** developer,  
**I want** unit tests for Account class,  
**So that** authentication logic is verified.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 5 |
| Wave | 2 |

**Acceptance Criteria:**
1. Test for successful user registration
2. Test for duplicate username rejection
3. Test for successful login
4. Test for failed login (wrong password)
5. Test for password change
6. All tests use mocked database connection

**Dependencies:** US-023

---

#### US-025: Transaction Unit Tests

**As a** developer,  
**I want** unit tests for transaction operations,  
**So that** financial logic is verified.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. Test for successful deposit
2. Test for successful withdrawal
3. Test for insufficient funds rejection
4. Test for transfer between accounts
5. Test for transaction recording
6. All tests verify correct balance updates

**Dependencies:** US-023

---

#### US-026: Code Coverage Reports

**As a** QA engineer,  
**I want** code coverage reports,  
**So that** I can identify untested code.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. JaCoCo plugin configured in pom.xml
2. Coverage report generated on `mvn test`
3. Report shows line and branch coverage
4. Coverage threshold set to 50% (fail build if below)
5. Report available in target/site/jacoco

**Dependencies:** US-023, US-024, US-025

---

### 3.3 Feature F-008: CI/CD Pipeline

---

#### US-027: Automated Build on Push

**As a** developer,  
**I want** automated builds on push,  
**So that** I get immediate feedback.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. GitHub Actions workflow triggers on push to main and PR branches
2. Workflow runs `mvn clean install`
3. Build status badge added to README
4. Build logs accessible in GitHub Actions
5. Build completes in under 5 minutes

**Dependencies:** US-020

---

#### US-028: Automated Tests in CI

**As a** developer,  
**I want** automated tests in CI,  
**So that** regressions are caught early.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. All unit tests run in CI pipeline
2. Test results reported in GitHub Actions
3. PR blocked if tests fail
4. Test coverage report uploaded as artifact
5. Coverage badge added to README

**Dependencies:** US-027, US-023

---

#### US-029: Deployment Automation

**As a** DevOps engineer,  
**I want** deployment automation,  
**So that** releases are consistent.

| Attribute | Value |
|-----------|-------|
| Priority | Could Have |
| Story Points | 3 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. Deployment workflow triggers on release tag
2. WAR artifact built and uploaded
3. Deployment to staging environment automated
4. Smoke tests run after deployment
5. Rollback procedure documented

**Dependencies:** US-027

---

### 3.4 Feature F-009: Code Quality Tools

---

#### US-030: SpotBugs Integration

**As a** developer,  
**I want** SpotBugs integrated,  
**So that** common bugs are detected.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 3 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. SpotBugs Maven plugin configured
2. Analysis runs on `mvn verify`
3. High-priority bugs fail the build
4. Report generated in target/spotbugsXml.xml
5. Exclusion filter for false positives

**Dependencies:** US-020

---

#### US-031: PMD Integration

**As a** developer,  
**I want** PMD integrated,  
**So that** code style issues are detected.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 3 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. PMD Maven plugin configured
2. Custom ruleset based on project standards
3. Analysis runs on `mvn verify`
4. Critical violations fail the build
5. Report generated in target/pmd.xml

**Dependencies:** US-020

---

#### US-032: OWASP Dependency-Check

**As a** security engineer,  
**I want** OWASP Dependency-Check,  
**So that** vulnerable dependencies are detected.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 6 |
| Wave | 2 |

**Acceptance Criteria:**
1. OWASP Dependency-Check plugin configured
2. Scan runs on `mvn verify`
3. CVSS score threshold set to 7.0 (fail on high/critical)
4. Report generated in target/dependency-check-report.html
5. Suppression file for false positives

**Dependencies:** US-020

---

## 4. Epic E-003: Java Platform Modernization

### 4.1 Feature F-010: Java 21 Upgrade

---

#### US-033: Java 21 Compilation

**As a** developer,  
**I want** the project to compile on Java 21,  
**So that** we use the latest LTS.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 8 |
| Sprint | 7 |
| Wave | 3 |

**Acceptance Criteria:**
1. pom.xml updated with Java 21 source and target
2. All source files compile without errors
3. All deprecation warnings documented
4. Application starts and runs on Java 21
5. All existing tests pass

**Dependencies:** US-020

---

#### US-034: CI/CD Java 21 Update

**As a** DevOps engineer,  
**I want** CI/CD updated for Java 21,  
**So that** builds use the correct version.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 7 |
| Wave | 3 |

**Acceptance Criteria:**
1. GitHub Actions workflow uses Java 21
2. Docker base image updated to Java 21
3. Build succeeds with Java 21 in CI
4. Documentation updated with Java 21 requirement

**Dependencies:** US-033, US-027

---

#### US-035: Java 21 Feature Documentation

**As a** developer,  
**I want** documentation of Java 21 features we can use,  
**So that** we leverage new capabilities.

| Attribute | Value |
|-----------|-------|
| Priority | Should Have |
| Story Points | 5 |
| Sprint | 7 |
| Wave | 3 |

**Acceptance Criteria:**
1. Document lists relevant Java 21 features
2. Examples of how to apply each feature
3. Guidelines for when to use each feature
4. Team training session conducted

**Dependencies:** US-033

---

### 4.2 Feature F-011: Jakarta Namespace Migration

---

#### US-036: Servlet Import Migration

**As a** developer,  
**I want** all servlet imports updated to jakarta namespace,  
**So that** we use Jakarta EE 10.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 13 |
| Sprint | 7-8 |
| Wave | 3 |

**Acceptance Criteria:**
1. All javax.servlet imports changed to jakarta.servlet
2. All javax.servlet.http imports changed to jakarta.servlet.http
3. All javax.servlet.annotation imports changed to jakarta.servlet.annotation
4. Application compiles without errors
5. All functionality works as before

**Files to Modify:**
- LoginServlet.java
- All other Servlet classes
- All JSP files

**Dependencies:** US-033

---

#### US-037: Web.xml Jakarta Update

**As a** developer,  
**I want** web.xml updated for Jakarta EE 10,  
**So that** deployment descriptor is compatible.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 5 |
| Sprint | 8 |
| Wave | 3 |

**Acceptance Criteria:**
1. web.xml schema updated to Jakarta EE 10
2. Namespace changed from javax to jakarta
3. Servlet version set to 6.0
4. Application deploys without errors

**Dependencies:** US-036

---

#### US-038: Tomcat 10.1.x Configuration

**As a** DevOps engineer,  
**I want** Tomcat 10.1.x configured,  
**So that** it supports Jakarta EE 10.

| Attribute | Value |
|-----------|-------|
| Priority | Must Have |
| Story Points | 8 |
| Sprint | 8 |
| Wave | 3 |

**Acceptance Criteria:**
1. Tomcat 10.1.x installed and configured
2. Application deploys successfully
3. All functionality works as expected
4. Deployment documentation updated

**Dependencies:** US-036, US-037

---

## 5. Story Summary by Wave

### Wave 1: Critical Security (Weeks 1-4)
| Story ID | Story | Points | Sprint |
|----------|-------|--------|--------|
| US-001 | Parameterized Database Queries | 8 | 1 |
| US-002 | SQL Injection Security Testing | 5 | 1 |
| US-003 | Secure Query Helper Utility | 5 | 1 |
| US-004 | SQL Injection Remediation Documentation | 3 | 2 |
| US-005 | BCrypt Password Hashing | 8 | 2 |
| US-006 | BCrypt Cost Factor Configuration | 5 | 2 |
| US-007 | Password Migration on First Login | 3 | 2 |
| US-008 | Password Policy Enforcement | 2 | 3 |
| US-009 | HTTP Session Authentication | 8 | 3 |
| US-010 | Session Timeout | 5 | 3 |
| US-011 | Secure Logout | 3 | 3 |
| US-012 | Session Fixation Protection | 5 | 3 |
| US-013 | Environment Variable Credentials | 5 | 4 |
| US-014 | Configuration File Template | 3 | 4 |
| US-015 | Secrets Scanning in CI | 5 | 4 |
| US-016 | User-Friendly Validation Messages | 5 | 4 |
| US-017 | Account Type Whitelist Validation | 3 | 4 |
| US-018 | Validation Utility Library | 5 | 4 |
| US-019 | Currency Amount Validation | 3 | 4 |
| **Total** | | **89** | |

### Wave 2: Build & Test Infrastructure (Weeks 3-6)
| Story ID | Story | Points | Sprint |
|----------|-------|--------|--------|
| US-020 | Maven POM Configuration | 5 | 5 |
| US-021 | Maven Standard Directory Layout | 5 | 5 |
| US-022 | Maven Environment Profiles | 3 | 5 |
| US-023 | JUnit 5 Configuration | 3 | 5 |
| US-024 | Account Class Unit Tests | 5 | 5 |
| US-025 | Transaction Unit Tests | 5 | 6 |
| US-026 | Code Coverage Reports | 5 | 6 |
| US-027 | Automated Build on Push | 5 | 6 |
| US-028 | Automated Tests in CI | 5 | 6 |
| US-029 | Deployment Automation | 3 | 6 |
| US-030 | SpotBugs Integration | 3 | 6 |
| US-031 | PMD Integration | 3 | 6 |
| US-032 | OWASP Dependency-Check | 5 | 6 |
| **Total** | | **55** | |

### Wave 3: Java Modernization (Weeks 5-12)
| Story ID | Story | Points | Sprint |
|----------|-------|--------|--------|
| US-033 | Java 21 Compilation | 8 | 7 |
| US-034 | CI/CD Java 21 Update | 5 | 7 |
| US-035 | Java 21 Feature Documentation | 5 | 7 |
| US-036 | Servlet Import Migration | 13 | 7-8 |
| US-037 | Web.xml Jakarta Update | 5 | 8 |
| US-038 | Tomcat 10.1.x Configuration | 8 | 8 |
| US-039 | Boxed Type Constructor Replacement | 5 | 9 |
| US-040 | Generic Type Migration | 5 | 9 |
| US-041 | Try-with-Resources Migration | 5 | 9 |
| US-042 | java.time Migration | 3 | 9 |
| US-043 | Record DTOs | 5 | 10 |
| US-044 | Pattern Matching | 3 | 10 |
| US-045 | Text Blocks | 3 | 10 |
| US-046 | Switch Expressions | 3 | 10 |
| **Total** | | **76** | |

---

## 6. Appendix

### 6.1 Story Point Reference

| Points | Complexity | Time Estimate |
|--------|------------|---------------|
| 1 | Trivial | < 2 hours |
| 2 | Simple | 2-4 hours |
| 3 | Small | 4-8 hours |
| 5 | Medium | 1-2 days |
| 8 | Large | 2-3 days |
| 13 | Complex | 3-5 days |
| 21 | Very Complex | 1-2 weeks |

### 6.2 Definition of Ready

- Story has clear acceptance criteria
- Dependencies identified
- Technical approach understood
- Estimated by team
- No blocking questions

### 6.3 Definition of Done

- Code complete and reviewed
- Unit tests written and passing
- Acceptance criteria verified
- Documentation updated
- Merged to main branch

---

**Document Owner:** Product Team  
**Last Updated:** January 30, 2026  
**Next Review:** Sprint Planning  
**Status:** Approved
