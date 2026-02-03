# Online Banking System - JMeter Performance Test Suite

This directory contains comprehensive JMeter performance test scripts for the Online Banking System. The test suite covers six critical performance scenarios designed to evaluate system behavior under various load conditions.

## Prerequisites

Before running the performance tests, ensure you have the following installed:

- Apache JMeter 5.6.3 or later (download from https://jmeter.apache.org/download_jmeter.cgi)
- Java JDK 8 or later
- The Online Banking System application deployed and running
- SQL Server database configured and accessible

## Directory Structure

```
performance-tests/
├── jmeter/
│   └── OnlineBankingPerformanceTests.jmx    # Main JMeter test plan
├── test-data/
│   ├── deposit_users.csv                     # Test users for deposit scenarios
│   ├── withdrawal_users.csv                  # Test users for withdrawal scenarios
│   ├── transaction_users.csv                 # Test users for transaction recording
│   ├── search_users.csv                      # Test users for transaction search
│   ├── balance_users.csv                     # Test users for balance inquiry
│   └── transfer_users.csv                    # Test users for transfer scenarios
├── results/                                  # Generated test results (created at runtime)
└── README.md                                 # This documentation
```

## Test Scenarios

### Scenario 1: Deposit Transaction Load Test

Tests the `deposit()` method under concurrent load for both checking and savings accounts.

**Source Code References:**
- `CheckingAccount.java:164-186`
- `SavingAccount.java:158-180`

**Parameters:**
| Parameter | Default | Description |
|-----------|---------|-------------|
| deposit.threads | 50 | Concurrent users (configurable: 50, 100, 200, 500) |
| deposit.loops | 1000 | Deposits per user |
| deposit.rampup | 60 | Ramp-up time in seconds |
| deposit.throughput | 600 | Target throughput (requests/minute) |

**Key Metrics:**
- Database connection creation/closure time
- SELECT query response time (balance retrieval)
- UPDATE query execution time
- End-to-end transaction completion time

**Success Criteria:**
- Response time < 2 seconds per deposit
- Success rate > 99%

### Scenario 2: Withdrawal Transaction Stress Test

Tests the `Withdraw()` method with insufficient balance scenarios and concurrent withdrawals.

**Source Code References:**
- `CheckingAccount.java:207-254`
- `SavingAccount.java:202-252`

**Parameters:**
| Parameter | Default | Description |
|-----------|---------|-------------|
| withdraw.threads | 100 | Concurrent users (configurable: 100, 250, 500) |
| withdraw.loops | 500 | Withdrawals per user |
| withdraw.rampup | 60 | Ramp-up time in seconds |
| withdraw.throughput | 300 | Target throughput (requests/minute) |
| race.threads | 10 | Threads for race condition testing |
| race.loops | 100 | Iterations for race condition testing |

**Critical Test Cases:**
- Normal withdrawals within balance
- Insufficient balance scenarios (amount exceeds balance)
- Large withdrawal amounts ($50,000+)
- Zero balance withdrawal attempts
- Race condition testing (multiple concurrent withdrawals from same account)

**Success Criteria:**
- Response time < 2 seconds per withdrawal
- Success rate > 99% (excluding insufficient balance cases)

### Scenario 3: Transaction Recording Performance Test

Tests the `recordTransaction()` method which generates unique transaction numbers and logs all operations.

**Source Code Reference:**
- `Transaction.java:46-95`

**Parameters:**
| Parameter | Default | Description |
|-----------|---------|-------------|
| transaction.threads | 200 | Concurrent users (configurable: 200, 500, 1000) |
| transaction.loops | 100 | Transactions per user |
| transaction.rampup | 30 | Ramp-up time in seconds |
| transaction.throughput | 1200 | Target throughput (requests/minute) |

**Key Concerns:**
- Random transaction number collision probability under high load (lines 55-61)
- INSERT statement performance with concurrent writes
- Timestamp generation accuracy (LocalTime and LocalDate at lines 63-68)

**Success Criteria:**
- Response time < 1 second per record
- Zero transaction number collisions

### Scenario 4: Transaction Search Query Performance Test

Tests the `searchTransaction()` method with date range queries.

**Source Code Reference:**
- `Transaction.java:96-143`

**Parameters:**
| Parameter | Default | Description |
|-----------|---------|-------------|
| search.threads | 50 | Concurrent users (configurable: 50, 100, 200) |
| search.loops | 50 | Searches per user |
| search.rampup | 30 | Ramp-up time in seconds |
| search.throughput | 120 | Target throughput (requests/minute) |

**Date Range Scenarios:**
- 1 day range (expected response time < 1s)
- 1 week range (expected response time < 2s)
- 1 month range (expected response time < 3s)
- 1 year range (expected response time < 5s)

**Query Pattern:**
```sql
SELECT * FROM Transactions WHERE TransactionDate BETWEEN '...' AND '...'
```

**Success Criteria:**
- Response time < 3 seconds for 1 month range
- Efficient Vector population with large result sets (100, 1000, 10000 transactions)

### Scenario 5: Balance Inquiry Load Test

Tests the `getBalance()` methods under high-frequency read operations.

**Source Code References:**
- `CheckingAccount.java:131-162`
- `SavingAccount.java:126-157`

**Parameters:**
| Parameter | Default | Description |
|-----------|---------|-------------|
| balance.threads | 500 | Concurrent users (configurable: 500, 1000, 2000) |
| balance.loops | 100 | Balance checks per user |
| balance.rampup | 60 | Ramp-up time in seconds |
| balance.throughput | 6000 | Target throughput (requests/minute) |

**Success Criteria:**
- Response time < 500ms per query
- Query frequency: 10 balance checks per second per user
- Note: No caching implemented in the application

### Scenario 6: End-to-End Transfer Scenario

Tests complete transfer flow: withdrawal from source + deposit to destination + transaction recording.

**Parameters:**
| Parameter | Default | Description |
|-----------|---------|-------------|
| transfer.threads | 100 | Concurrent transfers (configurable: 100, 250, 500) |
| transfer.loops | 50 | Transfers per user |
| transfer.rampup | 30 | Ramp-up time in seconds |
| transfer.throughput | 180 | Target throughput (requests/minute) |
| concurrent.transfer.threads | 5 | Threads for concurrent transfer testing |
| concurrent.transfer.loops | 50 | Iterations for concurrent transfer testing |

**Transfer Types:**
- Checking-to-Savings
- Savings-to-Checking
- Same-type transfers

**Critical Failure Scenarios Tested:**
- Partial transfer completion (withdrawal succeeds, deposit fails)
- Transaction recording failure after successful transfer
- Concurrent transfers from same source account
- Atomicity verification (total balance preservation)

**Success Criteria:**
- Total transfer time < 5 seconds
- Atomicity risk: High (no transaction boundaries implemented - test verifies this)

## Running the Tests

### GUI Mode (for test development and debugging)

```bash
# Navigate to JMeter bin directory
cd /path/to/apache-jmeter-5.6.3/bin

# Launch JMeter GUI
./jmeter.sh

# Open the test plan: performance-tests/jmeter/OnlineBankingPerformanceTests.jmx
```

### Non-GUI Mode (for actual performance testing)

```bash
# Basic execution
jmeter -n -t /path/to/OnlineBankingPerformanceTests.jmx -l results.jtl

# With custom parameters for Scenario 1 (Deposit Load Test)
jmeter -n -t OnlineBankingPerformanceTests.jmx \
  -Jdeposit.threads=200 \
  -Jdeposit.loops=1000 \
  -Jdeposit.rampup=120 \
  -Jresults.path=./results \
  -l results/deposit_test.jtl

# With custom server configuration
jmeter -n -t OnlineBankingPerformanceTests.jmx \
  -JSERVER_HOST=192.168.1.100 \
  -JSERVER_PORT=8080 \
  -JCONTEXT_PATH=/CSCI6810 \
  -l results/test_results.jtl

# Full test with all scenarios
jmeter -n -t OnlineBankingPerformanceTests.jmx \
  -Jdeposit.threads=100 \
  -Jwithdraw.threads=100 \
  -Jtransaction.threads=200 \
  -Jsearch.threads=50 \
  -Jbalance.threads=500 \
  -Jtransfer.threads=100 \
  -Jresults.path=./results \
  -l results/full_test.jtl
```

### Running Individual Scenarios

To run only specific scenarios, disable other Thread Groups in the JMeter GUI or use the following approach:

```bash
# Run only Deposit Load Test (disable others in GUI first, then save)
jmeter -n -t OnlineBankingPerformanceTests_DepositOnly.jmx -l deposit_results.jtl
```

## Configuration Parameters

### Server Configuration

| Parameter | Default | Description |
|-----------|---------|-------------|
| SERVER_HOST | localhost | Application server hostname |
| SERVER_PORT | 8080 | Application server port |
| CONTEXT_PATH | /CSCI6810 | Application context path |
| DB_HOST | 127.0.0.1 | Database server hostname |
| DB_PORT | 1433 | Database server port |
| DB_NAME | JavaClass | Database name |

### Test Data Configuration

| Parameter | Default | Description |
|-----------|---------|-------------|
| test.data.path | ../test-data | Path to CSV test data files |
| results.path | results | Path for output results |

## Test Data Files

### deposit_users.csv
Contains 50 test users with checking and savings account numbers for deposit testing.

### withdrawal_users.csv
Contains 31 test users with account balances for withdrawal testing, including:
- Users with various balance levels
- Users with zero balance (for edge case testing)
- High-balance users (for large withdrawal testing)
- A dedicated race condition test user

### transaction_users.csv
Contains 60 test users for transaction recording performance testing.

### search_users.csv
Contains 30 test users for transaction search testing.

### balance_users.csv
Contains 100 test users for high-frequency balance inquiry testing.

### transfer_users.csv
Contains 31 test users with balances for transfer testing, including a dedicated concurrent transfer test user.

## Output Reports

The test plan generates the following reports in the results directory:

| File | Description |
|------|-------------|
| aggregate_report.csv | Statistical summary (avg, min, max, throughput, error %) |
| summary_report.csv | Summary statistics per sampler |
| response_times.csv | Response time data over time |
| detailed_results.jtl | Detailed JTL file for further analysis |

### Generating HTML Report

After test execution, generate an HTML dashboard report:

```bash
jmeter -g results/detailed_results.jtl -o results/html-report
```

## Assertions and Thresholds

### Response Time Assertions

| Scenario | Maximum Response Time |
|----------|----------------------|
| Deposit | 2000ms |
| Withdrawal | 2000ms |
| Transaction Recording | 1000ms |
| Transaction Search (1 month) | 3000ms |
| Balance Inquiry | 500ms |
| End-to-End Transfer | 5000ms |

### Success Rate Targets

- All scenarios: > 99% success rate
- Withdrawal (excluding insufficient balance): > 99%

## Troubleshooting

### Common Issues

1. **Connection Refused**: Ensure the application server is running and accessible at the configured host/port.

2. **Database Connection Errors**: Verify SQL Server is running and the connection string in `DBConnection.java` is correct.

3. **Out of Memory**: Increase JMeter heap size:
   ```bash
   export HEAP="-Xms1g -Xmx4g"
   ```

4. **CSV File Not Found**: Ensure the `test.data.path` parameter points to the correct directory.

5. **High Error Rate**: Check application logs for exceptions. The application may not handle concurrent requests well due to lack of connection pooling.

### Performance Tuning Tips

1. **JMeter Settings**: For large-scale tests, increase the number of threads in `jmeter.properties`:
   ```properties
   httpclient4.retrycount=0
   httpsampler.max_redirects=5
   ```

2. **Disable Listeners**: In non-GUI mode, listeners are automatically disabled for better performance.

3. **Distributed Testing**: For very high loads, consider using JMeter distributed testing with multiple slave machines.

## Known Application Limitations

Based on code analysis, the following performance concerns exist in the application:

1. **No Connection Pooling**: Each operation creates a new database connection (`DBConnection.openConn()`), which is inefficient under load.

2. **No Transaction Boundaries**: Transfer operations (withdrawal + deposit) are not atomic, risking partial completion.

3. **Race Conditions**: Concurrent withdrawals from the same account may cause balance inconsistencies due to read-modify-write patterns without locking.

4. **Transaction Number Collisions**: The random number generation for transaction IDs (range 1000-10998) may cause collisions under high load.

5. **No Caching**: Balance queries always hit the database, with no caching layer.

These tests are designed to expose and measure the impact of these limitations under load.

## Contributing

When adding new test scenarios:

1. Add a new Thread Group to the JMX file
2. Create corresponding CSV test data files
3. Update this README with scenario documentation
4. Include appropriate assertions and listeners
