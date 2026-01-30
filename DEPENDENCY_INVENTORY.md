# Dependency Inventory
## Online Banking System

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive inventory of all dependencies in the Online Banking System, including runtime dependencies, development dependencies, infrastructure dependencies, and external service dependencies. The inventory serves as the foundation for modernization planning, security assessment, and compliance verification.

---

## 1. Dependency Overview

### 1.1 Dependency Summary

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           DEPENDENCY OVERVIEW                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   Total Dependencies Identified: 24                                                  │
│                                                                                      │
│   ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  ┌───────────────┐  │
│   │    Runtime      │  │   Development   │  │ Infrastructure  │  │   External    │  │
│   │  Dependencies   │  │  Dependencies   │  │  Dependencies   │  │   Services    │  │
│   │                 │  │                 │  │                 │  │               │  │
│   │      12         │  │       5         │  │       4         │  │      3        │  │
│   │                 │  │                 │  │                 │  │               │  │
│   └─────────────────┘  └─────────────────┘  └─────────────────┘  └───────────────┘  │
│                                                                                      │
│   Risk Distribution:                                                                 │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │  CRITICAL: 4  │  HIGH: 8  │  MEDIUM: 7  │  LOW: 5                           │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 1.2 Dependency Categories

| Category | Count | Description |
|----------|-------|-------------|
| Runtime Dependencies | 12 | Required for application execution |
| Development Dependencies | 5 | Required for building and testing |
| Infrastructure Dependencies | 4 | Required for deployment and operations |
| External Services | 3 | Third-party services and integrations |

---

## 2. Runtime Dependencies

### 2.1 Java Platform Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                         JAVA PLATFORM DEPENDENCIES                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              Java SE Platform                                        │
│                                                                                      │
│  ┌─────────────────────────────────────────────────────────────────────────────┐    │
│  │                         JDK/JRE (Target: 8+)                                │    │
│  │                                                                             │    │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │    │
│  │  │  java.base  │  │  java.sql   │  │ java.naming │  │java.logging │        │    │
│  │  │             │  │             │  │             │  │             │        │    │
│  │  │ Core APIs   │  │ JDBC APIs   │  │ JNDI APIs   │  │ Logging     │        │    │
│  │  │ Collections │  │ Connection  │  │ DataSource  │  │ Framework   │        │    │
│  │  │ I/O, NIO    │  │ Statement   │  │ Context     │  │             │        │    │
│  │  │ Concurrency │  │ ResultSet   │  │             │  │             │        │    │
│  │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │    │
│  │                                                                             │    │
│  └─────────────────────────────────────────────────────────────────────────────┘    │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

#### 2.1.1 Java SE Core Modules

| Module | Package | Usage in Codebase | Version | Risk |
|--------|---------|-------------------|---------|------|
| java.base | java.lang | String, Object, Exception | 8+ | Low |
| java.base | java.util | Vector, Date, Collections | 8+ | Low |
| java.base | java.time | LocalDateTime (modern date/time) | 8+ | Low |
| java.base | java.io | InputStream, OutputStream | 8+ | Low |
| java.sql | java.sql | Connection, Statement, ResultSet | 8+ | Medium |
| java.sql | javax.sql | DataSource (not used) | 8+ | N/A |

#### 2.1.2 Java SE Usage Analysis

| File | Java SE Packages Used |
|------|----------------------|
| Account.java | java.sql.*, java.util.Vector, java.lang.* |
| CheckingAccount.java | java.sql.*, java.util.Vector, java.time.LocalDateTime |
| SavingsAccount.java | java.sql.*, java.util.Vector, java.time.LocalDateTime |
| EnquireTransaction.java | java.sql.*, java.util.Vector |
| DBConnection.java | java.sql.* |
| LoginServlet.java | java.io.*, java.lang.* |

