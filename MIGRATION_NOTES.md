# Java 8 to Java 11 Migration Notes

## Phase 1: Build System Setup (Foundation)

**Migration Date:** February 2026  
**Target Version:** Java 11 (LTS)

---

## Summary

This document describes the Phase 1 migration of the Online Banking System from Java 8 to Java 11. Phase 1 focuses on establishing the build system foundation using Maven with Java 11 configuration.

---

## Changes Made

### 1. Maven Build System Configuration

A new `pom.xml` file was created with the following configuration:

**Project Coordinates:**
- GroupId: `com.mishra`
- ArtifactId: `online-banking-system`
- Version: `1.0.0-SNAPSHOT`
- Packaging: `war`

**Java 11 Configuration:**
- `maven.compiler.release` set to `11`
- UTF-8 encoding for source and reporting

**Maven Plugins:**
| Plugin | Version | Purpose |
|--------|---------|---------|
| maven-compiler-plugin | 3.11.0 | Java 11 compilation with `<release>11</release>` |
| maven-surefire-plugin | 3.2.5 | Unit test execution |
| maven-failsafe-plugin | 3.2.5 | Integration test execution |
| maven-enforcer-plugin | 3.5.0 | Enforces Java 11+ requirement |
| maven-war-plugin | 3.4.0 | WAR packaging |
| maven-javadoc-plugin | 3.6.3 | Javadoc generation |

### 2. Dependencies Added

| Dependency | Version | Scope | Purpose |
|------------|---------|-------|---------|
| javax.servlet-api | 4.0.1 | provided | Servlet API (provided by container) |
| javax.servlet.jsp-api | 2.3.3 | provided | JSP API (provided by container) |
| mssql-jdbc | 12.4.2.jre11 | compile | SQL Server JDBC driver (Java 11 compatible) |

### 3. Directory Structure Migration

The project was reorganized to follow Maven standard directory layout:

**Before (flat structure):**
```
/
├── *.java (all Java files in root)
├── *.jsp (all JSP files in root)
├── *.html (all HTML files in root)
└── README.md
```

**After (Maven standard layout):**
```
/
├── pom.xml
├── README.md
├── MIGRATION_NOTES.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── mishra/
        │           ├── Account.java
        │           ├── CheckingAccount.java
        │           ├── DBConnection.java
        │           ├── EnquireTransaction.java
        │           ├── LoginServlet.java
        │           ├── SavingAccount.java
        │           ├── SignUpServlet.java
        │           └── Transaction.java
        └── webapp/
            ├── WEB-INF/
            ├── AccountOverview.jsp
            ├── Deposit.jsp
            ├── Display.html
            ├── Logo.html
            ├── OpenBankAccount.jsp
            ├── SignUp.html
            ├── SignUp.jsp
            ├── Transfer.jsp
            ├── Withdraw.jsp
            ├── afterlogin.jsp
            ├── index.html
            └── login.html
```

### 4. Source Code Modifications

**Package declarations added to servlet files:**
- `LoginServlet.java` - Added `package com.mishra;`
- `SignUpServlet.java` - Added `package com.mishra;`

These files were originally in the default package and needed package declarations to match their new location in `src/main/java/com/mishra/`.

---

## Compilation Results

**Build Status:** SUCCESS

**Warnings (non-blocking):**
1. `DBConnection.java` - Uses deprecated API (raw type constructors for `Long`, `Double`, `Float`)
2. `EnquireTransaction.java` - Uses unchecked or unsafe operations (raw `Vector` types)

These warnings are expected in legacy code and do not prevent compilation. They can be addressed in a future modernization phase.

---

## Validation

The following validation steps were completed:

- [x] Project compiles successfully with `mvn compile`
- [x] Java 11 enforcer rule is active (requires JDK 11+)
- [x] All 8 Java source files compile without errors
- [x] Dependencies resolve correctly from Maven Central
- [x] WAR packaging configuration is in place

---

## Build Commands

```bash
# Clean and compile
mvn clean compile

# Package as WAR
mvn clean package

# Run with verbose output
mvn compile -X
```

---

## Known Issues and Future Work

### Phase 2 (Planned)
- Address deprecation warnings in `DBConnection.java`
- Fix unchecked operations in `EnquireTransaction.java`
- Add unit tests with JUnit 5
- Configure CI/CD pipeline

### Phase 3 (Planned)
- Modernize code to use Java 11 features where appropriate
- Replace raw types with generics
- Consider migrating from `javax.*` to `jakarta.*` namespace

---

## Environment Requirements

- **JDK:** 11 or higher (Temurin/Adoptium recommended)
- **Maven:** 3.6.3 or higher
- **Database:** SQL Server (connection configured in `DBConnection.java`)
- **Application Server:** Servlet 4.0 compatible (Tomcat 9+, Jetty 9.4+)

---

## References

- [Java 11 Release Notes](https://www.oracle.com/java/technologies/javase/11-relnotes.html)
- [Maven Compiler Plugin](https://maven.apache.org/plugins/maven-compiler-plugin/)
- [SQL Server JDBC Driver](https://docs.microsoft.com/en-us/sql/connect/jdbc/microsoft-jdbc-driver-for-sql-server)
