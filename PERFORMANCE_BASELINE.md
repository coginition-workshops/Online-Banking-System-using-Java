# Performance Baseline Report
## Online Banking System

**Document Version:** 1.0  
**Date:** January 30, 2026  
**Author:** Architecture Team  
**Repository:** Cognition-Partner-Workshops/Online-Banking-System-using-Java

---

## Executive Summary

This document establishes the performance baseline for the Online Banking System prior to modernization. It documents current performance characteristics, identifies bottlenecks, and provides benchmarks for comparison after the upgrade. The analysis covers response times, throughput, memory usage, database performance, and scalability metrics.

---

## 1. Current Performance Profile

### 1.1 System Overview

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CURRENT SYSTEM PERFORMANCE PROFILE                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Architecture Type:      Monolithic Servlet/JSP Application
    Database:               Microsoft SQL Server (local instance)
    Connection Pattern:     Connection-per-request (no pooling)
    Session Management:     URL parameters (stateless)
    Caching:                None
    Load Balancing:         None (single instance)
    
    
    Performance Characteristics:
    ────────────────────────────
    
    Characteristic              Current State           Impact
    ─────────────────────────────────────────────────────────────────
    Connection Pooling          Not implemented         HIGH (latency)
    Prepared Statements         Not used                HIGH (security + perf)
    Query Optimization          None                    MEDIUM
    Index Usage                 Unknown                 MEDIUM
    Caching Layer               None                    MEDIUM
    Async Processing            None                    LOW
```

### 1.2 Estimated Response Times

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ESTIMATED RESPONSE TIMES (BASELINE)                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Note: These are estimated values based on code analysis.
    Actual measurements should be taken in a test environment.
    
    
    Operation                   Estimated Time    Components
    ─────────────────────────────────────────────────────────────────────────────────
    
    Authentication (Login)
    ──────────────────────
    - Connection establishment      50-100ms      JDBC connection creation
    - Query execution               10-50ms       SELECT with string concat
    - Password comparison           1-5ms         Plaintext comparison
    - Response generation           5-10ms        Redirect to JSP
    ─────────────────────────────────────────────
    Total:                          66-165ms
    
    
    Account Overview
    ────────────────
    - Connection establishment      50-100ms      JDBC connection creation
    - Checking balance query        10-30ms       SELECT query
    - Savings balance query         10-30ms       SELECT query
    - JSP rendering                 20-50ms       HTML generation
    ─────────────────────────────────────────────
    Total:                          90-210ms
    
    
    Deposit Operation
    ─────────────────
    - Connection establishment      50-100ms      JDBC connection creation
    - Balance query                 10-30ms       SELECT current balance
    - Balance update                10-30ms       UPDATE with new balance
    - Transaction record            10-30ms       INSERT transaction
    - JSP rendering                 20-50ms       Confirmation page
    ─────────────────────────────────────────────
    Total:                          100-240ms
    
    
    Withdraw Operation
    ──────────────────
    - Connection establishment      50-100ms      JDBC connection creation
    - Balance query                 10-30ms       SELECT current balance
    - Balance validation            1-5ms         Check sufficient funds
    - Balance update                10-30ms       UPDATE with new balance
    - Transaction record            10-30ms       INSERT transaction
    - JSP rendering                 20-50ms       Confirmation page
    ─────────────────────────────────────────────
    Total:                          101-245ms
    
    
    Transfer Operation
    ──────────────────
    - Connection establishment      50-100ms      JDBC connection creation
    - Source balance query          10-30ms       SELECT source balance
    - Balance validation            1-5ms         Check sufficient funds
    - Source balance update         10-30ms       UPDATE source account
    - Dest balance query            10-30ms       SELECT dest balance
    - Dest balance update           10-30ms       UPDATE dest account
    - Transaction record            10-30ms       INSERT transaction
    - JSP rendering                 20-50ms       Confirmation page
    ─────────────────────────────────────────────
    Total:                          121-305ms
    
    
    Transaction Inquiry
    ───────────────────
    - Connection establishment      50-100ms      JDBC connection creation
    - Transaction query             20-100ms      SELECT with date range
    - Result processing             10-50ms       Vector population
    - JSP rendering                 30-100ms      Table generation
    ─────────────────────────────────────────────
    Total:                          110-350ms
```

