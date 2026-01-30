# Class Loader Hierarchy Analysis
## Online Banking System

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive analysis of the class loader hierarchy for the Online Banking System. It covers the current class loading structure, potential issues during migration, and recommendations for the target Spring Boot architecture. Understanding class loading is critical for successful Java version upgrades and framework migrations.

---

## 1. Class Loader Fundamentals

### 1.1 Java Class Loader Hierarchy

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA CLASS LOADER HIERARCHY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Standard Java Class Loader Hierarchy:
    ──────────────────────────────────────
    
                    ┌─────────────────────────┐
                    │   Bootstrap ClassLoader │
                    │   (Native Code)         │
                    │   Loads: java.lang.*    │
                    │          java.util.*    │
                    │          java.io.*      │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │  Platform ClassLoader   │
                    │  (Java 9+)              │
                    │  Loads: java.sql.*      │
                    │         javax.crypto.*  │
                    │         java.logging.*  │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │  Application ClassLoader│
                    │  (System ClassLoader)   │
                    │  Loads: Application     │
                    │         classes from    │
                    │         classpath       │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │  Custom ClassLoaders    │
                    │  (Servlet Container,    │
                    │   Spring, etc.)         │
                    └─────────────────────────┘
    
    
    Delegation Model:
    ─────────────────
    1. Child classloader delegates to parent first
    2. Parent attempts to load class
    3. If parent fails, child attempts to load
    4. If child fails, ClassNotFoundException thrown
```

### 1.2 Class Loader Types

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CLASS LOADER TYPES                                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. Bootstrap ClassLoader
       ─────────────────────
       - Implemented in native code (C/C++)
       - Loads core Java classes from rt.jar (Java 8) or modules (Java 9+)
       - Parent of all classloaders
       - Returns null when queried (getParent())
       
       Classes Loaded:
       - java.lang.Object
       - java.lang.String
       - java.lang.Class
       - java.util.* collections
       - java.io.* I/O classes
    
    2. Platform ClassLoader (Java 9+) / Extension ClassLoader (Java 8)
       ─────────────────────────────────────────────────────────────────
       Java 8: Extension ClassLoader
       - Loads from jre/lib/ext directory
       - Loads JDBC drivers, security providers
       
       Java 9+: Platform ClassLoader
       - Loads platform modules
       - java.sql, java.logging, java.xml, etc.
    
    3. Application ClassLoader (System ClassLoader)
       ─────────────────────────────────────────────
       - Loads classes from classpath
       - Loads application classes and dependencies
       - Default classloader for application code
    
    4. Custom ClassLoaders
       ────────────────────
       - Servlet container classloaders
       - Spring Boot classloaders
       - OSGi bundle classloaders
       - Plugin/module classloaders
```

---

## 2. Current Application Class Loading

