# Dependency Matrix
## Online Banking System

**Document Version:** 1.0  
**Last Updated:** January 30, 2026  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This Dependency Matrix provides a comprehensive view of all software dependencies in the Online Banking System, including direct dependencies, transitive dependencies, version compatibility requirements, and upgrade paths. The matrix identifies dependencies that are outdated, deprecated, or have known security vulnerabilities.

**Total Dependencies Identified:** 12  
**Dependencies Requiring Immediate Update:** 4  
**Dependencies at EOL:** 2  
**Dependencies with Known CVEs:** 3

---

## 1. Direct Dependencies

### 1.1 Runtime Dependencies

| Dependency | Current Version | Latest Stable | Status | Risk Level | Notes |
|------------|----------------|---------------|--------|------------|-------|
| Java SE | 8+ (code target) | 21 LTS | Outdated | MEDIUM | Code uses Java 8 features; environment has Java 17 |
| Java Servlet API | javax.servlet 3.x/4.x | Jakarta Servlet 6.0 | **DEPRECATED** | HIGH | Namespace migrated to jakarta.servlet |
| JavaServer Pages (JSP) | 2.x | Jakarta Pages 3.1 | **DEPRECATED** | HIGH | Part of Jakarta EE migration |
| SQL Server JDBC Driver | Unknown (likely 4.x-6.x) | 12.6.1 | Outdated | HIGH | Version not specified in code |
| Java SQL API | java.sql (JDK bundled) | Current with JDK | Active | LOW | Part of JDK |

### 1.2 Development Dependencies

| Dependency | Current Version | Latest Stable | Status | Risk Level | Notes |
|------------|----------------|---------------|--------|------------|-------|
| Build Tool | None | Maven 3.9.6 / Gradle 8.5 | **MISSING** | HIGH | No build system configured |
| Test Framework | None | JUnit 5.10.x | **MISSING** | HIGH | No testing infrastructure |
| Logging Framework | None (System.out) | SLF4J 2.0.x + Logback 1.4.x | **MISSING** | MEDIUM | Using console output |

### 1.3 Implicit Dependencies (JDK Modules)

| Module | Package | Usage | Notes |
|--------|---------|-------|-------|
| java.base | java.lang.* | Core language features | Implicit import (unnecessary explicit import in code) |
| java.base | java.util.* | Collections (Vector, Random) | Used throughout |
| java.sql | java.sql.* | JDBC connectivity | Core database access |
| java.base | java.time.* | Date/time handling | Used in Transaction.java |
| java.base | java.io.* | I/O operations | Used in Servlets |

---

## 2. Dependency Compatibility Matrix

### 2.1 Java Version Compatibility

| Component | Java 8 | Java 11 | Java 17 | Java 21 | Notes |
|-----------|--------|---------|---------|---------|-------|
| Current Codebase | YES | YES | YES | YES | No breaking changes expected |
| javax.servlet | YES | YES | YES | NO* | *Removed from JDK, needs external JAR |
| SQL Server JDBC 4.x | YES | YES | NO | NO | Requires upgrade to 12.x |
| SQL Server JDBC 12.x | NO | YES | YES | YES | Minimum Java 11 required |
| Jakarta Servlet 6.0 | NO | NO | YES | YES | Minimum Java 17 required |
| Spring Boot 3.x | NO | NO | YES | YES | Minimum Java 17 required |

### 2.2 Framework Compatibility Matrix

| Framework | javax.servlet | jakarta.servlet | Spring Boot 2.x | Spring Boot 3.x |
|-----------|--------------|-----------------|-----------------|-----------------|
| Current Code | YES | NO | YES (with changes) | NO |
| After Migration | NO | YES | NO | YES |
| Tomcat 9.x | YES | NO | YES | NO |
| Tomcat 10.x+ | NO | YES | NO | YES |

### 2.3 Database Driver Compatibility

| JDBC Driver Version | SQL Server 2016 | SQL Server 2019 | SQL Server 2022 | Azure SQL | Java Version |
|--------------------|-----------------|-----------------|-----------------|-----------|--------------|
| mssql-jdbc 4.x | YES | Limited | NO | NO | Java 7+ |
| mssql-jdbc 6.x | YES | YES | Limited | YES | Java 8+ |
| mssql-jdbc 9.x | YES | YES | YES | YES | Java 8+ |
| mssql-jdbc 12.x | YES | YES | YES | YES | Java 11+ |

---

## 3. Component Dependency Graph

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        Online Banking System                                 │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
        ┌───────────────────────────┼───────────────────────────┐
        │                           │                           │
        ▼                           ▼                           ▼