### 1.3 Response Time Distribution

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    RESPONSE TIME DISTRIBUTION (ESTIMATED)                            │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Percentile Analysis:
    ────────────────────
    
    Operation           P50 (ms)    P90 (ms)    P99 (ms)    Max (ms)
    ─────────────────────────────────────────────────────────────────
    Login               100         150         200         500
    Account Overview    130         180         250         600
    Deposit             150         200         280         700
    Withdraw            155         210         290         750
    Transfer            200         270         350         900
    Transaction Inquiry 200         300         450         1000
    
    
    Response Time Breakdown (Average):
    ──────────────────────────────────
    
    Component                   Time (ms)    Percentage
    ─────────────────────────────────────────────────────
    Connection Creation         75           45%
    Query Execution             40           24%
    Business Logic              10           6%
    JSP Rendering               35           21%
    Network/Other               7            4%
    ─────────────────────────────────────────────────────
    Total                       167          100%
    
    
    Visual Distribution:
    ────────────────────
    
    Connection Creation  ████████████████████████████████████████████░░░░░  45%
    Query Execution      ████████████████████████░░░░░░░░░░░░░░░░░░░░░░░░░  24%
    JSP Rendering        █████████████████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░  21%
    Business Logic       ██████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  6%
    Network/Other        ████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  4%
```

---

## 2. Database Performance Analysis

### 2.1 Query Performance

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    DATABASE QUERY PERFORMANCE ANALYSIS                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current Query Patterns:
    ───────────────────────
    
    1. Account Lookup (Login)
       ───────────────────────
       Query: SELECT * FROM Account WHERE Username='<user>'
       
       Issues:
       - String concatenation (SQL injection risk)
       - SELECT * instead of specific columns
       - No prepared statement caching
       
       Estimated Cost: 10-50ms
       
       Optimized Query:
       ```sql
       SELECT Username, Password, Name 
       FROM Account 
       WHERE Username = ?
       ```
       Expected Improvement: 20-40%
    
    
    2. Balance Query (Checking)
       ─────────────────────────
       Query: SELECT * FROM CheckingAccount WHERE CustomerID='<id>'
       
       Issues:
       - SELECT * retrieves unnecessary columns
       - No index verification on CustomerID
       
       Estimated Cost: 10-30ms
       
       Optimized Query:
       ```sql
       SELECT CheckingAccountNumber, Balance 
       FROM CheckingAccount 
       WHERE CustomerID = ?
       ```
       Expected Improvement: 15-30%
    
    
    3. Transaction Search
       ────────────────────
       Query: SELECT * FROM Transactions 
              WHERE CustomerID='<id>' 
              AND TransactionDate BETWEEN '<start>' AND '<end>'
       
       Issues:
       - String-based date comparison
       - No composite index on (CustomerID, TransactionDate)
       - Full table scan possible
       
       Estimated Cost: 20-100ms (grows with data)
       
       Optimized Query:
       ```sql
       SELECT TransactionNumber, TransactionAmount, TransactionType,
              TransactionDate, TransactionTime, FromAccount, ToAccount
       FROM Transactions
       WHERE CustomerID = ?
         AND TransactionDate BETWEEN ? AND ?
       ORDER BY TransactionDate DESC, TransactionTime DESC
       ```
       Expected Improvement: 40-60% (with proper indexing)
```

### 2.2 Index Recommendations

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    INDEX RECOMMENDATIONS                                             │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current Indexes (Assumed):
    ──────────────────────────
    - Account.Username (Primary Key)
    - CheckingAccount.CheckingAccountNumber (Primary Key)
    - SavingsAccount.SavingsAccountNumber (Primary Key)
    - Transactions.TransactionNumber (Primary Key)
    
    
    Recommended Additional Indexes:
    ───────────────────────────────
    
    1. CheckingAccount Customer Lookup
       ────────────────────────────────
       ```sql
       CREATE INDEX IX_CheckingAccount_CustomerID 
       ON CheckingAccount(CustomerID)
       INCLUDE (Balance);
       ```
       Impact: Faster balance lookups
       Expected Improvement: 20-40%
    
    2. SavingsAccount Customer Lookup
       ───────────────────────────────
       ```sql
       CREATE INDEX IX_SavingsAccount_CustomerID 
       ON SavingsAccount(CustomerID)
       INCLUDE (Balance, InterestRate);
       ```
       Impact: Faster balance lookups
       Expected Improvement: 20-40%
    
    3. Transaction History Query
       ──────────────────────────
       ```sql
       CREATE INDEX IX_Transactions_CustomerDate 
       ON Transactions(CustomerID, TransactionDate)
       INCLUDE (TransactionNumber, TransactionAmount, TransactionType, 
                TransactionTime, FromAccount, ToAccount);
       ```
       Impact: Faster transaction history queries
       Expected Improvement: 50-70%
    
    4. Transaction Date Range
       ───────────────────────
       ```sql
       CREATE INDEX IX_Transactions_Date 
       ON Transactions(TransactionDate, TransactionTime);
       ```
       Impact: Faster date-based reporting
       Expected Improvement: 30-50%