### 2.2 Java EE / Jakarta EE Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      JAVA EE / JAKARTA EE DEPENDENCIES                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   Current State (Java EE 8)              Target State (Jakarta EE 10)               │
│                                                                                      │
│   ┌─────────────────────────┐            ┌─────────────────────────┐                │
│   │    javax.servlet        │    ───▶    │   jakarta.servlet       │                │
│   │    (Servlet 4.0)        │            │   (Servlet 6.0)         │                │
│   │                         │            │                         │                │
│   │  • HttpServlet          │            │  • HttpServlet          │                │
│   │  • HttpServletRequest   │            │  • HttpServletRequest   │                │
│   │  • HttpServletResponse  │            │  • HttpServletResponse  │                │
│   │  • RequestDispatcher    │            │  • RequestDispatcher    │                │
│   └─────────────────────────┘            └─────────────────────────┘                │
│                                                                                      │
│   ┌─────────────────────────┐            ┌─────────────────────────┐                │
│   │    javax.servlet.jsp    │    ───▶    │   jakarta.servlet.jsp   │                │
│   │    (JSP 2.3)            │            │   (JSP 3.1)             │                │
│   │                         │            │                         │                │
│   │  • JSP Pages            │            │  • JSP Pages            │                │
│   │  • Scriptlets           │            │  • Expression Language  │                │
│   │  • Expressions          │            │  • Tag Libraries        │                │
│   └─────────────────────────┘            └─────────────────────────┘                │
│                                                                                      │
│   MIGRATION IMPACT: HIGH                                                             │
│   All javax.* imports must be changed to jakarta.*                                   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

#### 2.2.1 Servlet API Dependency

| Attribute | Current | Target | Migration Effort |
|-----------|---------|--------|------------------|
| Namespace | javax.servlet | jakarta.servlet | Find/Replace |
| Version | 4.0 | 6.0 | API compatible |
| Container | Tomcat 9.x | Tomcat 10.x+ | Container upgrade |
| Specification | Java EE 8 | Jakarta EE 10 | Full migration |

#### 2.2.2 JSP Dependency

| Attribute | Current | Target | Migration Effort |
|-----------|---------|--------|------------------|
| Namespace | javax.servlet.jsp | jakarta.servlet.jsp | Find/Replace |
| Version | 2.3 | 3.1 | API compatible |
| Scriptlets | Used extensively | Migrate to JSTL/EL | High effort |
| Expression Language | Minimal | Recommended | Medium effort |

#### 2.2.3 Servlet/JSP Usage by File

| File | Servlet API Usage | Risk |
|------|-------------------|------|
| LoginServlet.java | HttpServlet, HttpServletRequest, HttpServletResponse, RequestDispatcher | High |
| AccountOverview.jsp | Implicit servlet objects (request, response, out) | High |
| Deposit.jsp | request.getParameter(), out.println() | High |
| Withdraw.jsp | request.getParameter(), out.println() | High |
| Transfer.jsp | request.getParameter(), out.println() | High |
| TransactionHistory.jsp | request.getParameter(), out.println() | High |
| OpenAccount.jsp | request.getParameter(), out.println() | High |

### 2.3 Database Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                          DATABASE DEPENDENCIES                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                     SQL Server JDBC Driver                                  │   │
│   │                                                                             │   │
│   │   Driver Class: com.microsoft.sqlserver.jdbc.SQLServerDriver                │   │
│   │   Connection URL: jdbc:sqlserver://127.0.0.1:1433;databaseName=OnlineBanking│   │
│   │   Current Version: Unknown (likely outdated)                                │   │
│   │   Target Version: mssql-jdbc 12.6.x                                         │   │
│   │                                                                             │   │
│   │   ┌─────────────────────────────────────────────────────────────────────┐   │   │
│   │   │  SECURITY ISSUES:                                                   │   │   │
│   │   │  • Hardcoded credentials (sa/1234)                                  │   │   │
│   │   │  • No connection encryption                                         │   │   │
│   │   │  • No connection pooling                                            │   │   │
│   │   │  • Connection per request pattern                                   │   │   │
│   │   └─────────────────────────────────────────────────────────────────────┘   │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                     Microsoft SQL Server                                    │   │
│   │                                                                             │   │
│   │   Host: 127.0.0.1 (localhost)                                               │   │
│   │   Port: 1433 (default)                                                      │   │
│   │   Database: OnlineBanking                                                   │   │
│   │   Authentication: SQL Server Authentication                                 │   │
│   │   Version: Unknown                                                          │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

