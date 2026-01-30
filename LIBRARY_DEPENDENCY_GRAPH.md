# Library Upgrade Dependency Graph
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive analysis of library dependencies for the Online Banking System modernization. It includes dependency visualization, upgrade paths, compatibility matrices, and risk assessments for transitioning from the current implicit dependencies to a fully managed Maven-based dependency structure.

---

## 1. Current Dependency State

### 1.1 Current Dependencies (Implicit)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CURRENT DEPENDENCY STATE                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    The current application has NO explicit dependency management.
    Dependencies are implicitly provided by the runtime environment.

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │                         IMPLICIT DEPENDENCIES                                    │
    ├─────────────────────────────────────────────────────────────────────────────────┤
    │                                                                                 │
    │    ┌───────────────┐     ┌───────────────┐     ┌───────────────┐               │
    │    │  Java Runtime │     │  Servlet API  │     │  JDBC Driver  │               │
    │    │   (System)    │     │   (Tomcat)    │     │   (Manual)    │               │
    │    │   Unknown     │     │   Unknown     │     │   Unknown     │               │
    │    └───────────────┘     └───────────────┘     └───────────────┘               │
    │                                                                                 │
    │    Issues:                                                                      │
    │    ───────                                                                      │
    │    ✗ No version tracking                                                        │
    │    ✗ No transitive dependency management                                        │
    │    ✗ No vulnerability scanning                                                  │
    │    ✗ No reproducible builds                                                     │
    │    ✗ Manual JAR management                                                      │
    │                                                                                 │
    └─────────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Inferred Dependencies from Code Analysis

| Dependency | Package/Import | Current Version | Status |
|------------|----------------|-----------------|--------|
| Java SE | java.* | 8+ | EOL (free updates) |
| Servlet API | javax.servlet.* | 3.x-4.x | Deprecated namespace |
| JSP API | javax.servlet.jsp.* | 2.x | Deprecated namespace |
| SQL Server JDBC | com.microsoft.sqlserver.jdbc.* | Unknown | Likely outdated |
| JSTL | javax.servlet.jsp.jstl.* | 1.x | Deprecated namespace |

---

## 2. Target Dependency Structure

### 2.1 Dependency Hierarchy Diagram

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TARGET DEPENDENCY HIERARCHY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    online-banking-system (ROOT)
    │
    ├─── COMPILE SCOPE ────────────────────────────────────────────────────────────────
    │    │
    │    ├── com.microsoft.sqlserver:mssql-jdbc:12.6.1.jre11
    │    │   └── (no transitive dependencies)
    │    │
    │    ├── at.favre.lib:bcrypt:0.10.2
    │    │   └── (no transitive dependencies)
    │    │
    │    ├── org.slf4j:slf4j-api:2.0.11
    │    │   └── (no transitive dependencies)
    │    │
    │    ├── ch.qos.logback:logback-classic:1.4.14
    │    │   ├── ch.qos.logback:logback-core:1.4.14
    │    │   └── org.slf4j:slf4j-api:2.0.11 (managed)
    │    │
    │    ├── jakarta.validation:jakarta.validation-api:3.0.2
    │    │   └── (no transitive dependencies)
    │    │
    │    └── org.hibernate.validator:hibernate-validator:8.0.1.Final
    │        ├── jakarta.validation:jakarta.validation-api:3.0.2 (managed)
    │        ├── org.jboss.logging:jboss-logging:3.5.0.Final
    │        └── com.fasterxml:classmate:1.5.1
    │
    ├─── PROVIDED SCOPE ───────────────────────────────────────────────────────────────
    │    │
    │    ├── jakarta.servlet:jakarta.servlet-api:6.0.0
    │    │   └── (no transitive dependencies)
    │    │
    │    └── jakarta.servlet.jsp:jakarta.servlet.jsp-api:3.1.1
    │        └── (no transitive dependencies)
    │
    ├─── RUNTIME SCOPE ────────────────────────────────────────────────────────────────
    │    │
    │    ├── jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api:3.0.0
    │    │   └── jakarta.el:jakarta.el-api:5.0.1
    │    │
    │    └── org.glassfish.web:jakarta.servlet.jsp.jstl:3.0.1
    │        └── jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api:3.0.0 (managed)
    │
    └─── TEST SCOPE ───────────────────────────────────────────────────────────────────
         │
         ├── org.junit.jupiter:junit-jupiter:5.10.1
         │   ├── org.junit.jupiter:junit-jupiter-api:5.10.1
         │   │   ├── org.opentest4j:opentest4j:1.3.0
         │   │   ├── org.junit.platform:junit-platform-commons:1.10.1
         │   │   └── org.apiguardian:apiguardian-api:1.1.2
         │   ├── org.junit.jupiter:junit-jupiter-params:5.10.1
         │   └── org.junit.jupiter:junit-jupiter-engine:5.10.1
         │       └── org.junit.platform:junit-platform-engine:1.10.1
         │
         ├── org.mockito:mockito-core:5.8.0
         │   ├── net.bytebuddy:byte-buddy:1.14.10
         │   ├── net.bytebuddy:byte-buddy-agent:1.14.10
         │   └── org.objenesis:objenesis:3.3
         │
         ├── org.mockito:mockito-junit-jupiter:5.8.0
         │   └── org.mockito:mockito-core:5.8.0 (managed)
         │
         └── com.h2database:h2:2.2.224
             └── (no transitive dependencies)
