# API Compatibility Report
## Online Banking System

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a comprehensive API compatibility analysis for the Online Banking System modernization. It covers Java API changes across versions (8→11→17→21), Servlet API migration (javax→jakarta), JDBC API evolution, and framework API compatibility. The analysis identifies breaking changes, deprecated APIs, and provides migration guidance.

---

## 1. Java API Compatibility Analysis

### 1.1 Java Version Migration Path

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA VERSION MIGRATION PATH                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State          Intermediate           Target State
    ─────────────          ────────────           ────────────
    
    Java 8                 Java 11 LTS            Java 21 LTS
    (2014)        →        (2018)         →       (2023)
    
    
    API Compatibility Matrix:
    ─────────────────────────
    
    Feature                     Java 8    Java 11   Java 17   Java 21
    ─────────────────────────────────────────────────────────────────
    Boxed Type Constructors     OK        DEPRECATED REMOVED  REMOVED
    Nashorn JavaScript          OK        DEPRECATED REMOVED  REMOVED
    Applet API                  OK        DEPRECATED REMOVED  REMOVED
    Security Manager            OK        OK         DEPRECATED REMOVED
    Finalization                OK        OK         DEPRECATED DEPRECATED
    java.util.Date              OK        OK         OK        OK (legacy)
    java.time API               OK        OK         OK        OK
    var keyword                 N/A       OK         OK        OK
    Records                     N/A       N/A        OK        OK
    Sealed Classes              N/A       N/A        OK        OK
    Pattern Matching            N/A       N/A        PREVIEW   OK
    Virtual Threads             N/A       N/A        N/A       OK
```

### 1.2 Deprecated APIs in Current Codebase

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DEPRECATED API USAGE IN CODEBASE                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    API                         Location              Deprecated    Removed
    ─────────────────────────────────────────────────────────────────────────
    new Long(value)             Account.java:25       Java 9        Java 16
    new Long(value)             Account.java:30       Java 9        Java 16
    new Double(value)           CheckingAccount.java  Java 9        Java 16
    new Float(value)            SavingsAccount.java   Java 9        Java 16
    Class.forName() for JDBC    DBConnection.java     Java 6*       N/A
    Vector (raw type)           Transaction.java      Java 5*       N/A
    
    * Not deprecated but considered legacy/anti-pattern
    
    
    Migration Required:
    ───────────────────
    
    1. Boxed Type Constructors (CRITICAL - Will not compile on Java 16+)
       ─────────────────────────────────────────────────────────────────
       
       Before (Java 8):
       ```java
       Long accountNumber = new Long(12345);
       Double balance = new Double(1000.50);
       Float rate = new Float(0.05);
       ```
       
       After (Java 9+):
       ```java
       Long accountNumber = Long.valueOf(12345);
       Double balance = Double.valueOf(1000.50);
       Float rate = Float.valueOf(0.05f);
       
       // Or use primitives with autoboxing:
       Long accountNumber = 12345L;
       Double balance = 1000.50;
       Float rate = 0.05f;
       ```
    
    2. JDBC Driver Loading (Optional - Works but unnecessary)
       ─────────────────────────────────────────────────────
       
       Before (Pre-JDBC 4.0):
       ```java
       Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
       Connection conn = DriverManager.getConnection(url, user, pass);
       ```
       
       After (JDBC 4.0+, Java 6+):
       ```java
       // Driver auto-loaded via ServiceLoader
       Connection conn = DriverManager.getConnection(url, user, pass);
       ```
    
    3. Raw Type Collections (Recommended - Type safety)
       ────────────────────────────────────────────────
       
       Before:
       ```java
       Vector results = new Vector();
       results.add(row);
       Vector row = (Vector) results.get(0);
       ```
       
       After:
       ```java
       List<List<Object>> results = new ArrayList<>();
       results.add(row);
       List<Object> row = results.get(0);
       ```
```

### 1.3 Java Module System Impact (Java 9+)

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA MODULE SYSTEM (JPMS) IMPACT                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Module System Introduction:
    ───────────────────────────
    Java 9 introduced the Java Platform Module System (JPMS).
    This affects how the application accesses JDK internal APIs.
    
    
    Impact on Current Codebase:
    ───────────────────────────
    
    Module              Used By                 Status
    ─────────────────────────────────────────────────────
    java.base           All files               OK (automatic)
    java.sql            DBConnection.java       OK (automatic)
    java.logging        (not used)              OK (automatic)
    
    
    No Illegal Access Detected:
    ───────────────────────────
    The current codebase does not use any internal JDK APIs
    (sun.*, com.sun.*, jdk.internal.*).
    
    No --add-opens or --add-exports flags required.
    
    
    Recommended module-info.java (Optional):
    ────────────────────────────────────────
    ```java
    module com.banking.online {
        requires java.sql;
        requires java.logging;
        
        // For Spring Boot (if modularized)
        requires spring.boot;
        requires spring.boot.autoconfigure;
        requires spring.web;
        requires spring.data.jpa;
        
        exports com.banking.entity;
        exports com.banking.service;
        exports com.banking.controller;
        
        opens com.banking.entity to hibernate.core;
    }
    ```
    
    Note: Spring Boot applications typically run on classpath,
    not module path. Module-info.java is optional.
