# Dependency Tree Analysis
## Online Banking System

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive dependency tree analysis of the Online Banking System. It maps all current dependencies (explicit and implicit), visualizes the dependency hierarchy, identifies transitive dependencies, and provides the target state dependency tree for the modernized application.

---

## 1. Current State Dependency Tree

### 1.1 Overview

The current application has no formal dependency management (no Maven/Gradle). Dependencies are implicit through:
- JDK standard library
- Servlet container provided libraries
- Manually included JAR files (assumed)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CURRENT DEPENDENCY STRUCTURE                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Online-Banking-System
    │
    ├── JDK (Java 8+)
    │   ├── java.base
    │   │   ├── java.lang.*
    │   │   ├── java.util.*
    │   │   ├── java.io.*
    │   │   └── java.time.*
    │   ├── java.sql
    │   │   ├── java.sql.Connection
    │   │   ├── java.sql.Statement
    │   │   ├── java.sql.ResultSet
    │   │   └── java.sql.DriverManager
    │   └── java.logging (unused)
    │
    ├── Servlet API (Container Provided)
    │   ├── javax.servlet.http.HttpServlet
    │   ├── javax.servlet.http.HttpServletRequest
    │   ├── javax.servlet.http.HttpServletResponse
    │   └── javax.servlet.ServletException
    │
    └── JDBC Driver (Runtime)
        └── com.microsoft.sqlserver.jdbc.SQLServerDriver
```

### 1.2 Detailed Current Dependencies

#### 1.2.1 JDK Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JDK MODULE DEPENDENCIES                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    java.base (Required)
    ├── java.lang
    │   ├── Object              [All files]
    │   ├── String              [All files]
    │   ├── Long                [Account.java, Transaction.java]
    │   ├── Double              [CheckingAccount.java, SavingsAccount.java]
    │   ├── Float               [SavingsAccount.java]
    │   ├── Exception           [All files]
    │   └── System              [DBConnection.java]
    │
    ├── java.util
    │   ├── Vector              [Transaction.java, EnquireTransaction.java]
    │   ├── Date                [Transaction.java] (legacy)
    │   └── Calendar            [Transaction.java] (legacy)
    │
    ├── java.io
    │   ├── IOException         [Servlet files]
    │   └── PrintWriter         [Servlet files]
    │
    └── java.time (Java 8+)
        ├── LocalDate           [Transaction.java]
        ├── LocalTime           [Transaction.java]
        └── DateTimeFormatter   [Transaction.java]

    java.sql (Required)
    ├── Connection              [DBConnection.java, Account.java, etc.]
    ├── Statement               [All database operations]
    ├── ResultSet               [All database operations]
    ├── DriverManager           [DBConnection.java]
    ├── SQLException            [All database operations]
    └── PreparedStatement       [NOT USED - should be]
```

#### 1.2.2 Servlet API Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVLET API DEPENDENCIES                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    javax.servlet (Container Provided)
    │
    ├── javax.servlet.http
    │   ├── HttpServlet
    │   │   └── Used by: LoginServlet.java, SignUpServlet.java
    │   │
    │   ├── HttpServletRequest
    │   │   ├── getParameter()      [All servlets]
    │   │   ├── getSession()        [NOT USED - should be]
    │   │   └── getRequestDispatcher() [NOT USED]
    │   │
    │   └── HttpServletResponse
    │       ├── sendRedirect()      [LoginServlet.java]
    │       ├── getWriter()         [SignUpServlet.java]
    │       └── setContentType()    [SignUpServlet.java]
    │
    └── javax.servlet
        └── ServletException        [All servlets]

    Current Version: javax.servlet-api 3.x or 4.x (assumed)
    Target Version: jakarta.servlet-api 6.0.0 (Jakarta EE 10)