```

### 2.2 Visual Dependency Graph

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    VISUAL DEPENDENCY GRAPH                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────────────┐
                              │  online-banking-system  │
                              │        (ROOT)           │
                              └───────────┬─────────────┘
                                          │
          ┌───────────────────────────────┼───────────────────────────────┐
          │                               │                               │
          ▼                               ▼                               ▼
    ┌───────────┐                  ┌───────────┐                  ┌───────────┐
    │  Runtime  │                  │  Compile  │                  │   Test    │
    │Dependencies│                 │Dependencies│                 │Dependencies│
    └─────┬─────┘                  └─────┬─────┘                  └─────┬─────┘
          │                               │                               │
    ┌─────┴─────┐              ┌─────────┼─────────┐              ┌──────┴──────┐
    │           │              │         │         │              │             │
    ▼           ▼              ▼         ▼         ▼              ▼             ▼
┌───────┐  ┌───────┐      ┌───────┐ ┌───────┐ ┌───────┐     ┌───────┐    ┌───────┐
│Jakarta│  │Jakarta│      │ MSSQL │ │BCrypt │ │Logback│     │ JUnit │    │Mockito│
│Servlet│  │  JSP  │      │ JDBC  │ │       │ │       │     │   5   │    │       │
│  API  │  │  API  │      │       │ │       │ │       │     │       │    │       │
└───────┘  └───────┘      └───────┘ └───────┘ └───┬───┘     └───┬───┘    └───┬───┘
                                                  │             │            │
                                                  ▼             ▼            ▼
                                            ┌───────────┐  ┌───────┐   ┌───────┐
                                            │  SLF4J    │  │Platform│   │ByteBud│
                                            │   API     │  │Commons │   │  dy   │
                                            └───────────┘  └───────┘   └───────┘
```

---

## 3. Dependency Upgrade Paths

### 3.1 Core Dependencies

#### 3.1.1 Servlet API Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVLET API MIGRATION PATH                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT                    INTERMEDIATE                   TARGET
    ═══════                    ════════════                   ══════

    javax.servlet              javax.servlet                  jakarta.servlet
    (Unknown)                  4.0.1                          6.0.0
         │                          │                              │
         │                          │                              │
         ▼                          ▼                              ▼
    ┌─────────────┐           ┌─────────────┐           ┌─────────────┐
    │ Java EE 7/8 │    ──►    │ Java EE 8   │    ──►    │ Jakarta EE  │
    │ Servlet 3.x │           │ Servlet 4.0 │           │ Servlet 6.0 │
    └─────────────┘           └─────────────┘           └─────────────┘

    Migration Steps:
    ────────────────
    1. Add jakarta.servlet-api dependency
    2. Update imports: javax.servlet → jakarta.servlet
    3. Update web.xml namespace
    4. Update servlet container (Tomcat 10+)

    Code Changes Required:
    ──────────────────────
    BEFORE: import javax.servlet.http.HttpServlet;
    AFTER:  import jakarta.servlet.http.HttpServlet;

    BEFORE: import javax.servlet.http.HttpServletRequest;
    AFTER:  import jakarta.servlet.http.HttpServletRequest;
