# Online-Banking-System-using-Java

This is a Java-based online banking system developed for educational purposes. The system enables bank customers to manage their financial accounts through a web interface, performing common banking operations such as account creation, deposits, withdrawals, transfers, and transaction history inquiries.

## Project Structure

The project uses Maven for build management and follows a standard directory structure:

```
src/
├── main/java/com/mishra/
│   ├── Account.java           # User authentication and registration
│   ├── CheckingAccount.java   # Checking account operations
│   ├── SavingAccount.java     # Savings account operations (includes interest calculation)
│   ├── Transaction.java       # Transaction recording and search
│   ├── DBConnection.java      # Database connection utility
│   ├── LoginServlet.java      # Authentication servlet
│   └── SignUpServlet.java     # Registration servlet
└── test/java/com/mishra/
    ├── SavingAccountInterestTest.java    # TDD tests for interest calculation
    └── InterestTransactionTest.java      # TDD tests for interest transactions
```

## Building and Testing

### Prerequisites
- Java 11 or higher
- Maven 3.6+

### Build Commands
```bash
# Compile the project
mvn compile

# Run tests
mvn test

# Clean and build
mvn clean compile
```

## Features

### Existing Features
- User authentication (sign up, sign in, change password)
- Checking Account management (open, deposit, withdraw, get balance)
- Savings Account management (open, deposit, withdraw, get balance)
- Transaction recording and search by date range
- Transfer between accounts

### New Feature: Interest Calculation for Savings Account (TDD)

This feature implements interest calculation functionality for savings accounts as specified in the original requirements.

#### Feature Specification

**Simple Interest Calculation**
- Formula: `Interest = Principal × Rate × Time`
- Method: `calculateSimpleInterest(float principal, float annualRate, float timeInYears)`

**Compound Interest Calculation**
- Formula: `A = P(1 + r/n)^(nt)`, where Interest = A - P
- Method: `calculateCompoundInterest(float principal, float annualRate, float timeInYears, int compoundingFrequency)`
- Supports monthly (n=12) and yearly (n=1) compounding

**Interest Rate Management**
- `getInterestRate()` - Retrieve the current interest rate
- `setInterestRate(float rate)` - Set the interest rate (must be non-negative)

**Apply Interest**
- `calculateInterests()` - Calculate and apply interest to account balance, recording as a transaction

#### TDD Test Results

The feature follows Test-Driven Development (TDD) practices. Tests are written first to define expected behavior.

**Test Summary:**
| Test Class | Total | Passed | Failed | Errors |
|------------|-------|--------|--------|--------|
| SavingAccountInterestTest | 19 | 2 | 2 | 15 |
| InterestTransactionTest | 8 | 8 | 0 | 0 |
| **Total** | **27** | **10** | **2** | **15** |

**TDD Status: RED Phase**

All interest calculation tests fail with `UnsupportedOperationException` because the methods are stub implementations. This is the expected TDD workflow:
1. RED: Write failing tests (current state)
2. GREEN: Implement code to make tests pass
3. REFACTOR: Improve code while keeping tests green

#### Test Screenshots

![Test Results Summary](screenshots/test-results-summary.png)
![Test Results Details](screenshots/test-results-details.png)

#### Test Cases

**Simple Interest Tests:**
- `testCalculateSimpleInterest_ValidInputs` - Verify correct calculation with standard inputs
- `testCalculateSimpleInterest_ZeroBalance` - Interest should be 0 for zero balance
- `testCalculateSimpleInterest_ZeroRate` - Interest should be 0 for zero rate
- `testCalculateSimpleInterest_VariousInputs` - Parameterized test with multiple scenarios

**Compound Interest Tests:**
- `testCalculateCompoundInterest_Monthly` - Verify monthly compounding
- `testCalculateCompoundInterest_Yearly` - Verify yearly compounding
- `testCalculateCompoundInterest_MultipleYears` - Verify multi-year compounding
- `testCalculateCompoundInterest_InvalidFrequency` - Verify exception for invalid frequency

**Interest Rate Tests:**
- `testGetInterestRate` - Verify rate retrieval
- `testSetAndGetInterestRate` - Verify rate setting and retrieval
- `testSetInterestRate_NegativeRate` - Verify exception for negative rate

**Integration Tests:**
- `testApplyInterest_UpdatesBalance` - Verify balance update after applying interest
- `testCalculateInterests_MethodExists` - Verify method exists and is callable
- `testInterestCalculationWorkflow` - Full workflow test

## Original Requirements

Based on the use case, the following was implemented so that a customer can open a checking account and/or a savings account:

1. Create tables CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID), SavingsAccount(SavingsAccountNumber, CustomerName, Balance, InterestRate, CustomerID), Transactions(TransactionNumber, TransactionAmount, TransactionType, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID). Use varchar(50) for any non-numerical value including AccountNumber and TransactionNumber, and float for any numerical value. CustomerID here means Username.

2. Study entity class CheckingAccount.java, and then develop your entity classes SavingsAccount.java and Transaction.java that has a method for recording a transaction.

3. Add necessary statements to OpenBankAccountControl.java to open both Checking and Savings accounts, and record the transactions of opening deposits.

In continuation to the above:

1. Develop methods deposit(), withdraw() in your classes CheckingAccount and SavingsAccount, getBalance() and calculateInterests() in class SavingsAccount, searchTransaction() in class Transactions. Then implement Transfer, Deposit, and Withdraw functionalities.

2. Organize these functionalities as tabs in one window. The default tab is Account Overview. Tabs include: Account Overview, Open Account, Deposit, Withdraw, Transfer and Inquire Transactions.

## Database Schema

```sql
-- Account table for user authentication
Account(Username VARCHAR(50) PK, Password VARCHAR(50), Name VARCHAR(50))

-- Checking Account
CheckingAccount(CheckingAccountNumber VARCHAR(50) PK, CustomerName VARCHAR(50), 
                Balance FLOAT, CustomerID VARCHAR(50) FK)

-- Savings Account
SavingsAccount(SavingsAccountNumber VARCHAR(50) PK, CustomerName VARCHAR(50), 
               Balance FLOAT, InterestRate FLOAT, CustomerID VARCHAR(50) FK)

-- Transactions
Transactions(TransactionNumber VARCHAR(50) PK, TransactionAmount FLOAT,
             TransactionType VARCHAR(50), TransactionTime VARCHAR(50),
             TransactionDate VARCHAR(50), FromAccount VARCHAR(50),
             ToAccount VARCHAR(50), CustomerID VARCHAR(50) FK)
```

## Contributing

To implement the interest calculation feature (TDD GREEN phase):
1. Check out the branch: `devin/1770114514-interest-calculation-tdd-tests`
2. Implement the stub methods in `SavingAccount.java`
3. Run `mvn test` until all tests pass
4. Refactor as needed while keeping tests green
 