```

### 2.3 Connection Pool Analysis

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    CONNECTION POOL ANALYSIS                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current State: No Connection Pooling
    ────────────────────────────────────
    
    Each request:
    1. Creates new JDBC connection (50-100ms)
    2. Executes queries
    3. Closes connection
    
    Problems:
    - High latency per request
    - Resource exhaustion under load
    - No connection reuse
    - TCP handshake overhead
    
    
    Connection Pool Recommendation (HikariCP):
    ──────────────────────────────────────────
    
    Configuration:
    ```properties
    # HikariCP Configuration
    spring.datasource.hikari.minimum-idle=5
    spring.datasource.hikari.maximum-pool-size=20
    spring.datasource.hikari.idle-timeout=300000
    spring.datasource.hikari.pool-name=BankingHikariCP
    spring.datasource.hikari.max-lifetime=1200000
    spring.datasource.hikari.connection-timeout=20000
    spring.datasource.hikari.leak-detection-threshold=15000
    ```
    
    
    Pool Sizing Formula:
    ────────────────────
    
    connections = ((core_count * 2) + effective_spindle_count)
    
    For typical server (4 cores, SSD):
    connections = (4 * 2) + 1 = 9 (minimum)
    
    Recommended: 10-20 connections for this application
    
    
    Expected Performance Improvement:
    ─────────────────────────────────
    
    Metric                  Without Pool    With Pool    Improvement
    ─────────────────────────────────────────────────────────────────
    Connection Time         50-100ms        1-5ms        95%+
    Requests/Second         10-20           100-200      10x
    Resource Usage          High            Low          80%
    Under Load Stability    Poor            Good         Significant
```

---

## 3. Memory Performance Analysis

### 3.1 Memory Usage Profile

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MEMORY USAGE PROFILE (ESTIMATED)                                  │
└─────────────────────────────────────────────────────────────────────────────────────┘

    JVM Memory Configuration (Typical):
    ────────────────────────────────────
    
    Parameter               Current (Assumed)    Recommended
    ─────────────────────────────────────────────────────────
    Initial Heap (-Xms)     256MB               512MB
    Maximum Heap (-Xmx)     512MB               2GB
    Metaspace               Unlimited           256MB
    Stack Size              1MB                 1MB
    
    
    Memory Distribution (Estimated):
    ─────────────────────────────────
    
    Component               Memory (MB)    Percentage
    ─────────────────────────────────────────────────
    JVM Overhead            50-100         15%
    Servlet Container       100-150        25%
    Application Code        20-50          8%
    JDBC Connections        50-100         15%
    Session Data            0 (stateless)  0%
    Request Processing      50-100         15%
    GC Overhead             50-100         15%
    Buffer/Cache            30-50          7%
    ─────────────────────────────────────────────────
    Total                   350-650MB      100%
    
    
    Memory Leak Risks:
    ──────────────────
    
    Risk                    Location                Severity
    ─────────────────────────────────────────────────────────
    Unclosed Connections    DBConnection.java       HIGH
    Unclosed Statements     All DB operations       HIGH
    Unclosed ResultSets     All DB operations       HIGH
    Vector Growth           Transaction.java        MEDIUM
    String Concatenation    SQL queries             LOW