```

#### 3.1.2 JDBC Driver Upgrade

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JDBC DRIVER UPGRADE PATH                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT                    INTERMEDIATE                   TARGET
    ═══════                    ════════════                   ══════

    mssql-jdbc                 mssql-jdbc                     mssql-jdbc
    (Unknown/Old)              11.2.x                         12.6.1.jre11
         │                          │                              │
         │                          │                              │
         ▼                          ▼                              ▼
    ┌─────────────┐           ┌─────────────┐           ┌─────────────┐
    │ Java 8      │    ──►    │ Java 11     │    ──►    │ Java 21     │
    │ Compatible  │           │ Compatible  │           │ Compatible  │
    └─────────────┘           └─────────────┘           └─────────────┘

    Version Selection:
    ──────────────────
    - mssql-jdbc 12.6.1.jre11 for Java 11-21
    - mssql-jdbc 12.6.1.jre8 for Java 8 (if needed)

    New Features in 12.x:
    ─────────────────────
    - Always Encrypted with secure enclaves
    - Azure Active Directory authentication
    - Improved connection resiliency
    - Better performance with batch operations
```

#### 3.1.3 Logging Framework

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LOGGING FRAMEWORK UPGRADE PATH                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT                                        TARGET
    ═══════                                        ══════

    System.out.println()                           SLF4J + Logback
    (No logging framework)                         2.0.11 + 1.4.14
         │                                              │
         │                                              │
         ▼                                              ▼
    ┌─────────────────┐                         ┌─────────────────┐
    │ No structured   │          ──►            │ Structured      │
    │ logging         │                         │ logging with    │
    │ No log levels   │                         │ levels, MDC,    │
    │ No log files    │                         │ file rotation   │
    └─────────────────┘                         └─────────────────┘

    Dependency Chain:
    ─────────────────
    logback-classic:1.4.14
        ├── logback-core:1.4.14
        └── slf4j-api:2.0.11

    Code Changes:
    ─────────────
    BEFORE: System.out.println("User logged in: " + username);
    AFTER:  private static final Logger log = LoggerFactory.getLogger(LoginServlet.class);
            log.info("User logged in: {}", username);
```

### 3.2 Security Dependencies

#### 3.2.1 Password Hashing

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PASSWORD HASHING DEPENDENCY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT                                        TARGET
    ═══════                                        ══════

    Plaintext passwords                            BCrypt hashing
    (No hashing library)                           at.favre.lib:bcrypt:0.10.2
         │                                              │
         │                                              │
         ▼                                              ▼
    ┌─────────────────┐                         ┌─────────────────┐
    │ CRITICAL        │          ──►            │ Industry        │
    │ VULNERABILITY   │                         │ standard        │
    │                 │                         │ password        │
    │ Passwords       │                         │ hashing with    │
    │ stored in       │                         │ configurable    │
    │ plaintext       │                         │ cost factor     │
    └─────────────────┘                         └─────────────────┘

    Library Selection Rationale:
    ────────────────────────────
    - at.favre.lib:bcrypt chosen over Spring Security BCrypt
    - No Spring dependency required
    - Lightweight (no transitive dependencies)
    - Well-maintained and audited

    Code Example:
    ─────────────
    // Hash password
    String hash = BCrypt.withDefaults().hashToString(12, password.toCharArray());
    
    // Verify password
    BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), hash);
    if (result.verified) {
        // Password matches
    }
```

