# Performance Testing for Online Banking System

This directory contains performance testing setup for the Online Banking System APIs using Apache JMeter.

## Overview

The performance test suite covers all major banking operations:

- **User Registration (SignUp)** - Tests new user account creation
- **User Login** - Tests authentication performance
- **Account Overview** - Tests balance retrieval for checking and savings accounts
- **Deposit** - Tests deposit operations to checking and savings accounts
- **Withdraw** - Tests withdrawal operations from checking accounts
- **Transfer** - Tests fund transfers between checking and savings accounts
- **Transaction Inquiry** - Tests transaction history search functionality

## Prerequisites

### Apache JMeter Installation

1. Download Apache JMeter from: https://jmeter.apache.org/download_jmeter.cgi
2. Extract the archive to your preferred location
3. Set the `JMETER_HOME` environment variable or add JMeter's `bin` directory to your PATH

```bash
# Example: Set JMETER_HOME
export JMETER_HOME=/path/to/apache-jmeter-5.6.3

# Or add to PATH
export PATH=$PATH:/path/to/apache-jmeter-5.6.3/bin
```

### Java Requirements

JMeter requires Java 8 or higher. Ensure Java is installed and `JAVA_HOME` is set.

## Directory Structure

```
performance-tests/
├── jmeter/
│   ├── banking-api-test-plan.jmx    # Main JMeter test plan
│   └── test-data/
│       └── users.csv                 # Test user data for authenticated tests
├── scripts/
│   ├── run-performance-tests.sh     # Main test runner script
│   └── run-load-test.sh             # Predefined load test scenarios
├── reports/                          # Generated test reports (gitignored)
└── README.md                         # This file
```

## Running Performance Tests

### Quick Start

```bash
# Run with default settings (localhost:8080)
./scripts/run-performance-tests.sh

# Run against a specific server
./scripts/run-performance-tests.sh --host myserver.com --port 8080

# Run with custom load parameters
./scripts/run-performance-tests.sh --threads 20 --loops 10 --rampup 60
```

### Using Predefined Scenarios

The `run-load-test.sh` script provides predefined test scenarios:

```bash
# Smoke test - Quick validation (5 users, 1 loop)
./scripts/run-load-test.sh smoke

# Light load test (10 users, 5 loops)
./scripts/run-load-test.sh light

# Medium load test (25 users, 10 loops)
./scripts/run-load-test.sh medium

# Heavy load test (50 users, 20 loops)
./scripts/run-load-test.sh heavy

# Stress test (100 users, 30 loops)
./scripts/run-load-test.sh stress

# Endurance test (20 users, 100 loops)
./scripts/run-load-test.sh endurance

# Custom scenario
./scripts/run-load-test.sh custom --threads 30 --loops 15 --rampup 60
```

### Command Line Options

| Option | Description | Default |
|--------|-------------|---------|
| `-h, --host` | Target server hostname | localhost |
| `-p, --port` | Target server port | 8080 |
| `-c, --context` | Application context path | /CSCI6810 |
| `-t, --threads` | Number of concurrent threads | 10 |
| `-r, --rampup` | Ramp-up period in seconds | 30 |
| `-l, --loops` | Number of loop iterations | 5 |
| `-j, --jmeter` | Path to JMeter installation | auto-detect |
| `-o, --output` | Output directory for reports | ../reports |

### Environment Variables

You can also configure tests using environment variables:

```bash
export HOST=myserver.com
export PORT=8080
export CONTEXT=/CSCI6810
export THREADS=20
export RAMP_UP=60
export LOOPS=10
export JMETER_HOME=/path/to/jmeter

./scripts/run-performance-tests.sh
```

## Test Plan Details

### Thread Groups

The test plan includes separate thread groups for each API operation, allowing you to:
- Run all tests together for comprehensive load testing
- Enable/disable specific thread groups in JMeter GUI for targeted testing

### Test Data

The test uses CSV data files for user credentials. Edit `jmeter/test-data/users.csv` to add your test users:

```csv
username,password,customerName
testuser1,TestPass123!,Test User One
testuser2,TestPass123!,Test User Two
```

**Important**: Ensure these users exist in your database before running authenticated tests.

### Assertions

Each request includes response code assertions to verify successful responses. Failed assertions are logged in the results.

### Think Time

Constant timers are included between requests to simulate realistic user behavior:
- Login/Overview: 500ms
- Deposit/Withdraw/Transfer: 1000ms
- SignUp: 1000ms

## Viewing Results

After running tests, reports are generated in the `reports/` directory:

- **HTML Report**: Open `reports/html_report_<timestamp>/index.html` in a browser for detailed visualizations
- **JTL Results**: Raw results in `reports/results_<timestamp>.jtl`
- **Summary CSV**: Aggregate statistics in `reports/summary-report.csv`
- **JMeter Log**: Execution log in `reports/jmeter_<timestamp>.log`

### Key Metrics to Monitor

- **Response Time**: Average, median, 90th/95th/99th percentiles
- **Throughput**: Requests per second
- **Error Rate**: Percentage of failed requests
- **Latency**: Time to first byte

## Running in JMeter GUI

For test development and debugging, you can open the test plan in JMeter GUI:

```bash
$JMETER_HOME/bin/jmeter -t jmeter/banking-api-test-plan.jmx
```

**Note**: Always run actual performance tests in non-GUI mode for accurate results.

## Customizing Tests

### Adding New Test Cases

1. Open `banking-api-test-plan.jmx` in JMeter GUI
2. Add new Thread Groups or HTTP Samplers as needed
3. Configure appropriate assertions and timers
4. Save the test plan

### Modifying Load Parameters

You can modify default values in the test plan's User Defined Variables section or override them via command line.

## Troubleshooting

### Common Issues

1. **JMeter not found**: Set `JMETER_HOME` or add JMeter to PATH
2. **Connection refused**: Verify the target server is running and accessible
3. **Authentication failures**: Ensure test users exist in the database
4. **Out of memory**: Increase JMeter heap size in `jmeter/bin/jmeter` script

### Increasing JMeter Memory

Edit `$JMETER_HOME/bin/jmeter` and modify:

```bash
HEAP="-Xms1g -Xmx2g -XX:MaxMetaspaceSize=256m"
```

## Best Practices

1. **Baseline Testing**: Establish baseline metrics before making changes
2. **Incremental Load**: Start with light load and gradually increase
3. **Monitor Server**: Watch server resources (CPU, memory, DB connections) during tests
4. **Isolated Environment**: Run tests in a dedicated environment when possible
5. **Consistent Data**: Use the same test data for comparable results
6. **Multiple Runs**: Run tests multiple times and average results

## Integration with CI/CD

For automated performance testing in CI/CD pipelines:

```bash
# Example: Run smoke test and fail if error rate > 5%
./scripts/run-load-test.sh smoke --host $TEST_SERVER

# Check results programmatically
# (Add custom result parsing as needed)
```

## API Endpoints Tested

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/CSCI6810/SignUpServlet` | POST | User registration |
| `/CSCI6810/OnlineLoginServlet` | POST | User authentication |
| `/CSCI6810/AccountOverview.jsp` | GET | Account balances |
| `/CSCI6810/Deposit.jsp` | POST | Deposit funds |
| `/CSCI6810/WithdrawServlet` | POST | Withdraw funds |
| `/CSCI6810/Transfer.jsp` | POST | Transfer between accounts |
| `/CSCI6810/InquireTransactions.jsp` | POST | Transaction history |