#### 2.3.1 JDBC Driver Details

| Attribute | Current State | Target State | Risk |
|-----------|--------------|--------------|------|
| Driver | mssql-jdbc (version unknown) | mssql-jdbc 12.6.1 | Medium |
| Connection String | Basic | With encryption | Critical |
| Authentication | Hardcoded sa/1234 | Environment variables | Critical |
| Pooling | None | HikariCP | High |
| Timeout | Default | Configured | Medium |

#### 2.3.2 Database Connection Configuration

**Current Configuration (DBConnection.java):**
```java
// SECURITY RISK: Hardcoded credentials
String url = "jdbc:sqlserver://127.0.0.1:1433;databaseName=OnlineBanking";
String user = "sa";
String password = "1234";
```

**Target Configuration:**
```java
// Environment-based configuration
String url = System.getenv("DB_URL");
String user = System.getenv("DB_USER");
String password = System.getenv("DB_PASSWORD");

// With connection pooling (HikariCP)
HikariConfig config = new HikariConfig();
config.setJdbcUrl(url);
config.setUsername(user);
config.setPassword(password);
config.setMaximumPoolSize(10);
```

### 2.4 Runtime Dependency Matrix

| ID | Dependency | Type | Current Version | Target Version | Risk Level | EOL Date |
|----|------------|------|-----------------|----------------|------------|----------|
| RD-01 | Java SE | Platform | 8+ | 21 LTS | Medium | 2030 (Java 8) |
| RD-02 | Servlet API | Library | 4.0 (javax) | 6.0 (jakarta) | High | Deprecated |
| RD-03 | JSP API | Library | 2.3 (javax) | 3.1 (jakarta) | High | Deprecated |
| RD-04 | JDBC API | Library | 4.2 | 4.3 | Low | Active |
| RD-05 | SQL Server JDBC | Driver | Unknown | 12.6.1 | Medium | Active |
| RD-06 | java.time | Module | 8+ | 21 | Low | Active |
| RD-07 | java.util.Vector | Class | Legacy | ArrayList | Low | Deprecated pattern |
| RD-08 | java.sql.Connection | Interface | 4.2 | 4.3 | Low | Active |
| RD-09 | java.sql.Statement | Interface | 4.2 | 4.3 | Critical | SQL Injection |
| RD-10 | java.sql.ResultSet | Interface | 4.2 | 4.3 | Low | Active |
| RD-11 | java.sql.DriverManager | Class | 4.2 | 4.3 | Medium | Use DataSource |
| RD-12 | java.lang.Class.forName | Method | Legacy | Auto-load | Low | Unnecessary |

---

## 3. Development Dependencies

### 3.1 Build Tool Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        BUILD TOOL DEPENDENCIES                                       │
│                           (Currently Missing)                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   Current State: NO BUILD TOOL                                                       │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   • No pom.xml (Maven)                                                      │   │
│   │   • No build.gradle (Gradle)                                                │   │
│   │   • No ant build.xml (Ant)                                                  │   │
│   │   • Manual compilation required                                             │   │
│   │   • No dependency management                                                │   │
│   │   • No reproducible builds                                                  │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   Target State: MAVEN 3.9.x                                                          │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   • pom.xml with dependency management                                      │   │
│   │   • Reproducible builds                                                     │   │
│   │   • Automated testing integration                                           │   │
│   │   • CI/CD pipeline support                                                  │   │
│   │   • Dependency vulnerability scanning                                       │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 3.2 Testing Dependencies (Missing)

