# Java Incremental Version Upgrade Path
## Online Banking System Modernization

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document provides a detailed, step-by-step upgrade path for migrating the Online Banking System from its current Java 8+ compatible codebase to Java 21 LTS. The upgrade follows an incremental approach through intermediate LTS versions (Java 11, Java 17) to minimize risk and ensure compatibility at each stage.

---

## 1. Current State Assessment

### 1.1 Current Java Compatibility

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           CURRENT JAVA STATE                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Source Compatibility:     Java 8+
    Target Compilation:       Not specified (raw .java files)
    Build Tool:               None (manual compilation)
    Runtime Environment:      Unknown (likely Java 8)
    
    Code Characteristics:
    ─────────────────────
    ✓ Uses java.time API (Java 8+)
    ✗ Uses deprecated boxed type constructors (new Long(), new Double())
    ✗ Uses raw types (Vector without generics)
    ✗ Uses Class.forName() for JDBC (unnecessary since Java 6)
    ✗ Uses javax.servlet namespace (deprecated in Jakarta EE 9+)
```

### 1.2 Deprecated APIs in Current Codebase

| API | Location | Java Version Deprecated | Replacement |
|-----|----------|------------------------|-------------|
| `new Long(value)` | Multiple files | Java 9 | `Long.valueOf(value)` |
| `new Double(value)` | Multiple files | Java 9 | `Double.valueOf(value)` |
| `new Float(value)` | Multiple files | Java 9 | `Float.valueOf(value)` |
| `new Integer(value)` | Multiple files | Java 9 | `Integer.valueOf(value)` |
| Raw `Vector` | DBConnection.java | Java 5 | `Vector<String>` |
| `Class.forName()` JDBC | DBConnection.java | Java 6 | Auto-loading |

---

## 2. Upgrade Strategy

### 2.1 Incremental Version Path

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA VERSION UPGRADE PATH                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State              Intermediate Steps                    Target State
    ═════════════              ══════════════════                    ════════════

    ┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
    │   Java 8    │     │   Java 11   │     │   Java 17   │     │   Java 21   │
    │  (Current)  │ ──► │    (LTS)    │ ──► │    (LTS)    │ ──► │    (LTS)    │
    │             │     │             │     │             │     │   TARGET    │
    └─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘
          │                   │                   │                   │
          ▼                   ▼                   ▼                   ▼
    ┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
    │ Baseline    │     │ Module sys  │     │ Sealed cls  │     │ Virtual     │
    │ Deprecated  │     │ var keyword │     │ Records     │     │ threads     │
    │ APIs        │     │ HTTP Client │     │ Pattern     │     │ Sequenced   │
    │             │     │ String API  │     │ matching    │     │ collections │
    └─────────────┘     └─────────────┘     └─────────────┘     └─────────────┘

    Timeline:
    ─────────
    Java 8 → 11:  Week 7-8   (Wave 3)
    Java 11 → 17: Week 9-10  (Wave 3)
    Java 17 → 21: Week 11-12 (Wave 3)
```

### 2.2 Why Incremental Upgrades?

| Approach | Pros | Cons |
|----------|------|------|
| **Direct (8→21)** | Faster, single migration | High risk, many breaking changes at once |
| **Incremental (8→11→17→21)** | Lower risk, easier debugging, gradual learning | More effort, multiple test cycles |

**Recommendation:** Incremental approach for this project due to:
- No existing test coverage
- Legacy codebase with deprecated APIs
- Need to validate at each step
- Team learning curve

---

## 3. Phase 1: Java 8 to Java 11

### 3.1 Overview

| Attribute | Value |
|-----------|-------|
| Duration | 1 week |
| Risk Level | LOW |
| Key Changes | Module system awareness, deprecated API removal |

### 3.2 Pre-Upgrade Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 11 PRE-UPGRADE CHECKLIST                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

Environment Setup:
[ ] Download and install JDK 11 (Amazon Corretto, Eclipse Temurin, or Oracle)
[ ] Configure JAVA_HOME environment variable
[ ] Verify installation: java -version shows 11.x.x
[ ] Update IDE to support Java 11 (IntelliJ 2018.2+, Eclipse 2018-09+)