```

### 1.4 Java 11 API Changes

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 11 API CHANGES                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Removed APIs (Java 11):
    ───────────────────────
    
    API                         Replacement                 Impact
    ─────────────────────────────────────────────────────────────────
    Java EE modules             Jakarta EE                  HIGH
    - java.xml.ws               jakarta.xml.ws-api          Not used
    - java.xml.bind             jakarta.xml.bind-api        Not used
    - java.activation           jakarta.activation-api      Not used
    - java.transaction          jakarta.transaction-api     Not used
    - java.corba                N/A (discontinued)          Not used
    
    JavaFX                      openjfx                     Not used
    Nashorn                     GraalJS                     Not used
    Pack200                     N/A                         Not used
    
    
    New APIs Available (Java 11):
    ─────────────────────────────
    
    1. String Methods
       ───────────────
       ```java
       // New in Java 11
       String.isBlank()
       String.lines()
       String.strip()
       String.stripLeading()
       String.stripTrailing()
       String.repeat(int)
       
       // Example usage in codebase:
       // Before:
       if (username == null || username.trim().isEmpty())
       
       // After:
       if (username == null || username.isBlank())
       ```
    
    2. Collection.toArray(IntFunction)
       ─────────────────────────────────
       ```java
       // Before:
       String[] array = list.toArray(new String[0]);
       
       // After:
       String[] array = list.toArray(String[]::new);
       ```
    
    3. Files.readString() / writeString()
       ────────────────────────────────────
       ```java
       // Before:
       String content = new String(Files.readAllBytes(path));
       
       // After:
       String content = Files.readString(path);
       ```
    
    4. HttpClient (Standard)
       ──────────────────────
       ```java
       // New standard HTTP client (replaces HttpURLConnection)
       HttpClient client = HttpClient.newHttpClient();
       HttpRequest request = HttpRequest.newBuilder()
               .uri(URI.create("https://api.example.com"))
               .build();
       HttpResponse<String> response = client.send(request, 
               HttpResponse.BodyHandlers.ofString());
       ```
```

### 1.5 Java 17 API Changes

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 17 API CHANGES                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Removed APIs (Java 17):
    ───────────────────────
    
    API                         Status          Impact on Codebase
    ─────────────────────────────────────────────────────────────────
    Applet API                  Removed         Not used
    RMI Activation              Removed         Not used
    Security Manager (partial)  Deprecated      Not used
    
    
    New APIs Available (Java 17):
    ─────────────────────────────
    
    1. Sealed Classes
       ───────────────
       ```java
       // Restrict which classes can extend Account
       public sealed class Account permits CheckingAccount, SavingsAccount {
           // ...
       }
       
       public final class CheckingAccount extends Account {
           // ...
       }
       
       public final class SavingsAccount extends Account {
           // ...
       }
       ```
    
    2. Records (for DTOs)
       ───────────────────
       ```java
       // Before (verbose POJO):
       public class TransactionDTO {
           private final String transactionNumber;
           private final BigDecimal amount;
           private final String type;
           
           public TransactionDTO(String transactionNumber, 
                                 BigDecimal amount, String type) {
               this.transactionNumber = transactionNumber;
               this.amount = amount;
               this.type = type;
           }
           
           // getters, equals, hashCode, toString...
       }
       
       // After (Java 16+ record):
       public record TransactionDTO(
           String transactionNumber,
           BigDecimal amount,
           String type
       ) {}
       ```
    
    3. Pattern Matching for instanceof
       ────────────────────────────────
       ```java
       // Before:
       if (account instanceof CheckingAccount) {
           CheckingAccount checking = (CheckingAccount) account;
           checking.withdraw(amount);
       }
       
       // After:
       if (account instanceof CheckingAccount checking) {
           checking.withdraw(amount);
       }
       ```
    
    4. Text Blocks
       ────────────
       ```java
       // Before:
       String sql = "SELECT * FROM Account " +
                    "WHERE Username = ? " +
                    "AND Status = 'ACTIVE'";
       
       // After:
       String sql = """
           SELECT * FROM Account
           WHERE Username = ?
           AND Status = 'ACTIVE'
           """;
       ```
