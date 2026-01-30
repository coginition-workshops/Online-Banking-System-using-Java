# Java Upgrade Assessment Report
## Online Banking System

**Document Version:** 1.0  
**Assessment Date:** January 30, 2026  
**Prepared For:** Cognition-Partner-Workshops  
**Repository:** Online-Banking-System-using-Java

---

## Executive Summary

This report provides a comprehensive assessment of the Online Banking System's current Java and framework versions, identifies End-of-Life (EOL) risks, and outlines security and compliance concerns. The application is an educational Java Servlet/JSP web application originally developed between 2012-2018 for CSCI 6810 coursework. The assessment reveals critical security vulnerabilities and significant technical debt that require immediate attention before any production deployment.

**Overall Risk Rating: HIGH**

The application contains multiple critical security vulnerabilities including SQL injection, plaintext password storage, and lack of session management. Additionally, the technology stack uses deprecated APIs and frameworks that have reached or are approaching end-of-life status.

---

## 1. Current State Analysis

### 1.1 Application Overview

| Attribute | Value |
|-----------|-------|
| Application Type | Java Servlet/JSP Web Application |
| Original Development Period | 2012-2018 |
| Purpose | Educational Online Banking System |
| Database | Microsoft SQL Server |
| Build System | None (raw Java files) |

### 1.2 Technology Stack Inventory

| Component | Current Implementation | Notes |
|-----------|----------------------|-------|
| Java Language Features | Java 8+ (uses java.time package) | Code style reflects Java 1.4-7 era |
| Servlet API | javax.servlet (Java EE) | Legacy namespace |
| JSP | JavaServer Pages 2.x | Embedded in HTML |
| JDBC Driver | com.microsoft.sqlserver.jdbc.SQLServerDriver | Version unspecified |
| UI Framework | HTML Framesets | Deprecated in HTML5 |
| Build Tool | None | No Maven/Gradle configuration |
| Dependency Management | None | Manual JAR management |

### 1.3 Source Code Inventory

| File | Type | Package | Description |
|------|------|---------|-------------|
| Account.java | Entity | com.mishra | User authentication and registration |
| CheckingAccount.java | Entity | com.mishra | Checking account operations |
| SavingAccount.java | Entity | com.mishra | Savings account operations |
| Transaction.java | Entity | com.mishra | Transaction recording and search |
| EnquireTransaction.java | Entity | com.mishra | Transaction inquiry operations |
| DBConnection.java | Utility | com.mishra | Database connection management |
| LoginServlet.java | Controller | (default) | Authentication request handler |
| SignUpServlet.java | Controller | (default) | Registration request handler |
| AccountOverview.jsp | View | - | Account balance display |
| Deposit.jsp | View | - | Deposit form interface |
| Withdraw.jsp | View | - | Withdrawal form interface |
| Transfer.jsp | View | - | Transfer form interface |
| OpenBankAccount.jsp | View | - | Account creation form |
| InquireTransactions.jsp | View | - | Transaction search interface |

---

## 2. Version Assessment and EOL Risks

### 2.1 Java Version Analysis

| Aspect | Details |
|--------|---------|
| **Code Target Version** | Java 8+ (minimum, based on java.time usage) |
| **Environment Version** | OpenJDK 17.0.13 (installed on system) |
| **Recommended Target** | Java 21 LTS |

**Java Version EOL Timeline:**

| Version | Release Date | Premier Support End | Extended Support End | Status |
|---------|-------------|---------------------|---------------------|--------|
| Java 8 | March 2014 | March 2022 | December 2030 | Extended Support (paid) |
| Java 11 LTS | September 2018 | September 2023 | September 2026 | Extended Support |
| Java 17 LTS | September 2021 | September 2026 | September 2029 | Active Support |
| Java 21 LTS | September 2023 | September 2028 | September 2031 | **Recommended** |

**Risk Level: MEDIUM**
- Code uses Java 8 features but lacks modern Java enhancements
- No compatibility issues expected with Java 17/21 for current code
- Deprecated APIs will generate warnings but remain functional

### 2.2 Framework and Library EOL Assessment

#### 2.2.1 Servlet API (javax.servlet)

