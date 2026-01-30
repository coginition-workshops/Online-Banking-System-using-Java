# Technical Debt Register
## Online Banking System

**Document Version:** 1.0  
**Last Updated:** January 30, 2026  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This Technical Debt Register provides a comprehensive inventory of all identified technical debt items in the Online Banking System. Technical debt has been categorized by type, assessed for severity and business impact, and prioritized for remediation. The register serves as a living document to track debt reduction progress over time.

**Total Debt Items:** 47  
**Critical Items:** 12  
**High Priority Items:** 15  
**Medium Priority Items:** 14  
**Low Priority Items:** 6

**Estimated Total Remediation Effort:** 320-480 person-hours

---

## Debt Classification Framework

### Severity Levels

| Level | Definition | SLA for Remediation |
|-------|------------|---------------------|
| **CRITICAL** | Security vulnerability or system stability risk | Immediate (within 1 sprint) |
| **HIGH** | Significant maintainability or performance impact | Within 2 sprints |
| **MEDIUM** | Code quality or minor functionality issues | Within 1 quarter |
| **LOW** | Cosmetic or minor improvements | As capacity allows |

### Debt Categories

| Category | Code | Description |
|----------|------|-------------|
| Security | SEC | Security vulnerabilities and risks |
| Architecture | ARCH | Structural and design issues |
| Code Quality | CQ | Code standards and best practices |
| Dependencies | DEP | Library and framework issues |
| Testing | TEST | Test coverage and quality |
| Documentation | DOC | Missing or outdated documentation |
| Performance | PERF | Performance and scalability issues |
| Compliance | COMP | Regulatory and compliance gaps |

---

## Technical Debt Inventory

### Category: Security (SEC)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| SEC-001 | SQL Injection - Account Authentication | SQL queries built using string concatenation in signIn() method | Account.java:74-75 | CRITICAL | 4 | P1 |
| SEC-002 | SQL Injection - Account Registration | SQL queries built using string concatenation in signUp() method | Account.java:35-40 | CRITICAL | 4 | P1 |
| SEC-003 | SQL Injection - Password Change | SQL queries built using string concatenation in changePassword() | Account.java:111-115 | CRITICAL | 4 | P1 |
| SEC-004 | SQL Injection - Checking Account Operations | Multiple SQL injection points in deposit, withdraw, getBalance | CheckingAccount.java:40,75,103,136,173,181,216,224 | CRITICAL | 8 | P1 |
| SEC-005 | SQL Injection - Savings Account Operations | Multiple SQL injection points in deposit, withdraw, getBalance | SavingAccount.java:35,70,98,131,167,176,212,221 | CRITICAL | 8 | P1 |
| SEC-006 | SQL Injection - Transaction Recording | SQL injection in recordTransaction() and searchTransaction() | Transaction.java:58,70-71,104 | CRITICAL | 6 | P1 |
| SEC-007 | SQL Injection - Transaction Enquiry | SQL injection in FetchTransaction() | EnquireTransaction.java:28 | CRITICAL | 4 | P1 |
| SEC-008 | Plaintext Password Storage | Passwords stored without hashing in database | Account.java:39 | CRITICAL | 8 | P1 |
| SEC-009 | Plaintext Password Comparison | Password compared in plaintext during authentication | Account.java:74 | CRITICAL | 4 | P1 |
| SEC-010 | No Session Management | User identity passed via URL parameters instead of sessions | LoginServlet.java:52-54, all JSPs | CRITICAL | 16 | P1 |
| SEC-011 | Hardcoded Database Connection String | Database URL hardcoded in source code | DBConnection.java:18 | HIGH | 4 | P2 |
| SEC-012 | No Input Validation | User input used directly without validation | All Servlets/JSPs | HIGH | 24 | P2 |
| SEC-013 | No CSRF Protection | Forms lack CSRF tokens | All JSP forms | HIGH | 8 | P2 |
| SEC-014 | No HTTPS Enforcement | No TLS/SSL configuration | Configuration | MEDIUM | 4 | P3 |
| SEC-015 | Verbose Error Messages | Stack traces printed to console | All Java files | MEDIUM | 8 | P3 |