#### 3.2.2 Input Validation

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    VALIDATION DEPENDENCY                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT                                        TARGET
    ═══════                                        ══════

    No validation                                  Jakarta Validation + Hibernate
    (Manual checks only)                           3.0.2 + 8.0.1.Final
         │                                              │
         │                                              │
         ▼                                              ▼
    ┌─────────────────┐                         ┌─────────────────┐
    │ No input        │          ──►            │ Declarative     │
    │ validation      │                         │ validation      │
    │                 │                         │ with            │
    │ SQL injection   │                         │ annotations     │
    │ XSS vulnerable  │                         │                 │
    └─────────────────┘                         └─────────────────┘

    Dependency Chain:
    ─────────────────
    hibernate-validator:8.0.1.Final
        ├── jakarta.validation-api:3.0.2
        ├── jboss-logging:3.5.0.Final
        └── classmate:1.5.1

    Code Example:
    ─────────────
    public class User {
        @NotNull
        @Size(min = 3, max = 50)
        private String username;
        
        @NotNull
        @Email
        private String email;
        
        @NotNull
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$")
        private String password;
    }
```

### 3.3 Testing Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TESTING DEPENDENCIES                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    CURRENT                                        TARGET
    ═══════                                        ══════

    No testing framework                           JUnit 5 + Mockito + H2
    (No automated tests)                           5.10.1 + 5.8.0 + 2.2.224
         │                                              │
         │                                              │
         ▼                                              ▼
    ┌─────────────────┐                         ┌─────────────────┐
    │ No unit tests   │          ──►            │ Comprehensive   │
    │ No integration  │                         │ test suite      │
    │ tests           │                         │ with mocking    │
    │ Manual testing  │                         │ and in-memory   │
    │ only            │                         │ database        │
    └─────────────────┘                         └─────────────────┘

    JUnit 5 Dependency Chain:
    ─────────────────────────
    junit-jupiter:5.10.1
        ├── junit-jupiter-api:5.10.1
        │   ├── opentest4j:1.3.0
        │   ├── junit-platform-commons:1.10.1
        │   └── apiguardian-api:1.1.2
        ├── junit-jupiter-params:5.10.1
        └── junit-jupiter-engine:5.10.1
            └── junit-platform-engine:1.10.1

    Mockito Dependency Chain:
    ─────────────────────────
    mockito-core:5.8.0
        ├── byte-buddy:1.14.10
        ├── byte-buddy-agent:1.14.10
        └── objenesis:3.3
```

---

## 4. Compatibility Matrix

### 4.1 Java Version Compatibility

| Dependency | Java 8 | Java 11 | Java 17 | Java 21 |
|------------|--------|---------|---------|---------|
| jakarta.servlet-api:6.0.0 | NO | NO | YES | YES |
| jakarta.servlet.jsp-api:3.1.1 | NO | NO | YES | YES |
| mssql-jdbc:12.6.1.jre11 | NO | YES | YES | YES |
| bcrypt:0.10.2 | YES | YES | YES | YES |
| slf4j-api:2.0.11 | YES | YES | YES | YES |
| logback-classic:1.4.14 | NO | YES | YES | YES |
| hibernate-validator:8.0.1 | NO | NO | YES | YES |
| junit-jupiter:5.10.1 | YES | YES | YES | YES |
| mockito-core:5.8.0 | NO | YES | YES | YES |
| h2:2.2.224 | NO | YES | YES | YES |

### 4.2 Framework Compatibility

| Dependency | Servlet 4.0 | Servlet 5.0 | Servlet 6.0 |
|------------|-------------|-------------|-------------|
| jakarta.servlet-api:6.0.0 | NO | NO | YES |
| JSTL 3.0 | NO | NO | YES |
| Tomcat 9.x | YES | NO | NO |
| Tomcat 10.x | NO | YES | NO |
| Tomcat 10.1.x | NO | NO | YES |