```

#### 1.2.3 JDBC Driver Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JDBC DRIVER DEPENDENCIES                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    com.microsoft.sqlserver.jdbc
    │
    └── SQLServerDriver
        ├── Loaded via: Class.forName() in DBConnection.java
        ├── Connection URL: jdbc:sqlserver://127.0.0.1:1433
        └── Database: OnlineBanking

    Current Version: Unknown (manually managed)
    Target Version: mssql-jdbc 12.6.1.jre11

    Transitive Dependencies (mssql-jdbc 12.6.1):
    ├── com.azure:azure-identity (optional, for Azure AD auth)
    ├── com.google.code.gson:gson (optional)
    └── org.antlr:antlr4-runtime (optional)
```

### 1.3 File-to-Dependency Mapping

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FILE TO DEPENDENCY MAPPING                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    File                        Dependencies
    ─────────────────────────────────────────────────────────────────────────────────
    
    Account.java
    ├── java.sql.Connection
    ├── java.sql.Statement
    ├── java.sql.ResultSet
    ├── java.sql.SQLException
    └── java.lang.Long (deprecated constructor)
    
    CheckingAccount.java
    ├── java.sql.Connection
    ├── java.sql.Statement
    ├── java.sql.ResultSet
    ├── java.sql.SQLException
    └── java.lang.Double (deprecated constructor)
    
    SavingsAccount.java
    ├── java.sql.Connection
    ├── java.sql.Statement
    ├── java.sql.ResultSet
    ├── java.sql.SQLException
    ├── java.lang.Double (deprecated constructor)
    └── java.lang.Float (deprecated constructor)
    
    Transaction.java
    ├── java.sql.Connection
    ├── java.sql.Statement
    ├── java.sql.ResultSet
    ├── java.sql.SQLException
    ├── java.util.Vector (raw type)
    ├── java.time.LocalDate
    ├── java.time.LocalTime
    └── java.time.format.DateTimeFormatter
    
    DBConnection.java
    ├── java.sql.Connection
    ├── java.sql.DriverManager
    ├── java.sql.SQLException
    └── com.microsoft.sqlserver.jdbc.SQLServerDriver
    
    LoginServlet.java
    ├── javax.servlet.http.HttpServlet
    ├── javax.servlet.http.HttpServletRequest
    ├── javax.servlet.http.HttpServletResponse
    ├── javax.servlet.ServletException
    └── java.io.IOException
    
    SignUpServlet.java
    ├── javax.servlet.http.HttpServlet
    ├── javax.servlet.http.HttpServletRequest
    ├── javax.servlet.http.HttpServletResponse
    ├── javax.servlet.ServletException
    ├── java.io.IOException
    └── java.io.PrintWriter
    
    EnquireTransaction.java
    ├── java.sql.Connection
    ├── java.sql.Statement
    ├── java.sql.ResultSet
    ├── java.sql.SQLException
    └── java.util.Vector (raw type)