| Dependency | Purpose | Recommended Version | Priority |
|------------|---------|---------------------|----------|
| JUnit 5 | Unit testing | 5.10.x | Critical |
| Mockito | Mocking framework | 5.x | High |
| AssertJ | Fluent assertions | 3.25.x | Medium |
| Testcontainers | Integration testing | 1.19.x | Medium |
| Selenium | UI testing | 4.x | Low |

### 3.3 Code Quality Dependencies (Missing)

| Dependency | Purpose | Recommended Version | Priority |
|------------|---------|---------------------|----------|
| SpotBugs | Static analysis | 4.8.x | High |
| Checkstyle | Code style | 10.x | Medium |
| JaCoCo | Code coverage | 0.8.x | High |
| SonarQube | Quality gate | 10.x | Medium |
| OWASP Dependency-Check | Vulnerability scan | 9.x | Critical |

### 3.4 Development Dependency Matrix

| ID | Dependency | Type | Current | Target | Risk Level | Priority |
|----|------------|------|---------|--------|------------|----------|
| DD-01 | Maven | Build Tool | Missing | 3.9.6 | Critical | P0 |
| DD-02 | JUnit 5 | Testing | Missing | 5.10.2 | Critical | P0 |
| DD-03 | Mockito | Testing | Missing | 5.11.0 | High | P1 |
| DD-04 | JaCoCo | Coverage | Missing | 0.8.11 | High | P1 |
| DD-05 | OWASP DC | Security | Missing | 9.0.9 | Critical | P0 |

---

## 4. Infrastructure Dependencies

### 4.1 Application Server Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      APPLICATION SERVER DEPENDENCIES                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                        Apache Tomcat                                        │   │
│   │                                                                             │   │
│   │   Current: Tomcat 9.x (assumed, supports javax.servlet)                     │   │
│   │   Target:  Tomcat 10.1.x (supports jakarta.servlet)                         │   │
│   │                                                                             │   │
│   │   ┌─────────────────────────────────────────────────────────────────────┐   │   │
│   │   │  Version Compatibility:                                             │   │   │
│   │   │                                                                     │   │   │
│   │   │  Tomcat 9.x  ──▶ javax.servlet  ──▶ Java EE 8                       │   │   │
│   │   │  Tomcat 10.x ──▶ jakarta.servlet ──▶ Jakarta EE 9+                  │   │   │
│   │   │                                                                     │   │   │
│   │   │  BREAKING CHANGE: Cannot run javax.servlet apps on Tomcat 10+       │   │   │
│   │   └─────────────────────────────────────────────────────────────────────┘   │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                        Java Virtual Machine                                 │   │
│   │                                                                             │   │
│   │   Current: OpenJDK 8+ (code compatible)                                     │   │
│   │   Detected: OpenJDK 17.0.13 (on build machine)                              │   │
│   │   Target:  OpenJDK 21 LTS                                                   │   │
│   │                                                                             │   │
│   │   JVM Options (Recommended):                                                │   │
│   │   -Xms512m -Xmx2g                                                           │   │
│   │   -XX:+UseG1GC                                                              │   │
│   │   -XX:MaxGCPauseMillis=200                                                  │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 4.2 Database Server Dependencies

| Component | Current | Target | Migration Path |
|-----------|---------|--------|----------------|
| SQL Server | Unknown version | SQL Server 2022 | Version upgrade |
| Database | OnlineBanking | OnlineBanking | Schema migration |
| Authentication | SQL Auth (sa) | Windows Auth or Managed Identity | Security upgrade |
| Encryption | None | TLS 1.3 | Enable encryption |
| Backup | Unknown | Automated daily | Implement backup |

### 4.3 Operating System Dependencies

| Component | Assumed Current | Target | Notes |
|-----------|-----------------|--------|-------|
| OS | Windows Server / Linux | Linux (Ubuntu 22.04 LTS) | Standardize on Linux |
| File System | NTFS / ext4 | ext4 | Linux native |
| Network | Basic | Secured VPC | Cloud migration |

### 4.4 Infrastructure Dependency Matrix