| Aspect | Details |
|--------|---------|
| Current | javax.servlet (Java EE 8 and earlier) |
| Status | **DEPRECATED** - Namespace migrated to Jakarta EE |
| Migration Required | javax.servlet -> jakarta.servlet |
| Target Version | Jakarta Servlet 6.0 (Jakarta EE 10) |

**Risk Level: HIGH**
- Java EE has been transferred to Eclipse Foundation as Jakarta EE
- javax.* namespace no longer receives updates
- New application servers require jakarta.* namespace
- Breaking change: requires code modifications for all servlet imports

#### 2.2.2 SQL Server JDBC Driver

| Aspect | Details |
|--------|---------|
| Current | com.microsoft.sqlserver.jdbc.SQLServerDriver |
| Version | Unspecified (likely 4.x or older based on code age) |
| Latest Stable | mssql-jdbc 12.6.x |
| Java 21 Compatible | mssql-jdbc 12.4.0+ |

**Risk Level: MEDIUM**
- Older driver versions may have security vulnerabilities
- Connection string format may need updates
- Modern drivers support connection pooling and better performance

#### 2.2.3 HTML Framesets

| Aspect | Details |
|--------|---------|
| Current | HTML Framesets (index.html) |
| Status | **DEPRECATED** since HTML5 (2014) |
| Impact | Not supported in modern browsers' strict mode |

**Risk Level: LOW**
- Still functional in current browsers
- Not a security concern
- Affects user experience and accessibility

### 2.3 Deprecated Java APIs Identified

| Deprecated API | Location | Replacement | Since |
|---------------|----------|-------------|-------|
| `new Long(value)` | DBConnection.java:58 | `Long.valueOf(value)` | Java 9 |
| `new Double(value)` | DBConnection.java:61 | `Double.valueOf(value)` | Java 9 |
| `new Float(value)` | DBConnection.java:64 | `Float.valueOf(value)` | Java 9 |
| Raw `Vector` type | Multiple files | `Vector<Type>` with generics | Java 5 |
| `Class.forName()` for JDBC | DBConnection.java:26 | Automatic driver loading | JDBC 4.0 |
| `import java.lang.*` | Multiple files | Remove (implicit) | Always |

---

## 3. Security and Compliance Risk Assessment

### 3.1 Critical Security Vulnerabilities

#### 3.1.1 SQL Injection (OWASP A03:2021 - Injection)

**Severity: CRITICAL**

**Description:** All database queries throughout the application use string concatenation to build SQL statements, making them vulnerable to SQL injection attacks.

**Affected Files:**
- Account.java (lines 35, 39, 74, 111, 114)
- CheckingAccount.java (lines 40, 44-45, 75, 103, 136, 173, 181, 216, 224)
- SavingAccount.java (lines 35, 39-40, 70, 98, 131, 167, 176, 212, 221)
- Transaction.java (lines 58, 70-71, 104)
- EnquireTransaction.java (line 28)

**Example of Vulnerable Code:**
```java
String SQL_Command = "SELECT Name FROM Account WHERE Username ='" + Username + 
                     "'AND Password ='" + Password + "'";
ResultSet Rslt = Stmt.executeQuery(SQL_Command);
```

**Attack Vector:** An attacker could input `' OR '1'='1` as username to bypass authentication or `'; DROP TABLE Account; --` to destroy data.

**Remediation:** Replace all Statement objects with PreparedStatement using parameterized queries:
```java
String SQL_Command = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";
PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command);
pstmt.setString(1, Username);
pstmt.setString(2, Password);
ResultSet Rslt = pstmt.executeQuery();
```

#### 3.1.2 Plaintext Password Storage (OWASP A02:2021 - Cryptographic Failures)

**Severity: CRITICAL**

**Description:** User passwords are stored in the database in plaintext and compared directly without any hashing or encryption.

**Affected Files:**
- Account.java (signUp method, signIn method, changePassword method)

**Vulnerable Code:**
```java
SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('" + 
              Username + "','" + Password + "','" + Name + "')";
```

**Compliance Impact:**
- Violates PCI-DSS Requirement 8.2.1 (strong cryptography for passwords)
- Violates GDPR Article 32 (appropriate security measures)
- Violates SOC 2 Trust Services Criteria CC6.1