### 4.3 Dependency Version Matrix

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY VERSION MATRIX                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────────┐
    │ Dependency                    │ Min Version │ Recommended │ Max Tested │ Notes  │
    ├───────────────────────────────┼─────────────┼─────────────┼────────────┼────────┤
    │ jakarta.servlet-api           │ 6.0.0       │ 6.0.0       │ 6.0.0      │ Latest │
    │ jakarta.servlet.jsp-api       │ 3.1.0       │ 3.1.1       │ 3.1.1      │ Latest │
    │ mssql-jdbc                    │ 12.4.0      │ 12.6.1      │ 12.6.1     │ LTS    │
    │ bcrypt                        │ 0.10.0      │ 0.10.2      │ 0.10.2     │ Latest │
    │ slf4j-api                     │ 2.0.0       │ 2.0.11      │ 2.0.11     │ Latest │
    │ logback-classic               │ 1.4.0       │ 1.4.14      │ 1.4.14     │ Latest │
    │ hibernate-validator           │ 8.0.0       │ 8.0.1       │ 8.0.1      │ Latest │
    │ junit-jupiter                 │ 5.9.0       │ 5.10.1      │ 5.10.1     │ Latest │
    │ mockito-core                  │ 5.0.0       │ 5.8.0       │ 5.8.0      │ Latest │
    │ h2                            │ 2.2.0       │ 2.2.224     │ 2.2.224    │ Latest │
    └───────────────────────────────┴─────────────┴─────────────┴────────────┴────────┘
```

---

## 5. Upgrade Order

### 5.1 Recommended Upgrade Sequence

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY UPGRADE SEQUENCE                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    PHASE 1: Foundation (Week 3-4)
    ══════════════════════════════
    
    Step 1: Add Maven build tool
            │
            ▼
    Step 2: Add SLF4J + Logback (logging)
            │
            ▼
    Step 3: Add BCrypt (password hashing)
            │
            ▼
    Step 4: Add JUnit 5 + Mockito (testing)

    PHASE 2: Database Layer (Week 5-6)
    ═══════════════════════════════════
    
    Step 5: Upgrade MSSQL JDBC driver
            │
            ▼
    Step 6: Add H2 for testing
            │
            ▼
    Step 7: Add Hibernate Validator

    PHASE 3: Web Layer (Week 7-8)
    ═════════════════════════════
    
    Step 8: Migrate to Jakarta Servlet API
            │
            ▼
    Step 9: Migrate to Jakarta JSP API
            │
            ▼
    Step 10: Add JSTL 3.0

    PHASE 4: Spring Boot (Week 9-16)
    ════════════════════════════════
    
    Step 11: Add Spring Boot starter parent
            │
            ▼
    Step 12: Add Spring Boot dependencies
            │
            ▼
    Step 13: Remove explicit Jakarta dependencies
             (managed by Spring Boot)
```

### 5.2 Dependency Addition Order

| Order | Dependency | Reason | Risk |
|-------|------------|--------|------|
| 1 | slf4j-api + logback | No code changes, adds logging | LOW |
| 2 | bcrypt | Security fix, isolated change | MEDIUM |
| 3 | junit-jupiter | Testing infrastructure | LOW |
| 4 | mockito-core | Testing infrastructure | LOW |
| 5 | h2 | Testing infrastructure | LOW |
| 6 | mssql-jdbc (upgrade) | Database compatibility | MEDIUM |
| 7 | hibernate-validator | Input validation | MEDIUM |
| 8 | jakarta.servlet-api | Namespace migration | HIGH |
| 9 | jakarta.servlet.jsp-api | Namespace migration | HIGH |
| 10 | jakarta.servlet.jsp.jstl | JSP tag library | MEDIUM |

---

## 6. Risk Assessment

### 6.1 Dependency Risk Matrix

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY RISK MATRIX                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

                            IMPACT
                LOW         MEDIUM        HIGH          CRITICAL
            ┌───────────┬───────────┬───────────┬───────────┐
    HIGH    │           │           │ Jakarta   │           │
            │           │           │ Servlet   │           │
            │           │           │ Migration │           │
            ├───────────┼───────────┼───────────┼───────────┤
    MEDIUM  │           │ MSSQL     │ Jakarta   │           │
            │           │ JDBC      │ JSP       │           │
 LIKELIHOOD │           │ Upgrade   │ Migration │           │
            ├───────────┼───────────┼───────────┼───────────┤
    LOW     │ SLF4J     │ BCrypt    │ Hibernate │           │
            │ Logback   │ Addition  │ Validator │           │
            │ JUnit 5   │           │           │           │
            └───────────┴───────────┴───────────┴───────────┘
