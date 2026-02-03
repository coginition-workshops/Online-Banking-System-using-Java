# Selenium Tests for Online Banking System

This project contains automated Selenium WebDriver tests for the Online Banking System Java application.

## Project Structure

```
selenium-tests/
├── pom.xml                                    # Maven configuration
├── src/test/java/com/banking/
│   ├── pages/                                 # Page Object Model classes
│   │   ├── LoginPage.java
│   │   ├── SignUpPage.java
│   │   ├── NavigationPage.java
│   │   ├── AccountOverviewPage.java
│   │   ├── DepositPage.java
│   │   ├── WithdrawPage.java
│   │   ├── TransferPage.java
│   │   ├── OpenBankAccountPage.java
│   │   └── InquireTransactionsPage.java
│   ├── tests/                                 # Test classes
│   │   ├── LoginTest.java
│   │   ├── SignUpTest.java
│   │   ├── AccountOverviewTest.java
│   │   ├── DepositTest.java
│   │   ├── WithdrawTest.java
│   │   ├── TransferTest.java
│   │   └── InquireTransactionsTest.java
│   └── utils/                                 # Utility classes
│       ├── BaseTest.java
│       └── TestConfig.java
└── src/test/resources/
    └── testng.xml                             # TestNG suite configuration
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Chrome browser installed
- The Online Banking System application running on localhost:8080

## Configuration

Update the `TestConfig.java` file to configure:
- `BASE_URL`: The base URL of the application (default: `http://localhost:8080/CSCI6810`)
- `TEST_USERNAME`: Test user credentials
- `TEST_PASSWORD`: Test user password
- Timeout settings for waits

## Running Tests

### Run all tests
```bash
cd selenium-tests
mvn clean test
```

### Run specific test class
```bash
mvn test -Dtest=LoginTest
```

### Run tests with specific TestNG suite
```bash
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

## Test Coverage

### Authentication Tests
- Login page elements verification
- Successful login with valid credentials
- Login failure with empty username/password
- Login failure with invalid credentials
- Navigation links verification after login
- Sign up page accessibility

### Sign Up Tests
- Sign up page elements verification
- Successful user registration
- Registration failure with empty fields
- Registration failure with mismatched passwords
- Reset button functionality

### Account Overview Tests
- Account overview page accessibility
- Checking account display verification
- Saving account display verification
- Account numbers and balances display
- Refresh button functionality

### Deposit Tests
- Deposit page accessibility
- Deposit form elements verification
- Deposit to checking account
- Deposit to savings account
- Account type selection
- Amount field validation

### Withdraw Tests
- Withdraw page accessibility
- Withdraw form elements verification
- Withdraw from checking account
- Withdraw from savings account
- Insufficient funds handling
- Zero amount handling

### Transfer Tests
- Transfer page accessibility
- Transfer form default selections
- Transfer from checking to savings
- Transfer from savings to checking
- Account selection functionality
- Insufficient funds handling

### Transaction Inquiry Tests
- Inquire transactions page accessibility
- Date fields input validation
- Search with valid date range
- Search with current month
- Empty date fields handling
- Invalid date range handling

## Page Object Model

The tests use the Page Object Model (POM) design pattern for better maintainability:
- Each page has its own class with locators and methods
- Tests interact with pages through page object methods
- Frame switching is handled in the BaseTest class

## Frame Handling

The application uses HTML framesets. The tests handle frame switching:
- `logo` frame: Contains the bank logo
- `menu` frame: Contains login form and navigation links
- `display` frame: Contains the main content (account operations)

## Dependencies

- Selenium WebDriver 4.15.0
- TestNG 7.8.0
- WebDriverManager 5.6.2 (automatic driver management)
- SLF4J for logging