```

### 3.2 Garbage Collection Analysis

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    GARBAGE COLLECTION ANALYSIS                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Current GC Behavior (Estimated):
    ─────────────────────────────────
    
    GC Type                 Frequency       Duration    Impact
    ─────────────────────────────────────────────────────────────
    Minor GC (Young Gen)    Every 30-60s    10-50ms     Low
    Major GC (Old Gen)      Every 5-10min   100-500ms   Medium
    Full GC                 Rare            500-2000ms  High
    
    
    GC Pressure Sources:
    ────────────────────
    
    1. String Concatenation in SQL
       ────────────────────────────
       ```java
       // Creates multiple String objects
       String query = "SELECT * FROM Account WHERE Username='" + username + "'";
       ```
       Impact: Increased Young Gen pressure
       Solution: Use PreparedStatement with parameters
    
    2. Vector Usage
       ─────────────
       ```java
       // Vector grows dynamically, creates garbage
       Vector results = new Vector();
       while (rs.next()) {
           results.add(getNextRow(rs, rsmd));
       }
       ```
       Impact: Object allocation overhead
       Solution: Use ArrayList with initial capacity
    
    3. Connection Objects
       ───────────────────
       Each request creates/destroys Connection, Statement, ResultSet
       Impact: High object churn
       Solution: Connection pooling
    
    
    Recommended GC Configuration (Java 21):
    ───────────────────────────────────────
    
    ```bash
    # G1GC (default in Java 9+)
    java -XX:+UseG1GC \
         -XX:MaxGCPauseMillis=200 \
         -XX:G1HeapRegionSize=16m \
         -XX:InitiatingHeapOccupancyPercent=45 \
         -Xms512m \
         -Xmx2g \
         -jar banking-app.jar
    
    # Or ZGC for low latency (Java 15+)
    java -XX:+UseZGC \
         -XX:+ZGenerational \
         -Xms512m \
         -Xmx2g \
         -jar banking-app.jar
    ```
```

### 3.3 Memory Optimization Recommendations

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    MEMORY OPTIMIZATION RECOMMENDATIONS                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    1. Use try-with-resources
       ──────────────────────
       Before:
       ```java
       Connection conn = null;
       try {
           conn = ToDB.openConn();
           // use connection
       } finally {
           if (conn != null) conn.close();
       }
       ```
       
       After:
       ```java
       try (Connection conn = dataSource.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
           // use connection
       } // auto-closed
       ```
       
       Impact: Prevents connection leaks
    
    2. Use StringBuilder for String Building
       ──────────────────────────────────────
       Before:
       ```java
       String html = "<table>";
       for (Transaction tx : transactions) {
           html += "<tr><td>" + tx.getAmount() + "</td></tr>";
       }
       html += "</table>";
       ```
       
       After:
       ```java
       StringBuilder html = new StringBuilder("<table>");
       for (Transaction tx : transactions) {
           html.append("<tr><td>").append(tx.getAmount()).append("</td></tr>");
       }
       html.append("</table>");
       ```
       
       Impact: Reduces String object creation by 90%+
    
    3. Pre-size Collections
       ─────────────────────
       Before:
       ```java
       Vector results = new Vector();
       ```
       
       After:
       ```java
       List<TransactionDTO> results = new ArrayList<>(expectedSize);
       ```
       
       Impact: Reduces array copying during growth
```

---

## 4. Throughput Analysis

### 4.1 Current Throughput Estimates

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    THROUGHPUT ANALYSIS                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Single Instance Throughput (Estimated):
    ────────────────────────────────────────
    
    Scenario                    Requests/Second    Limiting Factor
    ─────────────────────────────────────────────────────────────────
    Login only                  6-10               Connection creation
    Account Overview only       5-8                Connection creation
    Mixed operations            4-7                Connection creation
    Transaction heavy           3-5                Query execution
    
    
    Throughput Calculation:
    ───────────────────────
    
    Average response time: 167ms
    Single thread throughput: 1000ms / 167ms = ~6 requests/second
    
    With 10 concurrent threads:
    Theoretical: 60 requests/second
    Actual (no pooling): ~20 requests/second (connection contention)
    
    
    Bottleneck Analysis:
    ────────────────────
    
    Bottleneck               Impact    Solution
    ─────────────────────────────────────────────────────────────────
    Connection creation      HIGH      Connection pooling
    No prepared statements   MEDIUM    Use PreparedStatement
    Synchronous I/O          MEDIUM    Async processing
    No caching               LOW       Add caching layer
    Single instance          LOW       Horizontal scaling
```

### 4.2 Scalability Analysis

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SCALABILITY ANALYSIS                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Vertical Scaling (Current Architecture):
    ─────────────────────────────────────────
    
    CPU Cores    Expected Throughput    Efficiency
    ─────────────────────────────────────────────────
    1            6 req/s                100%
    2            10 req/s               83%
    4            15 req/s               63%
    8            20 req/s               42%
    
    Note: Diminishing returns due to connection contention
    
    
    Horizontal Scaling (Not Currently Supported):
    ──────────────────────────────────────────────
    
    Current Limitations:
    - No session externalization
    - No load balancer configuration
    - Database single point of failure
    
    Required Changes:
    - Implement proper session management
    - Add load balancer (nginx, HAProxy)
    - Consider database replication
    
    
    Projected Scalability (After Modernization):
    ─────────────────────────────────────────────
    
    Instances    Expected Throughput    Notes
    ─────────────────────────────────────────────────────
    1            100 req/s              With connection pool
    2            190 req/s              95% efficiency
    4            360 req/s              90% efficiency
    8            680 req/s              85% efficiency