```

### 1.6 Java 21 API Changes

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 21 API CHANGES                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Removed/Deprecated APIs (Java 21):
    ───────────────────────────────────
    
    API                         Status          Impact
    ─────────────────────────────────────────────────────
    Security Manager            Removed         Not used
    Finalization                Deprecated      Review needed
    
    
    New APIs Available (Java 21):
    ─────────────────────────────
    
    1. Virtual Threads (Project Loom)
       ───────────────────────────────
       ```java
       // Before (Platform threads - expensive):
       ExecutorService executor = Executors.newFixedThreadPool(100);
       
       // After (Virtual threads - lightweight):
       ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
       
       // Or with Thread.ofVirtual():
       Thread.ofVirtual().start(() -> {
           // Handle request
       });
       
       // Spring Boot 3.2+ with virtual threads:
       // application.properties:
       // spring.threads.virtual.enabled=true
       ```
    
    2. Pattern Matching for switch
       ────────────────────────────
       ```java
       // Before:
       String accountType = getAccountType(account);
       BigDecimal fee;
       if ("CHECKING".equals(accountType)) {
           fee = BigDecimal.valueOf(5.00);
       } else if ("SAVINGS".equals(accountType)) {
           fee = BigDecimal.valueOf(2.00);
       } else {
           fee = BigDecimal.ZERO;
       }
       
       // After:
       BigDecimal fee = switch (account) {
           case CheckingAccount c -> BigDecimal.valueOf(5.00);
           case SavingsAccount s -> BigDecimal.valueOf(2.00);
           default -> BigDecimal.ZERO;
       };
       ```
    
    3. Record Patterns
       ────────────────
       ```java
       // With record:
       record AccountBalance(String accountNumber, BigDecimal balance) {}
       
       // Pattern matching with deconstruction:
       if (result instanceof AccountBalance(var number, var balance)) {
           System.out.println("Account " + number + " has balance " + balance);
       }
       ```
    
    4. Sequenced Collections
       ──────────────────────
       ```java
       // New interfaces: SequencedCollection, SequencedSet, SequencedMap
       
       List<Transaction> transactions = getTransactions();
       
       // New methods:
       Transaction first = transactions.getFirst();
       Transaction last = transactions.getLast();
       transactions.addFirst(newTransaction);
       transactions.addLast(newTransaction);
       
       // Reversed view:
       List<Transaction> reversed = transactions.reversed();
       ```
```

---

## 2. Servlet API Compatibility

### 2.1 javax to jakarta Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVLET API MIGRATION: javax → jakarta                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Migration Timeline:
    ────────────────────
    
    Java EE 8 (2017)     →    Jakarta EE 8 (2019)    →    Jakarta EE 9+ (2020+)
    javax.servlet             javax.servlet               jakarta.servlet
    (Oracle)                  (Eclipse Foundation)        (Namespace change)
    
    
    Package Mapping:
    ────────────────
    
    javax Package                    jakarta Package
    ─────────────────────────────────────────────────────────────────
    javax.servlet                    jakarta.servlet
    javax.servlet.http               jakarta.servlet.http
    javax.servlet.annotation         jakarta.servlet.annotation
    javax.servlet.descriptor         jakarta.servlet.descriptor
    
    
    Current Codebase Imports:
    ─────────────────────────
    
    File: LoginServlet.java
    ───────────────────────
    import javax.servlet.ServletException;
    import javax.servlet.http.HttpServlet;
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    
    File: SignUpServlet.java
    ────────────────────────
    import javax.servlet.ServletException;
    import javax.servlet.http.HttpServlet;
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    import java.io.PrintWriter;
    
    
    Required Changes:
    ─────────────────
    
    // Before (javax):
    import javax.servlet.ServletException;
    import javax.servlet.http.HttpServlet;
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    
    // After (jakarta):
    import jakarta.servlet.ServletException;
    import jakarta.servlet.http.HttpServlet;
    import jakarta.servlet.http.HttpServletRequest;
    import jakarta.servlet.http.HttpServletResponse;
```

### 2.2 Servlet API Version Compatibility

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVLET API VERSION COMPATIBILITY                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Version History:
    ────────────────
    
    Servlet Version    Java Version    Namespace    Container
    ─────────────────────────────────────────────────────────────
    Servlet 3.0        Java 6+         javax        Tomcat 7
    Servlet 3.1        Java 7+         javax        Tomcat 8
    Servlet 4.0        Java 8+         javax        Tomcat 9
    Servlet 5.0        Java 8+         jakarta      Tomcat 10
    Servlet 6.0        Java 17+        jakarta      Tomcat 10.1
    
    
    Current State:
    ──────────────
    - Assumed Servlet 3.x or 4.x (javax namespace)
    - Compatible with Tomcat 7/8/9
    
    Target State:
    ─────────────
    - Servlet 6.0 (jakarta namespace)
    - Compatible with Tomcat 10.1+
    - Required for Spring Boot 3.x
    
    
    API Changes (Servlet 4.0 → 6.0):
    ─────────────────────────────────
    
    1. Namespace Change (Breaking)
       ────────────────────────────
       All javax.servlet.* → jakarta.servlet.*
    
    2. New Methods (Servlet 5.0+)
       ──────────────────────────
       HttpServletRequest.getHttpServletMapping()
       HttpServletResponse.setTrailerFields()
       
    3. Removed Methods (Servlet 6.0)
       ─────────────────────────────
       HttpServletRequest.isRequestedSessionIdFromUrl() - removed
       (Use isRequestedSessionIdFromURL() instead)
       
       HttpServletResponse.encodeUrl() - removed
       (Use encodeURL() instead)
       
       HttpServletResponse.setStatus(int, String) - removed
       (Use setStatus(int) and sendError(int, String) instead)
```

