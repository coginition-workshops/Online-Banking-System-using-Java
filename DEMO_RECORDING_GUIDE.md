# Demo Recording Guide

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Overview

This document provides comprehensive demo scripts and recording guidelines for demonstrating the Java modernization features implemented in the Online Banking System. These demos showcase security improvements, code quality enhancements, and modern Java features.

---

## Demo Environment Setup

### Prerequisites

| Requirement | Version | Purpose |
|-------------|---------|---------|
| Java JDK | 17 or 21 | Runtime environment |
| Maven | 3.9+ | Build tool |
| SQL Server | 2019+ | Database |
| Tomcat | 10.1+ | Servlet container |
| IDE | IntelliJ/Eclipse | Code demonstration |
| Screen Recording | OBS/Camtasia | Recording tool |

### Environment Variables

```bash
export DB_URL="jdbc:sqlserver://localhost:1433;databaseName=OnlineBanking;encrypt=true;trustServerCertificate=true"
export DB_USERNAME="banking_app"
export DB_PASSWORD="<secure_password>"
export JAVA_HOME="/usr/lib/jvm/java-17-openjdk"
```

### Build Verification

```bash
# Verify build before demo
cd /path/to/Online-Banking-System-using-Java
mvn clean compile
mvn test
mvn checkstyle:check
mvn spotbugs:check
```

---

## Demo 1: Security Improvements

### Demo 1.1: SQL Injection Prevention

**Duration:** 5 minutes  
**Audience:** Security team, developers, stakeholders

#### Script

**Narrator:** "In this demo, we'll show how the modernized Online Banking System prevents SQL injection attacks."

**Step 1: Show Legacy Vulnerable Code**
```java
// BEFORE: Vulnerable to SQL injection
String query = "SELECT * FROM Account WHERE username='" + username + "' AND password='" + password + "'";
Statement stmt = conn.createStatement();
ResultSet rs = stmt.executeQuery(query);
```

**Step 2: Show Modern Secure Code**
```java
// AFTER: Protected with PreparedStatement
String query = "SELECT * FROM Account WHERE username = ? AND password_hash = ?";
try (PreparedStatement pstmt = conn.prepareStatement(query)) {
    pstmt.setString(1, username);
    pstmt.setString(2, passwordHash);
    try (ResultSet rs = pstmt.executeQuery()) {
        // Process results
    }
}
```

**Step 3: Demonstrate Attack Prevention**
- Attempt login with: `admin' OR '1'='1`
- Show that attack is blocked
- Explain parameterized query protection

**Key Points to Highlight:**
- All 24 SQL queries now use PreparedStatement
- Parameters are bound, not concatenated
- try-with-resources ensures proper cleanup

---

### Demo 1.2: Password Security with BCrypt

**Duration:** 5 minutes  
**Audience:** Security team, compliance officers

#### Script

**Narrator:** "This demo shows our implementation of BCrypt password hashing, replacing plaintext password storage."

**Step 1: Show PasswordUtils Class**
```java
public final class PasswordUtils {
    private static final int BCRYPT_COST = 12;
    
    public static String hashPassword(String plainPassword) {
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }
    
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }
}
```

**Step 2: Demonstrate Hashing**
```java
String password = "SecureP@ssw0rd!";
String hash = PasswordUtils.hashPassword(password);
// Output: $2a$12$K4Ld8Xk9Ym3Nq2Rp5Ts7Ue...
```

**Step 3: Show Legacy Migration**
```java
// Automatic migration on first login
if (storedPassword.startsWith("$2a$")) {
    // Already BCrypt - verify directly
    return PasswordUtils.verifyPassword(inputPassword, storedPassword);
} else {
    // Legacy plaintext - migrate to BCrypt
    if (inputPassword.equals(storedPassword)) {
        String newHash = PasswordUtils.hashPassword(inputPassword);
        updatePasswordInDatabase(username, newHash);
        return true;
    }
}
```

**Key Points to Highlight:**
- Cost factor 12 provides ~250ms hash time
- Automatic migration preserves existing accounts
- Passwords never stored or logged in plaintext

---

### Demo 1.3: Session Management