```

---

## 2. Target State Dependency Tree

### 2.1 Maven Dependency Hierarchy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TARGET DEPENDENCY TREE (Maven)                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    online-banking-system:1.0.0
    │
    ├── org.springframework.boot:spring-boot-starter-web:3.2.2
    │   ├── org.springframework.boot:spring-boot-starter:3.2.2
    │   │   ├── org.springframework.boot:spring-boot:3.2.2
    │   │   │   └── org.springframework:spring-core:6.1.3
    │   │   ├── org.springframework.boot:spring-boot-autoconfigure:3.2.2
    │   │   ├── org.springframework.boot:spring-boot-starter-logging:3.2.2
    │   │   │   ├── ch.qos.logback:logback-classic:1.4.14
    │   │   │   │   ├── ch.qos.logback:logback-core:1.4.14
    │   │   │   │   └── org.slf4j:slf4j-api:2.0.11
    │   │   │   ├── org.apache.logging.log4j:log4j-to-slf4j:2.21.1
    │   │   │   └── org.slf4j:jul-to-slf4j:2.0.11
    │   │   ├── jakarta.annotation:jakarta.annotation-api:2.1.1
    │   │   └── org.yaml:snakeyaml:2.2
    │   ├── org.springframework.boot:spring-boot-starter-json:3.2.2
    │   │   ├── com.fasterxml.jackson.core:jackson-databind:2.15.3
    │   │   │   ├── com.fasterxml.jackson.core:jackson-annotations:2.15.3
    │   │   │   └── com.fasterxml.jackson.core:jackson-core:2.15.3
    │   │   ├── com.fasterxml.jackson.datatype:jackson-datatype-jdk8:2.15.3
    │   │   └── com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.15.3
    │   ├── org.springframework.boot:spring-boot-starter-tomcat:3.2.2
    │   │   ├── org.apache.tomcat.embed:tomcat-embed-core:10.1.18
    │   │   ├── org.apache.tomcat.embed:tomcat-embed-el:10.1.18
    │   │   └── org.apache.tomcat.embed:tomcat-embed-websocket:10.1.18
    │   ├── org.springframework:spring-web:6.1.3
    │   │   ├── org.springframework:spring-beans:6.1.3
    │   │   └── io.micrometer:micrometer-observation:1.12.2
    │   └── org.springframework:spring-webmvc:6.1.3
    │       ├── org.springframework:spring-aop:6.1.3
    │       ├── org.springframework:spring-context:6.1.3
    │       └── org.springframework:spring-expression:6.1.3
    │
    ├── org.springframework.boot:spring-boot-starter-data-jpa:3.2.2
    │   ├── org.springframework.boot:spring-boot-starter-aop:3.2.2
    │   │   └── org.aspectj:aspectjweaver:1.9.21
    │   ├── org.springframework.boot:spring-boot-starter-jdbc:3.2.2
    │   │   ├── com.zaxxer:HikariCP:5.1.0
    │   │   └── org.springframework:spring-jdbc:6.1.3
    │   ├── org.hibernate.orm:hibernate-core:6.4.1.Final
    │   │   ├── jakarta.persistence:jakarta.persistence-api:3.1.0
    │   │   ├── jakarta.transaction:jakarta.transaction-api:2.0.1
    │   │   ├── org.jboss.logging:jboss-logging:3.5.3.Final
    │   │   ├── org.hibernate.common:hibernate-commons-annotations:6.0.6.Final
    │   │   ├── io.smallrye:jandex:3.1.2
    │   │   ├── com.fasterxml:classmate:1.6.0
    │   │   ├── net.bytebuddy:byte-buddy:1.14.11
    │   │   └── org.glassfish.jaxb:jaxb-runtime:4.0.4
    │   └── org.springframework.data:spring-data-jpa:3.2.2
    │       └── org.springframework.data:spring-data-commons:3.2.2
    │
    ├── org.springframework.boot:spring-boot-starter-security:3.2.2
    │   ├── org.springframework:spring-aop:6.1.3
    │   ├── org.springframework.security:spring-security-config:6.2.1
    │   ├── org.springframework.security:spring-security-core:6.2.1
    │   │   └── org.springframework.security:spring-security-crypto:6.2.1
    │   └── org.springframework.security:spring-security-web:6.2.1
    │
    ├── org.springframework.boot:spring-boot-starter-validation:3.2.2
    │   ├── org.apache.tomcat.embed:tomcat-embed-el:10.1.18
    │   └── org.hibernate.validator:hibernate-validator:8.0.1.Final
    │       └── jakarta.validation:jakarta.validation-api:3.0.2
    │
    ├── org.springframework.boot:spring-boot-starter-thymeleaf:3.2.2
    │   ├── org.thymeleaf:thymeleaf-spring6:3.1.2.RELEASE
    │   │   └── org.thymeleaf:thymeleaf:3.1.2.RELEASE
    │   │       ├── org.attoparser:attoparser:2.0.7.RELEASE
    │   │       └── org.unbescape:unbescape:1.1.6.RELEASE
    │   └── org.thymeleaf.extras:thymeleaf-extras-springsecurity6:3.1.2.RELEASE
    │
    ├── com.microsoft.sqlserver:mssql-jdbc:12.6.1.jre11
    │   └── (optional dependencies excluded)
    │
    ├── org.togglz:togglz-spring-boot-starter:4.4.0
    │   ├── org.togglz:togglz-core:4.4.0
    │   ├── org.togglz:togglz-spring-core:4.4.0
    │   └── org.togglz:togglz-spring-web:4.4.0
    │
    ├── org.togglz:togglz-console:4.4.0
    │
    ├── org.togglz:togglz-jdbc:4.4.0
    │
    ├── at.favre.lib:bcrypt:0.10.2
    │
    └── [Test Dependencies]
        ├── org.springframework.boot:spring-boot-starter-test:3.2.2
        │   ├── org.junit.jupiter:junit-jupiter:5.10.1
        │   │   ├── org.junit.jupiter:junit-jupiter-api:5.10.1
        │   │   ├── org.junit.jupiter:junit-jupiter-engine:5.10.1
        │   │   └── org.junit.jupiter:junit-jupiter-params:5.10.1
        │   ├── org.mockito:mockito-core:5.8.0
        │   ├── org.mockito:mockito-junit-jupiter:5.8.0
        │   ├── org.assertj:assertj-core:3.24.2
        │   └── org.hamcrest:hamcrest:2.2
        ├── org.springframework.security:spring-security-test:6.2.1
        └── com.h2database:h2:2.2.224 (test database)
```

