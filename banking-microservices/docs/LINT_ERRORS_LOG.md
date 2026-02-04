# Lint and Build Errors Log

This document records common lint and build errors encountered during the PostgreSQL migration project.

## Build Session: 2026-02-03

### Error 1: Missing Flyway PostgreSQL Dependency Version

**Error Message:**
```
[ERROR] 'dependencies.dependency.version' for org.flywaydb:flyway-database-postgresql:jar is missing.
```

**Affected Files:**
- account-service/pom.xml (line 53)
- banking-service/pom.xml (line 49)
- transaction-service/pom.xml (line 49)

**Root Cause:**
The `flyway-database-postgresql` dependency was declared in child modules without specifying a version, and the parent POM's dependency management section did not include this artifact.

**Solution:**
Added Flyway version property and dependency management entries in the parent pom.xml:
```xml
<properties>
    <flyway.version>10.7.1</flyway.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
            <version>${flyway.version}</version>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-database-postgresql</artifactId>
            <version>${flyway.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**Prevention:**
Always ensure all dependencies used in child modules are either:
1. Managed by Spring Boot parent (check spring-boot-dependencies BOM)
2. Explicitly declared in parent's dependencyManagement section

---

## Common Mistakes Reference

### 1. Dependency Version Management
- **Mistake**: Declaring dependencies in child modules without versions when not managed by parent
- **Fix**: Add version to dependencyManagement in parent POM

### 2. Float for Monetary Values
- **Mistake**: Using `float` or `double` for money (causes precision issues)
- **Fix**: Use `BigDecimal` in Java and `NUMERIC(19,4)` in PostgreSQL

### 3. Plaintext Passwords
- **Mistake**: Storing passwords as plaintext
- **Fix**: Use BCrypt hashing with VARCHAR(255) column size

### 4. String Concatenation in SQL
- **Mistake**: Building SQL queries with string concatenation (SQL injection risk)
- **Fix**: Use Spring Data JPA with parameterized queries

### 5. VARCHAR for Dates
- **Mistake**: Using VARCHAR to store dates/times
- **Fix**: Use `TIMESTAMP WITH TIME ZONE` in PostgreSQL and `OffsetDateTime` in Java

### 6. Sequential/Predictable IDs
- **Mistake**: Using sequential integers or user-provided strings as primary keys
- **Fix**: Use UUID for better security and distribution

---

## Build Success Summary

After fixing the Flyway dependency issue, all modules compiled successfully:

```
[INFO] Reactor Summary for Online Banking System 1.0.0-SNAPSHOT:
[INFO] 
[INFO] Online Banking System .............................. SUCCESS
[INFO] Common Module ...................................... SUCCESS
[INFO] Account Service .................................... SUCCESS
[INFO] Banking Service .................................... SUCCESS
[INFO] Transaction Service ................................ SUCCESS
[INFO] API Gateway ........................................ SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
```