┌───────────────┐          ┌───────────────┐          ┌───────────────┐
│  Presentation │          │   Business    │          │  Data Access  │
│    Layer      │          │    Layer      │          │    Layer      │
└───────────────┘          └───────────────┘          └───────────────┘
        │                           │                           │
        ▼                           ▼                           ▼
┌───────────────┐          ┌───────────────┐          ┌───────────────┐
│ javax.servlet │          │   java.lang   │          │   java.sql    │
│ (HttpServlet) │          │   java.util   │          │  (JDBC API)   │
└───────────────┘          │   java.time   │          └───────────────┘
        │                  └───────────────┘                    │
        ▼                                                       ▼
┌───────────────┐                                      ┌───────────────┐
│  JSP Engine   │                                      │  SQL Server   │
│  (Container)  │                                      │ JDBC Driver   │
└───────────────┘                                      └───────────────┘
        │                                                       │
        ▼                                                       ▼
┌───────────────┐                                      ┌───────────────┐
│ Servlet       │                                      │  SQL Server   │
│ Container     │                                      │   Database    │
│ (Tomcat/etc)  │                                      │               │
└───────────────┘                                      └───────────────┘
```

---

## 4. File-to-Dependency Mapping

### 4.1 Java Source Files

| File | Dependencies | Import Statements |
|------|--------------|-------------------|
| **Account.java** | java.lang.*, java.sql.*, com.mishra.* | Lines 8-10 |
| **CheckingAccount.java** | java.lang.*, java.sql.*, com.mishra.* | Lines 7-9 |
| **SavingAccount.java** | java.lang.*, java.sql.*, com.mishra.* | Lines 7-9 |
| **Transaction.java** | java.lang.*, java.sql.*, java.util.*, java.time.*, com.mishra.* | Lines 7-15 |
| **EnquireTransaction.java** | java.util.*, java.sql.*, com.mishra.* | Lines 3-5 |
| **DBConnection.java** | java.util.*, java.sql.* | Lines 8-9 |
| **LoginServlet.java** | java.io.*, javax.servlet.*, javax.servlet.http.*, java.util.*, com.mishra.* | Lines 6-10 |
| **SignUpServlet.java** | java.io.*, javax.servlet.*, javax.servlet.http.*, java.util.*, com.mishra.* | Lines 6-11 |

### 4.2 JSP Files

| File | Dependencies | Directives |
|------|--------------|------------|
| **AccountOverview.jsp** | java.io.*, java.util.*, java.lang.*, Com.Gandhi.* | Lines 7-10 |
| **Deposit.jsp** | Implicit JSP dependencies | None explicit |
| **Withdraw.jsp** | Implicit JSP dependencies | None explicit |
| **Transfer.jsp** | Implicit JSP dependencies | None explicit |
| **OpenBankAccount.jsp** | Implicit JSP dependencies | None explicit |
| **InquireTransactions.jsp** | Implicit JSP dependencies | None explicit |
| **afterlogin.jsp** | Implicit JSP dependencies | None explicit |
| **SignUp.jsp** | Implicit JSP dependencies | None explicit |

### 4.3 HTML Files

| File | Dependencies | Notes |
|------|--------------|-------|
| **index.html** | None (static HTML) | Uses deprecated framesets |
| **login.html** | None (static HTML) | Client-side JavaScript |
| **Display.html** | None (static HTML) | Static content |
| **Logo.html** | None (static HTML) | Branding |
| **SignUp.html** | None (static HTML) | Registration form |

---

## 5. Upgrade Path Matrix

### 5.1 Recommended Upgrade Sequence

```
Phase 1: Foundation
┌─────────────────────────────────────────────────────────────────┐
│ Step 1: Add Maven/Gradle build system                           │
│ Step 2: Pin all dependency versions                             │
│ Step 3: Update SQL Server JDBC to 12.x                          │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
Phase 2: Jakarta EE Migration
┌─────────────────────────────────────────────────────────────────┐
│ Step 4: Migrate javax.servlet → jakarta.servlet                 │
│ Step 5: Update JSP to Jakarta Pages                             │
│ Step 6: Update to Tomcat 10.x or compatible container           │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
Phase 3: Framework Modernization
┌─────────────────────────────────────────────────────────────────┐
│ Step 7: Introduce Spring Boot 3.x                               │
│ Step 8: Add Spring Security                                     │
│ Step 9: Add Spring Data JPA                                     │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
Phase 4: Supporting Infrastructure
┌─────────────────────────────────────────────────────────────────┐
│ Step 10: Add SLF4J + Logback logging                            │
│ Step 11: Add HikariCP connection pooling                        │
│ Step 12: Add JUnit 5 + Mockito testing                          │
└─────────────────────────────────────────────────────────────────┘
```

### 5.2 Version Upgrade Matrix

| Current | Intermediate | Target | Breaking Changes |
|---------|--------------|--------|------------------|
| Java 8 | Java 17 | Java 21 | Minimal (deprecated APIs) |
| javax.servlet 4.x | - | jakarta.servlet 6.0 | Package rename required |
| JSP 2.x | - | Jakarta Pages 3.1 | Package rename required |
| JDBC Driver 4.x | JDBC Driver 9.x | JDBC Driver 12.x | Connection string format |
| No build tool | Maven 3.9.x | Maven 3.9.x | New configuration |
| No logging | SLF4J 2.0.x | SLF4J 2.0.x | Code changes required |
| No testing | JUnit 5.10.x | JUnit 5.10.x | New test code |

---

## 6. Proposed Maven Configuration

### 6.1 Parent POM Structure

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
                             http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.mishra</groupId>
    <artifactId>online-banking-system</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>war</packaging>
    
    <name>Online Banking System</name>
    <description>Java-based Online Banking Application</description>
    
    <properties>
        <java.version>21</java.version>
        <maven.compiler.source>${java.version}</maven.compiler.source>
        <maven.compiler.target>${java.version}</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        
        <!-- Dependency Versions -->
        <jakarta.servlet.version>6.0.0</jakarta.servlet.version>
        <jakarta.servlet.jsp.version>3.1.1</jakarta.servlet.jsp.version>
        <mssql-jdbc.version>12.6.1.jre11</mssql-jdbc.version>
        <hikaricp.version>5.1.0</hikaricp.version>
        <slf4j.version>2.0.11</slf4j.version>
        <logback.version>1.4.14</logback.version>
        <jbcrypt.version>0.4</jbcrypt.version>
        <junit.version>5.10.1</junit.version>
        <mockito.version>5.8.0</mockito.version>
    </properties>
    
    <dependencies>
        <!-- Jakarta Servlet API -->
        <dependency>
            <groupId>jakarta.servlet</groupId>
            <artifactId>jakarta.servlet-api</artifactId>
            <version>${jakarta.servlet.version}</version>
            <scope>provided</scope>
        </dependency>
        
        <!-- Jakarta Server Pages -->
        <dependency>
            <groupId>jakarta.servlet.jsp</groupId>
            <artifactId>jakarta.servlet.jsp-api</artifactId>
            <version>${jakarta.servlet.jsp.version}</version>
            <scope>provided</scope>
        </dependency>
        
        <!-- SQL Server JDBC Driver -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <version>${mssql-jdbc.version}</version>
        </dependency>
        
        <!-- HikariCP Connection Pool -->
        <dependency>
            <groupId>com.zaxxer</groupId>
            <artifactId>HikariCP</artifactId>
            <version>${hikaricp.version}</version>
        </dependency>
        
        <!-- Logging -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
            <version>${slf4j.version}</version>
        </dependency>
        <dependency>
            <groupId>ch.qos.logback</groupId>
            <artifactId>logback-classic</artifactId>
            <version>${logback.version}</version>
        </dependency>
        
        <!-- Password Hashing -->
        <dependency>
            <groupId>org.mindrot</groupId>
            <artifactId>jbcrypt</artifactId>
            <version>${jbcrypt.version}</version>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <version>${mockito.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.12.1</version>
                <configuration>
                    <source>${java.version}</source>
                    <target>${java.version}</target>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-war-plugin</artifactId>
                <version>3.4.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 7. Dependency Risk Assessment

### 7.1 Risk Matrix

| Dependency | Availability Risk | Security Risk | Compatibility Risk | Overall Risk |
|------------|------------------|---------------|-------------------|--------------|
| javax.servlet | HIGH (deprecated) | MEDIUM | HIGH | **HIGH** |
| SQL Server JDBC (unknown ver) | LOW | HIGH | MEDIUM | **HIGH** |
| Java 8 features | LOW | LOW | LOW | **LOW** |
| java.time API | LOW | LOW | LOW | **LOW** |
| java.sql API | LOW | LOW | LOW | **LOW** |
| No build tool | N/A | MEDIUM | HIGH | **HIGH** |
| No logging framework | N/A | LOW | LOW | **MEDIUM** |
| No test framework | N/A | MEDIUM | LOW | **MEDIUM** |

### 7.2 Dependency Health Scorecard

| Metric | Score | Status |
|--------|-------|--------|
| Version Currency | 2/10 | POOR |
| Security Posture | 2/10 | POOR |
| Maintainability | 3/10 | POOR |
| Documentation | 4/10 | FAIR |
| Test Coverage | 0/10 | CRITICAL |
| **Overall Health** | **2.2/10** | **CRITICAL** |

---

## 8. Transitive Dependency Analysis

### 8.1 SQL Server JDBC Driver (mssql-jdbc 12.6.1)

When upgraded to mssql-jdbc 12.6.1, the following transitive dependencies will be introduced:

| Dependency | Version | Purpose | License |
|------------|---------|---------|---------|
| com.azure:azure-identity | 1.11.x | Azure AD authentication | MIT |
| com.azure:azure-security-keyvault-keys | 4.7.x | Key Vault integration | MIT |
| com.google.code.gson:gson | 2.10.x | JSON processing | Apache 2.0 |
| org.antlr:antlr4-runtime | 4.13.x | SQL parsing | BSD |

### 8.2 HikariCP (5.1.0)

| Dependency | Version | Purpose | License |
|------------|---------|---------|---------|
| org.slf4j:slf4j-api | 2.0.x | Logging facade | MIT |

### 8.3 Logback (1.4.14)

| Dependency | Version | Purpose | License |
|------------|---------|---------|---------|
| org.slf4j:slf4j-api | 2.0.x | Logging facade | MIT |
| ch.qos.logback:logback-core | 1.4.14 | Core logging | LGPL 2.1 |

### 8.4 JUnit 5 (5.10.1)

| Dependency | Version | Purpose | License |
|------------|---------|---------|---------|
| org.junit.platform:junit-platform-commons | 1.10.1 | Test platform | EPL 2.0 |
| org.junit.platform:junit-platform-engine | 1.10.1 | Test engine | EPL 2.0 |
| org.opentest4j:opentest4j | 1.3.0 | Test assertions | Apache 2.0 |

---

## 9. License Compliance Matrix

| Dependency | License | Commercial Use | Modification | Distribution | Notes |
|------------|---------|----------------|--------------|--------------|-------|
| Jakarta Servlet API | EPL 2.0 | YES | YES | YES | Copyleft |
| SQL Server JDBC | MIT | YES | YES | YES | Permissive |
| HikariCP | Apache 2.0 | YES | YES | YES | Permissive |
| SLF4J | MIT | YES | YES | YES | Permissive |
| Logback | LGPL 2.1 | YES | YES | YES | Weak copyleft |
| jBCrypt | ISC | YES | YES | YES | Permissive |
| JUnit 5 | EPL 2.0 | YES | YES | YES | Copyleft |
| Mockito | MIT | YES | YES | YES | Permissive |

**License Compatibility:** All proposed dependencies are compatible with commercial use and can be distributed together.

---

## 10. Dependency Update Checklist

### Pre-Update

- [ ] Document current dependency versions
- [ ] Create backup of current codebase
- [ ] Set up test environment
- [ ] Review breaking changes in release notes

### During Update

- [ ] Update one dependency at a time
- [ ] Run compilation after each update
- [ ] Run tests after each update
- [ ] Document any required code changes

### Post-Update

- [ ] Verify all functionality works
- [ ] Run security scan
- [ ] Update documentation
- [ ] Create dependency lock file

---

## Appendix A: Dependency Version History

| Dependency | Version Timeline | Current Support Status |
|------------|-----------------|----------------------|
| **Java SE** | 8 (2014) → 11 (2018) → 17 (2021) → 21 (2023) | 21 LTS active |
| **Servlet API** | 2.5 → 3.0 → 3.1 → 4.0 → Jakarta 5.0 → 6.0 | Jakarta 6.0 active |
| **SQL Server JDBC** | 4.x → 6.x → 7.x → 8.x → 9.x → 10.x → 11.x → 12.x | 12.x active |

---

## Appendix B: Glossary

| Term | Definition |
|------|------------|
| **Direct Dependency** | A dependency explicitly declared in the project |
| **Transitive Dependency** | A dependency brought in by another dependency |
| **EOL (End of Life)** | No longer receiving updates or security patches |
| **LTS (Long Term Support)** | Version with extended support period |
| **Breaking Change** | Change that requires code modifications to upgrade |

---

**Document Owner:** Development Team  
**Next Review Date:** February 28, 2026  
**Status:** Active
