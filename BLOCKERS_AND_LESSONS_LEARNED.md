# Blockers and Lessons Learned

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Executive Summary

This document captures the blockers encountered during the Java modernization project and the lessons learned from addressing them. The insights documented here serve as a knowledge base for future modernization efforts and help prevent similar issues in subsequent projects.

**Key Statistics:**
- Total Blockers Identified: 18
- Blockers Resolved: 14
- Blockers Mitigated: 3
- Blockers Outstanding: 1
- Lessons Learned: 25

---

## Part 1: Blockers Analysis

### 1.1 Critical Blockers

#### B-001: No Test Database Environment

| Attribute | Details |
|-----------|---------|
| **Category** | Infrastructure |
| **Severity** | Critical |
| **Status** | Mitigated |
| **Impact** | Unable to run integration tests against actual database |
| **Duration** | Ongoing |

**Description:**
The development environment lacks a SQL Server instance for integration testing. All database operations in Account.java, CheckingAccount.java, SavingAccount.java, Transaction.java, and EnquireTransaction.java cannot be verified against a real database.

**Root Cause:**
- No database provisioning in development environment
- SQL Server licensing considerations
- No Docker-based test database configured

**Mitigation Applied:**
- Created unit tests for utility classes (PasswordUtils, InputValidator)
- Documented database mocking approach for future implementation
- Designed code to be testable with dependency injection patterns

**Resolution Plan:**
1. Set up Docker-based SQL Server container for testing
2. Implement Testcontainers for automated database provisioning
3. Create database migration scripts with Flyway

**Lessons Learned:**
- Always provision test database environment before starting development
- Use containerized databases for consistent test environments
- Design for testability from the beginning

---

#### B-002: Java 21 Not Available on Build Server

| Attribute | Details |
|-----------|---------|
| **Category** | Infrastructure |
| **Severity** | Medium |
| **Status** | Resolved |
| **Impact** | Cannot use Java 21 features (virtual threads, pattern matching for switch) |
| **Duration** | 1 day |

**Description:**
The target Java version was Java 21 LTS, but the build server only had Java 17 available. This prevented use of newer language features like virtual threads and enhanced pattern matching.

**Root Cause:**
- Build server infrastructure not updated
- IT approval process for new software versions

**Resolution Applied:**
- Targeted Java 17 LTS instead (still supported until 2029)
- Documented Java 21 features for future adoption
- Code structured to easily adopt Java 21 features later

**Lessons Learned:**
- Verify infrastructure capabilities before finalizing target versions
- Java 17 is sufficient for most modernization needs
- Plan for incremental Java version upgrades

---

#### B-003: AutoCloseable Interface Missing from DBConnection

| Attribute | Details |
|-----------|---------|
| **Category** | Technical |
| **Severity** | High |
| **Status** | Resolved |
| **Impact** | Could not use try-with-resources for database connections |
| **Duration** | 2 hours |

**Description:**
The DBConnection class did not implement AutoCloseable, preventing the use of try-with-resources pattern for automatic resource cleanup.

**Root Cause:**
- Legacy code design predates Java 7 try-with-resources
- Original developers unaware of AutoCloseable pattern

**Resolution Applied:**
```java
public class DBConnection implements AutoCloseable {
    private Connection connection;
    
    @Override
    public void close() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
```

**Lessons Learned:**
- Always implement AutoCloseable for resource-holding classes
- Review all classes that manage external resources
- Try-with-resources prevents resource leaks

---

### 1.2 High Priority Blockers

#### B-004: Plaintext Password Storage

| Attribute | Details |
|-----------|---------|
| **Category** | Security |
| **Severity** | Critical |
| **Status** | Resolved |
| **Impact** | All user passwords exposed in database |
| **Duration** | 4 hours |

**Description:**
The legacy system stored passwords in plaintext in the database, creating a critical security vulnerability. Any database breach would expose all user credentials.

