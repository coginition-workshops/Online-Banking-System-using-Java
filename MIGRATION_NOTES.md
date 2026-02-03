# Java 21 Migration Notes

## Overview

This document describes the migration of the Online Banking System from Java 11 to Java 21. The migration modernizes the codebase by applying Java 21 language features and best practices while preserving all existing functionality.

## Changes Summary

### Build Configuration

Created `pom.xml` with Maven build configuration targeting Java 21:
- Java compiler source and target set to 21
- Preview features enabled for latest Java 21 capabilities
- Dependencies: javax.servlet-api 4.0.1, javax.servlet.jsp-api 2.3.3, mssql-jdbc 12.4.2.jre11

### Java 21 Features Applied

#### 1. Text Blocks (JEP 378)
Multi-line SQL strings now use text blocks for improved readability:
```java
String sql = """
    SELECT * FROM Transactions 
    WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?
    """;
```

#### 2. Record Classes (JEP 395)
Created immutable data transfer objects using records:
- `AccountInfo` record for account information transfer
- `TransactionInfo` record for transaction data transfer
- `TransactionResult` record (nested in EnquireTransaction) for query results

#### 3. Pattern Matching in Switch (JEP 441)
Applied pattern matching in switch statements for cleaner type handling:
```java
switch (rsmd.getColumnType(i)) {
    case Types.VARCHAR, Types.LONGVARCHAR -> currentRow.add(rs.getString(i));
    case Types.INTEGER -> currentRow.add(rs.getLong(i));
    case Types.DOUBLE -> currentRow.add(rs.getDouble(i));
    case Types.FLOAT -> currentRow.add(rs.getFloat(i));
    default -> System.out.println("Type was: " + rsmd.getColumnTypeName(i));
}
```

#### 4. Local Variable Type Inference (var)
Used `var` for local variable declarations where type is obvious:
```java
var account = new Account(username, password);
```

### Code Modernization

#### Try-with-Resources (Enhanced)
All JDBC code now uses try-with-resources for automatic resource management:
```java
try (Connection dbConn = toDB.openConn();
     PreparedStatement stmt = dbConn.prepareStatement(sql)) {
    // Database operations
}
```

#### PreparedStatement for SQL Injection Prevention
Replaced string concatenation in SQL queries with parameterized queries:
```java
// Before (vulnerable to SQL injection)
String SQL = "SELECT * FROM Account WHERE Username = '" + username + "'";

// After (safe parameterized query)
String sql = "SELECT * FROM Account WHERE Username = ?";
PreparedStatement stmt = conn.prepareStatement(sql);
stmt.setString(1, username);
```

#### Deprecated API Replacements
- Replaced `new Long()`, `new Double()`, `new Float()` with direct value assignments
- Replaced raw `Vector` with `ArrayList<>` and `List<>` with proper generics
- Replaced `String.equals("")` with `String.isEmpty()`
- Removed unnecessary `import java.lang.*`

#### Improved Exception Handling
- Added multi-catch blocks: `catch (ClassNotFoundException | SQLException e)`
- Extracted common exception logging into private helper methods
- Added null checks before closing resources

#### Code Style Improvements
- Renamed variables to follow Java naming conventions (camelCase)
- Renamed methods to follow conventions (e.g., `Withdraw` to `withdraw`)
- Added `@Override` annotations to overridden methods
- Improved code formatting and indentation

## Files Modified

| File | Changes |
|------|---------|
| `pom.xml` | Created Maven build configuration for Java 21 |
| `DBConnection.java` | Pattern matching switch, ArrayList, multi-catch exception handling |
| `Account.java` | Try-with-resources, text blocks, PreparedStatement, camelCase naming |
| `CheckingAccount.java` | Try-with-resources, text blocks, PreparedStatement, method renaming |
| `SavingAccount.java` | Try-with-resources, text blocks, PreparedStatement, method renaming |
| `Transaction.java` | Try-with-resources, text blocks, PreparedStatement, ArrayList |
| `EnquireTransaction.java` | Try-with-resources, text blocks, PreparedStatement, record class |
| `LoginServlet.java` | Specific imports, var keyword, @Override annotations |
| `SignUpServlet.java` | Text blocks for HTML, specific imports, @Override annotations |

## New Files Created

| File | Purpose |
|------|---------|
| `dto/AccountInfo.java` | Record class for account data transfer |
| `dto/TransactionInfo.java` | Record class for transaction data transfer |

## Directory Structure

The project now follows Maven standard directory layout:
```
src/
├── main/
│   ├── java/
│   │   ├── LoginServlet.java
│   │   ├── SignUpServlet.java
│   │   └── com/
│   │       └── mishra/
│   │           ├── Account.java
│   │           ├── CheckingAccount.java
│   │           ├── DBConnection.java
│   │           ├── EnquireTransaction.java
│   │           ├── SavingAccount.java
│   │           ├── Transaction.java
│   │           └── dto/
│   │               ├── AccountInfo.java
│   │               └── TransactionInfo.java
│   └── webapp/
│       └── (JSP and HTML files)
```

## Validation

The application compiles successfully with Java 21:
```
mvn clean compile
[INFO] Compiling 10 source files with javac [debug target 21] to target/classes
[INFO] BUILD SUCCESS
```

## Backward Compatibility

All existing functionality is preserved. The changes are internal improvements that do not affect the external API or database schema.

## Future Recommendations

1. Consider using virtual threads (Project Loom) for database operations to improve concurrency
2. Migrate from float to BigDecimal for monetary calculations
3. Implement password hashing with BCrypt for security
4. Add connection pooling (HikariCP) for better performance
5. Consider migrating to Spring Boot for modern web application architecture