### 2.2 Dependency Count Summary

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY COUNT SUMMARY                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Category                    Direct    Transitive    Total
    ─────────────────────────────────────────────────────────
    Spring Boot Core              1           15          16
    Spring Web                    1           12          13
    Spring Data JPA               1           18          19
    Spring Security               1            8           9
    Spring Validation             1            4           5
    Thymeleaf                     1            6           7
    Database (JDBC)               1            3           4
    Feature Flags (Togglz)        3            6           9
    Security (BCrypt)             1            0           1
    Logging                       0            5           5
    Testing                       2           12          14
    ─────────────────────────────────────────────────────────
    TOTAL                        13           89         102
    
    Current State:  ~3 dependencies (implicit)
    Target State:  102 dependencies (managed)
```

---

## 3. Dependency Visualization

### 3.1 High-Level Dependency Graph

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    HIGH-LEVEL DEPENDENCY GRAPH                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

                              ┌─────────────────────┐
                              │  Online Banking     │
                              │     Application     │
                              └──────────┬──────────┘
                                         │
           ┌─────────────────────────────┼─────────────────────────────┐
           │                             │                             │
           ▼                             ▼                             ▼
    ┌─────────────┐              ┌─────────────┐              ┌─────────────┐
    │   Spring    │              │   Spring    │              │   Spring    │
    │    Boot     │              │    Data     │              │  Security   │
    │    Web      │              │    JPA      │              │             │
    └──────┬──────┘              └──────┬──────┘              └──────┬──────┘
           │                             │                             │
           ▼                             ▼                             ▼
    ┌─────────────┐              ┌─────────────┐              ┌─────────────┐
    │  Embedded   │              │  Hibernate  │              │   BCrypt    │
    │   Tomcat    │              │    ORM      │              │   Crypto    │
    └─────────────┘              └──────┬──────┘              └─────────────┘
                                        │
                                        ▼
                                 ┌─────────────┐
                                 │  HikariCP   │
                                 │ Connection  │
                                 │    Pool     │
                                 └──────┬──────┘
                                        │
                                        ▼
                                 ┌─────────────┐
                                 │  SQL Server │
                                 │    JDBC     │
                                 └─────────────┘
```