**Duration:** 5 minutes  
**Audience:** Security team, developers

#### Script

**Narrator:** "This demo shows our migration from URL-based credentials to secure HTTP session management."

**Step 1: Show Legacy Insecure Approach**
```java
// BEFORE: Credentials in URL (INSECURE)
response.sendRedirect("AccountOverview.jsp?username=" + username + "&password=" + password);
```

**Step 2: Show Modern Session Management**
```java
// AFTER: Secure HTTP session
HttpSession oldSession = request.getSession(false);
if (oldSession != null) {
    oldSession.invalidate(); // Prevent session fixation
}

HttpSession session = request.getSession(true);
session.setAttribute("username", username);
session.setAttribute("accountId", accountId);
session.setMaxInactiveInterval(30 * 60); // 30 minutes

response.sendRedirect("AccountOverview.jsp");
```

**Step 3: Demonstrate Session Fixation Protection**
- Show session ID changes after login
- Demonstrate session timeout
- Show secure logout with session invalidation

**Key Points to Highlight:**
- No credentials in URLs or browser history
- Session fixation attack prevention
- Configurable session timeout

---

## Demo 2: Code Quality Improvements

### Demo 2.1: Maven Build System

**Duration:** 3 minutes  
**Audience:** Developers, DevOps

#### Script

**Narrator:** "This demo shows our Maven build configuration with integrated quality tools."

**Step 1: Show pom.xml Configuration**
```xml
<properties>
    <java.version>17</java.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
</properties>

<dependencies>
    <dependency>
        <groupId>jakarta.servlet</groupId>
        <artifactId>jakarta.servlet-api</artifactId>
        <version>6.0.0</version>
    </dependency>
    <dependency>
        <groupId>at.favre.lib</groupId>
        <artifactId>bcrypt</artifactId>
        <version>0.10.2</version>
    </dependency>
</dependencies>
```

**Step 2: Run Build Commands**
```bash
# Full build with quality checks
mvn clean compile        # Compile source code
mvn test                 # Run unit tests
mvn checkstyle:check     # Check code style
mvn spotbugs:check       # Static analysis
```

**Step 3: Show Build Output**
```
[INFO] BUILD SUCCESS
[INFO] Total time: 4.1 s
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
```

**Key Points to Highlight:**
- Consistent builds across environments
- Automated dependency management
- Integrated quality gates

---

### Demo 2.2: Unit Testing

**Duration:** 5 minutes  
**Audience:** Developers, QA

#### Script

**Narrator:** "This demo shows our JUnit 5 test suite with comprehensive coverage of security utilities."

**Step 1: Show PasswordUtilsTest**
```java
@Test
@DisplayName("Should hash password with BCrypt")
void testHashPassword() {
    String password = "TestPassword123!";
    String hash = PasswordUtils.hashPassword(password);
    
    assertNotNull(hash);
    assertTrue(hash.startsWith("$2a$12$"));
    assertNotEquals(password, hash);
}

@Test
@DisplayName("Should verify correct password")
void testVerifyCorrectPassword() {
    String password = "TestPassword123!";
    String hash = PasswordUtils.hashPassword(password);
    
    assertTrue(PasswordUtils.verifyPassword(password, hash));
}
```

**Step 2: Show InputValidatorTest**
```java
@Test
@DisplayName("Should reject SQL injection attempts")
void testSqlInjectionPrevention() {
    assertFalse(InputValidator.isValidUsername("admin' OR '1'='1"));
    assertFalse(InputValidator.isValidUsername("'; DROP TABLE users;--"));
}
```

**Step 3: Run Tests with Coverage**
```bash
mvn test
mvn jacoco:report
```

**Key Points to Highlight:**
- 26 unit tests, 100% pass rate
- 22% overall coverage, 95% for security utilities
- Descriptive test names with @DisplayName

---

## Demo 3: Modern Java Features

### Demo 3.1: Java 17 Language Features

**Duration:** 5 minutes  
**Audience:** Developers

#### Script

**Narrator:** "This demo shows how we've adopted modern Java 17 features throughout the codebase."

