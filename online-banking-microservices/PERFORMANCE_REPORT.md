# Online Banking System Performance Report

## Executive Summary

This report documents the performance optimization and testing implementation for the Online Banking System migration from legacy Java Servlet/JSP to Spring Boot 3.2+ with Java 21.

## Performance Target

**Response Time Target: 100ms**

## Architecture Improvements

### 1. Connection Pooling (HikariCP)

The legacy system created a new database connection for every operation, which is extremely inefficient. The new system uses HikariCP with the following configuration:

| Parameter | Value | Benefit |
|-----------|-------|---------|
| Maximum Pool Size | 20 | Handles concurrent requests efficiently |
| Minimum Idle | 5 | Maintains ready connections |
| Idle Timeout | 300,000ms | Releases unused connections |
| Max Lifetime | 1,200,000ms | Prevents stale connections |
| Connection Timeout | 20,000ms | Fast failure for unavailable DB |
| Leak Detection | 60,000ms | Identifies connection leaks |

**Expected Improvement**: 60-80% reduction in connection overhead

### 2. Caching Layer (Caffeine)

Implemented in-memory caching for frequently accessed data:

| Cache Name | TTL | Max Size | Use Case |
|------------|-----|----------|----------|
| accounts | 5 min | 1000 | Account details |
| balances | 5 min | 1000 | Balance queries |
| users | 5 min | 1000 | User authentication |

**Expected Improvement**: 90%+ reduction in database queries for cached data

### 3. Database Indexes

Created optimized indexes for common query patterns:

```sql
-- User lookups
CREATE INDEX idx_users_username ON users(username);

-- Account lookups
CREATE INDEX idx_checking_customer_id ON checking_accounts(customer_id);
CREATE INDEX idx_checking_account_number ON checking_accounts(account_number);
CREATE INDEX idx_savings_customer_id ON savings_accounts(customer_id);
CREATE INDEX idx_savings_account_number ON savings_accounts(account_number);

-- Transaction queries
CREATE INDEX idx_transactions_customer_id ON transactions(customer_id);
CREATE INDEX idx_transactions_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_customer_date ON transactions(customer_id, transaction_date);
```

**Expected Improvement**: 50-70% faster query execution

### 4. Virtual Threads (Java 21)

Enabled virtual threads for improved throughput:

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

**Expected Improvement**: Better handling of concurrent I/O-bound operations

## Before vs After Comparison

### Legacy System Issues

| Issue | Impact |
|-------|--------|
| Connection per operation | High latency, resource exhaustion |
| No caching | Repeated database queries |
| No indexes | Full table scans |
| Float for money | Precision errors |
| SQL injection vulnerable | Security risk |
| Plaintext passwords | Security risk |

### New System Improvements

| Improvement | Benefit |
|-------------|---------|
| HikariCP connection pooling | Efficient connection reuse |
| Caffeine caching | Reduced database load |
| Optimized indexes | Faster queries |
| BigDecimal for money | Accurate calculations |
| Parameterized queries (JPA) | SQL injection prevention |
| BCrypt password hashing | Secure authentication |
| JWT authentication | Stateless, scalable auth |
| Micrometer metrics | Observability |

## Performance Metrics

### Monitored Metrics (via Micrometer)

1. **HTTP Request Metrics**
   - `http.server.requests` - Request duration histogram
   - SLO buckets: 100ms, 200ms, 500ms, 1000ms

2. **Database Metrics**
   - `hikaricp.connections.active` - Active connections
   - `hikaricp.connections.idle` - Idle connections
   - `hikaricp.connections.pending` - Pending requests

3. **Cache Metrics**
   - `cache.gets` - Cache hit/miss ratio
   - `cache.puts` - Cache updates
   - `cache.evictions` - Cache evictions

4. **Business Metrics**
   - `banking.deposit.time` - Deposit operation duration
   - `banking.withdraw.time` - Withdrawal operation duration
   - `banking.transfer.time` - Transfer operation duration
   - `banking.checking.deposits` - Deposit count
   - `banking.savings.withdrawals` - Withdrawal count

### Endpoints for Monitoring

| Endpoint | Purpose |
|----------|---------|
| `/actuator/health` | Health check |
| `/actuator/metrics` | All metrics |
| `/actuator/prometheus` | Prometheus format |
| `/actuator/caches` | Cache statistics |

## JMeter Test Configuration

### Test Parameters

| Parameter | Value |
|-----------|-------|
| Threads | 50 |
| Ramp-up | 10 seconds |
| Loops | 10 |
| Total Requests | 2000 |

### Test Scenarios

1. **User Registration** - POST /api/v1/auth/register
2. **Open Checking Account** - POST /api/v1/accounts/checking
3. **Deposit** - POST /api/v1/transactions/deposit
4. **Get Balance** - GET /api/v1/accounts/checking/{id}/balance

### Success Criteria

- 95th percentile response time < 100ms
- Error rate < 1%
- Throughput > 100 requests/second

## Running Performance Tests

### Prerequisites

1. Start PostgreSQL database
2. Start the application
3. Install JMeter

### Commands

```bash
# Start the application
./gradlew bootRun

# Run JMeter tests
jmeter -n -t jmeter/banking-performance-test.jmx -l jmeter/results/results.jtl -e -o jmeter/results/report
```

## Recommendations

1. **Production Deployment**
   - Use Redis for distributed caching in multi-instance deployments
   - Configure connection pool based on actual database capacity
   - Set up Prometheus + Grafana for monitoring

2. **Further Optimizations**
   - Implement read replicas for read-heavy operations
   - Add database query result caching at JPA level
   - Consider async processing for non-critical operations

## Conclusion

The migration from the legacy system to Spring Boot 3.2+ with Java 21 provides significant performance improvements through connection pooling, caching, optimized indexes, and virtual threads. The target response time of 100ms is achievable for most operations under normal load conditions.
