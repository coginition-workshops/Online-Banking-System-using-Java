# Single Points of Failure (SPOF) Analysis for Chaos Validation

## Online Banking System - Java Application

This document identifies Single Points of Failure in the Online Banking System that should be targeted during Chaos Engineering validation exercises.

---

## Executive Summary

The Online Banking System has **7 critical Single Points of Failure** that could cause complete system outages or data integrity issues. The most severe are the database layer and the lack of transaction management for financial operations.

| SPOF Category | Severity | Impact | Chaos Test Priority |
|--------------|----------|--------|---------------------|
| Database Server | Critical | Complete outage | P0 |
| Database Connections | Critical | All operations fail | P0 |
| Application Server | Critical | Complete outage | P0 |
| Transaction Integrity | Critical | Data corruption | P0 |
| Authentication | High | No user access | P1 |
| Session Management | High | Security breach | P1 |
| Network Layer | Medium | Connectivity loss | P2 |

---

## Detailed SPOF Analysis

### 1. Database Server (SQL Server) - CRITICAL

**Location:** `DBConnection.java:18`
```java
URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
```

**Failure Mode:**
- Single SQL Server instance at localhost:1433
- No database replication or clustering
- No read replicas for load distribution
- Hardcoded connection string with no failover

**Impact:** Complete application failure - all banking operations depend on this single database instance.

**Chaos Experiments:**
1. **Database Shutdown:** Stop SQL Server service and observe application behavior
2. **Network Partition:** Block port 1433 using iptables/firewall rules
3. **Slow Database:** Introduce latency using tc (traffic control) on database connections
4. **Connection Exhaustion:** Simulate max connections reached scenario
5. **Disk Full:** Fill database disk to test storage failure handling

**Remediation Recommendations:**
- Implement database clustering (SQL Server Always On)
- Add read replicas for query distribution
- Configure connection string with failover partners
- Implement connection pooling

---

### 2. Database Connection Management - CRITICAL

**Location:** `DBConnection.java` (entire class)

**Failure Mode:**
- No connection pooling - each operation creates new connection
- No retry logic for failed connections
- No circuit breaker pattern
- Connections not properly closed in all error paths

**Code Evidence:**
```java
// Every operation creates a new connection
DBConnection ToDB = new DBConnection();
Connection DBConn = ToDB.openConn();
// ... operation ...
ToDB.closeConn();
```

**Impact:** 
- Connection leaks under load
- Database connection exhaustion
- Cascading failures across all operations

**Chaos Experiments:**
1. **Connection Pool Exhaustion:** Simulate high concurrent requests
2. **Slow Connection:** Add network latency to database connections
3. **Connection Timeout:** Configure very short connection timeouts
4. **Intermittent Failures:** Randomly drop database connections

**Remediation Recommendations:**
- Implement connection pooling (HikariCP, C3P0)
- Add retry logic with exponential backoff
- Implement circuit breaker pattern
- Add connection health checks

---

### 3. Application Server - CRITICAL

**Location:** Servlet container (Tomcat/similar)

**Failure Mode:**
- Single application server instance
- No load balancing
- No horizontal scaling capability
- Server crash = complete outage

**Impact:** Complete service unavailability if the single server fails.

**Chaos Experiments:**
1. **Process Kill:** Kill the Java/Tomcat process
2. **Memory Exhaustion:** Limit JVM heap and trigger OOM
3. **CPU Starvation:** Use stress tools to consume CPU
4. **Thread Pool Exhaustion:** Simulate slow requests blocking all threads
5. **Disk I/O Saturation:** Saturate disk I/O

**Remediation Recommendations:**
- Deploy multiple application instances
- Implement load balancer (nginx, HAProxy)
- Configure health checks and auto-restart
- Implement container orchestration (Kubernetes)

---

### 4. Transaction Integrity - CRITICAL

**Location:** `CheckingAccount.java:164-206`, `SavingAccount.java:158-201`

**Failure Mode:**
- No database transactions (no BEGIN/COMMIT/ROLLBACK)
- Race conditions in balance updates (read-modify-write without locks)
- No idempotency for financial operations
- Partial failures leave inconsistent state

**Code Evidence (Deposit operation):**
```java
// Read current balance
ResultSet reslt = stat.executeQuery(SQL_Command);
while (reslt.next()) {
    Balance = reslt.getFloat(1);
}
// Modify
Balance = Balance + Amount;
// Write - NO TRANSACTION BOUNDARY!
SQL_Command = "UPDATE CheckingAccount SET Balance = '" + Balance + "'...";
stat.executeUpdate(SQL_Command);
```

**Impact:**
- Lost updates under concurrent access
- Double deposits/withdrawals possible
- Inconsistent account balances
- Financial data corruption

**Chaos Experiments:**
1. **Concurrent Transactions:** Send simultaneous deposit/withdraw requests
2. **Mid-Transaction Failure:** Kill process between read and write
3. **Network Partition During Update:** Disconnect during SQL UPDATE
4. **Slow Writes:** Add latency to UPDATE operations only

**Remediation Recommendations:**
- Implement proper database transactions
- Use SELECT FOR UPDATE for balance reads
- Add optimistic/pessimistic locking
- Implement idempotency keys for operations
- Add transaction logging and reconciliation

---

### 5. Authentication System - HIGH