**Step 1: Generics Instead of Raw Types**
```java
// BEFORE: Raw Vector
Vector transactions = new Vector();

// AFTER: Generic Vector
Vector<String[]> transactions = new Vector<>();
```

**Step 2: Try-with-Resources**
```java
// BEFORE: Manual resource management
Connection conn = null;
try {
    conn = DBConnection.getConnection();
    // Use connection
} finally {
    if (conn != null) conn.close();
}

// AFTER: Automatic resource management
try (Connection conn = DBConnection.getConnection();
     PreparedStatement pstmt = conn.prepareStatement(query)) {
    // Resources automatically closed
}
```

**Step 3: java.time API**
```java
// BEFORE: Legacy Date handling
Date date = new Date();
SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

// AFTER: Modern java.time
LocalDateTime now = LocalDateTime.now();
String formatted = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
```

**Step 4: Switch Expressions (Preview)**
```java
String accountType = switch (type) {
    case "C" -> "Checking";
    case "S" -> "Savings";
    default -> "Unknown";
};
```

**Key Points to Highlight:**
- Type safety with generics
- Automatic resource cleanup
- Modern date/time handling
- Cleaner switch syntax

---

## Demo 4: Input Validation

### Demo 4.1: Whitelist Validation

**Duration:** 3 minutes  
**Audience:** Security team, developers

#### Script

**Narrator:** "This demo shows our whitelist-based input validation utility."

**Step 1: Show InputValidator Class**
```java
public final class InputValidator {
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_]{3,50}$");
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }
    
    public static boolean isValidAmount(String amount) {
        try {
            double value = Double.parseDouble(amount);
            return value > 0 && value <= 1_000_000;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
```

**Step 2: Demonstrate Validation**
```java
// Valid inputs
assertTrue(InputValidator.isValidUsername("john_doe123"));
assertTrue(InputValidator.isValidAmount("1000.50"));

// Invalid inputs (attack attempts)
assertFalse(InputValidator.isValidUsername("admin' OR '1'='1"));
assertFalse(InputValidator.isValidUsername("<script>alert('xss')</script>"));
assertFalse(InputValidator.isValidAmount("-100"));
```

**Key Points to Highlight:**
- Whitelist approach (allow known good)
- Regex patterns for format validation
- Range validation for amounts
- Null-safe implementations

---

## Demo 5: Build and Deployment

### Demo 5.1: Complete Build Pipeline

**Duration:** 5 minutes  
**Audience:** DevOps, developers

#### Script

**Narrator:** "This demo shows the complete build and verification pipeline."

**Step 1: Clean Build**
```bash
mvn clean compile
```
Expected output: BUILD SUCCESS

**Step 2: Run Tests**
```bash
mvn test
```
Expected output: Tests run: 26, Failures: 0, Errors: 0

**Step 3: Code Quality Checks**
```bash
mvn checkstyle:check
```
Expected output: No violations

```bash
mvn spotbugs:check
```
Expected output: No bugs found (warnings acceptable)

**Step 4: Package Application**
```bash
mvn package -DskipTests
```
Expected output: WAR file created in target/

**Step 5: Deploy to Tomcat**
```bash
cp target/online-banking.war $CATALINA_HOME/webapps/
```

**Key Points to Highlight:**
- Automated quality gates
- Reproducible builds
- WAR packaging for deployment

---

## Recording Guidelines

### Technical Setup

| Setting | Recommended Value |
|---------|-------------------|
| Resolution | 1920x1080 (Full HD) |
| Frame Rate | 30 fps |
| Audio | Clear narration, no background noise |
| Font Size | 14-16pt in IDE |
| Theme | Light theme for visibility |

### Recording Checklist

**Before Recording:**
- [ ] Close unnecessary applications
- [ ] Clear browser history and cache
- [ ] Prepare all code files to show
- [ ] Test all demo steps
- [ ] Verify database connectivity
- [ ] Check microphone levels

**During Recording:**
- [ ] Speak clearly and at moderate pace
- [ ] Pause briefly between sections
- [ ] Highlight important code sections
- [ ] Explain what you're doing
- [ ] Show both before and after code