### 2.3 Servlet Migration Script

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    AUTOMATED MIGRATION SCRIPT                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Option 1: OpenRewrite Recipe
    ────────────────────────────
    
    pom.xml:
    ```xml
    <plugin>
        <groupId>org.openrewrite.maven</groupId>
        <artifactId>rewrite-maven-plugin</artifactId>
        <version>5.23.0</version>
        <configuration>
            <activeRecipes>
                <recipe>org.openrewrite.java.migrate.jakarta.JavaxMigrationToJakarta</recipe>
            </activeRecipes>
        </configuration>
        <dependencies>
            <dependency>
                <groupId>org.openrewrite.recipe</groupId>
                <artifactId>rewrite-migrate-java</artifactId>
                <version>2.8.0</version>
            </dependency>
        </dependencies>
    </plugin>
    ```
    
    Run: mvn rewrite:run
    
    
    Option 2: IntelliJ IDEA Migration
    ──────────────────────────────────
    1. Refactor → Migrate Packages and Classes
    2. Select "javax to jakarta" migration
    3. Preview and apply changes
    
    
    Option 3: Manual sed Script
    ───────────────────────────
    ```bash
    # Find and replace in all Java files
    find . -name "*.java" -exec sed -i 's/javax\.servlet/jakarta.servlet/g' {} \;
    find . -name "*.java" -exec sed -i 's/javax\.annotation/jakarta.annotation/g' {} \;
    find . -name "*.java" -exec sed -i 's/javax\.persistence/jakarta.persistence/g' {} \;
    find . -name "*.java" -exec sed -i 's/javax\.validation/jakarta.validation/g' {} \;
    find . -name "*.java" -exec sed -i 's/javax\.transaction/jakarta.transaction/g' {} \;
    ```
```

---

## 3. JDBC API Compatibility

### 3.1 JDBC Version Evolution

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JDBC API VERSION EVOLUTION                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Version History:
    ────────────────
    
    JDBC Version    Java Version    Key Features
    ─────────────────────────────────────────────────────────────────
    JDBC 4.0        Java 6          Auto driver loading, RowId
    JDBC 4.1        Java 7          try-with-resources support
    JDBC 4.2        Java 8          Date/Time API support
    JDBC 4.3        Java 9          Sharding support
    
    
    Current Codebase JDBC Usage:
    ────────────────────────────
    
    File: DBConnection.java
    ───────────────────────
    ```java
    // Current (Pre-JDBC 4.0 pattern):
    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    Connection conn = DriverManager.getConnection(url, user, password);
    
    // Recommended (JDBC 4.0+):
    Connection conn = DriverManager.getConnection(url, user, password);
    // Driver auto-loaded via META-INF/services/java.sql.Driver
    ```
    
    
    API Compatibility Issues:
    ─────────────────────────
    
    Issue                       Current Code              Recommended
    ─────────────────────────────────────────────────────────────────
    Driver loading              Class.forName()           Auto-load
    Resource management         Manual close              try-with-resources
    Date handling               String columns            java.time types
    Null handling               Manual checks             Optional wrapper
```

### 3.2 SQL Server JDBC Driver Compatibility

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SQL SERVER JDBC DRIVER COMPATIBILITY                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Driver Version Matrix:
    ──────────────────────
    
    Driver Version    Java Support         SQL Server Support
    ─────────────────────────────────────────────────────────────────
    mssql-jdbc 9.x    Java 8, 11, 15       SQL Server 2012-2019
    mssql-jdbc 10.x   Java 8, 11, 17       SQL Server 2012-2022
    mssql-jdbc 11.x   Java 8, 11, 17       SQL Server 2014-2022
    mssql-jdbc 12.x   Java 8, 11, 17, 21   SQL Server 2016-2022
    
    
    Recommended Driver:
    ───────────────────
    mssql-jdbc 12.6.1.jre11 (for Java 11-21)
    
    Maven Dependency:
    ```xml
    <dependency>
        <groupId>com.microsoft.sqlserver</groupId>
        <artifactId>mssql-jdbc</artifactId>
        <version>12.6.1.jre11</version>
        <scope>runtime</scope>
    </dependency>
    ```
    
    
    Driver API Changes:
    ───────────────────
    
    Feature                     Old Driver          New Driver (12.x)
    ─────────────────────────────────────────────────────────────────
    Connection URL              jdbc:sqlserver://   jdbc:sqlserver://
    Authentication              SQL auth only       SQL + Azure AD + MSI
    Encryption                  Optional            Required by default
    TLS Version                 TLS 1.0+            TLS 1.2+ required
    
    
    Breaking Change - Encryption Default:
    ─────────────────────────────────────
    
    mssql-jdbc 10.x+ enables encryption by default.
    
    If connecting to older SQL Server without TLS:
    ```
    jdbc:sqlserver://localhost:1433;databaseName=OnlineBanking;encrypt=false;trustServerCertificate=true
    ```
    
    For production (recommended):
    ```
    jdbc:sqlserver://localhost:1433;databaseName=OnlineBanking;encrypt=true;trustServerCertificate=false
    ```