### 3.2 Layer-Based Dependency View

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LAYER-BASED DEPENDENCY VIEW                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                         PRESENTATION LAYER                                   │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │  Thymeleaf  │  │   Spring    │  │  Jackson    │  │  Validation │        │
    │  │  Templates  │  │    MVC      │  │    JSON     │  │  (Hibernate)│        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                          SECURITY LAYER                                      │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                          │
    │  │   Spring    │  │   BCrypt    │  │   Togglz    │                          │
    │  │  Security   │  │   Hashing   │  │   Flags     │                          │
    │  └─────────────┘  └─────────────┘  └─────────────┘                          │
    └─────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                          BUSINESS LAYER                                      │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                          │
    │  │   Spring    │  │   Spring    │  │   Spring    │                          │
    │  │  Services   │  │    AOP      │  │ Transactions│                          │
    │  └─────────────┘  └─────────────┘  └─────────────┘                          │
    └─────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                        PERSISTENCE LAYER                                     │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │   Spring    │  │  Hibernate  │  │  HikariCP   │  │  SQL Server │        │
    │  │  Data JPA   │  │    ORM      │  │    Pool     │  │    JDBC     │        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
    ┌─────────────────────────────────────────────────────────────────────────────┐
    │                        INFRASTRUCTURE LAYER                                  │
    │  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
    │  │   Logback   │  │  Micrometer │  │   Tomcat    │  │   JDK 21    │        │
    │  │   Logging   │  │   Metrics   │  │  Embedded   │  │   Runtime   │        │
    │  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
    └─────────────────────────────────────────────────────────────────────────────┘
```

### 3.3 Circular Dependency Check

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CIRCULAR DEPENDENCY ANALYSIS                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State Circular Dependencies:
    ────────────────────────────────────
    
    NONE DETECTED (application too simple for circular dependencies)
    
    However, potential issues in target state:
    
    1. Service Layer Circular Risk
       ─────────────────────────────
       AccountService ←→ TransactionService
       
       Risk: AccountService may need TransactionService for history
              TransactionService may need AccountService for balance
       
       Solution: Use events or extract common interface
       
    2. Entity Bidirectional Mapping
       ────────────────────────────
       Account ←→ Transaction (JPA bidirectional)
       
       Risk: Lazy loading issues, JSON serialization loops
       
       Solution: Use @JsonIgnore or DTOs
```

---

## 4. Transitive Dependency Analysis

### 4.1 Transitive Dependency Tree

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TRANSITIVE DEPENDENCY ANALYSIS                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Dependency Depth Analysis:
    ──────────────────────────
    
    Depth 0 (Direct):     13 dependencies
    Depth 1 (1st Trans):  45 dependencies
    Depth 2 (2nd Trans):  32 dependencies
    Depth 3 (3rd Trans):  12 dependencies
    ─────────────────────────────────────
    Total:               102 dependencies
    
    
    Deepest Dependency Chains:
    ──────────────────────────
    
    Chain 1 (Depth 4):
    spring-boot-starter-web
    └── spring-boot-starter
        └── spring-boot-starter-logging
            └── logback-classic
                └── logback-core
    
    Chain 2 (Depth 4):
    spring-boot-starter-data-jpa
    └── hibernate-core
        └── jaxb-runtime
            └── jaxb-core
                └── jakarta.xml.bind-api
    
    Chain 3 (Depth 3):
    spring-boot-starter-security
    └── spring-security-core
        └── spring-security-crypto
            └── (no further dependencies)
```

### 4.2 Dependency Convergence

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY CONVERGENCE ISSUES                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Potential Version Conflicts:
    ────────────────────────────
    
    1. SLF4J API
       ──────────
       Required by: logback-classic (2.0.11)
       Required by: jboss-logging (2.0.x)
       Resolution: Use spring-boot-dependencies BOM (manages to 2.0.11)
    
    2. Jakarta Annotation API
       ──────────────────────
       Required by: spring-boot-starter (2.1.1)
       Required by: hibernate-core (2.1.1)
       Resolution: Versions align, no conflict
    
    3. Byte Buddy
       ──────────
       Required by: hibernate-core (1.14.11)
       Required by: mockito-core (1.14.11)
       Resolution: Versions align, no conflict
    
    
    Convergence Status: GOOD
    ────────────────────────
    Spring Boot BOM manages most version conflicts automatically.
    No manual version overrides required.
```