```

### 6.2 Detailed Risk Analysis

| Dependency | Risk Level | Risk Description | Mitigation |
|------------|------------|------------------|------------|
| jakarta.servlet-api | HIGH | Namespace change requires all imports updated | Automated refactoring, thorough testing |
| jakarta.servlet.jsp-api | HIGH | JSP pages need namespace updates | Incremental migration, parallel running |
| mssql-jdbc | MEDIUM | Connection string changes, new features | Test in staging, rollback plan |
| bcrypt | MEDIUM | Password migration required | Dual-hash during transition |
| hibernate-validator | MEDIUM | New validation patterns | Gradual adoption, training |
| slf4j + logback | LOW | Additive change, no breaking changes | Standard configuration |
| junit-jupiter | LOW | Test infrastructure only | No production impact |
| mockito-core | LOW | Test infrastructure only | No production impact |
| h2 | LOW | Test infrastructure only | No production impact |

---

## 7. Transitive Dependency Analysis

### 7.1 Transitive Dependencies Summary

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TRANSITIVE DEPENDENCIES SUMMARY                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Direct Dependencies: 12
    Transitive Dependencies: 18
    Total Dependencies: 30

    Breakdown by Scope:
    ───────────────────
    Compile:    8 direct + 5 transitive = 13
    Provided:   2 direct + 0 transitive = 2
    Runtime:    2 direct + 1 transitive = 3
    Test:       4 direct + 12 transitive = 16
```

### 7.2 Potential Conflicts

| Conflict | Dependencies | Resolution |
|----------|--------------|------------|
| SLF4J version | logback-classic, other libs | Use dependencyManagement |
| Jakarta EL | JSTL, JSP | Use Jakarta EE BOM |
| Byte Buddy | Mockito, Hibernate | Use latest compatible |

### 7.3 Conflict Resolution Strategy

```xml
<!-- In pom.xml dependencyManagement section -->
<dependencyManagement>
    <dependencies>
        <!-- Jakarta EE BOM for consistent versions -->
        <dependency>
            <groupId>jakarta.platform</groupId>
            <artifactId>jakarta.jakartaee-bom</artifactId>
            <version>10.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        
        <!-- JUnit BOM for consistent versions -->
        <dependency>
            <groupId>org.junit</groupId>
            <artifactId>junit-bom</artifactId>
            <version>5.10.1</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        
        <!-- Explicit SLF4J version to avoid conflicts -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>2.0.11</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

---

## 8. Security Vulnerability Analysis

### 8.1 Known Vulnerabilities in Current State

| Component | CVE | Severity | Status |
|-----------|-----|----------|--------|
| Unknown JDBC | Multiple | CRITICAL | Unpatched |
| javax.servlet | CVE-2023-* | HIGH | Deprecated |
| No password hashing | CWE-256 | CRITICAL | Vulnerable |

### 8.2 Security Improvements with Target Dependencies

| Dependency | Security Benefit |
|------------|------------------|
| mssql-jdbc:12.6.1 | Latest security patches, encrypted connections |
| bcrypt:0.10.2 | Industry-standard password hashing |
| hibernate-validator:8.0.1 | Input validation, XSS prevention |
| jakarta.servlet-api:6.0.0 | Latest security features |

### 8.3 Dependency Scanning Configuration

```xml
<!-- OWASP Dependency Check Plugin -->
<plugin>
    <groupId>org.owasp</groupId>
    <artifactId>dependency-check-maven</artifactId>
    <version>9.0.7</version>
    <configuration>
        <failBuildOnCVSS>7</failBuildOnCVSS>
        <suppressionFiles>
            <suppressionFile>dependency-check-suppressions.xml</suppressionFile>
        </suppressionFiles>
    </configuration>
</plugin>
```

---

## 9. Migration Checklist

### 9.1 Pre-Migration Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PRE-MIGRATION CHECKLIST                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

[ ] Maven installed and configured
[ ] JDK 21 installed
[ ] IDE configured with Maven support
[ ] Backup of current codebase
[ ] Test environment prepared
[ ] Rollback plan documented
```