```

### 3.3 JDBC Code Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JDBC CODE MIGRATION EXAMPLES                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. Resource Management (try-with-resources)
       ─────────────────────────────────────────
       
       Before (Manual close):
       ```java
       Connection conn = null;
       Statement stmt = null;
       ResultSet rs = null;
       try {
           conn = DriverManager.getConnection(url, user, pass);
           stmt = conn.createStatement();
           rs = stmt.executeQuery("SELECT * FROM Account");
           while (rs.next()) {
               // process
           }
       } catch (SQLException e) {
           e.printStackTrace();
       } finally {
           if (rs != null) try { rs.close(); } catch (SQLException e) {}
           if (stmt != null) try { stmt.close(); } catch (SQLException e) {}
           if (conn != null) try { conn.close(); } catch (SQLException e) {}
       }
       ```
       
       After (try-with-resources):
       ```java
       try (Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(
                "SELECT * FROM Account WHERE Username = ?")) {
           pstmt.setString(1, username);
           try (ResultSet rs = pstmt.executeQuery()) {
               while (rs.next()) {
                   // process
               }
           }
       } catch (SQLException e) {
           log.error("Database error", e);
           throw new DataAccessException("Failed to query account", e);
       }
       ```
    
    2. Date/Time Handling (java.time)
       ────────────────────────────────
       
       Before (String-based):
       ```java
       String date = resultSet.getString("TransactionDate");
       String time = resultSet.getString("TransactionTime");
       ```
       
       After (java.time):
       ```java
       LocalDateTime timestamp = resultSet.getObject("TransactionTimestamp", 
                                                      LocalDateTime.class);
       // Or with JDBC 4.2+:
       LocalDate date = resultSet.getObject("TransactionDate", LocalDate.class);
       LocalTime time = resultSet.getObject("TransactionTime", LocalTime.class);
       ```
    
    3. Batch Operations
       ─────────────────
       
       Before (Individual inserts):
       ```java
       for (Transaction tx : transactions) {
           stmt.executeUpdate("INSERT INTO Transactions VALUES (...)");
       }
       ```
       
       After (Batch):
       ```java
       try (PreparedStatement pstmt = conn.prepareStatement(
               "INSERT INTO Transactions (TransactionNumber, Amount, Type) VALUES (?, ?, ?)")) {
           for (Transaction tx : transactions) {
               pstmt.setString(1, tx.getNumber());
               pstmt.setBigDecimal(2, tx.getAmount());
               pstmt.setString(3, tx.getType());
               pstmt.addBatch();
           }
           int[] results = pstmt.executeBatch();
       }
       ```
```

---

## 4. Spring Framework API Compatibility

### 4.1 Spring Boot Version Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING BOOT VERSION MIGRATION                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Migration Path:
    ───────────────
    
    No Spring (Current)  →  Spring Boot 3.2.x (Target)
    
    
    Spring Boot 3.x Requirements:
    ─────────────────────────────
    - Java 17+ (Java 21 recommended)
    - Jakarta EE 10 (jakarta.* namespace)
    - Spring Framework 6.x
    
    
    Key API Differences (Spring 5 → Spring 6):
    ──────────────────────────────────────────
    
    Category                Spring 5.x              Spring 6.x
    ─────────────────────────────────────────────────────────────────
    Namespace               javax.*                 jakarta.*
    Servlet API             Servlet 4.0             Servlet 6.0
    JPA                     JPA 2.2                 JPA 3.1
    Validation              Bean Validation 2.0     Bean Validation 3.0
    Persistence             javax.persistence       jakarta.persistence
    
    
    Spring Boot 3.x New Features:
    ─────────────────────────────
    
    1. Native Compilation (GraalVM)
       ─────────────────────────────
       ```bash
       mvn -Pnative native:compile
       ```
    
    2. Virtual Threads Support
       ────────────────────────
       ```properties
       spring.threads.virtual.enabled=true
       ```
    
    3. Observability (Micrometer)
       ──────────────────────────
       Built-in tracing and metrics support
    
    4. Problem Details (RFC 7807)
       ──────────────────────────
       Standardized error responses