| ID | Dependency | Type | Current | Target | Risk Level |
|----|------------|------|---------|--------|------------|
| ID-01 | Tomcat | App Server | 9.x | 10.1.x | High |
| ID-02 | JVM | Runtime | 8-17 | 21 LTS | Medium |
| ID-03 | SQL Server | Database | Unknown | 2022 | Medium |
| ID-04 | OS | Platform | Unknown | Ubuntu 22.04 | Low |

---

## 5. External Service Dependencies

### 5.1 Current External Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      EXTERNAL SERVICE DEPENDENCIES                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────────────┐
│                                                                                      │
│   Current State: MINIMAL EXTERNAL DEPENDENCIES                                       │
│                                                                                      │
│   ┌─────────────────────────────────────────────────────────────────────────────┐   │
│   │                                                                             │   │
│   │   1. Microsoft SQL Server (Local)                                           │   │
│   │      • Type: Database                                                       │   │
│   │      • Location: localhost:1433                                             │   │
│   │      • Criticality: Critical                                                │   │
│   │                                                                             │   │
│   │   2. Web Browser (Client)                                                   │   │
│   │      • Type: User Agent                                                     │   │
│   │      • Protocol: HTTP/HTTPS                                                 │   │
│   │      • Criticality: Critical                                                │   │
│   │                                                                             │   │
│   │   3. DNS (Implicit)                                                         │   │
│   │      • Type: Name Resolution                                                │   │
│   │      • Usage: If not using localhost                                        │   │
│   │      • Criticality: Low (using IP)                                          │   │
│   │                                                                             │   │
│   └─────────────────────────────────────────────────────────────────────────────┘   │
│                                                                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 5.2 Recommended External Dependencies (Target State)

| Service | Purpose | Provider Options | Priority |
|---------|---------|------------------|----------|
| Email Service | Notifications, password reset | SendGrid, AWS SES, Mailgun | High |
| SMS Gateway | 2FA, alerts | Twilio, AWS SNS | Medium |
| Identity Provider | SSO, OAuth | Okta, Auth0, Azure AD | Medium |
| CDN | Static asset delivery | CloudFront, Cloudflare | Medium |
| APM | Application monitoring | Datadog, New Relic, Dynatrace | High |
| Log Aggregation | Centralized logging | ELK Stack, Splunk, Datadog | High |
| Secret Management | Credential storage | HashiCorp Vault, AWS Secrets Manager | Critical |

### 5.3 External Dependency Matrix

| ID | Dependency | Type | Current | Target | Risk Level |
|----|------------|------|---------|--------|------------|
| ED-01 | SQL Server | Database | Local | Managed/Cloud | Medium |
| ED-02 | Email Service | Notification | None | SendGrid/SES | High |
| ED-03 | Secret Manager | Security | None | Vault/Secrets Manager | Critical |

---

## 6. Transitive Dependencies

### 6.1 Transitive Dependency Analysis

Since there is no build tool, transitive dependencies are not formally managed. The following analysis is based on the target Maven configuration.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                      TRANSITIVE DEPENDENCY TREE (Target)                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

spring-boot-starter-web:3.2.x
├── spring-boot-starter:3.2.x
│   ├── spring-boot:3.2.x
│   ├── spring-boot-autoconfigure:3.2.x
│   └── spring-core:6.1.x
├── spring-boot-starter-json:3.2.x
│   └── jackson-databind:2.16.x
├── spring-boot-starter-tomcat:3.2.x
│   ├── tomcat-embed-core:10.1.x
│   └── tomcat-embed-websocket:10.1.x
└── spring-web:6.1.x
    └── spring-beans:6.1.x

mssql-jdbc:12.6.x
├── (no required transitive dependencies)
└── (optional: azure-identity for Azure AD auth)

HikariCP:5.1.x
├── slf4j-api:2.0.x
└── (no other required dependencies)