```

### 4.3 Load Testing Recommendations

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    LOAD TESTING RECOMMENDATIONS                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Recommended Tools:
    ──────────────────
    
    1. Apache JMeter
       ───────────────
       - GUI-based test creation
       - Distributed testing support
       - Extensive reporting
       
       Test Plan:
       ```xml
       <ThreadGroup>
         <numThreads>50</numThreads>
         <rampUp>60</rampUp>
         <duration>300</duration>
       </ThreadGroup>
       ```
    
    2. Gatling
       ────────
       - Scala-based DSL
       - High performance
       - Detailed HTML reports
       
       Test Script:
       ```scala
       setUp(
         scn.inject(
           rampUsers(50).during(60.seconds),
           constantUsersPerSec(10).during(300.seconds)
         )
       ).protocols(httpProtocol)
       ```
    
    3. k6
       ───
       - JavaScript-based
       - Cloud integration
       - Modern approach
       
       Test Script:
       ```javascript
       export const options = {
         stages: [
           { duration: '1m', target: 50 },
           { duration: '5m', target: 50 },
           { duration: '1m', target: 0 },
         ],
       };
       ```
    
    
    Test Scenarios:
    ───────────────
    
    Scenario 1: Baseline
    ────────────────────
    - 10 concurrent users
    - 5 minute duration
    - Mixed operations
    - Measure: response times, throughput, errors
    
    Scenario 2: Stress Test
    ───────────────────────
    - Ramp from 10 to 100 users
    - Find breaking point
    - Measure: error rate, response degradation
    
    Scenario 3: Endurance Test
    ──────────────────────────
    - 50 concurrent users
    - 1 hour duration
    - Monitor: memory leaks, connection exhaustion
```

---

## 5. Performance Bottlenecks

### 5.1 Identified Bottlenecks

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    IDENTIFIED PERFORMANCE BOTTLENECKS                                │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Priority 1 (Critical):
    ──────────────────────
    
    1. No Connection Pooling
       ──────────────────────
       Location: DBConnection.java
       Impact: 45% of response time
       
       Current:
       ```java
       public Connection openConn() {
           Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
           return DriverManager.getConnection(url, user, password);
       }
       ```
       
       Solution: Implement HikariCP connection pool
       Expected Improvement: 40-50% response time reduction
    
    2. String Concatenation in SQL
       ────────────────────────────
       Location: All database operations
       Impact: Security + Performance
       
       Current:
       ```java
       String query = "SELECT * FROM Account WHERE Username='" + username + "'";
       ```
       
       Solution: Use PreparedStatement
       Expected Improvement: 10-20% query time reduction
    
    
    Priority 2 (High):
    ──────────────────
    
    3. No Query Result Caching
       ────────────────────────
       Location: Account lookups, balance queries
       Impact: Repeated database hits
       
       Solution: Implement caching (Caffeine/Redis)
       Expected Improvement: 30-50% for cached queries
    
    4. Inefficient Collection Usage
       ─────────────────────────────
       Location: Transaction.java (Vector usage)
       Impact: Memory allocation overhead
       
       Solution: Use ArrayList with initial capacity
       Expected Improvement: 10-15% memory reduction
    
    
    Priority 3 (Medium):
    ────────────────────
    
    5. No Index Optimization
       ──────────────────────
       Location: Database schema
       Impact: Full table scans
       
       Solution: Add recommended indexes
       Expected Improvement: 20-40% query time reduction
    
    6. JSP Compilation Overhead
       ─────────────────────────
       Location: All JSP files
       Impact: First request latency
       
       Solution: Pre-compile JSPs
       Expected Improvement: Eliminates first-request delay
```

### 5.2 Bottleneck Impact Matrix

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BOTTLENECK IMPACT MATRIX                                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Bottleneck              Response Time    Throughput    Memory    Effort
    ─────────────────────────────────────────────────────────────────────────
    No Connection Pool      HIGH             HIGH          MEDIUM    LOW
    String SQL              MEDIUM           MEDIUM        LOW       MEDIUM
    No Caching              MEDIUM           MEDIUM        LOW       MEDIUM
    Vector Usage            LOW              LOW           MEDIUM    LOW
    No Indexes              MEDIUM           MEDIUM        LOW       LOW
    JSP Compilation         LOW              LOW           LOW       LOW
    
    
    Remediation Priority:
    ─────────────────────
    
    1. Connection Pooling   - Highest ROI, lowest effort
    2. PreparedStatements   - Security + performance
    3. Database Indexes     - Quick win
    4. Caching Layer        - Medium effort, good ROI
    5. Collection Updates   - Easy refactoring
    6. JSP Pre-compilation  - Build configuration
```

