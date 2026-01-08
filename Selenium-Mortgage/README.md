# Selenium Mortgage Calculator Tests

Comprehensive Selenium test suite for the Mortgage Calculator application, including Unit, Integration, and System tests.

## Test Structure

```
Selenium-Mortgage/
├── pom.xml                                    # Maven configuration with Selenium dependencies
├── README.md                                  # This file
└── src/test/
    ├── java/com/mortgage/tests/
    │   ├── unit/                              # Unit Tests
    │   │   └── MortgageCalculatorUnitTest.java
    │   ├── integration/                       # Integration Tests
    │   │   └── MortgageCalculatorIntegrationTest.java
    │   ├── system/                            # System Tests (Selenium WebDriver)
    │   │   └── MortgageCalculatorSystemTest.java
    │   ├── pages/                             # Page Object Model classes
    │   │   ├── BasePage.java
    │   │   └── MortgageCalculatorPage.java
    │   └── utils/                             # Test utilities
    │       ├── TestConfig.java
    │       ├── WebDriverFactory.java
    │       ├── ScreenshotUtil.java
    │       ├── WaitUtil.java
    │       └── TestDataProvider.java
    └── resources/
        └── test-config.properties             # Test configuration

```

## Test Categories

### Unit Tests (`@Tag("unit")`)
Tests for individual calculation methods and validation logic:
- Monthly payment calculation accuracy
- Total payment and interest calculations
- Input validation (principal, interest rate, loan term)
- Amortization schedule generation
- Edge cases and boundary values
- Precision and rounding tests

### Integration Tests (`@Tag("integration")`)
Tests for end-to-end calculation workflows:
- Complete mortgage calculation flow
- Amortization schedule consistency
- Comparison analysis (15-year vs 30-year)
- Data consistency across calculations
- Concurrent calculation handling
- Error handling and recovery

### System Tests (`@Tag("system")`)
Selenium WebDriver tests for UI functionality:
- Page load and navigation
- Basic calculation functionality
- Input validation in UI
- Amortization table display
- Reset functionality
- User interaction (keyboard navigation, form submission)
- Edge cases in UI
- Responsive design (desktop, tablet, mobile)
- Performance tests
- Accessibility tests

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Chrome browser (for Selenium tests)
- Mortgage Calculator application running on localhost:8080 (for system tests)

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Unit Tests Only
```bash
mvn test -Punit-tests
```

### Run Integration Tests Only
```bash
mvn test -Pintegration-tests
```

### Run System Tests Only
```bash
mvn test -Psystem-tests
```

### Run Tests with Specific Browser
```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=chrome
mvn test -Dbrowser=edge
```

### Run Tests in Headless Mode
```bash
mvn test -Dheadless=true
```

### Run Tests Against Different Environment
```bash
mvn test -DbaseUrl=http://staging.example.com
```

## Configuration

Edit `src/test/resources/test-config.properties` to customize:

```properties
# Browser settings
browser=chrome
headless=true

# Application settings
baseUrl=http://localhost:8080

# Timeout settings (in seconds)
implicitWait=10
explicitWait=15
pageLoadTimeout=30

# Screenshot settings
screenshotOnFailure=true
screenshotDir=target/screenshots
```

## Test Reports

After running tests, reports are available at:
- Surefire reports: `target/surefire-reports/`
- Screenshots (on failure): `target/screenshots/`

## Page Object Model

The test suite uses the Page Object Model (POM) design pattern:

- **BasePage**: Abstract base class with common web element interactions
- **MortgageCalculatorPage**: Page object for the mortgage calculator UI

## Test Data

Test data is provided through:
- `TestDataProvider`: Parameterized test data for various mortgage scenarios
- CSV sources in parameterized tests
- Inline test data for specific scenarios

## Key Test Scenarios

1. **Standard 30-year mortgage**: $300,000 at 6.5% for 30 years
2. **15-year mortgage**: $200,000 at 5.0% for 15 years
3. **High-value mortgage**: $500,000+ at various rates
4. **Zero interest rate**: Special case handling
5. **Edge cases**: Very small/large principals, high/low rates
6. **Invalid inputs**: Negative values, non-numeric inputs, empty fields

## Extending the Test Suite

### Adding New Unit Tests
Add test methods to `MortgageCalculatorUnitTest.java` with `@Tag("unit")`.

### Adding New Integration Tests
Add test methods to `MortgageCalculatorIntegrationTest.java` with `@Tag("integration")`.

### Adding New System Tests
Add test methods to `MortgageCalculatorSystemTest.java` with `@Tag("system")`.

### Adding New Page Objects
1. Create a new class extending `BasePage`
2. Define locators and page-specific methods
3. Use in system tests