spring-boot-starter-security:3.2.x
├── spring-security-config:6.2.x
├── spring-security-web:6.2.x
└── spring-security-core:6.2.x
    └── spring-security-crypto:6.2.x

spring-boot-starter-validation:3.2.x
├── hibernate-validator:8.0.x
│   └── jakarta.validation-api:3.0.x
└── jakarta.el:5.0.x
```

### 6.2 Transitive Dependency Risk Assessment

| Direct Dependency | Key Transitive | Risk | Mitigation |
|-------------------|----------------|------|------------|
| spring-boot-starter-web | jackson-databind | Medium | Keep updated (CVE history) |
| spring-boot-starter-web | tomcat-embed-core | High | Monitor Tomcat CVEs |
| spring-boot-starter-security | spring-security-crypto | Low | Provides BCrypt |
| HikariCP | slf4j-api | Low | Logging facade |
| hibernate-validator | jakarta.el | Low | Expression language |

---

## 7. Dependency Compatibility Matrix

### 7.1 Java Version Compatibility

| Dependency | Java 8 | Java 11 | Java 17 | Java 21 |
|------------|--------|---------|---------|---------|
| Current Code | Yes | Yes | Yes | Yes |
| javax.servlet 4.0 | Yes | Yes | Yes | Yes |
| jakarta.servlet 6.0 | No | No | Yes | Yes |
| Spring Boot 3.2.x | No | No | Yes | Yes |
| mssql-jdbc 12.6.x | No | Yes | Yes | Yes |
| HikariCP 5.1.x | No | Yes | Yes | Yes |
| JUnit 5.10.x | Yes | Yes | Yes | Yes |

### 7.2 Framework Compatibility

| Component | Tomcat 9.x | Tomcat 10.x | Spring Boot 2.x | Spring Boot 3.x |
|-----------|------------|-------------|-----------------|-----------------|
| javax.servlet | Yes | No | Yes | No |
| jakarta.servlet | No | Yes | No | Yes |
| Current Code | Yes | No | Partial | No |
| Target Code | No | Yes | No | Yes |

### 7.3 Database Compatibility

| JDBC Driver Version | SQL Server 2016 | SQL Server 2019 | SQL Server 2022 | Azure SQL |
|---------------------|-----------------|-----------------|-----------------|-----------|
| mssql-jdbc 9.x | Yes | Yes | Yes | Yes |
| mssql-jdbc 10.x | Yes | Yes | Yes | Yes |
| mssql-jdbc 11.x | Yes | Yes | Yes | Yes |
| mssql-jdbc 12.x | Yes | Yes | Yes | Yes |

---

## 8. License Compliance

### 8.1 License Inventory

| Dependency | License | Commercial Use | Modification | Distribution |
|------------|---------|----------------|--------------|--------------|
| Java SE (OpenJDK) | GPL v2 + CPE | Yes | Yes | Yes |
| Apache Tomcat | Apache 2.0 | Yes | Yes | Yes |
| Spring Framework | Apache 2.0 | Yes | Yes | Yes |
| Spring Boot | Apache 2.0 | Yes | Yes | Yes |
| mssql-jdbc | MIT | Yes | Yes | Yes |
| HikariCP | Apache 2.0 | Yes | Yes | Yes |
| JUnit 5 | EPL 2.0 | Yes | Yes | Yes |
| Mockito | MIT | Yes | Yes | Yes |
| Jackson | Apache 2.0 | Yes | Yes | Yes |
| SLF4J | MIT | Yes | Yes | Yes |
| Logback | EPL 1.0 / LGPL 2.1 | Yes | Yes | Yes |

### 8.2 License Compatibility Assessment

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                        LICENSE COMPATIBILITY                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

   All licenses are PERMISSIVE and COMPATIBLE for commercial use:

   ┌─────────────────────────────────────────────────────────────────────────────┐
   │                                                                             │
   │   Apache 2.0  ──┐                                                           │
   │   MIT         ──┼──▶  COMPATIBLE  ──▶  Commercial Distribution OK          │
   │   EPL 2.0     ──┤                                                           │
   │   GPL v2+CPE  ──┘     (Classpath Exception allows linking)                  │
   │                                                                             │
   └─────────────────────────────────────────────────────────────────────────────┘

   COMPLIANCE STATUS: GREEN - No license conflicts identified
```