Build Configuration:
[ ] Create pom.xml with Java 11 source/target
[ ] Configure maven-compiler-plugin for Java 11
[ ] Set up project structure (src/main/java, src/test/java)

Dependency Verification:
[ ] Verify JDBC driver compatibility with Java 11
[ ] Check servlet container compatibility (Tomcat 9.x for javax.servlet)
[ ] Review any third-party libraries for Java 11 support
```

### 3.3 Breaking Changes in Java 9-11

| Change | Impact | Remediation |
|--------|--------|-------------|
| Module system (JPMS) | May affect classpath | Use classpath mode, not module path |
| Removed Java EE modules | JAXB, JAX-WS removed | Add explicit dependencies |
| Deprecated APIs removed | Some APIs removed | Replace before upgrade |
| Internal API encapsulation | sun.* packages restricted | Use public APIs |

### 3.4 Code Changes Required

#### 3.4.1 Replace Deprecated Boxed Type Constructors

**Before (Java 8):**
```java
// Account.java, CheckingAccount.java, SavingsAccount.java
Long accountNumber = new Long(12345);
Double balance = new Double(1000.50);
Float rate = new Float(0.05);
Integer count = new Integer(10);
```

**After (Java 11):**
```java
Long accountNumber = Long.valueOf(12345);
Double balance = Double.valueOf(1000.50);
Float rate = Float.valueOf(0.05f);
Integer count = Integer.valueOf(10);
```

#### 3.4.2 Add Generics to Raw Types

**Before (Java 8):**
```java
// DBConnection.java
public Vector getNextRow(ResultSet rs, ResultSetMetaData rsmd) {
    Vector currentRow = new Vector();
    // ...
    return currentRow;
}
```

**After (Java 11):**
```java
public Vector<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) {
    Vector<Object> currentRow = new Vector<>();
    // ...
    return currentRow;
}
```

#### 3.4.3 Remove Unnecessary Class.forName()

**Before (Java 8):**
```java
// DBConnection.java
public Connection openConn() {
    try {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        Conn = DriverManager.getConnection(url, user, password);
    } catch (ClassNotFoundException e) {
        // ...
    }
    return Conn;
}
```

**After (Java 11):**
```java
public Connection openConn() {
    try {
        // JDBC 4.0+ auto-loads drivers via ServiceLoader
        Conn = DriverManager.getConnection(url, user, password);
    } catch (SQLException e) {
        // ...
    }
    return Conn;
}
```

### 3.5 New Java 11 Features to Adopt

| Feature | Description | Example |
|---------|-------------|---------|
| `var` keyword | Local variable type inference | `var conn = getConnection();` |
| String methods | `isBlank()`, `lines()`, `strip()` | `if (input.isBlank())` |
| Collection factory | `List.of()`, `Set.of()`, `Map.of()` | `List.of("a", "b", "c")` |
| Optional methods | `isEmpty()`, `orElseThrow()` | `optional.isEmpty()` |
| Files methods | `readString()`, `writeString()` | `Files.readString(path)` |

### 3.6 Maven Configuration for Java 11

```xml
<!-- pom.xml -->
<project>
    <properties>
        <java.version>11</java.version>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
    </properties>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <release>11</release>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 3.7 Verification Steps

```bash
# 1. Compile with Java 11
mvn clean compile -Dmaven.compiler.source=11 -Dmaven.compiler.target=11

# 2. Run tests
mvn test

# 3. Check for deprecation warnings
mvn compile -Xlint:deprecation

# 4. Check for unchecked warnings
mvn compile -Xlint:unchecked

# 5. Package application
mvn package

# 6. Deploy to Tomcat 9.x and verify functionality
```

---

## 4. Phase 2: Java 11 to Java 17

### 4.1 Overview

| Attribute | Value |
|-----------|-------|
| Duration | 1 week |
| Risk Level | MEDIUM |
| Key Changes | Strong encapsulation, new language features |

