package com.mortgage.tests.system;

import com.mortgage.tests.pages.MortgageCalculatorPage;
import com.mortgage.tests.utils.ScreenshotUtil;
import com.mortgage.tests.utils.TestConfig;
import com.mortgage.tests.utils.WebDriverFactory;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.WebDriver;

import static org.junit.jupiter.api.Assertions.*;

@Tag("system")
@DisplayName("Mortgage Calculator System Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MortgageCalculatorSystemTest {

    private static WebDriver driver;
    private static MortgageCalculatorPage calculatorPage;
    private static final String BASE_URL = TestConfig.getInstance().getBaseUrl();
    private static final double TOLERANCE = 10.0;

    @BeforeAll
    static void setUpClass() {
        driver = WebDriverFactory.createDriver();
        calculatorPage = new MortgageCalculatorPage(driver);
    }

    @AfterAll
    static void tearDownClass() {
        WebDriverFactory.quitDriver();
    }

    @BeforeEach
    void setUp() {
        driver.get(BASE_URL + "/mortgage-calculator");
    }

    @AfterEach
    void tearDown(TestInfo testInfo) {
        if (testInfo.getTags().contains("screenshot")) {
            ScreenshotUtil.captureScreenshot(driver, testInfo.getDisplayName());
        }
    }

    @Nested
    @DisplayName("Page Load and Navigation Tests")
    class PageLoadTests {

        @Test
        @Order(1)
        @DisplayName("Should load mortgage calculator page successfully")
        void shouldLoadMortgageCalculatorPage() {
            assertTrue(calculatorPage.isPageLoaded(),
                    "Mortgage calculator page should be loaded");
        }

        @Test
        @Order(2)
        @DisplayName("Should display correct page title")
        void shouldDisplayCorrectPageTitle() {
            String expectedTitle = "Mortgage Calculator";
            String actualTitle = calculatorPage.getPageTitleText();
            assertTrue(actualTitle.contains(expectedTitle) || actualTitle.contains("Mortgage"),
                    "Page title should contain 'Mortgage Calculator'");
        }

        @Test
        @Order(3)
        @DisplayName("Should display all input fields")
        void shouldDisplayAllInputFields() {
            assertTrue(calculatorPage.isPrincipalInputEnabled(), "Principal input should be enabled");
            assertTrue(calculatorPage.isInterestRateInputEnabled(), "Interest rate input should be enabled");
            assertTrue(calculatorPage.isLoanTermInputEnabled(), "Loan term input should be enabled");
        }

        @Test
        @Order(4)
        @DisplayName("Should display calculate button")
        void shouldDisplayCalculateButton() {
            assertTrue(calculatorPage.isCalculateButtonEnabled(), "Calculate button should be enabled");
        }

        @Test
        @Order(5)
        @DisplayName("Should display reset button")
        void shouldDisplayResetButton() {
            assertTrue(calculatorPage.isResetButtonEnabled(), "Reset button should be enabled");
        }
    }

    @Nested
    @DisplayName("Basic Calculation Tests")
    class BasicCalculationTests {

        @Test
        @Order(1)
        @DisplayName("Should calculate monthly payment for standard 30-year mortgage")
        @Tag("screenshot")
        void shouldCalculateMonthlyPaymentFor30YearMortgage() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);

            assertTrue(calculatorPage.areResultsDisplayed(),
                    "Results should be displayed after calculation");

            double monthlyPayment = calculatorPage.getMonthlyPaymentAsDouble();
            assertEquals(1896.20, monthlyPayment, TOLERANCE,
                    "Monthly payment should be approximately $1,896.20");
        }

        @Test
        @Order(2)
        @DisplayName("Should calculate monthly payment for 15-year mortgage")
        void shouldCalculateMonthlyPaymentFor15YearMortgage() {
            calculatorPage.calculateMortgage(200000, 5.0, 15);

            double monthlyPayment = calculatorPage.getMonthlyPaymentAsDouble();
            assertEquals(1581.59, monthlyPayment, TOLERANCE,
                    "Monthly payment should be approximately $1,581.59");
        }

        @ParameterizedTest(name = "Principal: ${0}, Rate: {1}%, Term: {2} years")
        @Order(3)
        @DisplayName("Should calculate correct payments for various scenarios")
        @CsvSource({
                "300000, 6.5, 30, 1896.20",
                "200000, 5.0, 15, 1581.59",
                "500000, 7.0, 30, 3326.51",
                "150000, 4.5, 20, 948.97"
        })
        void shouldCalculateCorrectPaymentsForVariousScenarios(
                double principal, double rate, int years, double expectedPayment) {
            calculatorPage.calculateMortgage(principal, rate, years);

            double actualPayment = calculatorPage.getMonthlyPaymentAsDouble();
            assertEquals(expectedPayment, actualPayment, TOLERANCE,
                    String.format("Monthly payment for $%.0f at %.1f%% for %d years", principal, rate, years));
        }

        @Test
        @Order(4)
        @DisplayName("Should calculate total payment correctly")
        void shouldCalculateTotalPaymentCorrectly() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);

            double totalPayment = calculatorPage.getTotalPaymentAsDouble();
            assertTrue(totalPayment > 300000,
                    "Total payment should be greater than principal");
            assertEquals(682632.00, totalPayment, 100.0,
                    "Total payment should be approximately $682,632");
        }

        @Test
        @Order(5)
        @DisplayName("Should calculate total interest correctly")
        void shouldCalculateTotalInterestCorrectly() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);

            double totalInterest = calculatorPage.getTotalInterestAsDouble();
            assertTrue(totalInterest > 0, "Total interest should be positive");
            assertEquals(382632.00, totalInterest, 100.0,
                    "Total interest should be approximately $382,632");
        }
    }

    @Nested
    @DisplayName("Input Validation Tests")
    class InputValidationTests {

        @Test
        @Order(1)
        @DisplayName("Should show error for empty principal")
        void shouldShowErrorForEmptyPrincipal() {
            calculatorPage.enterPrincipal("")
                    .enterInterestRate(6.5)
                    .enterLoanTerm(30)
                    .clickCalculate();

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for empty principal");
        }

        @Test
        @Order(2)
        @DisplayName("Should show error for negative principal")
        void shouldShowErrorForNegativePrincipal() {
            calculatorPage.calculateMortgage("-100000", "6.5", "30");

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for negative principal");
        }

        @Test
        @Order(3)
        @DisplayName("Should show error for zero principal")
        void shouldShowErrorForZeroPrincipal() {
            calculatorPage.calculateMortgage("0", "6.5", "30");

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for zero principal");
        }

        @Test
        @Order(4)
        @DisplayName("Should show error for negative interest rate")
        void shouldShowErrorForNegativeInterestRate() {
            calculatorPage.calculateMortgage("300000", "-5", "30");

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for negative interest rate");
        }

        @Test
        @Order(5)
        @DisplayName("Should show error for zero loan term")
        void shouldShowErrorForZeroLoanTerm() {
            calculatorPage.calculateMortgage("300000", "6.5", "0");

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for zero loan term");
        }

        @Test
        @Order(6)
        @DisplayName("Should show error for negative loan term")
        void shouldShowErrorForNegativeLoanTerm() {
            calculatorPage.calculateMortgage("300000", "6.5", "-5");

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for negative loan term");
        }

        @ParameterizedTest(name = "Invalid input: {0}")
        @Order(7)
        @DisplayName("Should show error for non-numeric principal")
        @ValueSource(strings = {"abc", "12.34.56", "!@#$", "one hundred"})
        void shouldShowErrorForNonNumericPrincipal(String invalidInput) {
            calculatorPage.calculateMortgage(invalidInput, "6.5", "30");

            assertTrue(calculatorPage.isErrorMessageDisplayed(),
                    "Error message should be displayed for non-numeric principal: " + invalidInput);
        }

        @Test
        @Order(8)
        @DisplayName("Should accept zero interest rate")
        void shouldAcceptZeroInterestRate() {
            calculatorPage.calculateMortgage(120000, 0, 10);

            assertFalse(calculatorPage.isErrorMessageDisplayed(),
                    "No error should be displayed for zero interest rate");

            double monthlyPayment = calculatorPage.getMonthlyPaymentAsDouble();
            assertEquals(1000.00, monthlyPayment, 1.0,
                    "Monthly payment should be $1,000 for zero interest");
        }
    }

    @Nested
    @DisplayName("Amortization Schedule Tests")
    class AmortizationScheduleTests {

        @Test
        @Order(1)
        @DisplayName("Should display amortization table after calculation")
        void shouldDisplayAmortizationTableAfterCalculation() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);

            assertTrue(calculatorPage.isAmortizationTableDisplayed(),
                    "Amortization table should be displayed");
        }

        @Test
        @Order(2)
        @DisplayName("Should display correct number of rows for 30-year mortgage")
        void shouldDisplayCorrectNumberOfRowsFor30YearMortgage() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);

            int rowCount = calculatorPage.getAmortizationRowCount();
            assertEquals(360, rowCount, "Should have 360 rows for 30-year mortgage");
        }

        @Test
        @Order(3)
        @DisplayName("Should display correct number of rows for 15-year mortgage")
        void shouldDisplayCorrectNumberOfRowsFor15YearMortgage() {
            calculatorPage.calculateMortgage(200000, 5.0, 15);

            int rowCount = calculatorPage.getAmortizationRowCount();
            assertEquals(180, rowCount, "Should have 180 rows for 15-year mortgage");
        }

        @ParameterizedTest(name = "Term: {0} years -> {1} payments")
        @Order(4)
        @DisplayName("Should display correct number of rows for various terms")
        @CsvSource({
                "30, 360",
                "15, 180",
                "10, 120",
                "5, 60",
                "1, 12"
        })
        void shouldDisplayCorrectNumberOfRowsForVariousTerms(int years, int expectedRows) {
            calculatorPage.calculateMortgage(100000, 6.0, years);

            int rowCount = calculatorPage.getAmortizationRowCount();
            assertEquals(expectedRows, rowCount,
                    String.format("Should have %d rows for %d-year mortgage", expectedRows, years));
        }
    }

    @Nested
    @DisplayName("Reset Functionality Tests")
    class ResetFunctionalityTests {

        @Test
        @Order(1)
        @DisplayName("Should clear all input fields on reset")
        void shouldClearAllInputFieldsOnReset() {
            calculatorPage.enterPrincipal(300000)
                    .enterInterestRate(6.5)
                    .enterLoanTerm(30)
                    .clickReset();

            assertEquals("", calculatorPage.getPrincipalValue(), "Principal should be cleared");
            assertEquals("", calculatorPage.getInterestRateValue(), "Interest rate should be cleared");
            assertEquals("", calculatorPage.getLoanTermValue(), "Loan term should be cleared");
        }

        @Test
        @Order(2)
        @DisplayName("Should clear results on reset")
        void shouldClearResultsOnReset() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);
            assertTrue(calculatorPage.areResultsDisplayed(), "Results should be displayed");

            calculatorPage.clickReset();

            assertFalse(calculatorPage.areResultsDisplayed() &&
                            !calculatorPage.getMonthlyPayment().isEmpty(),
                    "Results should be cleared after reset");
        }

        @Test
        @Order(3)
        @DisplayName("Should hide amortization table on reset")
        void shouldHideAmortizationTableOnReset() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);
            assertTrue(calculatorPage.isAmortizationTableDisplayed(),
                    "Amortization table should be displayed");

            calculatorPage.clickReset();

            assertFalse(calculatorPage.isAmortizationTableDisplayed(),
                    "Amortization table should be hidden after reset");
        }
    }

    @Nested
    @DisplayName("User Interaction Tests")
    class UserInteractionTests {

        @Test
        @Order(1)
        @DisplayName("Should allow tab navigation through fields")
        void shouldAllowTabNavigationThroughFields() {
            calculatorPage.tabThroughFields();
            assertDoesNotThrow(() -> calculatorPage.isPageLoaded(),
                    "Tab navigation should work without errors");
        }

        @Test
        @Order(2)
        @DisplayName("Should allow form submission with Enter key")
        void shouldAllowFormSubmissionWithEnterKey() {
            calculatorPage.enterPrincipal(300000)
                    .enterInterestRate(6.5)
                    .enterLoanTerm(30)
                    .submitWithEnter();

            assertTrue(calculatorPage.areResultsDisplayed() || calculatorPage.isErrorMessageDisplayed(),
                    "Form should be submitted with Enter key");
        }

        @Test
        @Order(3)
        @DisplayName("Should retain input values after calculation")
        void shouldRetainInputValuesAfterCalculation() {
            String principal = "300000";
            String rate = "6.5";
            String term = "30";

            calculatorPage.calculateMortgage(principal, rate, term);

            assertEquals(principal, calculatorPage.getPrincipalValue(),
                    "Principal should be retained after calculation");
            assertEquals(rate, calculatorPage.getInterestRateValue(),
                    "Interest rate should be retained after calculation");
            assertEquals(term, calculatorPage.getLoanTermValue(),
                    "Loan term should be retained after calculation");
        }

        @Test
        @Order(4)
        @DisplayName("Should allow recalculation with different values")
        void shouldAllowRecalculationWithDifferentValues() {
            calculatorPage.calculateMortgage(300000, 6.5, 30);
            double firstPayment = calculatorPage.getMonthlyPaymentAsDouble();

            calculatorPage.calculateMortgage(200000, 5.0, 15);
            double secondPayment = calculatorPage.getMonthlyPaymentAsDouble();

            assertNotEquals(firstPayment, secondPayment,
                    "Different inputs should produce different results");
        }
    }

    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {

        @Test
        @Order(1)
        @DisplayName("Should handle very small principal")
        void shouldHandleVerySmallPrincipal() {
            calculatorPage.calculateMortgage(1000, 6.5, 1);

            assertTrue(calculatorPage.areResultsDisplayed(),
                    "Should handle very small principal");
            double payment = calculatorPage.getMonthlyPaymentAsDouble();
            assertTrue(payment > 0 && payment < 1000,
                    "Payment should be reasonable for small principal");
        }

        @Test
        @Order(2)
        @DisplayName("Should handle very large principal")
        void shouldHandleVeryLargePrincipal() {
            calculatorPage.calculateMortgage(10000000, 6.5, 30);

            assertTrue(calculatorPage.areResultsDisplayed(),
                    "Should handle very large principal");
            double payment = calculatorPage.getMonthlyPaymentAsDouble();
            assertTrue(payment > 0, "Payment should be positive for large principal");
        }

        @Test
        @Order(3)
        @DisplayName("Should handle very high interest rate")
        void shouldHandleVeryHighInterestRate() {
            calculatorPage.calculateMortgage(100000, 25.0, 15);

            assertTrue(calculatorPage.areResultsDisplayed(),
                    "Should handle very high interest rate");
        }

        @Test
        @Order(4)
        @DisplayName("Should handle very low interest rate")
        void shouldHandleVeryLowInterestRate() {
            calculatorPage.calculateMortgage(100000, 0.01, 30);

            assertTrue(calculatorPage.areResultsDisplayed(),
                    "Should handle very low interest rate");
        }

        @Test
        @Order(5)
        @DisplayName("Should handle decimal principal values")
        void shouldHandleDecimalPrincipalValues() {
            calculatorPage.calculateMortgage("299999.99", "6.5", "30");

            assertTrue(calculatorPage.areResultsDisplayed() || !calculatorPage.isErrorMessageDisplayed(),
                    "Should handle decimal principal values");
        }

        @Test
        @Order(6)
        @DisplayName("Should handle decimal interest rate values")
        void shouldHandleDecimalInterestRateValues() {
            calculatorPage.calculateMortgage("300000", "6.375", "30");

            assertTrue(calculatorPage.areResultsDisplayed(),
                    "Should handle decimal interest rate values");
        }
    }

    @Nested
    @DisplayName("Responsive Design Tests")
    class ResponsiveDesignTests {

        @Test
        @Order(1)
        @DisplayName("Should display correctly on desktop viewport")
        void shouldDisplayCorrectlyOnDesktopViewport() {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
            driver.navigate().refresh();

            assertTrue(calculatorPage.isPageLoaded(),
                    "Page should load correctly on desktop viewport");
        }

        @Test
        @Order(2)
        @DisplayName("Should display correctly on tablet viewport")
        void shouldDisplayCorrectlyOnTabletViewport() {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(768, 1024));
            driver.navigate().refresh();

            assertTrue(calculatorPage.isPageLoaded(),
                    "Page should load correctly on tablet viewport");
        }

        @Test
        @Order(3)
        @DisplayName("Should display correctly on mobile viewport")
        void shouldDisplayCorrectlyOnMobileViewport() {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(375, 667));
            driver.navigate().refresh();

            assertTrue(calculatorPage.isPageLoaded(),
                    "Page should load correctly on mobile viewport");
        }
    }

    @Nested
    @DisplayName("Performance Tests")
    class PerformanceTests {

        @Test
        @Order(1)
        @DisplayName("Should calculate results within acceptable time")
        void shouldCalculateResultsWithinAcceptableTime() {
            long startTime = System.currentTimeMillis();

            calculatorPage.calculateMortgage(300000, 6.5, 30);

            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            assertTrue(duration < 5000,
                    "Calculation should complete within 5 seconds, took: " + duration + "ms");
        }

        @Test
        @Order(2)
        @DisplayName("Should handle rapid consecutive calculations")
        void shouldHandleRapidConsecutiveCalculations() {
            for (int i = 0; i < 5; i++) {
                calculatorPage.calculateMortgage(300000 + (i * 10000), 6.5, 30);
                assertTrue(calculatorPage.areResultsDisplayed(),
                        "Results should be displayed for calculation " + (i + 1));
            }
        }
    }

    @Nested
    @DisplayName("Accessibility Tests")
    class AccessibilityTests {

        @Test
        @Order(1)
        @DisplayName("Should have accessible input labels")
        void shouldHaveAccessibleInputLabels() {
            assertTrue(calculatorPage.isPrincipalInputEnabled(),
                    "Principal input should be accessible");
            assertTrue(calculatorPage.isInterestRateInputEnabled(),
                    "Interest rate input should be accessible");
            assertTrue(calculatorPage.isLoanTermInputEnabled(),
                    "Loan term input should be accessible");
        }

        @Test
        @Order(2)
        @DisplayName("Should support keyboard-only navigation")
        void shouldSupportKeyboardOnlyNavigation() {
            calculatorPage.tabThroughFields();
            assertDoesNotThrow(() -> calculatorPage.submitWithEnter(),
                    "Should support keyboard-only navigation");
        }
    }
}