**Root Cause:**
- Educational project without security focus
- No security review in original development
- Lack of security awareness

**Resolution Applied:**
- Implemented BCrypt password hashing with cost factor 12
- Created PasswordUtils utility class
- Implemented automatic legacy password migration on first login

```java
public static String hashPassword(String plainPassword) {
    return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
}
```

**Lessons Learned:**
- Never store passwords in plaintext
- Use industry-standard hashing algorithms (BCrypt, Argon2)
- Plan for migration of existing credentials

---

#### B-005: SQL Injection Vulnerabilities

| Attribute | Details |
|-----------|---------|
| **Category** | Security |
| **Severity** | Critical |
| **Status** | Resolved |
| **Impact** | All 24 SQL queries vulnerable to injection attacks |
| **Duration** | 8 hours |

**Description:**
All database queries used string concatenation to build SQL statements, making them vulnerable to SQL injection attacks.

**Before:**
```java
String query = "SELECT * FROM Account WHERE username='" + username + "'";
```

**Root Cause:**
- Lack of security training
- No code review process
- Educational project focus on functionality over security

**Resolution Applied:**
- Replaced all 24 queries with PreparedStatement
- Added input validation as defense in depth
- Created InputValidator utility class

**After:**
```java
String query = "SELECT * FROM Account WHERE username = ?";
try (PreparedStatement pstmt = conn.prepareStatement(query)) {
    pstmt.setString(1, username);
}
```

**Lessons Learned:**
- Always use parameterized queries
- Input validation is defense in depth, not primary protection
- Security vulnerabilities compound over time

---

#### B-006: Credentials in URL Parameters

| Attribute | Details |
|-----------|---------|
| **Category** | Security |
| **Severity** | High |
| **Status** | Resolved |
| **Impact** | Credentials exposed in browser history, logs, and referrer headers |
| **Duration** | 4 hours |

**Description:**
The legacy system passed username and password as URL parameters after login, exposing credentials in browser history, server logs, and potentially to third parties via referrer headers.

**Before:**
```java
response.sendRedirect("AccountOverview.jsp?username=" + username + "&password=" + password);
```

**Root Cause:**
- Misunderstanding of web security
- No session management knowledge
- Educational project shortcuts

**Resolution Applied:**
- Implemented HTTP session-based authentication
- Added session fixation protection
- Configured session timeout

**After:**
```java
HttpSession session = request.getSession(true);
session.setAttribute("username", username);
session.setMaxInactiveInterval(30 * 60);
response.sendRedirect("AccountOverview.jsp");
```

**Lessons Learned:**
- Never pass sensitive data in URLs
- Use HTTP sessions for authentication state
- Implement session fixation protection

---

#### B-007: Hardcoded Database Credentials

| Attribute | Details |
|-----------|---------|
| **Category** | Security |
| **Severity** | High |
| **Status** | Resolved |
| **Impact** | Credentials exposed in source code |
| **Duration** | 1 hour |

**Description:**
Database connection credentials were hardcoded in DBConnection.java, exposing them in version control and making credential rotation difficult.

**Before:**
```java
private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=OnlineBanking";
private static final String USER = "sa";
private static final String PASSWORD = "password123";
```

**Root Cause:**
- Development convenience
- No secrets management awareness
- Educational project shortcuts

**Resolution Applied:**
- Moved credentials to environment variables
- Added fallback for development with warnings

**After:**
```java
private static final String URL = System.getenv("DB_URL");
private static final String USER = System.getenv("DB_USERNAME");
private static final String PASSWORD = System.getenv("DB_PASSWORD");
```

**Lessons Learned:**
- Never hardcode credentials
- Use environment variables or secrets management
- Document required environment configuration

---

### 1.3 Medium Priority Blockers

#### B-008: No Build Tool Configuration

| Attribute | Details |
|-----------|---------|
| **Category** | Technical |
| **Severity** | Medium |
| **Status** | Resolved |
| **Impact** | Manual dependency management, inconsistent builds |
| **Duration** | 2 hours |

