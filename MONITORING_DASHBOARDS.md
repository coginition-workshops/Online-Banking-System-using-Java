# Monitoring Dashboards

## Online Banking System - Java Modernization Project

**Project:** Online Banking System Java Upgrade  
**Document Version:** 1.0  
**Date:** February 2, 2026

---

## Overview

This document defines the monitoring dashboards for the Online Banking System, covering application performance, security metrics, infrastructure health, and business KPIs. These dashboards provide real-time visibility into system health and enable proactive issue detection.

---

## Dashboard Architecture

### Monitoring Stack

| Component | Tool | Purpose |
|-----------|------|---------|
| Metrics Collection | Micrometer | Application metrics |
| Time Series DB | Prometheus | Metrics storage |
| Visualization | Grafana | Dashboard display |
| Log Aggregation | ELK Stack | Log analysis |
| APM | Elastic APM | Application tracing |
| Alerting | Alertmanager | Alert routing |

### Data Flow

```
Application → Micrometer → Prometheus → Grafana
     ↓
  Logback → Filebeat → Elasticsearch → Kibana
     ↓
 Elastic APM Agent → APM Server → Elasticsearch
```

---

## Dashboard 1: Application Overview

### Purpose
Provide a high-level view of application health and performance.

### Panels

#### 1.1 Health Status
```
┌─────────────────────────────────────────────────────────────────┐
│  APPLICATION HEALTH                                              │
├─────────────────────────────────────────────────────────────────┤
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐            │
│  │  APP    │  │   DB    │  │ CACHE   │  │ QUEUE   │            │
│  │   UP    │  │   UP    │  │   UP    │  │   UP    │            │
│  │  ●      │  │  ●      │  │  ●      │  │  ●      │            │
│  └─────────┘  └─────────┘  └─────────┘  └─────────┘            │
│                                                                  │
│  Uptime: 99.97%          Last Restart: 7 days ago               │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `application.health.status` - Overall health (UP/DOWN)
- `database.health.status` - Database connectivity
- `application.uptime.seconds` - Time since last restart

#### 1.2 Request Rate
```
┌─────────────────────────────────────────────────────────────────┐
│  REQUESTS PER SECOND                                    [1h]    │
├─────────────────────────────────────────────────────────────────┤
│  150 ┤                                                          │
│  125 ┤        ╭───╮                    ╭──╮                     │
│  100 ┤    ╭───╯   ╰───╮            ╭───╯  ╰──╮                  │
│   75 ┤╭───╯           ╰────────────╯         ╰───╮              │
│   50 ┤                                           ╰───           │
│   25 ┤                                                          │
│    0 ┼──────────────────────────────────────────────────────    │
│      09:00    09:15    09:30    09:45    10:00                  │
│                                                                  │
│  Current: 127 req/s    Peak: 142 req/s    Avg: 98 req/s        │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `http.server.requests.count` - Total request count
- `http.server.requests.rate` - Requests per second

#### 1.3 Response Time Distribution
```
┌─────────────────────────────────────────────────────────────────┐
│  RESPONSE TIME PERCENTILES                              [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  P50:  ████████████████████░░░░░░░░░░░░░░░░░░░░  125ms         │
│  P75:  ████████████████████████████░░░░░░░░░░░░  187ms         │
│  P90:  ████████████████████████████████████░░░░  245ms         │
│  P95:  ████████████████████████████████████████  312ms         │
│  P99:  ████████████████████████████████████████  487ms         │
│                                                                  │
│  Target: P95 < 500ms    Status: ● PASSING                       │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `http.server.requests.duration.p50`
- `http.server.requests.duration.p95`
- `http.server.requests.duration.p99`

#### 1.4 Error Rate
```
┌─────────────────────────────────────────────────────────────────┐
│  ERROR RATE                                             [1h]    │
├─────────────────────────────────────────────────────────────────┤
│  5% ┤                                                           │
│  4% ┤                                                           │
│  3% ┤                                                           │
│  2% ┤                                                           │
│  1% ┤    ╭╮                                                     │
│  0% ┼────╯╰─────────────────────────────────────────────────    │
│     09:00    09:15    09:30    09:45    10:00                   │
│                                                                  │
│  Current: 0.12%    Target: < 1%    Status: ● PASSING            │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `http.server.requests.error.rate` - Percentage of 4xx/5xx responses
- `http.server.requests.5xx.count` - Server error count