```

### 4.2 Spring Data JPA Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING DATA JPA MIGRATION                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State (Raw JDBC):
    ─────────────────────────
    ```java
    // Account.java - signIn method
    public String signIn(String username, String password) {
        String query = "SELECT * FROM Account WHERE Username='" + username + "'";
        // ... execute query, check password
    }
    ```
    
    
    Target State (Spring Data JPA):
    ────────────────────────────────
    
    1. Entity Definition
       ──────────────────
       ```java
       @Entity
       @Table(name = "Account")
       public class Account {
           
           @Id
           @Column(name = "Username")
           private String username;
           
           @Column(name = "Password")
           private String passwordHash;
           
           @Column(name = "Name")
           private String name;
           
           @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
           private List<CheckingAccount> checkingAccounts;
           
           @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
           private List<SavingsAccount> savingsAccounts;
           
           // getters, setters
       }
       ```
    
    2. Repository Interface
       ────────────────────
       ```java
       @Repository
       public interface AccountRepository extends JpaRepository<Account, String> {
           
           Optional<Account> findByUsername(String username);
           
           @Query("SELECT a FROM Account a WHERE a.username = :username")
           Optional<Account> findByUsernameCustom(@Param("username") String username);
           
           boolean existsByUsername(String username);
       }
       ```
    
    3. Service Layer
       ──────────────
       ```java
       @Service
       @Transactional
       public class AccountService {
           
           private final AccountRepository accountRepository;
           private final PasswordEncoder passwordEncoder;
           
           public AccountService(AccountRepository accountRepository,
                                 PasswordEncoder passwordEncoder) {
               this.accountRepository = accountRepository;
               this.passwordEncoder = passwordEncoder;
           }
           
           public Optional<Account> authenticate(String username, String password) {
               return accountRepository.findByUsername(username)
                   .filter(account -> passwordEncoder.matches(password, 
                                                              account.getPasswordHash()));
           }
       }
       ```
```

### 4.3 Spring Security Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SPRING SECURITY MIGRATION                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State (No Security):
    ────────────────────────────
    - Plaintext passwords
    - URL parameter authentication
    - No session management
    - No CSRF protection
    
    
    Target State (Spring Security 6.x):
    ────────────────────────────────────
    
    1. Security Configuration
       ──────────────────────
       ```java
       @Configuration
       @EnableWebSecurity
       public class SecurityConfig {
           
           @Bean
           public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
               return http
                   .authorizeHttpRequests(auth -> auth
                       .requestMatchers("/", "/login", "/signup", "/css/**", "/js/**").permitAll()
                       .requestMatchers("/admin/**").hasRole("ADMIN")
                       .anyRequest().authenticated()
                   )
                   .formLogin(form -> form
                       .loginPage("/login")
                       .defaultSuccessUrl("/account/overview")
                       .permitAll()
                   )
                   .logout(logout -> logout
                       .logoutSuccessUrl("/login?logout")
                       .permitAll()
                   )
                   .csrf(Customizer.withDefaults())
                   .sessionManagement(session -> session
                       .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                       .maximumSessions(1)
                   )
                   .build();
           }
           
           @Bean
           public PasswordEncoder passwordEncoder() {
               return new BCryptPasswordEncoder();
           }
       }
       ```
    
    2. UserDetailsService
       ───────────────────
       ```java
       @Service
       public class CustomUserDetailsService implements UserDetailsService {
           
           private final AccountRepository accountRepository;
           
           @Override
           public UserDetails loadUserByUsername(String username) 
                   throws UsernameNotFoundException {
               Account account = accountRepository.findByUsername(username)
                   .orElseThrow(() -> new UsernameNotFoundException(
                       "User not found: " + username));
               
               return User.builder()
                   .username(account.getUsername())
                   .password(account.getPasswordHash())
                   .roles("USER")
                   .build();
           }
       }
       ```
    
    
    Spring Security API Changes (5.x → 6.x):
    ─────────────────────────────────────────
    
    Change                          5.x                         6.x
    ─────────────────────────────────────────────────────────────────
    Config style                    WebSecurityConfigurerAdapter Lambda DSL
    antMatchers()                   antMatchers()               requestMatchers()
    authorizeRequests()             authorizeRequests()         authorizeHttpRequests()
    CSRF default                    Enabled                     Enabled
    Session fixation                migrateSession              changeSessionId
```

---

## 5. Third-Party Library API Compatibility

### 5.1 Logging Framework Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LOGGING FRAMEWORK MIGRATION                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State:
    ──────────────
    - No logging framework
    - System.out.println() / e.printStackTrace()
    
    
    Target State (SLF4J + Logback):
    ────────────────────────────────
    
    1. Logger Declaration
       ───────────────────
       ```java
       import org.slf4j.Logger;
       import org.slf4j.LoggerFactory;
       
       public class AccountService {
           private static final Logger log = LoggerFactory.getLogger(AccountService.class);
           
           public void deposit(String accountId, BigDecimal amount) {
               log.info("Processing deposit: accountId={}, amount={}", accountId, amount);
               try {
                   // business logic
                   log.debug("Deposit completed successfully");
               } catch (Exception e) {
                   log.error("Deposit failed for account {}", accountId, e);
                   throw e;
               }
           }
       }
       ```
    
    2. Logback Configuration
       ─────────────────────
       ```xml
       <!-- logback-spring.xml -->
       <configuration>
           <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
               <encoder>
                   <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
               </encoder>
           </appender>
           
           <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
               <file>logs/banking.log</file>
               <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
                   <fileNamePattern>logs/banking.%d{yyyy-MM-dd}.log</fileNamePattern>
                   <maxHistory>30</maxHistory>
               </rollingPolicy>
               <encoder>
                   <pattern>%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n</pattern>
               </encoder>
           </appender>
           
           <root level="INFO">
               <appender-ref ref="CONSOLE" />
               <appender-ref ref="FILE" />
           </root>
       </configuration>
       ```
```