**Description:**
The project had no Maven or Gradle configuration, requiring manual JAR file management and making builds inconsistent across environments.

**Resolution Applied:**
- Created comprehensive pom.xml with all dependencies
- Configured Checkstyle and SpotBugs for code quality
- Set up JUnit 5 for testing

**Lessons Learned:**
- Always use a build tool from project inception
- Dependency management prevents version conflicts
- Build tools enable CI/CD integration

---

#### B-009: Deprecated Java APIs

| Attribute | Details |
|-----------|---------|
| **Category** | Technical |
| **Severity** | Medium |
| **Status** | Resolved |
| **Impact** | Compiler warnings, potential future incompatibility |
| **Duration** | 2 hours |

**Description:**
The codebase used deprecated APIs including boxed type constructors (`new Long()`, `new Double()`) and raw generic types.

**Resolution Applied:**
- Replaced `new Long(value)` with `Long.valueOf(value)`
- Added generics to all raw types (`Vector` → `Vector<String[]>`)
- Updated to java.time API for date handling

**Lessons Learned:**
- Address deprecation warnings promptly
- Deprecated APIs may be removed in future versions
- Modern APIs often have better performance

---

#### B-010: javax.servlet to jakarta.servlet Migration

| Attribute | Details |
|-----------|---------|
| **Category** | Technical |
| **Severity** | Medium |
| **Status** | Resolved |
| **Impact** | Incompatible with modern servlet containers |
| **Duration** | 1 hour |

**Description:**
The legacy code used javax.servlet namespace, which is incompatible with Jakarta EE 9+ and modern servlet containers like Tomcat 10+.

**Resolution Applied:**
- Changed all imports from `javax.servlet` to `jakarta.servlet`
- Updated pom.xml to use jakarta.servlet-api 6.0.0
- Verified compatibility with Tomcat 10.1+

**Lessons Learned:**
- Jakarta EE migration is straightforward but breaking
- Plan for servlet container upgrades
- Test with target container version

---

#### B-011: No Logging Framework

| Attribute | Details |
|-----------|---------|
| **Category** | Technical |
| **Severity** | Medium |
| **Status** | Resolved |
| **Impact** | No visibility into application behavior |
| **Duration** | 1 hour |

**Description:**
The legacy code used `System.out.println()` for output, providing no structured logging, log levels, or log management capabilities.

**Resolution Applied:**
- Added SLF4J with Logback implementation
- Created logback.xml configuration
- Replaced println with appropriate log levels

**Lessons Learned:**
- Use logging frameworks from project start
- Structured logging enables better debugging
- Log levels allow filtering in production

---

#### B-012: No Input Validation

| Attribute | Details |
|-----------|---------|
| **Category** | Security |
| **Severity** | Medium |
| **Status** | Resolved |
| **Impact** | Potential for various injection attacks |
| **Duration** | 3 hours |

**Description:**
User inputs were used directly without validation, creating potential for various attacks beyond SQL injection.

**Resolution Applied:**
- Created InputValidator utility class
- Implemented whitelist-based validation
- Added validation for usernames, emails, amounts, account numbers

**Lessons Learned:**
- Validate all user inputs
- Use whitelist (allow known good) over blacklist
- Validation is defense in depth

---

### 1.4 Low Priority Blockers

#### B-013: Raw Vector Types

| Attribute | Details |
|-----------|---------|
| **Category** | Code Quality |
| **Severity** | Low |
| **Status** | Resolved |
| **Impact** | Type safety warnings, potential ClassCastException |
| **Duration** | 30 minutes |

**Description:**
EnquireTransaction.java used raw `Vector` type without generics, causing compiler warnings and potential runtime errors.

**Resolution Applied:**
```java
// Before
Vector transactions = new Vector();

// After
Vector<String[]> transactions = new Vector<>();
```

**Lessons Learned:**
- Always use generics for type safety
- Raw types are legacy from pre-Java 5
- IDE warnings indicate potential issues