### 2.1 Current Architecture Class Loading

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CURRENT APPLICATION CLASS LOADING                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Servlet Container Class Loading (Tomcat):
    ──────────────────────────────────────────
    
                    ┌─────────────────────────┐
                    │   Bootstrap ClassLoader │
                    │   JDK Core Classes      │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │   System ClassLoader    │
                    │   Tomcat Bootstrap      │
                    │   (bootstrap.jar,       │
                    │    tomcat-juli.jar)     │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │   Common ClassLoader    │
                    │   Shared Libraries      │
                    │   ($CATALINA_HOME/lib)  │
                    └───────────┬─────────────┘
                                │
                    ┌───────────┴───────────┐
                    │                       │
                    ▼                       ▼
        ┌─────────────────────┐ ┌─────────────────────┐
        │  WebApp ClassLoader │ │  WebApp ClassLoader │
        │  (Banking App)      │ │  (Other App)        │
        │  WEB-INF/classes    │ │  WEB-INF/classes    │
        │  WEB-INF/lib/*.jar  │ │  WEB-INF/lib/*.jar  │
        └─────────────────────┘ └─────────────────────┘
    
    
    Current Application Classes:
    ────────────────────────────
    
    Package: com.mishra
    ────────────────────
    
    Class                       Loaded By               Dependencies
    ─────────────────────────────────────────────────────────────────────
    Account.java                WebApp ClassLoader      java.sql.*
    CheckingAccount.java        WebApp ClassLoader      java.sql.*
    SavingsAccount.java         WebApp ClassLoader      java.sql.*
    Transaction.java            WebApp ClassLoader      java.sql.*, java.util.Vector
    DBConnection.java           WebApp ClassLoader      java.sql.*
    LoginServlet.java           WebApp ClassLoader      javax.servlet.*
    SignUpServlet.java          WebApp ClassLoader      javax.servlet.*
```

### 2.2 Class Loading Order

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CLASS LOADING ORDER                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Application Startup Sequence:
    ─────────────────────────────
    
    1. JVM Initialization
       ───────────────────
       Bootstrap ClassLoader loads:
       - java.lang.Object
       - java.lang.Class
       - java.lang.ClassLoader
       - java.lang.String
       - java.lang.System
    
    2. Servlet Container Startup
       ──────────────────────────
       System ClassLoader loads:
       - org.apache.catalina.startup.Bootstrap
       - org.apache.catalina.startup.Catalina
       - Tomcat core classes
    
    3. Web Application Deployment
       ──────────────────────────
       WebApp ClassLoader loads:
       - Servlet classes (LoginServlet, SignUpServlet)
       - Entity classes (Account, CheckingAccount, etc.)
       - Utility classes (DBConnection)
       - Third-party JARs from WEB-INF/lib
    
    4. First Request Processing
       ─────────────────────────
       On-demand loading:
       - JSP compiled classes
       - JDBC driver classes
       - Additional dependencies
    
    
    Class Loading Timeline:
    ───────────────────────
    
    Time        Event                           Classes Loaded
    ─────────────────────────────────────────────────────────────────
    T+0ms       JVM Start                       Bootstrap classes
    T+100ms     Container Init                  Tomcat core
    T+500ms     App Deployment                  Servlets, Entities
    T+1000ms    First Request                   JSP, JDBC Driver
    T+1500ms    Database Query                  SQL Server Driver
```

### 2.3 Current Class Dependencies

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CLASS DEPENDENCY GRAPH                                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Class Dependency Visualization:
    ───────────────────────────────
    
    LoginServlet.java
    ├── javax.servlet.http.HttpServlet
    ├── javax.servlet.http.HttpServletRequest
    ├── javax.servlet.http.HttpServletResponse
    ├── javax.servlet.ServletException
    ├── java.io.IOException
    └── com.mishra.Account
        └── com.mishra.DBConnection
            ├── java.sql.Connection
            ├── java.sql.DriverManager
            ├── java.sql.Statement
            ├── java.sql.ResultSet
            └── com.microsoft.sqlserver.jdbc.SQLServerDriver
    
    
    SignUpServlet.java
    ├── javax.servlet.http.HttpServlet
    ├── javax.servlet.http.HttpServletRequest
    ├── javax.servlet.http.HttpServletResponse
    ├── java.io.PrintWriter
    └── com.mishra.Account
        └── (same as above)
    
    
    CheckingAccount.java / SavingsAccount.java
    ├── com.mishra.DBConnection
    │   └── (JDBC classes)
    └── java.lang.String
    
    
    Transaction.java
    ├── com.mishra.DBConnection
    │   └── (JDBC classes)
    ├── java.util.Vector
    └── java.lang.String
    
    
    Dependency Matrix:
    ──────────────────
    
                        DBConn  Account  Checking  Savings  Trans  Login  SignUp
    ─────────────────────────────────────────────────────────────────────────────
    DBConnection          -       -        -         -        -      -      -
    Account               X       -        -         -        -      -      -
    CheckingAccount       X       -        -         -        -      -      -
    SavingsAccount        X       -        -         -        -      -      -
    Transaction           X       -        -         -        -      -      -
    LoginServlet          -       X        -         -        -      -      -
    SignUpServlet         -       X        -         -        -      -      -
```

---

## 3. Java Module System Impact

### 3.1 Java 9+ Module System (JPMS)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA MODULE SYSTEM (JPMS) IMPACT                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module System Overview:
    ───────────────────────
    
    Java 9 introduced the Java Platform Module System (JPMS).
    This affects class loading and visibility.
    
    
    JDK Module Structure:
    ─────────────────────
    
    java.base (always available)
    ├── java.lang
    ├── java.util
    ├── java.io
    ├── java.nio
    └── java.time
    
    java.sql (requires explicit dependency)
    ├── java.sql.Connection
    ├── java.sql.DriverManager
    ├── java.sql.Statement
    └── java.sql.ResultSet
    
    java.logging
    └── java.util.logging
    
    
    Module Graph for Banking Application:
    ─────────────────────────────────────
    
    ┌─────────────────────────────────────────────────────────────┐
    │                    com.banking.online                        │
    │                    (Application Module)                      │
    └─────────────────────────────────────────────────────────────┘
                    │
                    │ requires
                    ▼
    ┌───────────────┬───────────────┬───────────────┐
    │   java.base   │   java.sql    │  java.logging │
    │   (implicit)  │   (explicit)  │  (optional)   │
    └───────────────┴───────────────┴───────────────┘
    
    
    module-info.java (if modularized):
    ───────────────────────────────────
    
    ```java
    module com.banking.online {
        // Required modules
        requires java.sql;
        requires java.logging;
        
        // For Spring Boot
        requires spring.boot;
        requires spring.boot.autoconfigure;
        requires spring.web;
        requires spring.data.jpa;
        requires jakarta.persistence;
        
        // Exported packages
        exports com.banking.entity;
        exports com.banking.service;
        exports com.banking.controller;
        exports com.banking.repository;
        
        // Open for reflection (JPA, Spring)
        opens com.banking.entity to hibernate.core, spring.core;
        opens com.banking.config to spring.core;
    }
    ```
```

### 3.2 Classpath vs Module Path

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CLASSPATH VS MODULE PATH                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Classpath Mode (Current):
    ─────────────────────────
    
    java -cp "lib/*:classes" com.mishra.Main
    
    Characteristics:
    - All classes in unnamed module
    - No encapsulation enforcement
    - All packages accessible
    - Traditional Java behavior
    
    
    Module Path Mode (Java 9+):
    ───────────────────────────
    
    java --module-path mods -m com.banking.online/com.banking.Main
    
    Characteristics:
    - Strong encapsulation
    - Explicit dependencies
    - Compile-time checking
    - Better security
    
    
    Hybrid Mode (Recommended for Migration):
    ────────────────────────────────────────
    
    java --module-path mods --add-modules ALL-MODULE-PATH -cp "lib/*" com.banking.Main
    
    Characteristics:
    - Gradual migration
    - Mix of modules and classpath
    - Flexibility during transition
    
    
    Spring Boot Approach:
    ─────────────────────
    Spring Boot applications typically run on classpath, not module path.
    This is the recommended approach for most applications.
    
    ```bash
    java -jar banking-app.jar
    ```
    
    Spring Boot's fat JAR contains all dependencies and uses
    a custom classloader (LaunchedURLClassLoader).
```

### 3.3 Illegal Access Warnings

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ILLEGAL ACCESS WARNINGS                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Java 9-15: Warning Mode
    ───────────────────────
    WARNING: An illegal reflective access operation has occurred
    WARNING: Illegal reflective access by X to Y
    WARNING: Please consider reporting this to the maintainers of X
    
    
    Java 16+: Deny Mode (Default)
    ─────────────────────────────
    java.lang.reflect.InaccessibleObjectException:
    Unable to make field private final X accessible:
    module java.base does not "opens X" to unnamed module
    
    
    Current Codebase Analysis:
    ──────────────────────────
    
    The current codebase does NOT use:
    - sun.* internal APIs
    - com.sun.* internal APIs
    - jdk.internal.* APIs
    - Reflection on JDK internals
    
    Status: NO ILLEGAL ACCESS DETECTED
    
    
    Common Issues in Other Applications:
    ────────────────────────────────────
    
    Issue                       Solution
    ─────────────────────────────────────────────────────────────────
    Reflection on java.lang     --add-opens java.base/java.lang=ALL-UNNAMED
    Reflection on java.util     --add-opens java.base/java.util=ALL-UNNAMED
    Reflection on java.io       --add-opens java.base/java.io=ALL-UNNAMED
    JAXB missing                Add jakarta.xml.bind-api dependency
    
    
    JVM Arguments (if needed):
    ──────────────────────────
    
    ```bash
    java --add-opens java.base/java.lang=ALL-UNNAMED \
         --add-opens java.base/java.util=ALL-UNNAMED \
         --add-opens java.base/java.lang.reflect=ALL-UNNAMED \
         -jar banking-app.jar
    ```
```

---

## 4. Spring Boot Class Loading

### 4.1 Spring Boot Class Loader Architecture

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING BOOT CLASS LOADER ARCHITECTURE                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Spring Boot Fat JAR Structure:
    ──────────────────────────────
    
    banking-app.jar
    ├── META-INF/
    │   └── MANIFEST.MF
    ├── org/springframework/boot/loader/
    │   ├── JarLauncher.class
    │   ├── LaunchedURLClassLoader.class
    │   └── ...
    ├── BOOT-INF/
    │   ├── classes/
    │   │   └── com/banking/...
    │   └── lib/
    │       ├── spring-boot-3.2.2.jar
    │       ├── spring-core-6.1.3.jar
    │       └── ...
    └── BOOT-INF/classpath.idx
    
    
    Spring Boot Class Loader Hierarchy:
    ────────────────────────────────────
    
                    ┌─────────────────────────┐
                    │   Bootstrap ClassLoader │
                    │   JDK Core Classes      │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │   Platform ClassLoader  │
                    │   JDK Platform Modules  │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │   Application ClassLoader│
                    │   Spring Boot Launcher  │
                    │   (JarLauncher)         │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │  LaunchedURLClassLoader │
                    │  BOOT-INF/classes       │
                    │  BOOT-INF/lib/*.jar     │
                    └─────────────────────────┘
    
    
    Class Loading Order in Spring Boot:
    ────────────────────────────────────
    
    1. JarLauncher starts
    2. Creates LaunchedURLClassLoader
    3. Loads BOOT-INF/classes first
    4. Loads BOOT-INF/lib/*.jar
    5. Starts Spring Application
```

### 4.2 Spring Context Class Loading

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING CONTEXT CLASS LOADING                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Spring Bean Loading Process:
    ────────────────────────────
    
    1. Component Scanning
       ───────────────────
       Spring scans packages for @Component, @Service, @Repository, @Controller
       
       ```java
       @SpringBootApplication
       @ComponentScan("com.banking")
       public class BankingApplication {
           public static void main(String[] args) {
               SpringApplication.run(BankingApplication.class, args);
           }
       }
       ```
    
    2. Bean Definition Loading
       ────────────────────────
       - @Configuration classes processed
       - @Bean methods registered
       - @Import classes loaded
       
    3. Bean Instantiation
       ───────────────────
       - Constructor injection
       - Field injection (@Autowired)
       - Setter injection
       
    4. Bean Post-Processing
       ─────────────────────
       - @PostConstruct methods
       - BeanPostProcessor implementations
       - AOP proxy creation
    
    
    Target Application Bean Hierarchy:
    ──────────────────────────────────
    
    BankingApplication (Main)
    │
    ├── Configuration Beans
    │   ├── SecurityConfig
    │   ├── DataSourceConfig
    │   └── WebConfig
    │
    ├── Repository Beans
    │   ├── AccountRepository
    │   ├── CheckingAccountRepository
    │   ├── SavingsAccountRepository
    │   └── TransactionRepository
    │
    ├── Service Beans
    │   ├── AccountService
    │   ├── TransactionService
    │   └── AuthenticationService
    │
    └── Controller Beans
        ├── AccountController
        ├── TransactionController
        └── AuthController
```

### 4.3 DevTools Class Loading

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING BOOT DEVTOOLS CLASS LOADING                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    DevTools Restart ClassLoader:
    ─────────────────────────────
    
    Spring Boot DevTools uses two classloaders:
    
    1. Base ClassLoader (static)
       ──────────────────────────
       - Loads third-party JARs
       - Never restarted
       - Faster restarts
       
    2. Restart ClassLoader (dynamic)
       ──────────────────────────────
       - Loads application classes
       - Discarded and recreated on restart
       - Enables hot reload
    
    
    Class Loader Hierarchy with DevTools:
    ─────────────────────────────────────
    
                    ┌─────────────────────────┐
                    │   Bootstrap ClassLoader │
                    └───────────┬─────────────┘
                                │
                                ▼
                    ┌─────────────────────────┐
                    │   Application ClassLoader│
                    └───────────┬─────────────┘
                                │
                    ┌───────────┴───────────┐
                    │                       │
                    ▼                       ▼
        ┌─────────────────────┐ ┌─────────────────────┐
        │  Base ClassLoader   │ │ Restart ClassLoader │
        │  (Third-party JARs) │ │ (App Classes)       │
        │  - spring-*.jar     │ │ - com.banking.*     │
        │  - hibernate-*.jar  │ │ - Reloaded on       │
        │  - Never restarted  │ │   file change       │
        └─────────────────────┘ └─────────────────────┘
    
    
    Configuration:
    ──────────────
    
    ```properties
    # application.properties
    spring.devtools.restart.enabled=true
    spring.devtools.restart.poll-interval=1s
    spring.devtools.restart.quiet-period=400ms
    
    # Exclude from restart
    spring.devtools.restart.exclude=static/**,public/**
    ```
```

---

## 5. Potential Class Loading Issues

### 5.1 Common Class Loading Problems

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    COMMON CLASS LOADING PROBLEMS                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. ClassNotFoundException
       ──────────────────────
       
       Cause: Class not found in any classloader
       
       Example:
       ```
       java.lang.ClassNotFoundException: com.microsoft.sqlserver.jdbc.SQLServerDriver
       ```
       
       Solutions:
       - Add missing dependency to pom.xml
       - Verify JAR is in classpath
       - Check for typos in class name
    
    
    2. NoClassDefFoundError
       ─────────────────────
       
       Cause: Class was available at compile time but not at runtime
       
       Example:
       ```
       java.lang.NoClassDefFoundError: javax/servlet/http/HttpServlet
       ```
       
       Solutions:
       - Ensure runtime dependencies are included
       - Check scope (compile vs provided vs runtime)
       - Verify transitive dependencies
    
    
    3. ClassCastException (Classloader Issue)
       ──────────────────────────────────────
       
       Cause: Same class loaded by different classloaders
       
       Example:
       ```
       java.lang.ClassCastException: com.banking.Account cannot be cast to com.banking.Account
       ```
       
       Solutions:
       - Ensure single classloader loads the class
       - Check for duplicate JARs
       - Use parent-first delegation
    
    
    4. LinkageError
       ─────────────
       
       Cause: Class definition changed after dependent class was compiled
       
       Example:
       ```
       java.lang.LinkageError: loader constraint violation
       ```
       
       Solutions:
       - Clean and rebuild
       - Verify consistent versions
       - Check for conflicting dependencies
```

### 5.2 Migration-Specific Issues

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MIGRATION-SPECIFIC CLASS LOADING ISSUES                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. javax to jakarta Namespace
       ──────────────────────────
       
       Issue: Mixed javax and jakarta classes
       
       Example:
       ```
       java.lang.NoClassDefFoundError: javax/servlet/http/HttpServlet
       ```
       
       Cause: Application uses javax.servlet but container provides jakarta.servlet
       
       Solution:
       - Migrate all imports to jakarta.*
       - Use OpenRewrite for automated migration
       - Ensure consistent namespace across all dependencies
    
    
    2. Split Package Problem
       ─────────────────────
       
       Issue: Same package in multiple modules/JARs
       
       Example:
       ```
       java.lang.module.ResolutionException: 
       Package javax.annotation in both module java.xml.ws.annotation and module javax.annotation.api
       ```
       
       Solution:
       - Exclude conflicting modules
       - Use --patch-module if necessary
       - Consolidate to single source
    
    
    3. Reflection Access Denied
       ────────────────────────
       
       Issue: Java 16+ denies reflective access to JDK internals
       
       Example:
       ```
       java.lang.reflect.InaccessibleObjectException:
       Unable to make field private final byte[] java.lang.String.value accessible
       ```
       
       Solution:
       - Update library to newer version
       - Add --add-opens JVM argument
       - Refactor to avoid reflection
    
    
    4. Service Provider Loading
       ────────────────────────
       
       Issue: ServiceLoader can't find implementations
       
       Example:
       ```
       java.util.ServiceConfigurationError: 
       java.sql.Driver: Provider com.microsoft.sqlserver.jdbc.SQLServerDriver not found
       ```
       
       Solution:
       - Verify META-INF/services files
       - Check module-info.java provides clause
       - Ensure JAR is on correct path
```

### 5.3 Dependency Conflict Resolution

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPENDENCY CONFLICT RESOLUTION                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Conflict Detection:
    ────────────────────
    
    ```bash
    # Maven dependency tree
    mvn dependency:tree -Dverbose
    
    # Find conflicts
    mvn dependency:tree -Dverbose | grep "omitted for conflict"
    
    # Analyze dependencies
    mvn dependency:analyze
    ```
    
    
    Common Conflicts in Banking Application:
    ────────────────────────────────────────
    
    Conflict                    Resolution
    ─────────────────────────────────────────────────────────────────
    slf4j-api versions          Use Spring Boot BOM version
    jackson versions            Use Spring Boot BOM version
    hibernate versions          Use Spring Boot BOM version
    jakarta.* vs javax.*        Exclude javax.*, use jakarta.*
    
    
    Resolution Strategies:
    ──────────────────────
    
    1. Dependency Management (BOM)
       ────────────────────────────
       ```xml
       <dependencyManagement>
           <dependencies>
               <dependency>
                   <groupId>org.springframework.boot</groupId>
                   <artifactId>spring-boot-dependencies</artifactId>
                   <version>3.2.2</version>
                   <type>pom</type>
                   <scope>import</scope>
               </dependency>
           </dependencies>
       </dependencyManagement>
       ```
    
    2. Explicit Exclusions
       ────────────────────
       ```xml
       <dependency>
           <groupId>some.group</groupId>
           <artifactId>some-artifact</artifactId>
           <exclusions>
               <exclusion>
                   <groupId>javax.servlet</groupId>
                   <artifactId>javax.servlet-api</artifactId>
               </exclusion>
           </exclusions>
       </dependency>
       ```
    
    3. Version Override
       ─────────────────
       ```xml
       <properties>
           <jackson.version>2.15.3</jackson.version>
           <slf4j.version>2.0.9</slf4j.version>
       </properties>
       ```
```

---

## 6. JAR File Organization

### 6.1 Current JAR Structure

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CURRENT JAR/CLASS STRUCTURE                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State (No Build Tool):
    ───────────────────────────────
    
    The current application has no build tool and consists of:
    
    /
    ├── *.java                 # Source files (not compiled)
    ├── *.jsp                  # JSP files
    ├── *.html                 # HTML files
    └── (no JAR structure)
    
    
    Expected WAR Structure (After Build Tool):
    ──────────────────────────────────────────
    
    banking-app.war
    ├── META-INF/
    │   └── MANIFEST.MF
    ├── WEB-INF/
    │   ├── web.xml
    │   ├── classes/
    │   │   └── com/
    │   │       └── mishra/
    │   │           ├── Account.class
    │   │           ├── CheckingAccount.class
    │   │           ├── SavingsAccount.class
    │   │           ├── Transaction.class
    │   │           ├── DBConnection.class
    │   │           ├── LoginServlet.class
    │   │           └── SignUpServlet.class
    │   └── lib/
    │       └── mssql-jdbc-12.6.1.jre11.jar
    ├── *.jsp
    └── *.html
```

### 6.2 Target JAR Structure (Spring Boot)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TARGET JAR STRUCTURE (SPRING BOOT)                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Spring Boot Executable JAR:
    ───────────────────────────
    
    banking-app.jar
    │
    ├── META-INF/
    │   ├── MANIFEST.MF
    │   │   Main-Class: org.springframework.boot.loader.JarLauncher
    │   │   Start-Class: com.banking.BankingApplication
    │   └── maven/
    │       └── com.banking/banking-app/pom.xml
    │
    ├── org/springframework/boot/loader/
    │   ├── JarLauncher.class
    │   ├── LaunchedURLClassLoader.class
    │   ├── archive/
    │   └── jar/
    │
    ├── BOOT-INF/
    │   ├── classes/
    │   │   ├── application.properties
    │   │   ├── application.yml
    │   │   ├── static/
    │   │   │   ├── css/
    │   │   │   └── js/
    │   │   ├── templates/
    │   │   │   ├── login.html
    │   │   │   ├── account-overview.html
    │   │   │   └── ...
    │   │   └── com/
    │   │       └── banking/
    │   │           ├── BankingApplication.class
    │   │           ├── config/
    │   │           │   ├── SecurityConfig.class
    │   │           │   └── DataSourceConfig.class
    │   │           ├── entity/
    │   │           │   ├── Account.class
    │   │           │   ├── CheckingAccount.class
    │   │           │   ├── SavingsAccount.class
    │   │           │   └── Transaction.class
    │   │           ├── repository/
    │   │           │   ├── AccountRepository.class
    │   │           │   └── TransactionRepository.class
    │   │           ├── service/
    │   │           │   ├── AccountService.class
    │   │           │   └── TransactionService.class
    │   │           └── controller/
    │   │               ├── AccountController.class
    │   │               └── TransactionController.class
    │   │
    │   ├── lib/
    │   │   ├── spring-boot-3.2.2.jar
    │   │   ├── spring-boot-autoconfigure-3.2.2.jar
    │   │   ├── spring-core-6.1.3.jar
    │   │   ├── spring-web-6.1.3.jar
    │   │   ├── spring-webmvc-6.1.3.jar
    │   │   ├── spring-data-jpa-3.2.2.jar
    │   │   ├── spring-security-core-6.2.1.jar
    │   │   ├── hibernate-core-6.4.1.Final.jar
    │   │   ├── mssql-jdbc-12.6.1.jre11.jar
    │   │   ├── jackson-databind-2.15.3.jar
    │   │   ├── slf4j-api-2.0.9.jar
    │   │   ├── logback-classic-1.4.14.jar
    │   │   └── ... (other dependencies)
    │   │
    │   ├── classpath.idx
    │   └── layers.idx
    │
    └── BOOT-INF/lib/ (102 JARs total)
```

### 6.3 Layered JAR Structure

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LAYERED JAR STRUCTURE (DOCKER OPTIMIZATION)                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Spring Boot 2.3+ Layered JARs:
    ──────────────────────────────
    
    Layers (bottom to top):
    
    Layer 1: dependencies
    ──────────────────────
    - Third-party dependencies
    - Rarely changes
    - Cached in Docker layer
    
    Layer 2: spring-boot-loader
    ───────────────────────────
    - Spring Boot loader classes
    - Changes with Spring Boot version
    
    Layer 3: snapshot-dependencies
    ──────────────────────────────
    - SNAPSHOT dependencies
    - Changes frequently during development
    
    Layer 4: application
    ────────────────────
    - Application classes
    - Changes most frequently
    
    
    Dockerfile with Layers:
    ───────────────────────
    
    ```dockerfile
    # Extract layers
    FROM eclipse-temurin:21-jre as builder
    WORKDIR /app
    COPY target/banking-app.jar app.jar
    RUN java -Djarmode=layertools -jar app.jar extract
    
    # Build image
    FROM eclipse-temurin:21-jre
    WORKDIR /app
    COPY --from=builder /app/dependencies/ ./
    COPY --from=builder /app/spring-boot-loader/ ./
    COPY --from=builder /app/snapshot-dependencies/ ./
    COPY --from=builder /app/application/ ./
    ENTRYPOINT ["java", "org.springframework.boot.loader.JarLauncher"]
    ```
    
    
    Layer Configuration:
    ────────────────────
    
    ```xml
    <!-- pom.xml -->
    <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
        <configuration>
            <layers>
                <enabled>true</enabled>
            </layers>
        </configuration>
    </plugin>
    ```
```

---

## 7. Classpath Analysis

### 7.1 Current Classpath

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CURRENT CLASSPATH ANALYSIS                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State (Servlet Container):
    ───────────────────────────────────
    
    The classpath is managed by the servlet container (Tomcat).
    
    Effective Classpath:
    ────────────────────
    
    1. JDK Classes (Bootstrap)
       ────────────────────────
       $JAVA_HOME/lib/modules (Java 9+)
       or
       $JAVA_HOME/lib/rt.jar (Java 8)
    
    2. Tomcat Classes (System)
       ────────────────────────
       $CATALINA_HOME/bin/bootstrap.jar
       $CATALINA_HOME/bin/tomcat-juli.jar
    
    3. Common Libraries (Common)
       ──────────────────────────
       $CATALINA_HOME/lib/*.jar
       - servlet-api.jar
       - jsp-api.jar
       - el-api.jar
    
    4. Application Classes (WebApp)
       ─────────────────────────────
       WEB-INF/classes/
       WEB-INF/lib/*.jar
       - mssql-jdbc.jar (assumed)
    
    
    Classpath Order (WebApp ClassLoader):
    ─────────────────────────────────────
    
    1. WEB-INF/classes (application classes)
    2. WEB-INF/lib/*.jar (application libraries)
    3. Delegated to parent (Common ClassLoader)
    4. Delegated to parent (System ClassLoader)
    5. Delegated to parent (Bootstrap ClassLoader)
```

### 7.2 Target Classpath (Spring Boot)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    TARGET CLASSPATH (SPRING BOOT)                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Spring Boot Classpath:
    ───────────────────────
    
    When running as executable JAR:
    
    java -jar banking-app.jar
    
    Effective Classpath (LaunchedURLClassLoader):
    ──────────────────────────────────────────────
    
    1. BOOT-INF/classes/
       ─────────────────
       - Application classes
       - Configuration files
       - Static resources
    
    2. BOOT-INF/lib/*.jar
       ────────────────────
       - All dependencies (102 JARs)
       - Loaded in order from classpath.idx
    
    
    Classpath Index (classpath.idx):
    ─────────────────────────────────
    
    ```
    - "BOOT-INF/lib/spring-boot-3.2.2.jar"
    - "BOOT-INF/lib/spring-boot-autoconfigure-3.2.2.jar"
    - "BOOT-INF/lib/spring-core-6.1.3.jar"
    - "BOOT-INF/lib/spring-web-6.1.3.jar"
    - "BOOT-INF/lib/spring-webmvc-6.1.3.jar"
    - "BOOT-INF/lib/spring-data-jpa-3.2.2.jar"
    - "BOOT-INF/lib/hibernate-core-6.4.1.Final.jar"
    - "BOOT-INF/lib/mssql-jdbc-12.6.1.jre11.jar"
    ... (102 entries)
    ```
    
    
    Development Classpath (IDE):
    ────────────────────────────
    
    When running from IDE:
    
    1. target/classes/ (compiled application)
    2. Maven dependencies (~/.m2/repository/...)
    3. JDK modules
```

---

## 8. Class Loading Recommendations

### 8.1 Migration Recommendations

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CLASS LOADING MIGRATION RECOMMENDATIONS                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. Use Classpath Mode (Not Module Path)
       ─────────────────────────────────────
       
       Recommendation: Run Spring Boot on classpath, not module path
       
       Rationale:
       - Spring Boot designed for classpath
       - Simpler configuration
       - Better compatibility
       - Easier debugging
       
       ```bash
       # Recommended
       java -jar banking-app.jar
       
       # Not recommended (unless specific need)
       java --module-path mods -m com.banking/com.banking.Main
       ```
    
    2. Avoid Split Packages
       ────────────────────
       
       Recommendation: Ensure each package is in only one JAR
       
       Check for splits:
       ```bash
       # Find duplicate packages
       jar -tf lib/*.jar | grep "^com/banking" | sort | uniq -d
       ```
    
    3. Use Spring Boot BOM for Dependency Management
       ──────────────────────────────────────────────
       
       Recommendation: Let Spring Boot manage dependency versions
       
       ```xml
       <parent>
           <groupId>org.springframework.boot</groupId>
           <artifactId>spring-boot-starter-parent</artifactId>
           <version>3.2.2</version>
       </parent>
       ```
    
    4. Exclude Conflicting Dependencies
       ─────────────────────────────────
       
       Recommendation: Explicitly exclude javax.* when using jakarta.*
       
       ```xml
       <dependency>
           <groupId>some.group</groupId>
           <artifactId>some-artifact</artifactId>
           <exclusions>
               <exclusion>
                   <groupId>javax.servlet</groupId>
                   <artifactId>*</artifactId>
               </exclusion>
           </exclusions>
       </dependency>
       ```
```

### 8.2 Troubleshooting Guide

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CLASS LOADING TROUBLESHOOTING GUIDE                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Diagnostic Commands:
    ────────────────────
    
    1. Print Class Loading
       ────────────────────
       ```bash
       java -verbose:class -jar banking-app.jar 2>&1 | grep "com.banking"
       ```
    
    2. Print ClassLoader Hierarchy
       ────────────────────────────
       ```java
       ClassLoader cl = MyClass.class.getClassLoader();
       while (cl != null) {
           System.out.println(cl);
           cl = cl.getParent();
       }
       ```
    
    3. Find Class Location
       ────────────────────
       ```java
       URL location = MyClass.class.getProtectionDomain()
                                   .getCodeSource()
                                   .getLocation();
       System.out.println(location);
       ```
    
    4. List All Loaded Classes
       ────────────────────────
       ```bash
       # Using jcmd
       jcmd <pid> VM.class_hierarchy
       
       # Using jmap
       jmap -histo <pid> | grep "com.banking"
       ```
    
    
    Common Issues and Solutions:
    ────────────────────────────
    
    Issue: "Class not found" after migration
    Solution: Check dependency scope (compile vs provided)
    
    Issue: "Method not found" after upgrade
    Solution: Check for API changes in new version
    
    Issue: "Duplicate class" warning
    Solution: Use dependency:tree to find duplicates
    
    Issue: "Illegal reflective access"
    Solution: Add --add-opens or update library
```

---

## 9. Related Documents

| Document | Purpose |
|----------|---------|
| DEPENDENCY_TREE.md | Dependency hierarchy analysis |
| API_COMPATIBILITY_REPORT.md | API migration guide |
| JAVA_UPGRADE_PATH.md | Java version upgrade steps |
| SPRING_BOOT_MIGRATION.md | Spring Boot migration guide |

---

## 10. Appendix

### 10.1 Class Loader Debugging Code

```java
/**
 * Utility class for debugging class loading issues
 */