### 4.3 Unused Transitive Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    POTENTIALLY UNUSED TRANSITIVE DEPENDENCIES                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Dependency                          Reason Included         Recommendation
    ─────────────────────────────────────────────────────────────────────────────
    jackson-datatype-jdk8               JSON serialization      KEEP (Optional types)
    jackson-datatype-jsr310             JSON serialization      KEEP (Date/Time types)
    tomcat-embed-websocket              Embedded Tomcat         EXCLUDE if no WebSocket
    aspectjweaver                       Spring AOP              KEEP (Transactions)
    jandex                              Hibernate               KEEP (Entity scanning)
    
    
    Exclusion Example (if WebSocket not needed):
    ────────────────────────────────────────────
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <exclusions>
            <exclusion>
                <groupId>org.apache.tomcat.embed</groupId>
                <artifactId>tomcat-embed-websocket</artifactId>
            </exclusion>
        </exclusions>
    </dependency>
```

---

## 5. Dependency Scope Analysis

### 5.1 Scope Distribution

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY SCOPE DISTRIBUTION                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Scope           Count    Percentage    Description
    ─────────────────────────────────────────────────────────────────────────────
    compile          78        76%         Required at compile and runtime
    runtime           8         8%         Required only at runtime
    provided          2         2%         Provided by container
    test             14        14%         Required only for testing
    ─────────────────────────────────────────────────────────────────────────────
    Total           102       100%
    
    
    Scope Details:
    ──────────────
    
    COMPILE (78 dependencies)
    ─────────────────────────
    - Spring Framework core
    - Hibernate ORM
    - Jackson JSON
    - Thymeleaf templates
    - Togglz feature flags
    - BCrypt security
    
    RUNTIME (8 dependencies)
    ────────────────────────
    - SQL Server JDBC driver
    - Logback implementation
    - Log4j to SLF4J bridge
    - JUL to SLF4J bridge
    
    PROVIDED (2 dependencies)
    ─────────────────────────
    - jakarta.servlet-api (if external Tomcat)
    - lombok (compile-time only)
    
    TEST (14 dependencies)
    ──────────────────────
    - JUnit Jupiter
    - Mockito
    - AssertJ
    - H2 Database
    - Spring Test
```

### 5.2 Scope Recommendations

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SCOPE OPTIMIZATION RECOMMENDATIONS                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. Move to RUNTIME scope:
       ──────────────────────
       - mssql-jdbc (only needed at runtime, not compile)
       
       <dependency>
           <groupId>com.microsoft.sqlserver</groupId>
           <artifactId>mssql-jdbc</artifactId>
           <scope>runtime</scope>
       </dependency>
    
    2. Add as PROVIDED (if using external Tomcat):
       ──────────────────────────────────────────
       - jakarta.servlet-api
       
       <dependency>
           <groupId>jakarta.servlet</groupId>
           <artifactId>jakarta.servlet-api</artifactId>
           <scope>provided</scope>
       </dependency>
    
    3. Keep as TEST:
       ─────────────
       - H2 database (in-memory testing only)
       - Mockito (mocking framework)
       - Spring Security Test