### 9.2 Migration Execution Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION EXECUTION CHECKLIST                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

Phase 1 - Foundation:
[ ] Create pom.xml with basic structure
[ ] Add SLF4J and Logback dependencies
[ ] Replace System.out with Logger
[ ] Add BCrypt dependency
[ ] Implement password hashing
[ ] Add JUnit 5 and Mockito
[ ] Create initial test suite
[ ] Verify build succeeds

Phase 2 - Database:
[ ] Add MSSQL JDBC 12.6.1
[ ] Update connection string
[ ] Add H2 for testing
[ ] Create integration tests
[ ] Add Hibernate Validator
[ ] Implement input validation
[ ] Verify database operations

Phase 3 - Web Layer:
[ ] Add Jakarta Servlet API
[ ] Update servlet imports
[ ] Add Jakarta JSP API
[ ] Update JSP imports
[ ] Add JSTL 3.0
[ ] Update JSTL tags
[ ] Update web.xml
[ ] Deploy to Tomcat 10.1
[ ] Verify all pages work
```

---

## 10. Appendix

### 10.1 Full Dependency Tree (Target State)

```
online-banking-system:war:1.0.0-SNAPSHOT
+- jakarta.servlet:jakarta.servlet-api:jar:6.0.0:provided
+- jakarta.servlet.jsp:jakarta.servlet.jsp-api:jar:3.1.1:provided
+- jakarta.servlet.jsp.jstl:jakarta.servlet.jsp.jstl-api:jar:3.0.0:compile
|  \- jakarta.el:jakarta.el-api:jar:5.0.1:compile
+- org.glassfish.web:jakarta.servlet.jsp.jstl:jar:3.0.1:runtime
+- com.microsoft.sqlserver:mssql-jdbc:jar:12.6.1.jre11:compile
+- at.favre.lib:bcrypt:jar:0.10.2:compile
+- org.slf4j:slf4j-api:jar:2.0.11:compile
+- ch.qos.logback:logback-classic:jar:1.4.14:compile
|  \- ch.qos.logback:logback-core:jar:1.4.14:compile
+- jakarta.validation:jakarta.validation-api:jar:3.0.2:compile
+- org.hibernate.validator:hibernate-validator:jar:8.0.1.Final:compile
|  +- org.jboss.logging:jboss-logging:jar:3.5.0.Final:compile
|  \- com.fasterxml:classmate:jar:1.5.1:compile
+- org.junit.jupiter:junit-jupiter:jar:5.10.1:test
|  +- org.junit.jupiter:junit-jupiter-api:jar:5.10.1:test
|  |  +- org.opentest4j:opentest4j:jar:1.3.0:test
|  |  +- org.junit.platform:junit-platform-commons:jar:1.10.1:test
|  |  \- org.apiguardian:apiguardian-api:jar:1.1.2:test
|  +- org.junit.jupiter:junit-jupiter-params:jar:5.10.1:test
|  \- org.junit.jupiter:junit-jupiter-engine:jar:5.10.1:test
|     \- org.junit.platform:junit-platform-engine:jar:1.10.1:test
+- org.mockito:mockito-core:jar:5.8.0:test
|  +- net.bytebuddy:byte-buddy:jar:1.14.10:test
|  +- net.bytebuddy:byte-buddy-agent:jar:1.14.10:test
|  \- org.objenesis:objenesis:jar:3.3:test
+- org.mockito:mockito-junit-jupiter:jar:5.8.0:test
\- com.h2database:h2:jar:2.2.224:test
```

### 10.2 Related Documents

| Document | Purpose |
|----------|---------|
| BUILD_TOOL_UPGRADE.md | Maven configuration details |
| JAVA_UPGRADE_PATH.md | Java version upgrade |
| SPRING_BOOT_MIGRATION.md | Spring Boot migration |
| CVE_REPORT.md | Security vulnerabilities |

### 10.3 References

- [Maven Dependency Mechanism](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html)
- [Jakarta EE 10 Specifications](https://jakarta.ee/specifications/)
- [OWASP Dependency Check](https://owasp.org/www-project-dependency-check/)

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before Wave 2  
**Status:** Approved