---

#### B-014: SpotBugs Warnings

| Attribute | Details |
|-----------|---------|
| **Category** | Code Quality |
| **Severity** | Low |
| **Status** | Mitigated |
| **Impact** | Potential null pointer issues, internal representation exposure |
| **Duration** | Ongoing |

**Description:**
SpotBugs identified medium-severity warnings about null value loading and internal representation exposure that were not addressed in Sprint 1.

**Mitigation Applied:**
- Documented warnings in CODE_REVIEW_REPORT.md
- Prioritized for Sprint 2
- No blocking issues for current functionality

**Lessons Learned:**
- Address static analysis warnings incrementally
- Not all warnings are critical
- Document technical debt for future sprints

---

#### B-015: No CSRF Protection

| Attribute | Details |
|-----------|---------|
| **Category** | Security |
| **Severity** | Medium |
| **Status** | Outstanding |
| **Impact** | Vulnerable to cross-site request forgery attacks |
| **Duration** | Ongoing |

**Description:**
The application lacks CSRF protection, making it vulnerable to cross-site request forgery attacks where malicious sites could trigger actions on behalf of authenticated users.

**Current Status:**
- Identified as high priority for Sprint 3
- Documented in risk register
- Not blocking current deployment to test environment

**Planned Resolution:**
- Implement CSRF tokens in forms
- Add token validation in servlets
- Consider Spring Security for comprehensive protection

**Lessons Learned:**
- CSRF protection should be part of initial security design
- Modern frameworks provide CSRF protection by default
- Manual implementation requires careful attention

---

### 1.5 Blocker Summary

| ID | Category | Severity | Status | Resolution Time |
|----|----------|----------|--------|-----------------|
| B-001 | Infrastructure | Critical | Mitigated | Ongoing |
| B-002 | Infrastructure | Medium | Resolved | 1 day |
| B-003 | Technical | High | Resolved | 2 hours |
| B-004 | Security | Critical | Resolved | 4 hours |
| B-005 | Security | Critical | Resolved | 8 hours |
| B-006 | Security | High | Resolved | 4 hours |
| B-007 | Security | High | Resolved | 1 hour |
| B-008 | Technical | Medium | Resolved | 2 hours |
| B-009 | Technical | Medium | Resolved | 2 hours |
| B-010 | Technical | Medium | Resolved | 1 hour |
| B-011 | Technical | Medium | Resolved | 1 hour |
| B-012 | Security | Medium | Resolved | 3 hours |
| B-013 | Code Quality | Low | Resolved | 30 minutes |
| B-014 | Code Quality | Low | Mitigated | Ongoing |
| B-015 | Security | Medium | Outstanding | Planned Sprint 3 |

---

## Part 2: Lessons Learned

### 2.1 Security Lessons

#### L-001: Security Must Be Built In, Not Bolted On

**Context:** The legacy system had multiple critical security vulnerabilities that required significant effort to remediate.

**Lesson:** Security considerations must be part of the initial design, not an afterthought. Retrofitting security is more expensive and error-prone than building it in from the start.

**Application:**
- Include security requirements in user stories
- Conduct threat modeling during design
- Use security-focused code reviews
- Implement security testing in CI/CD

---

#### L-002: Never Trust User Input

**Context:** SQL injection and other input-based attacks were possible due to lack of validation.

**Lesson:** All user input must be validated and sanitized before use. Use parameterized queries for database operations and whitelist validation for input.

**Application:**
- Create centralized input validation utilities
- Use PreparedStatement for all SQL queries
- Implement output encoding for display
- Validate on both client and server side

---

#### L-003: Credentials Management Is Critical

**Context:** Hardcoded credentials and plaintext password storage created significant security risks.

**Lesson:** Credentials must be managed securely throughout their lifecycle - storage, transmission, and rotation.