---

## Dashboard 2: Security Monitoring

### Purpose
Monitor security-related metrics and detect potential threats.

### Panels

#### 2.1 Authentication Metrics
```
┌─────────────────────────────────────────────────────────────────┐
│  AUTHENTICATION                                         [24h]   │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Successful Logins:     1,247                                   │
│  Failed Logins:         23                                      │
│  Failed Login Rate:     1.8%                                    │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Failed Logins by Hour                                    │   │
│  │  10 ┤     ╭╮                                             │   │
│  │   5 ┤ ╭╮  ││  ╭╮                    ╭╮                   │   │
│  │   0 ┼─╯╰──╯╰──╯╰────────────────────╯╰───────────────    │   │
│  │     00   04   08   12   16   20   24                     │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Alert Threshold: > 10 failed/hour    Status: ● NORMAL          │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `security.authentication.success.count`
- `security.authentication.failure.count`
- `security.authentication.failure.rate`

#### 2.2 Session Activity
```
┌─────────────────────────────────────────────────────────────────┐
│  SESSION ACTIVITY                                       [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Active Sessions:       342                                     │
│  Sessions Created:      127                                     │
│  Sessions Expired:      89                                      │
│  Sessions Invalidated:  38                                      │
│                                                                  │
│  Average Session Duration: 12m 34s                              │
│  Max Concurrent Sessions: 412                                   │
│                                                                  │
│  Session Fixation Attempts: 0    Status: ● SECURE               │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `http.sessions.active`
- `http.sessions.created`
- `http.sessions.expired`
- `security.session.fixation.attempts`

#### 2.3 SQL Injection Detection
```
┌─────────────────────────────────────────────────────────────────┐
│  SQL INJECTION MONITORING                               [24h]   │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Blocked Attempts:      7                                       │
│  Suspicious Patterns:   12                                      │
│                                                                  │
│  Recent Blocked Attempts:                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Time       │ IP            │ Pattern                     │   │
│  ├─────────────────────────────────────────────────────────┤   │
│  │ 09:23:45   │ 192.168.1.45  │ ' OR '1'='1                │   │
│  │ 08:15:22   │ 10.0.0.123    │ '; DROP TABLE              │   │
│  │ 07:45:11   │ 172.16.0.89   │ UNION SELECT               │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  PreparedStatement Usage: 100%    Status: ● PROTECTED           │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `security.sql.injection.blocked`
- `security.input.validation.failures`

#### 2.4 Password Security
```
┌─────────────────────────────────────────────────────────────────┐
│  PASSWORD SECURITY                                      [24h]   │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  BCrypt Hash Operations:    1,523                               │
│  Average Hash Time:         248ms                               │
│  Legacy Passwords Migrated: 47                                  │
│  Remaining Legacy:          12                                  │
│                                                                  │
│  Password Policy Violations:                                    │
│  - Too Short:       3                                           │
│  - No Uppercase:    2                                           │
│  - No Number:       1                                           │
│                                                                  │
│  Brute Force Attempts: 0    Status: ● SECURE                    │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `security.password.hash.count`
- `security.password.hash.duration`
- `security.password.migration.count`
- `security.password.bruteforce.attempts`

---

## Dashboard 3: Database Performance

### Purpose
Monitor database connectivity, query performance, and connection pool health.

### Panels

#### 3.1 Connection Pool Status
```
┌─────────────────────────────────────────────────────────────────┐
│  CONNECTION POOL (HikariCP)                             [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Pool Size:        20                                           │
│  Active:           8  ████████░░░░░░░░░░░░  40%                │
│  Idle:             12 ████████████░░░░░░░░  60%                │
│  Waiting:          0  ░░░░░░░░░░░░░░░░░░░░  0%                 │
│                                                                  │
│  Connection Acquire Time:                                       │
│  - Average:    2.3ms                                            │
│  - P95:        8.7ms                                            │
│  - Max:        45ms                                             │
│                                                                  │
│  Connection Timeouts: 0    Status: ● HEALTHY                    │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `hikaricp.connections.active`
- `hikaricp.connections.idle`
- `hikaricp.connections.pending`
- `hikaricp.connections.acquire.duration`

#### 3.2 Query Performance
```
┌─────────────────────────────────────────────────────────────────┐
│  QUERY PERFORMANCE                                      [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Total Queries:     12,456                                      │
│  Queries/Second:    3.5                                         │
│                                                                  │
│  Query Duration by Type:                                        │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ SELECT Account     │ ████████░░░░░░░░░░░░  12ms         │   │
│  │ SELECT Transaction │ ██████████████░░░░░░  23ms         │   │
│  │ INSERT Transaction │ ████████████░░░░░░░░  18ms         │   │
│  │ UPDATE Account     │ ██████████░░░░░░░░░░  15ms         │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Slow Queries (>100ms): 3    Status: ● GOOD                     │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `database.query.count`
- `database.query.duration`
- `database.query.slow.count`

#### 3.3 Database Health
```
┌─────────────────────────────────────────────────────────────────┐
│  DATABASE HEALTH                                        [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Status:           ● CONNECTED                                  │
│  Server:           SQL Server 2022                              │
│  Database:         OnlineBanking                                │
│                                                                  │
│  Health Check:                                                  │
│  - Last Check:     2 seconds ago                                │
│  - Response Time:  3ms                                          │
│  - Consecutive OK: 1,247                                        │
│                                                                  │
│  Connection Errors (24h): 0                                     │
│  Deadlocks (24h):         0                                     │
│  Timeouts (24h):          0                                     │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `database.health.status`
- `database.health.check.duration`
- `database.errors.connection`
- `database.errors.deadlock`

---

## Dashboard 4: JVM Performance

### Purpose
Monitor Java Virtual Machine health and performance.

### Panels

#### 4.1 Memory Usage
```
┌─────────────────────────────────────────────────────────────────┐
│  JVM MEMORY                                             [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Heap Memory:                                                   │
│  Used:      512 MB  ████████████████░░░░░░░░░░  64%            │
│  Committed: 800 MB                                              │
│  Max:       2048 MB                                             │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ 2GB ┤                                                    │   │
│  │ 1GB ┤                                                    │   │
│  │512M ┤────────────────────────────────────────────────    │   │
│  │  0  ┼────────────────────────────────────────────────    │   │
│  │     09:00    09:15    09:30    09:45    10:00            │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  GC Overhead: 1.2%    Status: ● HEALTHY                         │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `jvm.memory.heap.used`
- `jvm.memory.heap.committed`
- `jvm.memory.heap.max`
- `jvm.gc.overhead`

#### 4.2 Garbage Collection
```
┌─────────────────────────────────────────────────────────────────┐
│  GARBAGE COLLECTION                                     [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Young Gen (G1):                                                │
│  - Collections:    127                                          │
│  - Total Time:     1.2s                                         │
│  - Avg Duration:   9.4ms                                        │
│                                                                  │
│  Old Gen (G1):                                                  │
│  - Collections:    3                                            │
│  - Total Time:     0.4s                                         │
│  - Avg Duration:   133ms                                        │
│                                                                  │
│  Memory Reclaimed: 4.7 GB                                       │
│  GC Pause Time:    < 200ms    Status: ● OPTIMAL                 │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `jvm.gc.young.count`
- `jvm.gc.young.duration`
- `jvm.gc.old.count`
- `jvm.gc.old.duration`

#### 4.3 Thread Pool
```
┌─────────────────────────────────────────────────────────────────┐
│  THREAD POOL                                            [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Total Threads:     87                                          │
│  Active Threads:    23                                          │
│  Daemon Threads:    64                                          │
│                                                                  │
│  Thread States:                                                 │
│  RUNNABLE:    23  ████████████████████████░░░░░░  26%          │
│  WAITING:     45  ████████████████████████████████████████ 52% │
│  BLOCKED:     0   ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░  0%           │
│  TIMED_WAIT:  19  ████████████████░░░░░░░░░░░░░░  22%          │
│                                                                  │
│  Deadlocks: 0    Status: ● HEALTHY                              │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `jvm.threads.live`
- `jvm.threads.daemon`
- `jvm.threads.states`
- `jvm.threads.deadlocked`

---

## Dashboard 5: Business Metrics

### Purpose
Track business-level KPIs and user activity.

### Panels

#### 5.1 Transaction Volume
```
┌─────────────────────────────────────────────────────────────────┐
│  TRANSACTION VOLUME                                     [24h]   │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Total Transactions:    4,567                                   │
│  Total Amount:          $1,234,567.89                           │
│                                                                  │
│  By Type:                                                       │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Deposits      │ ████████████████████████  2,134 (47%)   │   │
│  │ Withdrawals   │ ██████████████████░░░░░░  1,567 (34%)   │   │
│  │ Transfers     │ ████████░░░░░░░░░░░░░░░░    866 (19%)   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Average Transaction: $270.34                                   │
│  Peak Hour: 2:00 PM (523 transactions)                          │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `business.transactions.count`
- `business.transactions.amount`
- `business.transactions.by.type`

#### 5.2 User Activity
```
┌─────────────────────────────────────────────────────────────────┐
│  USER ACTIVITY                                          [24h]   │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Active Users:          1,247                                   │
│  New Registrations:     34                                      │
│  Returning Users:       1,213                                   │
│                                                                  │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Users by Hour                                            │   │
│  │ 200 ┤           ╭────╮                                   │   │
│  │ 150 ┤      ╭────╯    ╰────╮                              │   │
│  │ 100 ┤  ╭───╯              ╰───╮                          │   │
│  │  50 ┤──╯                      ╰──────────────────────    │   │
│  │   0 ┼────────────────────────────────────────────────    │   │
│  │     00   04   08   12   16   20   24                     │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Peak Concurrent: 342 users at 2:15 PM                          │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `business.users.active`
- `business.users.new`
- `business.users.concurrent`

#### 5.3 Account Activity
```
┌─────────────────────────────────────────────────────────────────┐
│  ACCOUNT ACTIVITY                                       [24h]   │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Account Operations:                                            │
│  - Balance Inquiries:   3,456                                   │
│  - Statement Views:     1,234                                   │
│  - Account Updates:     89                                      │
│                                                                  │
│  Account Types:                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │ Checking  │ ████████████████████████████  1,847 (65%)   │   │
│  │ Savings   │ ████████████████░░░░░░░░░░░░    987 (35%)   │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                  │
│  Average Balance: $4,567.89                                     │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `business.accounts.operations`
- `business.accounts.by.type`
- `business.accounts.balance.average`

---

## Dashboard 6: Infrastructure

### Purpose
Monitor server and infrastructure health.

### Panels

#### 6.1 Server Resources
```
┌─────────────────────────────────────────────────────────────────┐
│  SERVER RESOURCES                                       [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  CPU Usage:                                                     │
│  ████████████████████████░░░░░░░░░░░░░░░░  45%                 │
│                                                                  │
│  Memory Usage:                                                  │
│  ██████████████████████████████░░░░░░░░░░  62%                 │
│                                                                  │
│  Disk Usage:                                                    │
│  ████████████████░░░░░░░░░░░░░░░░░░░░░░░░  35%                 │
│                                                                  │
│  Network I/O:                                                   │
│  In:  12.5 MB/s    Out: 8.3 MB/s                               │
│                                                                  │
│  Load Average: 2.34, 2.12, 1.98    Status: ● HEALTHY            │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `system.cpu.usage`
- `system.memory.usage`
- `system.disk.usage`
- `system.network.io`

#### 6.2 Tomcat Metrics
```
┌─────────────────────────────────────────────────────────────────┐
│  TOMCAT SERVER                                          [1h]    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Version:          10.1.18                                      │
│  Uptime:           7d 4h 23m                                    │
│                                                                  │
│  Thread Pool:                                                   │
│  - Max Threads:    200                                          │
│  - Active:         23  ████░░░░░░░░░░░░░░░░  12%               │
│  - Busy:           8   ██░░░░░░░░░░░░░░░░░░  4%                │
│                                                                  │
│  Connector (HTTP/1.1):                                          │
│  - Requests:       127/s                                        │
│  - Errors:         0.12%                                        │
│  - Processing:     245ms avg                                    │
│                                                                  │
│  Sessions: 342 active    Status: ● RUNNING                      │
└─────────────────────────────────────────────────────────────────┘
```

**Metrics:**
- `tomcat.threads.current`
- `tomcat.threads.busy`
- `tomcat.sessions.active`
- `tomcat.requests.count`

---

## Alert Configuration

### Critical Alerts

| Alert | Condition | Severity | Action |
|-------|-----------|----------|--------|
| Application Down | health.status == DOWN | Critical | Page on-call |
| Database Unreachable | db.health == DOWN | Critical | Page on-call |
| High Error Rate | error.rate > 5% | Critical | Page on-call |
| Memory Exhaustion | heap.used > 90% | Critical | Page on-call |

### Warning Alerts

| Alert | Condition | Severity | Action |
|-------|-----------|----------|--------|
| High Response Time | p95 > 1000ms | Warning | Slack notification |
| Connection Pool Exhaustion | pool.waiting > 10 | Warning | Slack notification |
| High CPU Usage | cpu.usage > 80% | Warning | Slack notification |
| Failed Login Spike | failed.logins > 20/hour | Warning | Security team |

### Info Alerts

| Alert | Condition | Severity | Action |
|-------|-----------|----------|--------|
| Deployment Started | deployment.started | Info | Slack notification |
| GC Pause Long | gc.pause > 500ms | Info | Log only |
| New User Registration | user.registered | Info | Log only |

---

## Grafana Dashboard JSON

### Import Instructions

1. Navigate to Grafana → Dashboards → Import
2. Upload the JSON file or paste the configuration
3. Select Prometheus as the data source
4. Click Import

### Dashboard Variables

| Variable | Type | Values |
|----------|------|--------|
| `$environment` | Query | prod, staging, dev |
| `$instance` | Query | All instances |
| `$interval` | Interval | 1m, 5m, 15m, 1h |

---

## Prometheus Metrics Reference

### Application Metrics

```yaml
# Request metrics
http_server_requests_seconds_count{uri="/login", method="POST"}
http_server_requests_seconds_sum{uri="/login", method="POST"}
http_server_requests_seconds_bucket{uri="/login", method="POST", le="0.5"}

# Security metrics
security_authentication_success_total
security_authentication_failure_total
security_session_active_count

# Database metrics
hikaricp_connections_active
hikaricp_connections_idle
hikaricp_connections_pending
database_query_duration_seconds

# JVM metrics
jvm_memory_used_bytes{area="heap"}
jvm_gc_pause_seconds_count
jvm_threads_live_threads
```

### Custom Metrics Implementation

```java
@Component
public class MetricsConfiguration {
    
    private final MeterRegistry registry;
    
    @Bean
    public Counter loginSuccessCounter() {
        return Counter.builder("security.authentication.success")
            .description("Successful login attempts")
            .register(registry);
    }
    
    @Bean
    public Counter loginFailureCounter() {
        return Counter.builder("security.authentication.failure")
            .description("Failed login attempts")
            .register(registry);
    }
    
    @Bean
    public Timer queryTimer() {
        return Timer.builder("database.query.duration")
            .description("Database query duration")
            .register(registry);
    }
}
```

---

## Appendix: Dashboard Screenshots

### A.1 Main Dashboard Layout

```
┌─────────────────────────────────────────────────────────────────────────────┐
│  ONLINE BANKING SYSTEM - MONITORING DASHBOARD                               │
├─────────────────────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │ Health: UP  │  │ Req/s: 127  │  │ P95: 312ms  │  │ Errors: 0.1%│        │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
│                                                                              │
│  ┌────────────────────────────────┐  ┌────────────────────────────────┐    │
│  │ Request Rate (1h)              │  │ Response Time (1h)             │    │
│  │ [Graph]                        │  │ [Graph]                        │    │
│  └────────────────────────────────┘  └────────────────────────────────┘    │
│                                                                              │
│  ┌────────────────────────────────┐  ┌────────────────────────────────┐    │
│  │ JVM Memory (1h)                │  │ Database Connections (1h)      │    │
│  │ [Graph]                        │  │ [Graph]                        │    │
│  └────────────────────────────────┘  └────────────────────────────────┘    │
│                                                                              │
│  ┌────────────────────────────────────────────────────────────────────┐    │
│  │ Recent Alerts                                                       │    │
│  │ [Table]                                                             │    │
│  └────────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

**Document Control:**
- Version: 1.0
- Created: February 2, 2026
- Last Updated: February 2, 2026
- Next Review: Monthly