**Remediation:** Implement password hashing using BCrypt or Argon2:
```java
import org.mindrot.jbcrypt.BCrypt;

// During registration
String hashedPassword = BCrypt.hashpw(Password, BCrypt.gensalt(12));

// During authentication
if (BCrypt.checkpw(inputPassword, storedHashedPassword)) {
    // Authentication successful
}
```

#### 3.1.3 Broken Authentication - No Session Management (OWASP A07:2021)

**Severity: HIGH**

**Description:** The application passes user credentials and identity through URL parameters instead of using secure HTTP sessions.

**Affected Files:**
- LoginServlet.java (lines 52-54)
- afterlogin.jsp
- All JSP pages that receive UserID parameter

**Vulnerable Pattern:**
```java
req.getRequestDispatcher("/CSCI6810/afterlogin.jsp").forward(req, res);
// URL becomes: /afterlogin.jsp?UserID=john&CustomerName=John+Doe
```

**Security Impact:**
- Credentials visible in browser history
- Credentials logged in web server access logs
- Credentials exposed in HTTP Referer headers
- Susceptible to session fixation attacks

**Remediation:** Implement proper HTTP session management:
```java
HttpSession session = req.getSession();
session.setAttribute("UserID", Username);
session.setAttribute("CustomerName", CustomerName);
session.setMaxInactiveInterval(1800); // 30 minutes
```

### 3.2 High Security Vulnerabilities

#### 3.2.1 Hardcoded Database Credentials (OWASP A05:2021 - Security Misconfiguration)

**Severity: HIGH**

**Location:** DBConnection.java (line 18)

**Vulnerable Code:**
```java
URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
```

**Remediation:** Externalize credentials to environment variables or secure vault:
```java
String dbUrl = System.getenv("DB_URL");
String dbUser = System.getenv("DB_USER");
String dbPassword = System.getenv("DB_PASSWORD");
```

#### 3.2.2 Missing Input Validation (OWASP A03:2021 - Injection)

**Severity: HIGH**

**Description:** User input from request parameters is used directly without validation or sanitization.

**Affected Files:** All Servlet and JSP files

**Example:**
```java
Username = req.getParameter("UserName");
// Used directly in SQL query without validation
```

**Remediation:** Implement input validation:
```java
String username = req.getParameter("UserName");
if (username == null || !username.matches("^[a-zA-Z0-9_]{3,20}$")) {
    throw new ValidationException("Invalid username format");
}
```

### 3.3 Medium Security Vulnerabilities

#### 3.3.1 Missing CSRF Protection (OWASP A01:2021 - Broken Access Control)

**Severity: MEDIUM**

**Description:** Forms do not include CSRF tokens, allowing cross-site request forgery attacks.

**Remediation:** Implement CSRF tokens in all forms and validate on server side.

#### 3.3.2 No HTTPS Enforcement

**Severity: MEDIUM**

**Description:** No configuration for HTTPS/TLS enforcement visible in the codebase.

**Remediation:** Configure web server to redirect HTTP to HTTPS and set secure cookie flags.

#### 3.3.3 Verbose Error Messages

**Severity: MEDIUM**

**Description:** Exception stack traces are printed to console, potentially exposing sensitive information.

**Remediation:** Implement proper logging framework with appropriate log levels.

### 3.4 Compliance Risk Summary

| Regulation | Requirement | Current Status | Gap |
|------------|-------------|----------------|-----|
| **PCI-DSS** | 8.2.1 - Strong cryptography for passwords | Non-compliant | Plaintext passwords |
| **PCI-DSS** | 6.5.1 - Injection flaws | Non-compliant | SQL injection vulnerable |
| **PCI-DSS** | 6.5.10 - Broken authentication | Non-compliant | No session management |
| **GDPR** | Article 32 - Security of processing | Non-compliant | Multiple vulnerabilities |
| **SOC 2** | CC6.1 - Logical access security | Non-compliant | Weak authentication |
| **OWASP Top 10** | Multiple categories | Non-compliant | 5+ categories affected |

---