### 4.2 Pre-Upgrade Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 17 PRE-UPGRADE CHECKLIST                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

Environment Setup:
[ ] Download and install JDK 17 (Amazon Corretto, Eclipse Temurin, or Oracle)
[ ] Update JAVA_HOME environment variable
[ ] Verify installation: java -version shows 17.x.x
[ ] Update IDE to support Java 17 (IntelliJ 2021.2+, Eclipse 2021-09+)

Build Configuration:
[ ] Update pom.xml to Java 17 source/target
[ ] Update maven-compiler-plugin configuration
[ ] Review and update any JVM arguments

Dependency Verification:
[ ] Update JDBC driver to Java 17 compatible version
[ ] Verify servlet container compatibility (Tomcat 10.x for jakarta.servlet)
[ ] Update all third-party libraries to Java 17 compatible versions
```

### 4.3 Breaking Changes in Java 12-17

| Change | Impact | Remediation |
|--------|--------|-------------|
| Strong encapsulation | Internal APIs blocked by default | Use `--add-opens` or migrate to public APIs |
| Removed Nashorn | JavaScript engine removed | Use GraalJS if needed |
| Removed RMI Activation | RMI Activation removed | Not applicable to this project |
| Security Manager deprecated | For removal | Not applicable to this project |

### 4.4 New Java 17 Features to Adopt

| Feature | Description | Example |
|---------|-------------|---------|
| Records | Immutable data classes | `record Account(String id, String name) {}` |
| Sealed classes | Restricted inheritance | `sealed class Account permits CheckingAccount, SavingsAccount` |
| Pattern matching for instanceof | Simplified type checks | `if (obj instanceof String s) { use(s); }` |
| Text blocks | Multi-line strings | `"""SELECT * FROM accounts"""` |
| Switch expressions | Enhanced switch | `var result = switch(x) { case 1 -> "one"; };` |

### 4.5 Code Refactoring Opportunities

#### 4.5.1 Pattern Matching for instanceof

**Before (Java 11):**
```java
// Various files
if (obj instanceof String) {
    String s = (String) obj;
    // use s
}
```

**After (Java 17):**
```java
if (obj instanceof String s) {
    // use s directly
}
```

#### 4.5.2 Text Blocks for SQL Queries

**Before (Java 11):**
```java
// Account.java
String query = "SELECT * FROM Account " +
               "WHERE Username = '" + username + "' " +
               "AND Password = '" + password + "'";
```

**After (Java 17 with PreparedStatement):**
```java
String query = """
    SELECT * FROM Account
    WHERE Username = ?
    AND Password = ?
    """;
PreparedStatement pstmt = conn.prepareStatement(query);
pstmt.setString(1, username);
pstmt.setString(2, password);
```

#### 4.5.3 Records for Data Transfer Objects

**Before (Java 11):**
```java
// New DTO class
public class AccountDTO {
    private final String accountNumber;
    private final String customerName;
    private final double balance;
    
    public AccountDTO(String accountNumber, String customerName, double balance) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.balance = balance;
    }
    
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerName() { return customerName; }
    public double getBalance() { return balance; }
    
    @Override
    public boolean equals(Object o) { /* ... */ }
    @Override
    public int hashCode() { /* ... */ }
    @Override
    public String toString() { /* ... */ }
}
```

**After (Java 17):**
```java
public record AccountDTO(String accountNumber, String customerName, double balance) {}
```

### 4.6 Maven Configuration for Java 17

```xml
<!-- pom.xml -->
<project>
    <properties>
        <java.version>17</java.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
    </properties>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <release>17</release>
                    <compilerArgs>
                        <arg>--enable-preview</arg> <!-- Optional: for preview features -->
                    </compilerArgs>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### 4.7 Verification Steps

```bash
# 1. Compile with Java 17
mvn clean compile

# 2. Run tests
mvn test

# 3. Check for illegal reflective access
java --illegal-access=warn -jar target/app.jar

# 4. Verify no internal API usage
jdeps --jdk-internals target/app.jar

# 5. Package and deploy
mvn package
```