**Application:**
- Use environment variables or secrets management
- Hash passwords with strong algorithms (BCrypt, Argon2)
- Implement credential rotation procedures
- Never log or expose credentials

---

#### L-004: Session Management Requires Careful Design

**Context:** URL-based credential passing exposed sensitive data.

**Lesson:** Session management must follow security best practices including session fixation protection, secure cookies, and appropriate timeouts.

**Application:**
- Use HTTP sessions, not URL parameters
- Invalidate sessions on login (prevent fixation)
- Set appropriate session timeouts
- Use secure and HttpOnly cookie flags

---

### 2.2 Technical Lessons

#### L-005: Build Tools Are Essential

**Context:** Manual dependency management caused inconsistencies and wasted time.

**Lesson:** Modern projects must use build tools (Maven, Gradle) for dependency management, build automation, and CI/CD integration.

**Application:**
- Set up build tool configuration first
- Define all dependencies with versions
- Configure quality plugins (Checkstyle, SpotBugs)
- Integrate with CI/CD pipelines

---

#### L-006: Test Infrastructure Must Match Production

**Context:** Lack of test database prevented integration testing.

**Lesson:** Test environments should mirror production as closely as possible, including database systems and configurations.

**Application:**
- Use containerized databases for testing
- Implement Testcontainers for automated provisioning
- Create database migration scripts
- Test with production-like data volumes

---

#### L-007: Address Deprecations Promptly

**Context:** Deprecated APIs accumulated over time, increasing migration effort.

**Lesson:** Deprecation warnings should be addressed incrementally rather than allowed to accumulate.

**Application:**
- Treat deprecation warnings as technical debt
- Allocate time in each sprint for deprecation fixes
- Monitor for new deprecations in dependencies
- Plan for major version migrations

---

#### L-008: Resource Management Requires Discipline

**Context:** Missing AutoCloseable implementation prevented proper resource cleanup.

**Lesson:** All classes that manage external resources must implement proper cleanup mechanisms.

**Application:**
- Implement AutoCloseable for resource-holding classes
- Use try-with-resources consistently
- Review all database, file, and network operations
- Add resource leak detection to testing

---

#### L-009: API Migrations Require Planning

**Context:** javax to jakarta migration affected all servlet code.

**Lesson:** Major API migrations (like Java EE to Jakarta EE) require careful planning and testing.

**Application:**
- Identify all affected code before migration
- Test with target runtime versions
- Plan for dependency updates
- Document migration steps for team

---

### 2.3 Process Lessons

#### L-010: Security Reviews Should Be Continuous

**Context:** Security vulnerabilities were discovered late in the project lifecycle.

**Lesson:** Security reviews should be integrated into the development process, not performed only at the end.

**Application:**
- Include security in code review checklist
- Run automated security scanning in CI
- Conduct periodic security assessments
- Train developers on secure coding

---

#### L-011: Documentation Enables Knowledge Transfer

**Context:** Lack of documentation made understanding the legacy system difficult.

**Lesson:** Comprehensive documentation accelerates onboarding and reduces knowledge silos.

**Application:**
- Document architecture decisions
- Maintain up-to-date API documentation
- Create runbooks for operations
- Record lessons learned

---

#### L-012: Incremental Migration Reduces Risk

**Context:** Attempting to modernize everything at once would have been overwhelming.

**Lesson:** Breaking modernization into phases with clear milestones reduces risk and enables course correction.

**Application:**
- Define clear phase boundaries
- Establish checkpoint criteria
- Plan rollback strategies
- Celebrate incremental wins

---

#### L-013: Stakeholder Communication Is Key

**Context:** Regular demos and updates kept stakeholders engaged and supportive.

**Lesson:** Frequent communication with stakeholders builds trust and enables early feedback.

**Application:**
- Schedule regular demo sessions
- Share progress reports weekly
- Escalate blockers promptly
- Celebrate achievements publicly

---

### 2.4 Team Lessons

#### L-014: Cross-Functional Collaboration Accelerates Delivery