---

## 6. Performance Targets

### 6.1 Target Metrics

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PERFORMANCE TARGETS (POST-MODERNIZATION)                          │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Response Time Targets:
    ──────────────────────
    
    Operation               Current (ms)    Target (ms)    Improvement
    ─────────────────────────────────────────────────────────────────────
    Login                   100-165         30-50          70%
    Account Overview        90-210          20-40          80%
    Deposit                 100-240         30-60          75%
    Withdraw                101-245         30-60          75%
    Transfer                121-305         40-80          75%
    Transaction Inquiry     110-350         50-100         70%
    
    
    Throughput Targets:
    ───────────────────
    
    Metric                  Current         Target         Improvement
    ─────────────────────────────────────────────────────────────────────
    Requests/Second         6-10            100-200        15-20x
    Concurrent Users        10-20           200-500        20-25x
    Peak Load Handling      Poor            Good           Significant
    
    
    Resource Utilization Targets:
    ─────────────────────────────
    
    Metric                  Current         Target         Notes
    ─────────────────────────────────────────────────────────────────────
    CPU Utilization         High at load    <70% at load   Headroom
    Memory Utilization      Variable        <80% of heap   Stable
    DB Connections          Unbounded       Pooled (20)    Controlled
    GC Pause Time           100-500ms       <50ms          G1GC tuned
```

### 6.2 SLA Definitions

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    SERVICE LEVEL AGREEMENT (SLA) DEFINITIONS                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Response Time SLAs:
    ────────────────────
    
    Tier        P50         P90         P99         P99.9
    ─────────────────────────────────────────────────────────
    Critical    <50ms       <100ms      <200ms      <500ms
    Standard    <100ms      <200ms      <500ms      <1000ms
    Batch       <1000ms     <2000ms     <5000ms     <10000ms
    
    
    Availability SLAs:
    ──────────────────
    
    Tier        Uptime      Downtime/Month    Downtime/Year
    ─────────────────────────────────────────────────────────
    Platinum    99.99%      4.3 minutes       52.6 minutes
    Gold        99.9%       43.2 minutes      8.76 hours
    Silver      99.5%       3.6 hours         43.8 hours
    
    Target: Gold (99.9% uptime)
    
    
    Error Rate SLAs:
    ────────────────
    
    Metric                  Target          Maximum
    ─────────────────────────────────────────────────
    HTTP 5xx Rate           <0.1%           <1%
    Transaction Failures    <0.01%          <0.1%
    Timeout Rate            <0.1%           <0.5%
```

---

## 7. Monitoring and Observability

### 7.1 Metrics to Collect

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    METRICS COLLECTION STRATEGY                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Application Metrics (Micrometer):
    ──────────────────────────────────
    
    1. HTTP Metrics
       ─────────────
       - http.server.requests (histogram)
       - http.server.requests.active (gauge)
       
    2. JVM Metrics
       ────────────
       - jvm.memory.used
       - jvm.memory.max
       - jvm.gc.pause
       - jvm.threads.live
       
    3. Database Metrics
       ─────────────────
       - hikaricp.connections.active
       - hikaricp.connections.idle
       - hikaricp.connections.pending
       - jdbc.connections.active
       
    4. Business Metrics
       ─────────────────
       - banking.transactions.total (counter)
       - banking.transactions.amount (summary)
       - banking.login.attempts (counter)
       - banking.login.failures (counter)
    
    
    Spring Boot Actuator Configuration:
    ────────────────────────────────────
    
    ```yaml
    management:
      endpoints:
        web:
          exposure:
            include: health,metrics,prometheus
      metrics:
        tags:
          application: online-banking
        distribution:
          percentiles-histogram:
            http.server.requests: true
          slo:
            http.server.requests: 50ms,100ms,200ms,500ms
    ```