---

## 5. Phase 3: Java 17 to Java 21

### 5.1 Overview

| Attribute | Value |
|-----------|-------|
| Duration | 2 weeks |
| Risk Level | LOW |
| Key Changes | Virtual threads, sequenced collections, pattern matching enhancements |

### 5.2 Pre-Upgrade Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA 21 PRE-UPGRADE CHECKLIST                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

Environment Setup:
[ ] Download and install JDK 21 (Amazon Corretto, Eclipse Temurin, or Oracle)
[ ] Update JAVA_HOME environment variable
[ ] Verify installation: java -version shows 21.x.x
[ ] Update IDE to support Java 21 (IntelliJ 2023.2+, Eclipse 2023-09+)

Build Configuration:
[ ] Update pom.xml to Java 21 source/target
[ ] Update maven-compiler-plugin configuration
[ ] Review and update any JVM arguments

Dependency Verification:
[ ] Update JDBC driver to Java 21 compatible version (mssql-jdbc 12.6.x)
[ ] Verify servlet container compatibility (Tomcat 10.1.x for jakarta.servlet)
[ ] Update all third-party libraries to Java 21 compatible versions
```

### 5.3 New Java 21 Features to Adopt

| Feature | Description | Example |
|---------|-------------|---------|
| Virtual threads | Lightweight threads | `Thread.startVirtualThread(() -> task())` |
| Sequenced collections | Ordered collection access | `list.getFirst()`, `list.getLast()` |
| Record patterns | Deconstruct records | `if (obj instanceof Point(int x, int y))` |
| Pattern matching for switch | Enhanced switch patterns | `switch(obj) { case String s -> ... }` |
| String templates (Preview) | Embedded expressions | `STR."Hello \{name}"` |

### 5.4 Code Refactoring Opportunities

#### 5.4.1 Virtual Threads for Database Operations

**Before (Java 17):**
```java
// Traditional thread pool for concurrent operations
ExecutorService executor = Executors.newFixedThreadPool(10);
executor.submit(() -> {
    // Database operation
});
```

**After (Java 21):**
```java
// Virtual threads for better scalability
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    executor.submit(() -> {
        // Database operation - no thread pool sizing needed
    });
}
```

#### 5.4.2 Sequenced Collections

**Before (Java 17):**
```java
// Getting first/last elements
List<Transaction> transactions = getTransactions();
Transaction first = transactions.get(0);
Transaction last = transactions.get(transactions.size() - 1);
```

**After (Java 21):**
```java
List<Transaction> transactions = getTransactions();
Transaction first = transactions.getFirst();
Transaction last = transactions.getLast();
```

#### 5.4.3 Pattern Matching for Switch

**Before (Java 17):**
```java
// Account type handling
public void processAccount(Object account) {
    if (account instanceof CheckingAccount) {
        CheckingAccount ca = (CheckingAccount) account;
        processChecking(ca);
    } else if (account instanceof SavingsAccount) {
        SavingsAccount sa = (SavingsAccount) account;
        processSavings(sa);
    } else {
        throw new IllegalArgumentException("Unknown account type");
    }
}
```

**After (Java 21):**
```java
public void processAccount(Object account) {
    switch (account) {
        case CheckingAccount ca -> processChecking(ca);
        case SavingsAccount sa -> processSavings(sa);
        case null -> throw new NullPointerException("Account cannot be null");
        default -> throw new IllegalArgumentException("Unknown account type");
    }
}
```

### 5.5 Maven Configuration for Java 21

```xml
<!-- pom.xml -->
<project>
    <properties>
        <java.version>21</java.version>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
    </properties>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.12.1</version>
                <configuration>
                    <release>21</release>
                </configuration>
            </plugin>
        </plugins>
    </build>
    
    <dependencies>
        <!-- Updated JDBC driver for Java 21 -->
        <dependency>
            <groupId>com.microsoft.sqlserver</groupId>
            <artifactId>mssql-jdbc</artifactId>
            <version>12.6.1.jre11</version>
        </dependency>
    </dependencies>