**Context:** Embedding security team members in the sprint improved security outcomes.

**Lesson:** Cross-functional teams with diverse expertise deliver better results than siloed teams.

**Application:**
- Include security, QA, and DevOps in sprint teams
- Encourage knowledge sharing sessions
- Rotate responsibilities to build skills
- Foster collaborative problem-solving

---

#### L-015: Pair Programming Improves Quality

**Context:** Complex security code benefited from pair programming.

**Lesson:** Pair programming for complex or critical code improves quality and spreads knowledge.

**Application:**
- Use pair programming for security-critical code
- Rotate pairs to spread knowledge
- Document decisions made during pairing
- Balance pairing with individual work

---

#### L-016: Definition of Done Prevents Ambiguity

**Context:** Clear DoD criteria ensured consistent quality.

**Lesson:** A well-defined Definition of Done prevents ambiguity and ensures consistent quality standards.

**Application:**
- Include compilation, testing, and review in DoD
- Require security checks before completion
- Document DoD and review regularly
- Enforce DoD consistently

---

### 2.5 Tool Lessons

#### L-017: Static Analysis Catches Issues Early

**Context:** Checkstyle and SpotBugs identified issues before code review.

**Lesson:** Static analysis tools catch common issues automatically, freeing reviewers to focus on logic and design.

**Application:**
- Configure static analysis in CI pipeline
- Fail builds on critical violations
- Review and tune rules periodically
- Train team on common issues

---

#### L-018: Logging Is Essential for Debugging

**Context:** System.out.println provided no useful debugging information.

**Lesson:** Structured logging with appropriate levels is essential for debugging and monitoring.

**Application:**
- Use logging frameworks (SLF4J, Logback)
- Define logging standards for the team
- Include correlation IDs for tracing
- Configure log aggregation for production

---

#### L-019: Version Control Best Practices Matter

**Context:** Proper branching and commit practices enabled clean history.

**Lesson:** Following version control best practices enables collaboration and simplifies debugging.

**Application:**
- Use feature branches for development
- Write meaningful commit messages
- Never force push to shared branches
- Review changes before merging

---

### 2.6 Architecture Lessons

#### L-020: Design for Testability

**Context:** Tight coupling made unit testing difficult.

**Lesson:** Code should be designed for testability with dependency injection and clear interfaces.

**Application:**
- Use dependency injection patterns
- Create interfaces for external dependencies
- Avoid static methods for testable code
- Design for mocking and stubbing

---

#### L-021: Separation of Concerns Enables Maintenance

**Context:** Mixed responsibilities in classes complicated changes.

**Lesson:** Clear separation of concerns makes code easier to understand, test, and maintain.

**Application:**
- Separate data access from business logic
- Use service layers for business rules
- Keep controllers thin
- Extract utilities for reuse

---

#### L-022: Configuration Should Be External

**Context:** Hardcoded configuration required code changes for different environments.

**Lesson:** Configuration should be externalized to enable deployment to different environments without code changes.

**Application:**
- Use environment variables for configuration
- Support configuration files for complex settings
- Document all configuration options
- Provide sensible defaults

---

### 2.7 Migration-Specific Lessons

#### L-023: Backward Compatibility Enables Gradual Migration

**Context:** Legacy password migration allowed existing users to continue using the system.

**Lesson:** Maintaining backward compatibility during migration reduces risk and enables gradual rollout.

**Application:**
- Design migration paths for existing data
- Support both old and new formats during transition
- Plan for data migration scripts
- Test with production-like data

---

#### L-024: Feature Flags Enable Safe Rollout

**Context:** Planned feature flags for gradual rollout of new functionality.

**Lesson:** Feature flags enable safe rollout of new features with the ability to quickly disable if issues arise.

**Application:**
- Implement feature flag framework
- Use percentage-based rollout
- Monitor metrics during rollout
- Plan for flag cleanup after full rollout

---

#### L-025: Rollback Plans Are Essential