## 4. Upgrade Goals and Recommendations

### 4.1 Upgrade Roadmap

```
Phase 1 (Immediate)     Phase 2 (Short-term)     Phase 3 (Medium-term)     Phase 4 (Long-term)
    |                        |                         |                         |
    v                        v                         v                         v
+----------------+    +------------------+    +-------------------+    +------------------+
| Critical       |    | Java             |    | Architecture      |    | Compliance &     |
| Security Fixes |    | Modernization    |    | Modernization     |    | Best Practices   |
| (1-2 weeks)    |    | (2-4 weeks)      |    | (4-8 weeks)       |    | (Ongoing)        |
+----------------+    +------------------+    +-------------------+    +------------------+
```

### 4.2 Phase 1: Critical Security Fixes (Immediate Priority)

**Timeline:** 1-2 weeks  
**Priority:** CRITICAL

| Task | Description | Effort | Files Affected |
|------|-------------|--------|----------------|
| 1.1 | Replace SQL string concatenation with PreparedStatement | 3-4 days | All Java files with SQL |
| 1.2 | Implement BCrypt password hashing | 1-2 days | Account.java |
| 1.3 | Implement HTTP session management | 2-3 days | All Servlets and JSPs |
| 1.4 | Externalize database credentials | 0.5 days | DBConnection.java |
| 1.5 | Add basic input validation | 1-2 days | All input handlers |

### 4.3 Phase 2: Java Modernization (Short-term)

**Timeline:** 2-4 weeks  
**Priority:** HIGH

| Task | Description | Effort | Impact |
|------|-------------|--------|--------|
| 2.1 | Add Maven build configuration | 1 day | Dependency management |
| 2.2 | Migrate javax.servlet to jakarta.servlet | 2-3 days | Jakarta EE compatibility |
| 2.3 | Replace deprecated boxed type constructors | 0.5 days | Code quality |
| 2.4 | Add generics to raw type usages | 1 day | Type safety |
| 2.5 | Update SQL Server JDBC driver to 12.x | 0.5 days | Security patches |
| 2.6 | Remove unnecessary imports | 0.5 days | Code cleanliness |
| 2.7 | Implement try-with-resources for JDBC | 1-2 days | Resource management |

### 4.4 Phase 3: Architecture Modernization (Medium-term)

**Timeline:** 4-8 weeks  
**Priority:** MEDIUM

| Task | Description | Effort | Benefit |
|------|-------------|--------|---------|
| 3.1 | Migrate to Spring Boot framework | 2-3 weeks | Modern architecture |
| 3.2 | Replace HTML Framesets with modern UI | 1-2 weeks | User experience |
| 3.3 | Implement connection pooling (HikariCP) | 1-2 days | Performance |
| 3.4 | Add SLF4J + Logback logging | 1-2 days | Observability |
| 3.5 | Implement HTTPS/TLS enforcement | 1 day | Security |
| 3.6 | Add unit and integration tests | 1-2 weeks | Quality assurance |

### 4.5 Phase 4: Compliance and Best Practices (Long-term)

**Timeline:** Ongoing  
**Priority:** MEDIUM

| Task | Description | Compliance Mapping |
|------|-------------|-------------------|
| 4.1 | Implement comprehensive input validation | OWASP A03 |
| 4.2 | Add CSRF protection | OWASP A01 |
| 4.3 | Implement audit logging for transactions | PCI-DSS 10.x, SOC 2 |
| 4.4 | Add rate limiting | OWASP A04 |
| 4.5 | Implement automated security scanning (SAST/DAST) | DevSecOps |
| 4.6 | Add API documentation | Maintainability |
| 4.7 | Implement health checks and monitoring | Operational excellence |

---

## 5. Target Technology Stack

### 5.1 Recommended Versions