public class ClassLoaderDebugger {
    
    public static void printClassLoaderHierarchy(Class<?> clazz) {
        System.out.println("Class: " + clazz.getName());
        ClassLoader cl = clazz.getClassLoader();
        int level = 0;
        while (cl != null) {
            System.out.println("  Level " + level + ": " + cl.getClass().getName());
            cl = cl.getParent();
            level++;
        }
        System.out.println("  Level " + level + ": Bootstrap ClassLoader (null)");
    }
    
    public static void printClassLocation(Class<?> clazz) {
        try {
            URL location = clazz.getProtectionDomain()
                               .getCodeSource()
                               .getLocation();
            System.out.println("Class " + clazz.getName() + " loaded from: " + location);
        } catch (Exception e) {
            System.out.println("Could not determine location for: " + clazz.getName());
        }
    }
    
    public static void findDuplicateClasses(String className) {
        try {
            Enumeration<URL> resources = Thread.currentThread()
                .getContextClassLoader()
                .getResources(className.replace('.', '/') + ".class");
            
            System.out.println("Locations for " + className + ":");
            while (resources.hasMoreElements()) {
                System.out.println("  " + resources.nextElement());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

### 10.2 JVM Arguments Reference

```bash
# Class loading diagnostics
-verbose:class                    # Print class loading
-XX:+TraceClassLoading           # Trace class loading
-XX:+TraceClassUnloading         # Trace class unloading

# Module system
--add-opens java.base/java.lang=ALL-UNNAMED
--add-opens java.base/java.util=ALL-UNNAMED
--add-opens java.base/java.lang.reflect=ALL-UNNAMED
--add-exports java.base/sun.nio.ch=ALL-UNNAMED

# Classpath/Module path
-cp "lib/*:classes"              # Classpath
--module-path mods               # Module path
-m com.banking/com.banking.Main  # Main module

# Spring Boot specific
-Dspring.devtools.restart.enabled=true
-Dspring.profiles.active=dev
```

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Spring Boot migration  
**Status:** Approved