### Category: Architecture (ARCH)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| ARCH-001 | No Build System | Project lacks Maven/Gradle configuration | Root directory | HIGH | 8 | P2 |
| ARCH-002 | No Dependency Management | Dependencies managed manually without version control | N/A | HIGH | 8 | P2 |
| ARCH-003 | Connection-per-Operation Pattern | Each database operation creates new connection | All entity classes | HIGH | 16 | P2 |
| ARCH-004 | No Connection Pooling | Database connections not pooled | DBConnection.java | HIGH | 8 | P2 |
| ARCH-005 | Mixed Concerns in JSP | Business logic embedded in presentation layer | All JSP files | MEDIUM | 24 | P3 |
| ARCH-006 | No Service Layer | Direct database access from controllers | All Servlets | MEDIUM | 32 | P3 |
| ARCH-007 | No Repository Pattern | Data access scattered across entity classes | All entity classes | MEDIUM | 24 | P3 |
| ARCH-008 | Frameset-based UI | Deprecated HTML framesets for layout | index.html | LOW | 40 | P4 |
| ARCH-009 | No API Layer | No REST API for potential mobile/external clients | N/A | LOW | 40 | P4 |

### Category: Code Quality (CQ)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| CQ-001 | Raw Type Usage - Vector | Vector used without generics | DBConnection.java:48, Transaction.java:22, EnquireTransaction.java:9 | MEDIUM | 4 | P3 |
| CQ-002 | Deprecated Boxed Type Constructors | Using new Long(), new Double(), new Float() | DBConnection.java:58,61,64 | MEDIUM | 2 | P3 |
| CQ-003 | Unnecessary Import | import java.lang.* is implicit | Account.java:8, CheckingAccount.java:7, SavingAccount.java:7, Transaction.java:7 | LOW | 1 | P4 |
| CQ-004 | Redundant Self-Import | Package imports itself (com.mishra.*) | Account.java:10, CheckingAccount.java:9, SavingAccount.java:9, Transaction.java:15, EnquireTransaction.java:5 | LOW | 1 | P4 |
| CQ-005 | Inconsistent Naming Conventions | Mix of camelCase and PascalCase for variables | Multiple files | MEDIUM | 4 | P3 |
| CQ-006 | Magic Numbers | Hardcoded values without constants | Transaction.java:56 (9999, 1000) | LOW | 2 | P4 |
| CQ-007 | No Null Checks | Potential NullPointerException risks | Multiple files | MEDIUM | 8 | P3 |
| CQ-008 | Resource Leaks | JDBC resources not always closed in finally blocks | All entity classes | HIGH | 12 | P2 |
| CQ-009 | Duplicate Code | Similar patterns repeated across account classes | CheckingAccount.java, SavingAccount.java | MEDIUM | 8 | P3 |
| CQ-010 | No Logging Framework | Using System.out.println for logging | All Java files | MEDIUM | 8 | P3 |

### Category: Dependencies (DEP)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| DEP-001 | Deprecated Servlet Namespace | Using javax.servlet instead of jakarta.servlet | LoginServlet.java:7-8, SignUpServlet.java:7-8 | HIGH | 8 | P2 |
| DEP-002 | Unknown JDBC Driver Version | SQL Server JDBC driver version not specified | DBConnection.java:26 | MEDIUM | 4 | P3 |
| DEP-003 | No Version Pinning | Dependencies not version-controlled | N/A | HIGH | 4 | P2 |
| DEP-004 | Legacy JDBC Driver Loading | Using Class.forName() instead of automatic loading | DBConnection.java:26 | LOW | 1 | P4 |

### Category: Testing (TEST)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| TEST-001 | No Unit Tests | Zero unit test coverage | N/A | HIGH | 40 | P2 |
| TEST-002 | No Integration Tests | No automated integration testing | N/A | HIGH | 24 | P2 |
| TEST-003 | No Test Framework | No JUnit or TestNG configured | N/A | HIGH | 4 | P2 |
| TEST-004 | No Mocking Framework | No Mockito or similar for unit testing | N/A | MEDIUM | 4 | P3 |

