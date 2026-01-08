# Mortgage Calculator

A Java application to calculate mortgage payments, total interest, and generate amortization schedules.

## Features

- Calculate monthly mortgage payments
- Calculate total payment over the loan term
- Calculate total interest paid
- Generate detailed amortization schedules with yearly summaries
- Support for both interactive and command-line modes
- Input validation and error handling

## Requirements

- Java 17 or higher
- Maven 3.6+

## Building the Application

```bash
mvn clean package
```

## Running the Application

### Interactive Mode

```bash
mvn exec:java
```

Or after building:

```bash
java -jar target/mortgage-calculator-1.0.0.jar
```

### Command-Line Mode

```bash
java -jar target/mortgage-calculator-1.0.0.jar <principal> <annual_interest_rate> <loan_term_years>
```

Example:
```bash
java -jar target/mortgage-calculator-1.0.0.jar 300000 6.5 30
```

## Running Tests

```bash
mvn test
```

## Example Output

```
================================================================================
                    MORTGAGE SUMMARY
================================================================================
Loan Amount:          $300,000.00
Annual Interest Rate: 6.500%
Loan Term:            30 years (360 months)
--------------------------------------------------------------------------------
Monthly Payment:      $1,896.20
Total Payment:        $682,632.00
Total Interest:       $382,632.00
Interest as % of Loan: 127.54%
================================================================================
```

## Project Structure

```
mortgage-calculator/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/mortgage/calculator/
    │   ├── MortgageCalculator.java    # Core calculation logic
    │   └── MortgageApp.java           # Main application with UI
    └── test/java/com/mortgage/calculator/
        └── MortgageCalculatorTest.java # Unit tests
```

## API Usage

```java
MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);

BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();
BigDecimal totalPayment = calculator.calculateTotalPayment();
BigDecimal totalInterest = calculator.calculateTotalInterest();

List<AmortizationEntry> schedule = calculator.generateAmortizationSchedule();
```