### 5.2 Validation Framework Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    VALIDATION FRAMEWORK MIGRATION                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State:
    ──────────────
    - Client-side JavaScript validation only
    - No server-side validation
    
    
    Target State (Jakarta Bean Validation 3.0):
    ────────────────────────────────────────────
    
    1. Entity Validation
       ──────────────────
       ```java
       import jakarta.validation.constraints.*;
       
       public class DepositRequest {
           
           @NotBlank(message = "Account ID is required")
           private String accountId;
           
           @NotNull(message = "Amount is required")
           @Positive(message = "Amount must be positive")
           @Digits(integer = 10, fraction = 2, message = "Invalid amount format")
           private BigDecimal amount;
           
           @NotBlank(message = "Account type is required")
           @Pattern(regexp = "CHECKING|SAVINGS", message = "Invalid account type")
           private String accountType;
           
           // getters, setters
       }
       ```
    
    2. Controller Validation
       ─────────────────────
       ```java
       @RestController
       @RequestMapping("/api/transactions")
       public class TransactionController {
           
           @PostMapping("/deposit")
           public ResponseEntity<TransactionResponse> deposit(
                   @Valid @RequestBody DepositRequest request,
                   BindingResult bindingResult) {
               
               if (bindingResult.hasErrors()) {
                   throw new ValidationException(bindingResult);
               }
               
               // process deposit
           }
       }
       ```
    
    
    Validation API Changes (javax → jakarta):
    ─────────────────────────────────────────
    
    javax.validation.constraints.*  →  jakarta.validation.constraints.*
    javax.validation.Valid          →  jakarta.validation.Valid
    javax.validation.Validator      →  jakarta.validation.Validator
```

### 5.3 JSON Processing Migration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JSON PROCESSING MIGRATION                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State:
    ──────────────
    - No JSON processing (HTML forms only)
    
    
    Target State (Jackson 2.15.x):
    ───────────────────────────────
    
    1. DTO with Jackson Annotations
       ─────────────────────────────
       ```java
       import com.fasterxml.jackson.annotation.*;
       
       @JsonInclude(JsonInclude.Include.NON_NULL)
       public class AccountDTO {
           
           @JsonProperty("account_number")
           private String accountNumber;
           
           @JsonProperty("customer_name")
           private String customerName;
           
           @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
           private LocalDateTime createdAt;
           
           @JsonIgnore
           private String internalId;
           
           // getters, setters
       }
       ```
    
    2. Custom Serializer
       ──────────────────
       ```java
       public class MoneySerializer extends JsonSerializer<BigDecimal> {
           @Override
           public void serialize(BigDecimal value, JsonGenerator gen, 
                                 SerializerProvider serializers) throws IOException {
               gen.writeString(value.setScale(2, RoundingMode.HALF_UP).toString());
           }
       }
       ```
    
    
    Jackson API Compatibility:
    ──────────────────────────
    - Jackson 2.15.x is compatible with Java 8-21
    - No breaking changes from Jackson 2.12.x
    - Spring Boot 3.2.x includes Jackson 2.15.x
```

---

## 6. API Compatibility Testing Strategy

### 6.1 Compatibility Test Matrix

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    API COMPATIBILITY TEST MATRIX                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Test Category           Test Type               Tools
    ─────────────────────────────────────────────────────────────────
    Java API                Compilation             javac with target version
    Java API                Runtime                 JUnit with different JDKs
    Servlet API             Integration             Testcontainers + Tomcat
    JDBC API                Integration             H2 + SQL Server
    Spring API              Unit + Integration      Spring Test
    JSON API                Unit                    Jackson ObjectMapper tests
    
    
    Test Execution Plan:
    ────────────────────
    
    Phase 1: Compilation Tests
    ──────────────────────────
    ```bash
    # Test compilation with Java 11
    mvn clean compile -Dmaven.compiler.source=11 -Dmaven.compiler.target=11
    
    # Test compilation with Java 17
    mvn clean compile -Dmaven.compiler.source=17 -Dmaven.compiler.target=17
    
    # Test compilation with Java 21
    mvn clean compile -Dmaven.compiler.source=21 -Dmaven.compiler.target=21
    ```
    
    Phase 2: Runtime Tests
    ──────────────────────
    ```bash
    # Run tests with different JDKs
    JAVA_HOME=/usr/lib/jvm/java-11 mvn test
    JAVA_HOME=/usr/lib/jvm/java-17 mvn test
    JAVA_HOME=/usr/lib/jvm/java-21 mvn test
    ```
    
    Phase 3: Integration Tests
    ──────────────────────────
    ```java
    @SpringBootTest
    @Testcontainers
    class DatabaseIntegrationTest {
        
        @Container
        static MSSQLServerContainer<?> sqlServer = new MSSQLServerContainer<>()
                .acceptLicense();
        
        @Test
        void testJdbcCompatibility() {
            // Test JDBC operations
        }
    }
    ```