| Component | Current | Target | Rationale |
|-----------|---------|--------|-----------|
| **Java** | 8+ (code), 17 (env) | **21 LTS** | Latest LTS, support until 2031 |
| **Jakarta EE** | Java EE (javax) | **Jakarta EE 10** | Current stable, active development |
| **Spring Boot** | None | **3.2.x** | Modern framework, Java 17+ required |
| **SQL Server JDBC** | Unknown | **12.6.x** | Latest stable, security patches |
| **Build Tool** | None | **Maven 3.9.x** | Industry standard, wide support |
| **Logging** | System.out | **SLF4J 2.x + Logback** | Industry standard |
| **Connection Pool** | None | **HikariCP 5.x** | Best performance |
| **Password Hashing** | None | **BCrypt (jBCrypt)** | Industry standard |
| **Testing** | None | **JUnit 5 + Mockito** | Modern testing |

### 5.2 Proposed Maven Dependencies

```xml
<properties>
    <java.version>21</java.version>
    <spring-boot.version>3.2.2</spring-boot.version>
</properties>

<dependencies>
    <!-- Spring Boot Starter Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    
    <!-- Spring Boot Starter Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    
    <!-- SQL Server JDBC Driver -->
    <dependency>
        <groupId>com.microsoft.sqlserver</groupId>
        <artifactId>mssql-jdbc</artifactId>
        <version>12.6.1.jre11</version>
    </dependency>
    
    <!-- HikariCP Connection Pool -->
    <dependency>
        <groupId>com.zaxxer</groupId>
        <artifactId>HikariCP</artifactId>
        <version>5.1.0</version>
    </dependency>
    
    <!-- BCrypt for Password Hashing -->
    <dependency>
        <groupId>org.mindrot</groupId>
        <artifactId>jbcrypt</artifactId>
        <version>0.4</version>
    </dependency>
</dependencies>
```

---

## 6. Risk Matrix Summary

| Risk Category | Current Risk | Post-Phase 1 | Post-Phase 2 | Post-Phase 4 |
|--------------|--------------|--------------|--------------|--------------|
| SQL Injection | CRITICAL | LOW | LOW | LOW |
| Password Security | CRITICAL | LOW | LOW | LOW |
| Session Management | HIGH | LOW | LOW | LOW |
| EOL Components | HIGH | HIGH | LOW | LOW |
| Compliance | HIGH | MEDIUM | LOW | LOW |
| Code Quality | MEDIUM | MEDIUM | LOW | LOW |
| **Overall** | **CRITICAL** | **MEDIUM** | **LOW** | **LOW** |

---

## 7. Conclusion

The Online Banking System requires significant upgrades to meet modern security standards and compliance requirements. The most critical issues are the SQL injection vulnerabilities and plaintext password storage, which must be addressed immediately before any production deployment.

The recommended approach is to follow the phased upgrade roadmap, starting with critical security fixes in Phase 1, followed by Java modernization in Phase 2. This approach allows for incremental improvements while maintaining application stability.

**Key Recommendations:**
1. Do not deploy this application to production in its current state
2. Prioritize Phase 1 security fixes immediately
3. Establish a build system (Maven) early to manage dependencies
4. Consider a complete rewrite using Spring Boot for long-term maintainability
5. Implement automated security testing as part of CI/CD pipeline

---

## Appendix A: File-by-File Vulnerability Summary

| File | SQL Injection | Password Issues | Session Issues | Deprecated APIs |
|------|--------------|-----------------|----------------|-----------------|
| Account.java | YES | YES | - | YES |
| CheckingAccount.java | YES | - | - | YES |
| SavingAccount.java | YES | - | - | YES |
| Transaction.java | YES | - | - | YES |
| EnquireTransaction.java | YES | - | - | YES |
| DBConnection.java | - | - | - | YES |
| LoginServlet.java | - | - | YES | - |
| SignUpServlet.java | - | - | - | - |
| All JSP files | - | - | YES | - |

---

## Appendix B: References

- OWASP Top 10 2021: https://owasp.org/Top10/
- Oracle Java SE Support Roadmap: https://www.oracle.com/java/technologies/java-se-support-roadmap.html
- Jakarta EE Specifications: https://jakarta.ee/specifications/
- PCI DSS v4.0: https://www.pcisecuritystandards.org/
- Microsoft JDBC Driver for SQL Server: https://docs.microsoft.com/en-us/sql/connect/jdbc/

---

**Report Prepared By:** Devin AI  
**Review Status:** Pending  
**Next Review Date:** Upon completion of Phase 1