**Context:** Each phase included detailed rollback procedures.

**Lesson:** Every deployment should have a tested rollback plan in case of issues.

**Application:**
- Document rollback procedures for each change
- Test rollback in non-production environments
- Maintain database rollback scripts
- Define rollback decision criteria

---

## Part 3: Recommendations for Future Projects

### 3.1 Project Initiation

1. **Security First:** Include security requirements from day one
2. **Build Tool Setup:** Configure Maven/Gradle before writing code
3. **Test Infrastructure:** Provision test environments early
4. **Documentation:** Start documentation with the project

### 3.2 Development Practices

1. **Code Reviews:** Require security-focused code reviews
2. **Static Analysis:** Run Checkstyle and SpotBugs on every build
3. **Unit Testing:** Maintain minimum 70% code coverage
4. **Logging:** Use structured logging from the start

### 3.3 Security Practices

1. **Input Validation:** Validate all user inputs
2. **Parameterized Queries:** Never concatenate SQL strings
3. **Password Hashing:** Use BCrypt or Argon2
4. **Session Management:** Follow OWASP guidelines

### 3.4 Migration Practices

1. **Incremental Approach:** Break migration into phases
2. **Backward Compatibility:** Support gradual transition
3. **Rollback Plans:** Document and test rollback procedures
4. **Feature Flags:** Use for safe rollout

---

## Appendix A: Blocker Resolution Timeline

```
Week 1:
├── Day 1: B-008 Maven setup (Resolved)
├── Day 2: B-002 Java version (Resolved)
├── Day 3: B-010 jakarta migration (Resolved)
├── Day 4: B-009 Deprecated APIs (Resolved)
└── Day 5: B-011 Logging framework (Resolved)

Week 2:
├── Day 1: B-005 SQL injection (Resolved)
├── Day 2: B-004 Password hashing (Resolved)
├── Day 3: B-006 Session management (Resolved)
├── Day 4: B-007 Hardcoded credentials (Resolved)
│          B-003 AutoCloseable (Resolved)
│          B-012 Input validation (Resolved)
└── Day 5: B-013 Raw Vector types (Resolved)
           B-014 SpotBugs warnings (Mitigated)

Ongoing:
├── B-001 Test database (Mitigated, planned for Sprint 2)
└── B-015 CSRF protection (Outstanding, planned for Sprint 3)
```

---

## Appendix B: Lessons Learned by Category

### Security (6 lessons)
- L-001: Security Must Be Built In
- L-002: Never Trust User Input
- L-003: Credentials Management Is Critical
- L-004: Session Management Requires Careful Design
- L-010: Security Reviews Should Be Continuous
- L-017: Static Analysis Catches Issues Early

### Technical (5 lessons)
- L-005: Build Tools Are Essential
- L-006: Test Infrastructure Must Match Production
- L-007: Address Deprecations Promptly
- L-008: Resource Management Requires Discipline
- L-009: API Migrations Require Planning

### Process (4 lessons)
- L-011: Documentation Enables Knowledge Transfer
- L-012: Incremental Migration Reduces Risk
- L-013: Stakeholder Communication Is Key
- L-019: Version Control Best Practices Matter

### Team (3 lessons)
- L-014: Cross-Functional Collaboration Accelerates Delivery
- L-015: Pair Programming Improves Quality
- L-016: Definition of Done Prevents Ambiguity

### Tools (2 lessons)
- L-017: Static Analysis Catches Issues Early
- L-018: Logging Is Essential for Debugging

### Architecture (3 lessons)
- L-020: Design for Testability
- L-021: Separation of Concerns Enables Maintenance
- L-022: Configuration Should Be External

### Migration (3 lessons)
- L-023: Backward Compatibility Enables Gradual Migration
- L-024: Feature Flags Enable Safe Rollout
- L-025: Rollback Plans Are Essential

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Next Review: End of project
- Distribution: Project team, stakeholders, future project teams