### Category: Documentation (DOC)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| DOC-001 | Outdated README | README lacks setup and deployment instructions | README.md | MEDIUM | 4 | P3 |
| DOC-002 | No API Documentation | No Javadoc or API documentation | All Java files | MEDIUM | 16 | P3 |
| DOC-003 | No Architecture Documentation | No system architecture diagrams | N/A | MEDIUM | 8 | P3 |
| DOC-004 | No Database Schema Documentation | Database schema not documented | N/A | MEDIUM | 4 | P3 |

### Category: Performance (PERF)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| PERF-001 | No Connection Pooling | New connection created for each operation | DBConnection.java | HIGH | 8 | P2 |
| PERF-002 | No Caching | No caching layer for frequently accessed data | N/A | MEDIUM | 16 | P3 |
| PERF-003 | Inefficient Query Patterns | Multiple queries where one would suffice | Multiple entity classes | MEDIUM | 12 | P3 |

### Category: Compliance (COMP)

| ID | Title | Description | File(s) | Severity | Effort (hrs) | Priority |
|----|-------|-------------|---------|----------|--------------|----------|
| COMP-001 | PCI-DSS Non-Compliance | Multiple PCI-DSS requirement violations | Multiple | CRITICAL | See SEC items | P1 |
| COMP-002 | No Audit Logging | Financial transactions not audit logged | Transaction.java | HIGH | 16 | P2 |
| COMP-003 | No Data Encryption at Rest | Sensitive data not encrypted in database | Database | HIGH | 24 | P2 |

---

## Debt Remediation Roadmap

### Sprint 1-2: Critical Security (P1)

| Week | Items | Focus Area | Effort |
|------|-------|------------|--------|
| 1 | SEC-001 to SEC-007 | SQL Injection Remediation | 38 hrs |
| 2 | SEC-008 to SEC-010 | Authentication & Session | 28 hrs |

**Deliverables:**
- All SQL queries converted to PreparedStatement
- BCrypt password hashing implemented
- HTTP session management implemented

### Sprint 3-4: High Priority (P2)

| Week | Items | Focus Area | Effort |
|------|-------|------------|--------|
| 3 | ARCH-001, ARCH-002, DEP-001, DEP-003 | Build System & Dependencies | 28 hrs |
| 4 | SEC-011, SEC-012, SEC-013 | Security Hardening | 36 hrs |
| 5 | ARCH-003, ARCH-004, PERF-001 | Connection Management | 32 hrs |
| 6 | TEST-001, TEST-002, TEST-003 | Test Infrastructure | 68 hrs |
| 7 | CQ-008, COMP-002, COMP-003 | Resource Management & Compliance | 52 hrs |

**Deliverables:**
- Maven build configuration
- Jakarta EE migration
- Connection pooling with HikariCP
- Basic test coverage (>50%)
- Audit logging framework

### Sprint 5-8: Medium Priority (P3)

| Sprint | Items | Focus Area | Effort |
|--------|-------|------------|--------|
| 5 | ARCH-005, ARCH-006, ARCH-007 | Architecture Refactoring | 80 hrs |
| 6 | CQ-001 to CQ-007, CQ-009, CQ-010 | Code Quality | 37 hrs |
| 7 | DOC-001 to DOC-004 | Documentation | 32 hrs |
| 8 | SEC-014, SEC-015, PERF-002, PERF-003 | Security & Performance | 40 hrs |

**Deliverables:**
- Service layer implementation
- Repository pattern
- Comprehensive documentation
- Performance optimizations

### Backlog: Low Priority (P4)

| Items | Focus Area | Effort |
|-------|------------|--------|
| ARCH-008, ARCH-009 | UI Modernization & API | 80 hrs |
| CQ-003, CQ-004, CQ-006, DEP-004 | Code Cleanup | 5 hrs |

---

## Debt Metrics Dashboard

### Current State