</project>
```

### 5.6 Verification Steps

```bash
# 1. Compile with Java 21
mvn clean compile

# 2. Run tests
mvn test

# 3. Verify virtual thread support
java -Djdk.virtualThreadScheduler.parallelism=1 -jar target/app.jar

# 4. Check for any remaining deprecations
mvn compile -Xlint:deprecation

# 5. Performance baseline comparison
# Run load tests and compare with Java 17 baseline

# 6. Package and deploy to Tomcat 10.1.x
mvn package
```

---

## 6. Jakarta Namespace Migration

### 6.1 Overview

The migration from `javax.servlet` to `jakarta.servlet` is required for Java 21 with modern servlet containers.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    NAMESPACE MIGRATION                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    javax.servlet.*                              jakarta.servlet.*
    ═══════════════                              ═════════════════

    javax.servlet.http.HttpServlet       ──►    jakarta.servlet.http.HttpServlet
    javax.servlet.http.HttpServletRequest ──►   jakarta.servlet.http.HttpServletRequest
    javax.servlet.http.HttpServletResponse ──►  jakarta.servlet.http.HttpServletResponse
    javax.servlet.http.HttpSession       ──►    jakarta.servlet.http.HttpSession
    javax.servlet.ServletException       ──►    jakarta.servlet.ServletException
    javax.servlet.RequestDispatcher      ──►    jakarta.servlet.RequestDispatcher

    Servlet Container:
    ──────────────────
    Tomcat 9.x (javax.servlet)           ──►    Tomcat 10.1.x (jakarta.servlet)
```

### 6.2 Migration Steps

#### 6.2.1 Update Import Statements

**Before:**
```java
// LoginServlet.java
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
```

**After:**
```java
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
```

#### 6.2.2 Update web.xml

**Before:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee
                             http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd"
         version="4.0">
```

**After:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee
                             https://jakarta.ee/xml/ns/jakartaee/web-app_6_0.xsd"
         version="6.0">
```

#### 6.2.3 Update Maven Dependencies

```xml
<!-- Before (javax) -->
<dependency>
    <groupId>javax.servlet</groupId>
    <artifactId>javax.servlet-api</artifactId>
    <version>4.0.1</version>
    <scope>provided</scope>
</dependency>

<!-- After (jakarta) -->
<dependency>
    <groupId>jakarta.servlet</groupId>
    <artifactId>jakarta.servlet-api</artifactId>
    <version>6.0.0</version>
    <scope>provided</scope>
</dependency>
```

### 6.3 Automated Migration Tool

Use Eclipse Transformer for automated migration:

```bash
# Download Eclipse Transformer
wget https://repo1.maven.org/maven2/org/eclipse/transformer/org.eclipse.transformer.cli/0.5.0/org.eclipse.transformer.cli-0.5.0.jar

# Transform WAR file
java -jar org.eclipse.transformer.cli-0.5.0.jar \
    input.war output.war \
    -tr jakarta-renames.properties
```

---

## 7. Upgrade Verification Matrix

### 7.1 Test Cases by Java Version

| Test Category | Java 11 | Java 17 | Java 21 |
|---------------|---------|---------|---------|
| Compilation | Must pass | Must pass | Must pass |
| Unit tests | Must pass | Must pass | Must pass |
| Integration tests | Must pass | Must pass | Must pass |
| Deprecation warnings | 0 critical | 0 critical | 0 critical |
| Performance baseline | Within 10% | Within 10% | Within 10% |
| Security scan | Pass | Pass | Pass |

### 7.2 Functional Test Checklist

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    FUNCTIONAL VERIFICATION CHECKLIST                                 │
└─────────────────────────────────────────────────────────────────────────────────────┘

Authentication:
[ ] User login with valid credentials
[ ] User login with invalid credentials (error handling)
[ ] User registration (sign up)
[ ] Password change