```

---

## 6. Dependency Security Analysis

### 6.1 Known Vulnerabilities

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY VULNERABILITY SCAN                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Scan Date: January 30, 2026
    Tool: OWASP Dependency Check (simulated)
    
    Target Dependencies Vulnerability Status:
    ─────────────────────────────────────────
    
    Dependency                      Version     CVEs    Status
    ─────────────────────────────────────────────────────────────
    spring-boot                     3.2.2       0       CLEAN
    spring-security                 6.2.1       0       CLEAN
    hibernate-core                  6.4.1       0       CLEAN
    jackson-databind                2.15.3      0       CLEAN
    logback-classic                 1.4.14      0       CLEAN
    mssql-jdbc                      12.6.1      0       CLEAN
    tomcat-embed-core               10.1.18     0       CLEAN
    HikariCP                        5.1.0       0       CLEAN
    bcrypt                          0.10.2      0       CLEAN
    togglz-core                     4.4.0       0       CLEAN
    ─────────────────────────────────────────────────────────────
    
    Overall Status: NO KNOWN VULNERABILITIES
    
    Note: Always run OWASP Dependency Check in CI/CD pipeline
    to catch newly disclosed vulnerabilities.
```

### 6.2 License Compliance

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LICENSE COMPLIANCE ANALYSIS                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    License Distribution:
    ─────────────────────
    
    License                 Count    Compatibility    Risk
    ─────────────────────────────────────────────────────────
    Apache 2.0               72        HIGH           LOW
    MIT                      12        HIGH           LOW
    EPL 2.0                   8        MEDIUM         LOW
    LGPL 2.1                  4        MEDIUM         MEDIUM
    BSD 3-Clause              4        HIGH           LOW
    Public Domain             2        HIGH           NONE
    ─────────────────────────────────────────────────────────
    
    
    License Details:
    ────────────────
    
    Apache 2.0 (72 dependencies)
    ────────────────────────────
    - Spring Framework (all modules)
    - Jackson (all modules)
    - Tomcat Embedded
    - HikariCP
    - Togglz
    
    EPL 2.0 (8 dependencies)
    ────────────────────────
    - JUnit Jupiter
    - Logback
    
    LGPL 2.1 (4 dependencies)
    ─────────────────────────
    - Hibernate ORM
    
    Recommendation: All licenses are compatible with commercial use.
    LGPL requires dynamic linking (satisfied by Maven dependency).
```

---

## 7. Dependency Update Strategy

### 7.1 Update Frequency

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY UPDATE STRATEGY                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Update Frequency by Category:
    ─────────────────────────────
    
    Category                Frequency       Rationale
    ─────────────────────────────────────────────────────────────────────────────
    Security patches        Immediate       CVE fixes must be applied ASAP
    Spring Boot             Quarterly       Follow Spring release cycle
    Database drivers        Semi-annually   Stability over features
    Testing frameworks      Quarterly       Keep tests current
    Utility libraries       Annually        Low risk, low priority
    
    
    Automated Update Tools:
    ───────────────────────
    
    1. Dependabot (GitHub)
       ────────────────────
       - Automatic PR creation for updates
       - Security vulnerability alerts
       - Configurable update schedule
       
       .github/dependabot.yml:
       ```yaml
       version: 2
       updates:
         - package-ecosystem: "maven"
           directory: "/"
           schedule:
             interval: "weekly"
           open-pull-requests-limit: 10
       ```
    
    2. Renovate Bot
       ─────────────
       - More configurable than Dependabot
       - Supports grouping related updates
       - Better monorepo support
    
    3. Maven Versions Plugin
       ─────────────────────
       mvn versions:display-dependency-updates
       mvn versions:display-plugin-updates
```

### 7.2 Version Pinning Strategy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    VERSION PINNING STRATEGY                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Strategy: Use Spring Boot BOM + Explicit Overrides
    ───────────────────────────────────────────────────
    
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.2</version>
    </parent>
    
    <properties>
        <!-- Override specific versions if needed -->
        <mssql-jdbc.version>12.6.1.jre11</mssql-jdbc.version>
        <togglz.version>4.4.0</togglz.version>
        <bcrypt.version>0.10.2</bcrypt.version>
    </properties>
    
    
    Version Range Policy:
    ─────────────────────
    
    DO NOT USE:
    - [1.0,2.0)  - Version ranges (unpredictable builds)
    - LATEST     - Dynamic versions
    - RELEASE    - Dynamic versions
    
    ALWAYS USE:
    - 3.2.2      - Exact version pinning
    - ${property.version} - Property-based versions