```

### 7.2 Alerting Thresholds

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    ALERTING THRESHOLDS                                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Critical Alerts (Page Immediately):
    ────────────────────────────────────
    
    Metric                          Threshold           Duration
    ─────────────────────────────────────────────────────────────
    Error Rate (5xx)                >5%                 1 minute
    Response Time P99               >2000ms             5 minutes
    Database Connection Pool        100% exhausted      1 minute
    JVM Heap Usage                  >95%                5 minutes
    Application Down                Health check fail   30 seconds
    
    
    Warning Alerts (Notify Team):
    ─────────────────────────────
    
    Metric                          Threshold           Duration
    ─────────────────────────────────────────────────────────────
    Error Rate (5xx)                >1%                 5 minutes
    Response Time P90               >500ms              10 minutes
    Database Connection Pool        >80% used           5 minutes
    JVM Heap Usage                  >80%                10 minutes
    GC Pause Time                   >200ms              5 minutes
    
    
    Prometheus Alert Rules:
    ───────────────────────
    
    ```yaml
    groups:
      - name: banking-alerts
        rules:
          - alert: HighErrorRate
            expr: |
              sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m])) 
              / sum(rate(http_server_requests_seconds_count[5m])) > 0.05
            for: 1m
            labels:
              severity: critical
            annotations:
              summary: High error rate detected
              
          - alert: SlowResponseTime
            expr: |
              histogram_quantile(0.99, 
                sum(rate(http_server_requests_seconds_bucket[5m])) by (le)
              ) > 2
            for: 5m
            labels:
              severity: critical
            annotations:
              summary: P99 response time exceeds 2 seconds
    ```
```

---

## 8. Benchmark Methodology

### 8.1 Benchmark Environment

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BENCHMARK ENVIRONMENT SPECIFICATION                               │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Application Server:
    ────────────────────
    - CPU: 4 cores (minimum)
    - RAM: 8GB (minimum)
    - Storage: SSD
    - OS: Linux (Ubuntu 22.04 LTS)
    - JVM: OpenJDK 21
    
    Database Server:
    ────────────────
    - CPU: 4 cores (minimum)
    - RAM: 16GB (minimum)
    - Storage: SSD
    - SQL Server 2019+
    
    Load Generator:
    ───────────────
    - Separate machine from application
    - Sufficient network bandwidth
    - JMeter/Gatling/k6
    
    
    Test Data:
    ──────────
    - 10,000 user accounts
    - 100,000 transactions
    - Realistic data distribution
```

### 8.2 Benchmark Procedures

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    BENCHMARK PROCEDURES                                              │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Pre-Benchmark Checklist:
    ────────────────────────
    [ ] Clean database state
    [ ] Restart application server
    [ ] Clear JVM caches
    [ ] Verify network connectivity
    [ ] Disable unnecessary services
    [ ] Enable monitoring
    
    
    Benchmark Execution:
    ────────────────────
    
    1. Warmup Phase (5 minutes)
       ─────────────────────────
       - 10 concurrent users
       - All operations
       - Discard results
    
    2. Baseline Test (10 minutes)
       ──────────────────────────
       - 50 concurrent users
       - Mixed workload
       - Record all metrics
    
    3. Stress Test (15 minutes)
       ─────────────────────────
       - Ramp 10 → 200 users
       - Find saturation point
       - Record error rates
    
    4. Endurance Test (1 hour)
       ─────────────────────────
       - 50 concurrent users
       - Monitor for degradation
       - Check for memory leaks
    
    
    Post-Benchmark Analysis:
    ────────────────────────
    [ ] Generate reports
    [ ] Compare against targets
    [ ] Identify regressions
    [ ] Document findings
```

---

## 9. Performance Improvement Roadmap

### 9.1 Phased Improvements

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    PERFORMANCE IMPROVEMENT ROADMAP                                   │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Phase 1: Quick Wins (Week 1-2)
    ──────────────────────────────
    
    Improvement              Effort    Impact    Expected Gain
    ─────────────────────────────────────────────────────────────
    Connection Pooling       2 days    HIGH      40-50% response time
    Database Indexes         1 day     MEDIUM    20-30% query time
    PreparedStatements       3 days    MEDIUM    10-20% + security
    
    Total Expected Improvement: 50-60% response time reduction
    
    
    Phase 2: Architecture (Week 3-6)
    ─────────────────────────────────
    
    Improvement              Effort    Impact    Expected Gain
    ─────────────────────────────────────────────────────────────
    Spring Boot Migration    2 weeks   HIGH      Modern stack
    JPA/Hibernate            1 week    MEDIUM    Query optimization
    Caching Layer            3 days    MEDIUM    30-50% for reads
    
    Total Expected Improvement: Additional 30-40% improvement
    
    
    Phase 3: Optimization (Week 7-10)
    ──────────────────────────────────
    
    Improvement              Effort    Impact    Expected Gain
    ─────────────────────────────────────────────────────────────
    Query Optimization       1 week    MEDIUM    20-30% query time
    JVM Tuning               2 days    LOW       10-15% GC time
    Async Processing         1 week    MEDIUM    Throughput increase
    
    Total Expected Improvement: Additional 20-30% improvement
    
    
    Phase 4: Scale (Week 11-14)
    ───────────────────────────
    
    Improvement              Effort    Impact    Expected Gain
    ─────────────────────────────────────────────────────────────
    Load Balancing           3 days    HIGH      Horizontal scale
    Session Externalization  2 days    MEDIUM    Stateless scaling
    Database Optimization    1 week    MEDIUM    Query performance
    
    Total Expected Improvement: Linear scalability