```

### 6.2 Automated Compatibility Checks

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    AUTOMATED COMPATIBILITY CHECKS                                    │
└─────────────────────────────────────────────────────────────────────────────────────┘

    GitHub Actions Workflow:
    ────────────────────────
    
    ```yaml
    name: API Compatibility Tests
    
    on: [push, pull_request]
    
    jobs:
      compatibility-test:
        strategy:
          matrix:
            java: [11, 17, 21]
        runs-on: ubuntu-latest
        
        steps:
          - uses: actions/checkout@v4
          
          - name: Set up JDK ${{ matrix.java }}
            uses: actions/setup-java@v4
            with:
              java-version: ${{ matrix.java }}
              distribution: 'temurin'
          
          - name: Compile with Java ${{ matrix.java }}
            run: mvn clean compile -DskipTests
          
          - name: Run Tests with Java ${{ matrix.java }}
            run: mvn test
          
          - name: Check for Deprecated API Usage
            run: |
              mvn compile -Xlint:deprecation 2>&1 | tee deprecation.log
              if grep -q "warning:" deprecation.log; then
                echo "::warning::Deprecated API usage detected"
              fi
    ```
    
    
    Maven Enforcer Plugin:
    ──────────────────────
    
    ```xml
    <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-enforcer-plugin</artifactId>
        <version>3.4.1</version>
        <executions>
            <execution>
                <id>enforce-java</id>
                <goals>
                    <goal>enforce</goal>
                </goals>
                <configuration>
                    <rules>
                        <requireJavaVersion>
                            <version>[17,)</version>
                            <message>Java 17+ is required</message>
                        </requireJavaVersion>
                        <bannedDependencies>
                            <excludes>
                                <exclude>javax.servlet:*</exclude>
                                <exclude>javax.persistence:*</exclude>
                            </excludes>
                            <message>javax.* dependencies are banned. Use jakarta.* instead.</message>
                        </bannedDependencies>
                    </rules>
                </configuration>
            </execution>
        </executions>
    </plugin>
    ```
```

---

## 7. Migration Checklist

### 7.1 Pre-Migration Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PRE-MIGRATION CHECKLIST                                           │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Java Version Migration:
    ───────────────────────
    [ ] Identify all deprecated API usage
    [ ] Check for removed APIs in target version
    [ ] Verify no internal JDK API usage (sun.*, com.sun.*)
    [ ] Review module system requirements
    [ ] Test compilation with target Java version
    
    Servlet API Migration:
    ──────────────────────
    [ ] Inventory all javax.servlet imports
    [ ] Plan namespace migration (javax → jakarta)
    [ ] Verify servlet container compatibility
    [ ] Test with target servlet container
    
    JDBC Migration:
    ───────────────
    [ ] Verify JDBC driver compatibility
    [ ] Test connection with new driver
    [ ] Update connection string if needed
    [ ] Test all database operations
    
    Framework Migration:
    ────────────────────
    [ ] Review Spring Boot 3.x requirements
    [ ] Plan Spring Security migration
    [ ] Plan Spring Data JPA migration
    [ ] Test with Spring Boot 3.x
```

### 7.2 Post-Migration Verification

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    POST-MIGRATION VERIFICATION                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Functional Verification:
    ────────────────────────
    [ ] All unit tests pass
    [ ] All integration tests pass
    [ ] Manual smoke testing completed
    [ ] Performance baseline maintained
    
    API Verification:
    ─────────────────
    [ ] No deprecated API warnings
    [ ] No illegal access warnings
    [ ] All endpoints respond correctly
    [ ] Error handling works as expected
    
    Security Verification:
    ──────────────────────
    [ ] Authentication works correctly
    [ ] Authorization rules enforced
    [ ] CSRF protection active
    [ ] Session management working
    
    Compatibility Verification:
    ──────────────────────────
    [ ] Database operations work
    [ ] External integrations work
    [ ] Logging works correctly
    [ ] Monitoring/metrics work
```

---

## 8. Related Documents

| Document | Purpose |
|----------|---------|
| JAVA_UPGRADE_PATH.md | Detailed Java version upgrade steps |
| SPRING_BOOT_MIGRATION.md | Spring Boot migration guide |
| DEPENDENCY_MATRIX.md | Dependency version compatibility |
| CVE_REPORT.md | Security vulnerability analysis |

---

## 9. References

- [Java SE Documentation](https://docs.oracle.com/en/java/javase/)
- [Jakarta EE Migration Guide](https://jakarta.ee/resources/jakarta-ee-9-migration-guide/)
- [Spring Boot 3.0 Migration Guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.0-Migration-Guide)
- [SQL Server JDBC Driver](https://docs.microsoft.com/en-us/sql/connect/jdbc/)

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Wave 2 completion  
**Status:** Approved