Account Operations:
[ ] View account overview (checking + savings balances)
[ ] Open new checking account
[ ] Open new savings account
[ ] Deposit to checking account
[ ] Deposit to savings account
[ ] Withdraw from checking account
[ ] Withdraw from savings account (with balance validation)
[ ] Transfer between accounts

Transaction History:
[ ] Search transactions by date range
[ ] View transaction details

Error Handling:
[ ] Database connection failure handling
[ ] Invalid input handling
[ ] Insufficient balance handling
```

---

## 8. Rollback Procedures

### 8.1 Rollback Strategy by Phase

| Phase | Rollback Complexity | Procedure |
|-------|---------------------|-----------|
| Java 8 → 11 | LOW | Revert pom.xml, redeploy to Tomcat 9.x |
| Java 11 → 17 | LOW | Revert pom.xml, redeploy |
| Java 17 → 21 | MEDIUM | Revert pom.xml, revert jakarta→javax, redeploy to Tomcat 9.x |

### 8.2 Rollback Checklist

```bash
# 1. Stop application server
sudo systemctl stop tomcat

# 2. Restore previous WAR file
cp /backup/app-java{previous}.war /opt/tomcat/webapps/app.war

# 3. Restore previous pom.xml
git checkout HEAD~1 -- pom.xml

# 4. If rolling back from Java 21 to 17, restore javax imports
git checkout HEAD~1 -- src/main/java/**/*.java

# 5. Rebuild with previous Java version
export JAVA_HOME=/usr/lib/jvm/java-{previous}-openjdk
mvn clean package

# 6. Deploy and restart
cp target/app.war /opt/tomcat/webapps/
sudo systemctl start tomcat

# 7. Verify functionality
curl -I http://localhost:8080/app/
```

---

## 9. Timeline Summary

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    JAVA UPGRADE TIMELINE                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Week 7          Week 8          Week 9          Week 10         Week 11         Week 12
    ┌───────────────────────────────────────────────────────────────────────────────────┐
    │ Java 8 → 11   │ Java 11 → 17  │ Java 17 → 21  │ Jakarta       │ Testing &     │
    │               │               │               │ Migration     │ Stabilization │
    │ ▪ Deprecated  │ ▪ Records     │ ▪ Virtual     │ ▪ javax→      │ ▪ Performance │
    │   API removal │ ▪ Pattern     │   threads     │   jakarta     │ ▪ Security    │
    │ ▪ Generics    │   matching    │ ▪ Sequenced   │ ▪ Tomcat      │ ▪ Bug fixes   │
    │ ▪ var keyword │ ▪ Text blocks │   collections │   10.1.x      │ ▪ Release     │
    └───────────────────────────────────────────────────────────────────────────────────┘
          │               │               │               │               │
          ▼               ▼               ▼               ▼               ▼
       Checkpoint      Checkpoint      Checkpoint      Checkpoint      Release
         Gate 1          Gate 2          Gate 3          Gate 4         R3.0.0
```

---

## 10. Appendix

### 10.1 JDK Distribution Recommendations

| Distribution | License | Support | Recommendation |
|--------------|---------|---------|----------------|
| Amazon Corretto | Free | LTS | Recommended for production |
| Eclipse Temurin | Free | LTS | Recommended for development |
| Oracle JDK | Commercial | LTS | If Oracle support required |
| Azul Zulu | Free/Commercial | LTS | Alternative option |

### 10.2 Related Documents

| Document | Purpose |
|----------|---------|
| UPGRADE_ASSESSMENT_REPORT.md | Initial assessment |
| INCREMENTAL_UPGRADE_PLAN.md | Wave planning |
| SPRING_BOOT_MIGRATION.md | Spring Boot migration details |
| BUILD_TOOL_UPGRADE.md | Maven setup details |

### 10.3 References

- [Oracle Java SE Support Roadmap](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)
- [JEP Index](https://openjdk.org/jeps/0)
- [Jakarta EE Migration Guide](https://jakarta.ee/resources/jakarta-ee-9-migration-guide/)
- [Eclipse Transformer](https://projects.eclipse.org/projects/technology.transformer)

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** Before Wave 3  
**Status:** Approved