```

### 9.2 Expected Results

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                    EXPECTED PERFORMANCE RESULTS                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

    Response Time Progression:
    ──────────────────────────
    
    Phase           P50 (ms)    P90 (ms)    P99 (ms)
    ─────────────────────────────────────────────────
    Current         130         200         350
    After Phase 1   65          100         175
    After Phase 2   40          70          120
    After Phase 3   30          50          90
    After Phase 4   25          45          80
    
    
    Throughput Progression:
    ───────────────────────
    
    Phase           Req/Sec     Concurrent Users
    ─────────────────────────────────────────────
    Current         6-10        10-20
    After Phase 1   30-50       50-100
    After Phase 2   80-120      150-250
    After Phase 3   120-180     250-400
    After Phase 4   200-500+    500-1000+
    
    
    Visual Improvement:
    ───────────────────
    
    Response Time (P50):
    Current     ████████████████████████████████████████████████████  130ms
    Phase 1     ██████████████████████████░░░░░░░░░░░░░░░░░░░░░░░░░░  65ms
    Phase 2     ████████████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  40ms
    Phase 3     ████████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  30ms
    Phase 4     ██████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  25ms
```

---

## 10. Related Documents

| Document | Purpose |
|----------|---------|
| CODE_ANALYSIS_REPORT.md | Code quality and complexity analysis |
| DEPENDENCY_TREE.md | Dependency hierarchy and optimization |
| SPRING_BOOT_MIGRATION.md | Migration to Spring Boot |
| CI_CD_PIPELINE.md | Automated testing and deployment |

---

## 11. Appendix

### 11.1 JMeter Test Plan Template

```xml
<?xml version="1.0" encoding="UTF-8"?>
<jmeterTestPlan version="1.2">
  <hashTree>
    <TestPlan guiclass="TestPlanGui" testclass="TestPlan" testname="Banking Performance Test">
      <elementProp name="TestPlan.user_defined_variables" elementType="Arguments">
        <collectionProp name="Arguments.arguments">
          <elementProp name="BASE_URL" elementType="Argument">
            <stringProp name="Argument.name">BASE_URL</stringProp>
            <stringProp name="Argument.value">http://localhost:8080</stringProp>
          </elementProp>
        </collectionProp>
      </elementProp>
    </TestPlan>
    <hashTree>
      <ThreadGroup guiclass="ThreadGroupGui" testclass="ThreadGroup" testname="Banking Users">
        <intProp name="ThreadGroup.num_threads">50</intProp>
        <intProp name="ThreadGroup.ramp_time">60</intProp>
        <boolProp name="ThreadGroup.scheduler">true</boolProp>
        <stringProp name="ThreadGroup.duration">300</stringProp>
      </ThreadGroup>
    </hashTree>
  </hashTree>
</jmeterTestPlan>
```

### 11.2 Grafana Dashboard JSON

```json
{
  "dashboard": {
    "title": "Banking Application Performance",
    "panels": [
      {
        "title": "Request Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "sum(rate(http_server_requests_seconds_count[1m]))"
          }
        ]
      },
      {
        "title": "Response Time P99",
        "type": "graph",
        "targets": [
          {
            "expr": "histogram_quantile(0.99, sum(rate(http_server_requests_seconds_bucket[5m])) by (le))"
          }
        ]
      },
      {
        "title": "Error Rate",
        "type": "graph",
        "targets": [
          {
            "expr": "sum(rate(http_server_requests_seconds_count{status=~\"5..\"}[5m])) / sum(rate(http_server_requests_seconds_count[5m]))"
          }
        ]
      }
    ]
  }
}
```

---

**Document Owner:** Architecture Team  
**Last Updated:** January 30, 2026  
**Next Review:** After Phase 1 completion  
**Status:** Approved