**After Recording:**
- [ ] Review recording for errors
- [ ] Add chapter markers
- [ ] Export in MP4 format
- [ ] Upload to shared location
- [ ] Update demo catalog

### Demo Catalog

| Demo ID | Title | Duration | Audience | File |
|---------|-------|----------|----------|------|
| DEMO-001 | SQL Injection Prevention | 5 min | Security | demo_sql_injection.mp4 |
| DEMO-002 | BCrypt Password Hashing | 5 min | Security | demo_bcrypt.mp4 |
| DEMO-003 | Session Management | 5 min | Security | demo_sessions.mp4 |
| DEMO-004 | Maven Build System | 3 min | DevOps | demo_maven.mp4 |
| DEMO-005 | Unit Testing | 5 min | QA | demo_testing.mp4 |
| DEMO-006 | Java 17 Features | 5 min | Developers | demo_java17.mp4 |
| DEMO-007 | Input Validation | 3 min | Security | demo_validation.mp4 |
| DEMO-008 | Build Pipeline | 5 min | DevOps | demo_pipeline.mp4 |

---

## Sprint Demo Agenda

### Sprint 1 Demo (45 minutes)

| Time | Topic | Presenter |
|------|-------|-----------|
| 0:00 | Welcome and Sprint Overview | Scrum Master |
| 0:05 | Security Improvements Demo | Security Champion |
| 0:20 | Code Quality Demo | Tech Lead |
| 0:30 | Build System Demo | DevOps |
| 0:35 | Q&A | All |
| 0:45 | End | - |

### Sprint 2 Demo (Planned)

| Time | Topic | Presenter |
|------|-------|-----------|
| 0:00 | Welcome and Sprint Overview | Scrum Master |
| 0:05 | Connection Pooling Demo | Developer |
| 0:15 | Integration Testing Demo | QA Lead |
| 0:25 | CI/CD Pipeline Demo | DevOps |
| 0:35 | Q&A | All |
| 0:45 | End | - |

---

## Appendix A: Code Snippets for Demo

### A.1 Before/After Comparison - Account.java

**Before (Vulnerable):**
```java
public static boolean signin(String username, String password) {
    String query = "SELECT * FROM Account WHERE username='" + username + 
                   "' AND password='" + password + "'";
    Statement stmt = conn.createStatement();
    ResultSet rs = stmt.executeQuery(query);
    return rs.next();
}
```

**After (Secure):**
```java
public static boolean signin(String username, String password, HttpSession session) {
    if (!InputValidator.isValidUsername(username)) {
        return false;
    }
    
    String query = "SELECT account_id, password_hash FROM Account WHERE username = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(query)) {
        pstmt.setString(1, username);
        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (PasswordUtils.verifyPassword(password, storedHash)) {
                    session.setAttribute("username", username);
                    session.setAttribute("accountId", rs.getInt("account_id"));
                    return true;
                }
            }
        }
    }
    return false;
}
```

### A.2 Test Output Example

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.mishra.PasswordUtilsTest
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.234 s
[INFO] Running com.mishra.InputValidatorTest
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.089 s
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

---

## Appendix B: Troubleshooting

### Common Demo Issues

| Issue | Solution |
|-------|----------|
| Database connection fails | Verify environment variables are set |
| Build fails | Run `mvn clean` and retry |
| Tests fail | Check database connectivity |
| Tomcat won't start | Check port 8080 availability |
| Recording choppy | Close other applications |

### Environment Verification Script

```bash
#!/bin/bash
echo "=== Demo Environment Check ==="
echo "Java version:"
java -version
echo ""
echo "Maven version:"
mvn -version
echo ""
echo "Environment variables:"
echo "DB_URL: ${DB_URL:-(not set)}"
echo "DB_USERNAME: ${DB_USERNAME:-(not set)}"
echo "JAVA_HOME: ${JAVA_HOME:-(not set)}"
echo ""
echo "Build verification:"
cd /path/to/Online-Banking-System-using-Java
mvn clean compile -q && echo "Build: SUCCESS" || echo "Build: FAILED"
mvn test -q && echo "Tests: SUCCESS" || echo "Tests: FAILED"
```

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Next Review: Before each sprint demo