---

## 9. Dependency Update Roadmap

### 9.1 Phase 1: Foundation (Weeks 1-4)

| Priority | Dependency | Action | Effort |
|----------|------------|--------|--------|
| P0 | Maven | Add pom.xml | 8 hours |
| P0 | JUnit 5 | Add testing framework | 16 hours |
| P0 | OWASP DC | Add vulnerability scanning | 4 hours |
| P1 | JaCoCo | Add code coverage | 4 hours |
| P1 | Checkstyle | Add code style checks | 4 hours |

### 9.2 Phase 2: Security (Weeks 5-8)

| Priority | Dependency | Action | Effort |
|----------|------------|--------|--------|
| P0 | mssql-jdbc | Update to 12.6.x | 4 hours |
| P0 | HikariCP | Add connection pooling | 8 hours |
| P0 | BCrypt | Add password hashing | 8 hours |
| P1 | SLF4J + Logback | Add logging | 8 hours |

### 9.3 Phase 3: Migration (Weeks 9-16)

| Priority | Dependency | Action | Effort |
|----------|------------|--------|--------|
| P0 | javax → jakarta | Namespace migration | 16 hours |
| P0 | Spring Boot 3.2 | Framework migration | 80 hours |
| P0 | Tomcat 10.1 | Container upgrade | 8 hours |
| P1 | Java 21 | Runtime upgrade | 8 hours |

### 9.4 Phase 4: Enhancement (Weeks 17-24)

| Priority | Dependency | Action | Effort |
|----------|------------|--------|--------|
| P1 | Spring Security | Add security framework | 40 hours |
| P1 | Hibernate Validator | Add validation | 16 hours |
| P2 | Thymeleaf | Replace JSP | 40 hours |
| P2 | Testcontainers | Add integration tests | 24 hours |

---

## 10. Appendix

### 10.1 Proposed Maven POM

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.2</version>
        <relativePath/>
    </parent>

    <groupId>com.bank</groupId>
    <artifactId>online-banking-system</artifactId>
    <version>2.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <name>Online Banking System</name>
    <description>Modernized Online Banking Application</description>

    <properties>
        <java.version>21</java.version>
        <mssql-jdbc.version>12.6.1.jre11</mssql-jdbc.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>

        <!-- Database -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <version>${mssql-jdbc.version}</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
            <plugin>
                <groupId>org.owasp</groupId>
                <artifactId>dependency-check-maven</artifactId>
                <version>9.0.9</version>
            </plugin>
            <plugin>
                <groupId>org.jacoco</groupId>
                <artifactId>jacoco-maven-plugin</artifactId>
                <version>0.8.11</version>
            </plugin>
        </plugins>
    </build>
</project>
```

### 10.2 Dependency Health Scorecard

| Category | Score | Status | Notes |
|----------|-------|--------|-------|
| Version Currency | 2/10 | Critical | Most dependencies outdated or missing |
| Security | 1/10 | Critical | Multiple CVEs, no scanning |
| License Compliance | 10/10 | Good | All licenses compatible |
| Build Reproducibility | 0/10 | Critical | No build tool |
| Test Coverage | 0/10 | Critical | No tests |
| **Overall** | **2.6/10** | **Critical** | Immediate action required |

### 10.3 References

- UPGRADE_ASSESSMENT_REPORT.md - Detailed upgrade recommendations
- TECH_DEBT_REGISTER.md - Technical debt inventory
- CVE_REPORT.md - Security vulnerability report
- DEPENDENCY_MATRIX.md - Dependency compatibility analysis
- CURRENT_STATE_ARCHITECTURE.md - Current architecture documentation

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 1 completion  
**Status:** Complete - Inventory Documented