**Location:** `LoginServlet.java`, `Account.java:64-103`

**Failure Mode:**
- Single authentication endpoint
- No backup authentication mechanism
- Plaintext password storage and comparison
- No rate limiting or brute force protection

**Code Evidence:**
```java
String SQL_Command = "SELECT Name FROM Account WHERE Username ='" + Username + 
                     "'AND Password ='" + Password + "'";
```

**Impact:**
- Authentication failure blocks all users
- SQL injection vulnerability
- Credential theft risk

**Chaos Experiments:**
1. **Authentication Service Failure:** Block LoginServlet
2. **Brute Force Attack:** Send rapid login attempts
3. **SQL Injection:** Test with malicious input
4. **Session Fixation:** Test session handling

**Remediation Recommendations:**
- Hash passwords (bcrypt, Argon2)
- Implement rate limiting
- Add multi-factor authentication
- Use parameterized queries
- Implement account lockout

---

### 6. Session Management - HIGH

**Location:** `afterlogin.jsp`, all JSP pages

**Failure Mode:**
- No server-side session management
- User context passed via URL parameters
- Session state lost on server restart
- No session timeout handling

**Code Evidence:**
```jsp
<a href="/CSCI6810/Deposit.jsp?UserID=<%=Username%>&CustomerName=<%=CustomerName%>">
```

**Impact:**
- Session hijacking via URL manipulation
- No session invalidation capability
- User impersonation possible

**Chaos Experiments:**
1. **URL Parameter Tampering:** Modify UserID in URL
2. **Session Replay:** Reuse old session URLs
3. **Server Restart:** Test session persistence

**Remediation Recommendations:**
- Implement HttpSession management
- Use secure session cookies
- Add session timeout
- Implement CSRF protection

---

### 7. Network Layer - MEDIUM

**Location:** `DBConnection.java:18`

**Failure Mode:**
- Hardcoded localhost connection
- No timeout configurations
- No network redundancy
- No DNS failover

**Impact:** Network issues cause application hangs or failures.

**Chaos Experiments:**
1. **Network Latency:** Add 100ms, 500ms, 1s latency
2. **Packet Loss:** Introduce 1%, 5%, 10% packet loss
3. **DNS Failure:** Block DNS resolution
4. **Port Blocking:** Block specific ports

**Remediation Recommendations:**
- Configure connection timeouts
- Implement retry with backoff
- Add network health monitoring
- Use connection pooling with validation

---

## Chaos Engineering Test Plan

### Phase 1: Database Resilience (Week 1)

| Test | Tool | Duration | Success Criteria |
|------|------|----------|------------------|
| DB Shutdown | systemctl stop mssql | 5 min | Graceful degradation, error messages |
| Connection Timeout | tc netem delay | 10 min | Timeout handling, no hangs |
| Connection Exhaustion | Load test | 15 min | Connection limits enforced |

### Phase 2: Application Resilience (Week 2)

| Test | Tool | Duration | Success Criteria |
|------|------|----------|------------------|
| Process Kill | kill -9 | 5 min | Auto-restart, no data loss |
| Memory Pressure | stress-ng | 10 min | OOM handling, graceful shutdown |
| CPU Saturation | stress-ng | 10 min | Request queuing, no crashes |

### Phase 3: Transaction Integrity (Week 3)

| Test | Tool | Duration | Success Criteria |
|------|------|----------|------------------|
| Concurrent Updates | JMeter | 15 min | No lost updates |
| Mid-Transaction Kill | Custom script | 10 min | Rollback or consistent state |
| Network Partition | iptables | 10 min | Transaction timeout handling |

### Phase 4: Security Chaos (Week 4)

| Test | Tool | Duration | Success Criteria |
|------|------|----------|------------------|
| Brute Force | Hydra | 10 min | Rate limiting active |
| SQL Injection | SQLMap | 15 min | Input sanitization |
| Session Hijacking | Manual | 10 min | Session validation |

---

## Recommended Chaos Engineering Tools

1. **Chaos Monkey** - Random instance termination
2. **Gremlin** - Comprehensive chaos platform
3. **Litmus** - Kubernetes-native chaos engineering
4. **Pumba** - Docker chaos testing
5. **tc (Traffic Control)** - Network chaos
6. **stress-ng** - System resource stress testing
7. **JMeter** - Load testing and concurrent access

---

## Risk Matrix

```
                    LIKELIHOOD
                Low    Medium    High
           ┌─────────┬─────────┬─────────┐
     High  │ Network │ Auth    │ DB      │
           │ Issues  │ Failure │ Failure │
IMPACT     ├─────────┼─────────┼─────────┤
    Medium │ Session │ App     │ Txn     │
           │ Issues  │ Server  │ Race    │
           ├─────────┼─────────┼─────────┤
     Low   │         │ Timeout │ Conn    │
           │         │ Issues  │ Leaks   │
           └─────────┴─────────┴─────────┘
```

---

## Conclusion

The Online Banking System has significant Single Points of Failure that pose risks to availability, data integrity, and security. The most critical issues are:

1. **No database redundancy** - Single SQL Server instance
2. **No transaction management** - Race conditions in financial operations
3. **No connection pooling** - Connection exhaustion under load
4. **Insecure session management** - URL-based user context

Chaos engineering exercises should prioritize these areas to validate system resilience and drive architectural improvements.