```
Debt Distribution by Category:
Security     ████████████████████ 15 items (32%)
Architecture █████████████        9 items (19%)
Code Quality ██████████████       10 items (21%)
Dependencies ████                 4 items (9%)
Testing      ████                 4 items (9%)
Documentation████                 4 items (9%)
Performance  ███                  3 items (6%)
Compliance   ███                  3 items (6%)

Debt Distribution by Severity:
CRITICAL ████████████ 12 items (26%)
HIGH     ███████████████ 15 items (32%)
MEDIUM   ██████████████ 14 items (30%)
LOW      ██████ 6 items (13%)
```

### Effort Distribution

| Priority | Item Count | Total Effort (hrs) | % of Total |
|----------|------------|-------------------|------------|
| P1 (Critical) | 12 | 66 | 17% |
| P2 (High) | 15 | 188 | 48% |
| P3 (Medium) | 14 | 109 | 28% |
| P4 (Low) | 6 | 85 | 22% |
| **Total** | **47** | **448** | **100%** |

---

## Tracking and Governance

### Review Cadence

| Activity | Frequency | Participants |
|----------|-----------|--------------|
| Debt Review Meeting | Bi-weekly | Tech Lead, Architects |
| Priority Reassessment | Monthly | Product Owner, Tech Lead |
| Metrics Reporting | Sprint End | Scrum Master |
| Executive Summary | Quarterly | Leadership |

### Success Metrics

| Metric | Current | Target (6 months) | Target (12 months) |
|--------|---------|-------------------|-------------------|
| Critical Items | 12 | 0 | 0 |
| High Priority Items | 15 | 5 | 0 |
| Test Coverage | 0% | 50% | 80% |
| Security Scan Findings | N/A | <5 High | 0 High |

### Debt Prevention Guidelines

1. **Code Review Requirements**
   - All PRs must pass security scan
   - No new raw SQL queries allowed
   - Test coverage must not decrease

2. **Definition of Done**
   - Security review completed
   - Unit tests written
   - Documentation updated

3. **Architectural Decision Records**
   - Document all significant technical decisions
   - Review impact on existing debt

---

## Appendix: Debt Item Details

### SEC-001: SQL Injection - Account Authentication

**Current Code:**
```java
String SQL_Command = "SELECT Name FROM Account WHERE Username ='" + Username + 
                     "'AND Password ='" + Password + "'";
ResultSet Rslt = Stmt.executeQuery(SQL_Command);
```

**Remediated Code:**
```java
String SQL_Command = "SELECT Name FROM Account WHERE Username = ? AND Password = ?";
PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command);
pstmt.setString(1, Username);
pstmt.setString(2, hashedPassword);
ResultSet Rslt = pstmt.executeQuery();
```

### SEC-008: Plaintext Password Storage

**Current Code:**
```java
SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES ('" + 
              Username + "','" + Password + "','" + Name + "')";
```

**Remediated Code:**
```java
import org.mindrot.jbcrypt.BCrypt;

String hashedPassword = BCrypt.hashpw(Password, BCrypt.gensalt(12));
String SQL_Command = "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)";
PreparedStatement pstmt = DBConn.prepareStatement(SQL_Command);
pstmt.setString(1, Username);
pstmt.setString(2, hashedPassword);
pstmt.setString(3, Name);
pstmt.executeUpdate();
```

### CQ-008: Resource Leaks

**Current Code:**
```java
try {
    DBConnection ToDB = new DBConnection();
    Connection DBConn = ToDB.openConn();
    Statement Stmt = DBConn.createStatement();
    // ... operations ...
    Stmt.close();
    ToDB.closeConn();
} catch (SQLException e) {
    // Resources not closed on exception
}
```

**Remediated Code:**
```java
try (Connection conn = dataSource.getConnection();
     PreparedStatement pstmt = conn.prepareStatement(SQL_Command)) {
    // ... operations ...
} catch (SQLException e) {
    logger.error("Database operation failed", e);
    throw new DataAccessException("Operation failed", e);
}
```

---

**Document Owner:** Development Team  
**Next Review Date:** February 28, 2026  
**Status:** Active