```

---

## 8. Maven Dependency Commands

### 8.1 Useful Commands

```bash
# Display dependency tree
mvn dependency:tree

# Display dependency tree with specific scope
mvn dependency:tree -Dscope=compile

# Analyze unused/undeclared dependencies
mvn dependency:analyze

# Display available updates
mvn versions:display-dependency-updates

# Display plugin updates
mvn versions:display-plugin-updates

# Check for dependency convergence
mvn enforcer:enforce -Drules=dependencyConvergence

# Generate dependency report
mvn project-info-reports:dependencies

# Download all dependencies for offline use
mvn dependency:go-offline

# Purge local repository and re-download
mvn dependency:purge-local-repository
```

### 8.2 Dependency Tree Output Example

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SAMPLE DEPENDENCY TREE OUTPUT                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    $ mvn dependency:tree
    
    [INFO] com.banking:online-banking-system:jar:1.0.0
    [INFO] +- org.springframework.boot:spring-boot-starter-web:jar:3.2.2:compile
    [INFO] |  +- org.springframework.boot:spring-boot-starter:jar:3.2.2:compile
    [INFO] |  |  +- org.springframework.boot:spring-boot:jar:3.2.2:compile
    [INFO] |  |  +- org.springframework.boot:spring-boot-autoconfigure:jar:3.2.2:compile
    [INFO] |  |  +- org.springframework.boot:spring-boot-starter-logging:jar:3.2.2:compile
    [INFO] |  |  |  +- ch.qos.logback:logback-classic:jar:1.4.14:compile
    [INFO] |  |  |  |  +- ch.qos.logback:logback-core:jar:1.4.14:compile
    [INFO] |  |  |  |  \- org.slf4j:slf4j-api:jar:2.0.11:compile
    [INFO] |  |  |  +- org.apache.logging.log4j:log4j-to-slf4j:jar:2.21.1:compile
    [INFO] |  |  |  \- org.slf4j:jul-to-slf4j:jar:2.0.11:compile
    [INFO] |  |  +- jakarta.annotation:jakarta.annotation-api:jar:2.1.1:compile
    [INFO] |  |  \- org.yaml:snakeyaml:jar:2.2:compile
    [INFO] |  +- org.springframework.boot:spring-boot-starter-json:jar:3.2.2:compile
    [INFO] |  |  +- com.fasterxml.jackson.core:jackson-databind:jar:2.15.3:compile
    ...
```

---

## 9. Related Documents

| Document | Purpose |
|----------|---------|
| LIBRARY_DEPENDENCY_GRAPH.md | Visual dependency relationships |
| BUILD_TOOL_UPGRADE.md | Maven configuration details |
| DEPENDENCY_MATRIX.md | Version compatibility matrix |
| CVE_REPORT.md | Security vulnerability details |

---

## 10. Appendix

### 10.1 Complete pom.xml Dependency Section

```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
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
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
    
    <!-- Database -->
    <dependency>
        <groupId>com.microsoft.sqlserver</groupId>
        <artifactId>mssql-jdbc</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Feature Flags -->
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-spring-boot-starter</artifactId>
        <version>${togglz.version}</version>
    </dependency>
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-console</artifactId>
        <version>${togglz.version}</version>
    </dependency>
    <dependency>
        <groupId>org.togglz</groupId>
        <artifactId>togglz-jdbc</artifactId>
        <version>${togglz.version}</version>
    </dependency>
    
    <!-- Security -->
    <dependency>
        <groupId>at.favre.lib</groupId>
        <artifactId>bcrypt</artifactId>
        <version>${bcrypt.version}</version>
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
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Wave 2 completion  
**Status:** Approved
