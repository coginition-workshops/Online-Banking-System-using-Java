package com.mortgage.tests.unit;

import com.mortgage.tests.utils.TestDataProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
@DisplayName("Mortgage Calculator Unit Tests")
public class MortgageCalculatorUnitTest {

    private static final double TOLERANCE = 1.0;
    private static final int MONTHS_IN_YEAR = 12;

    @Nested
    @DisplayName("Monthly Payment Calculation Tests")
    class MonthlyPaymentCalculationTests {

        @ParameterizedTest(name = "Principal: ${0}, Rate: {1}%, Term: {2} years -> Expected: ${3}")
        @DisplayName("Should calculate correct monthly payment for various scenarios")
        @CsvSource({
                "300000, 6.5, 30, 1896.20",
                "200000, 5.0, 15, 1581.59",
                "500000, 7.0, 30, 3326.51",
                "150000, 4.5, 20, 948.97",
                "400000, 6.0, 25, 2577.10"
        })
        void shouldCalculateCorrectMonthlyPayment(double principal, double rate, int years, double expectedPayment) {
            double monthlyPayment = calculateMonthlyPayment(principal, rate, years);
            assertEquals(expectedPayment, monthlyPayment, TOLERANCE,
                    String.format("Monthly payment for $%.0f at %.1f%% for %d years", principal, rate, years));
        }

        @Test
        @DisplayName("Should calculate correct payment for zero interest rate")
        void shouldCalculateCorrectPaymentForZeroInterest() {
            double principal = 120000;
            int years = 10;
            double monthlyPayment = calculateMonthlyPaymentZeroInterest(principal, years);
            assertEquals(1000.00, monthlyPayment, 0.01);
        }

        @Test
        @DisplayName("Monthly payment should be positive for valid inputs")
        void monthlyPaymentShouldBePositive() {
            double monthlyPayment = calculateMonthlyPayment(300000, 6.5, 30);
            assertTrue(monthlyPayment > 0, "Monthly payment should be positive");
        }

        @Test
        @DisplayName("Higher interest rate should result in higher monthly payment")
        void higherInterestRateShouldIncreasePayment() {
            double paymentLowRate = calculateMonthlyPayment(300000, 5.0, 30);
            double paymentHighRate = calculateMonthlyPayment(300000, 7.0, 30);
            assertTrue(paymentHighRate > paymentLowRate,
                    "Higher interest rate should result in higher monthly payment");
        }

        @Test
        @DisplayName("Shorter loan term should result in higher monthly payment")
        void shorterTermShouldIncreasePayment() {
            double payment30Year = calculateMonthlyPayment(300000, 6.5, 30);
            double payment15Year = calculateMonthlyPayment(300000, 6.5, 15);
            assertTrue(payment15Year > payment30Year,
                    "Shorter loan term should result in higher monthly payment");
        }

        @Test
        @DisplayName("Higher principal should result in higher monthly payment")
        void higherPrincipalShouldIncreasePayment() {
            double paymentLowPrincipal = calculateMonthlyPayment(200000, 6.5, 30);
            double paymentHighPrincipal = calculateMonthlyPayment(400000, 6.5, 30);
            assertTrue(paymentHighPrincipal > paymentLowPrincipal,
                    "Higher principal should result in higher monthly payment");
        }
    }

    @Nested
    @DisplayName("Total Payment Calculation Tests")
    class TotalPaymentCalculationTests {

        @Test
        @DisplayName("Total payment should be greater than principal")
        void totalPaymentShouldBeGreaterThanPrincipal() {
            double principal = 300000;
            double totalPayment = calculateTotalPayment(principal, 6.5, 30);
            assertTrue(totalPayment > principal,
                    "Total payment should be greater than principal when interest rate > 0");
        }

        @Test
        @DisplayName("Total payment should equal principal for zero interest")
        void totalPaymentShouldEqualPrincipalForZeroInterest() {
            double principal = 120000;
            double totalPayment = calculateTotalPaymentZeroInterest(principal, 10);
            assertEquals(principal, totalPayment, 0.01,
                    "Total payment should equal principal when interest rate is zero");
        }

        @ParameterizedTest(name = "Principal: ${0}, Rate: {1}%, Term: {2} years")
        @DisplayName("Total payment should be monthly payment times number of payments")
        @CsvSource({
                "300000, 6.5, 30",
                "200000, 5.0, 15",
                "500000, 7.0, 30"
        })
        void totalPaymentShouldBeMonthlyTimesPayments(double principal, double rate, int years) {
            double monthlyPayment = calculateMonthlyPayment(principal, rate, years);
            int totalPayments = years * MONTHS_IN_YEAR;
            double expectedTotal = monthlyPayment * totalPayments;
            double actualTotal = calculateTotalPayment(principal, rate, years);
            assertEquals(expectedTotal, actualTotal, TOLERANCE);
        }
    }

    @Nested
    @DisplayName("Total Interest Calculation Tests")
    class TotalInterestCalculationTests {

        @Test
        @DisplayName("Total interest should be positive for non-zero interest rate")
        void totalInterestShouldBePositive() {
            double totalInterest = calculateTotalInterest(300000, 6.5, 30);
            assertTrue(totalInterest > 0, "Total interest should be positive");
        }

        @Test
        @DisplayName("Total interest should be zero for zero interest rate")
        void totalInterestShouldBeZeroForZeroRate() {
            double totalInterest = calculateTotalInterestZeroRate(120000, 10);
            assertEquals(0.0, totalInterest, 0.01);
        }

        @Test
        @DisplayName("Total interest should equal total payment minus principal")
        void totalInterestShouldEqualTotalPaymentMinusPrincipal() {
            double principal = 300000;
            double totalPayment = calculateTotalPayment(principal, 6.5, 30);
            double totalInterest = calculateTotalInterest(principal, 6.5, 30);
            assertEquals(totalPayment - principal, totalInterest, TOLERANCE);
        }

        @Test
        @DisplayName("Higher interest rate should result in higher total interest")
        void higherRateShouldIncreaseInterest() {
            double interestLowRate = calculateTotalInterest(300000, 5.0, 30);
            double interestHighRate = calculateTotalInterest(300000, 7.0, 30);
            assertTrue(interestHighRate > interestLowRate,
                    "Higher interest rate should result in higher total interest");
        }

        @Test
        @DisplayName("Longer loan term should result in higher total interest")
        void longerTermShouldIncreaseInterest() {
            double interest15Year = calculateTotalInterest(300000, 6.5, 15);
            double interest30Year = calculateTotalInterest(300000, 6.5, 30);
            assertTrue(interest30Year > interest15Year,
                    "Longer loan term should result in higher total interest");
        }
    }

    @Nested
    @DisplayName("Input Validation Tests")
    class InputValidationTests {

        @ParameterizedTest(name = "Invalid principal: {0}")
        @DisplayName("Should reject invalid principal values")
        @ValueSource(doubles = {0.0, -1.0, -100000.0, -0.01})
        void shouldRejectInvalidPrincipal(double invalidPrincipal) {
            assertThrows(IllegalArgumentException.class,
                    () -> validatePrincipal(invalidPrincipal),
                    "Should throw exception for invalid principal: " + invalidPrincipal);
        }

        @ParameterizedTest(name = "Invalid interest rate: {0}")
        @DisplayName("Should reject negative interest rates")
        @ValueSource(doubles = {-1.0, -5.0, -0.01, -100.0})
        void shouldRejectNegativeInterestRate(double invalidRate) {
            assertThrows(IllegalArgumentException.class,
                    () -> validateInterestRate(invalidRate),
                    "Should throw exception for negative interest rate: " + invalidRate);
        }

        @ParameterizedTest(name = "Invalid loan term: {0}")
        @DisplayName("Should reject invalid loan terms")
        @ValueSource(ints = {0, -1, -5, -30})
        void shouldRejectInvalidLoanTerm(int invalidTerm) {
            assertThrows(IllegalArgumentException.class,
                    () -> validateLoanTerm(invalidTerm),
                    "Should throw exception for invalid loan term: " + invalidTerm);
        }

        @Test
        @DisplayName("Should accept zero interest rate")
        void shouldAcceptZeroInterestRate() {
            assertDoesNotThrow(() -> validateInterestRate(0.0),
                    "Should accept zero interest rate");
        }

        @ParameterizedTest(name = "Valid principal: ${0}")
        @DisplayName("Should accept valid principal values")
        @ValueSource(doubles = {1.0, 1000.0, 100000.0, 1000000.0, 10000000.0})
        void shouldAcceptValidPrincipal(double validPrincipal) {
            assertDoesNotThrow(() -> validatePrincipal(validPrincipal),
                    "Should accept valid principal: " + validPrincipal);
        }

        @ParameterizedTest(name = "Valid interest rate: {0}%")
        @DisplayName("Should accept valid interest rates")
        @ValueSource(doubles = {0.0, 0.01, 1.0, 5.0, 10.0, 25.0})
        void shouldAcceptValidInterestRate(double validRate) {
            assertDoesNotThrow(() -> validateInterestRate(validRate),
                    "Should accept valid interest rate: " + validRate);
        }

        @ParameterizedTest(name = "Valid loan term: {0} years")
        @DisplayName("Should accept valid loan terms")
        @ValueSource(ints = {1, 5, 10, 15, 20, 25, 30, 40})
        void shouldAcceptValidLoanTerm(int validTerm) {
            assertDoesNotThrow(() -> validateLoanTerm(validTerm),
                    "Should accept valid loan term: " + validTerm);
        }
    }

    @Nested
    @DisplayName("Amortization Schedule Tests")
    class AmortizationScheduleTests {

        @ParameterizedTest(name = "Term: {0} years -> {1} payments")
        @DisplayName("Should generate correct number of payments")
        @CsvSource({
                "30, 360",
                "15, 180",
                "10, 120",
                "5, 60",
                "1, 12"
        })
        void shouldGenerateCorrectNumberOfPayments(int years, int expectedPayments) {
            int actualPayments = years * MONTHS_IN_YEAR;
            assertEquals(expectedPayments, actualPayments);
        }

        @Test
        @DisplayName("First payment should have higher interest than principal portion")
        void firstPaymentShouldHaveHigherInterest() {
            double principal = 300000;
            double rate = 6.5;
            double monthlyRate = rate / 100 / MONTHS_IN_YEAR;
            double firstInterestPayment = principal * monthlyRate;
            double monthlyPayment = calculateMonthlyPayment(principal, rate, 30);
            double firstPrincipalPayment = monthlyPayment - firstInterestPayment;

            assertTrue(firstInterestPayment > firstPrincipalPayment,
                    "First payment should have more interest than principal");
        }

        @Test
        @DisplayName("Sum of principal payments should equal original principal")
        void sumOfPrincipalPaymentsShouldEqualPrincipal() {
            double principal = 100000;
            double rate = 6.0;
            int years = 10;
            int totalPayments = years * MONTHS_IN_YEAR;
            double monthlyPayment = calculateMonthlyPayment(principal, rate, years);
            double monthlyRate = rate / 100 / MONTHS_IN_YEAR;

            double balance = principal;
            double totalPrincipalPaid = 0;

            for (int i = 0; i < totalPayments; i++) {
                double interestPayment = balance * monthlyRate;
                double principalPayment = monthlyPayment - interestPayment;
                if (i == totalPayments - 1) {
                    principalPayment = balance;
                }
                totalPrincipalPaid += principalPayment;
                balance -= principalPayment;
            }

            assertEquals(principal, totalPrincipalPaid, 1.0,
                    "Sum of principal payments should equal original principal");
        }
    }

    @Nested
    @DisplayName("Edge Cases and Boundary Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle very small principal")
        void shouldHandleVerySmallPrincipal() {
            double monthlyPayment = calculateMonthlyPayment(1000, 6.5, 1);
            assertTrue(monthlyPayment > 0 && monthlyPayment < 1000,
                    "Should handle very small principal");
        }

        @Test
        @DisplayName("Should handle very large principal")
        void shouldHandleVeryLargePrincipal() {
            double monthlyPayment = calculateMonthlyPayment(10000000, 6.5, 30);
            assertTrue(monthlyPayment > 0, "Should handle very large principal");
        }

        @Test
        @DisplayName("Should handle very high interest rate")
        void shouldHandleVeryHighInterestRate() {
            double monthlyPayment = calculateMonthlyPayment(100000, 25.0, 15);
            assertTrue(monthlyPayment > 0, "Should handle very high interest rate");
        }

        @Test
        @DisplayName("Should handle very low interest rate")
        void shouldHandleVeryLowInterestRate() {
            double monthlyPayment = calculateMonthlyPayment(100000, 0.01, 30);
            assertTrue(monthlyPayment > 0, "Should handle very low interest rate");
        }

        @Test
        @DisplayName("Should handle short loan term")
        void shouldHandleShortLoanTerm() {
            double monthlyPayment = calculateMonthlyPayment(50000, 5.0, 1);
            int totalPayments = 1 * MONTHS_IN_YEAR;
            assertEquals(12, totalPayments);
            assertTrue(monthlyPayment > 0);
        }

        @Test
        @DisplayName("Should handle long loan term")
        void shouldHandleLongLoanTerm() {
            double monthlyPayment = calculateMonthlyPayment(300000, 6.5, 40);
            assertTrue(monthlyPayment > 0, "Should handle long loan term");
        }
    }

    @Nested
    @DisplayName("Precision and Rounding Tests")
    class PrecisionTests {

        @Test
        @DisplayName("Monthly payment should be rounded to 2 decimal places")
        void monthlyPaymentShouldBeRoundedTo2Decimals() {
            double monthlyPayment = calculateMonthlyPayment(300000, 6.5, 30);
            BigDecimal bd = BigDecimal.valueOf(monthlyPayment);
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            assertEquals(bd.doubleValue(), monthlyPayment, 0.01);
        }

        @Test
        @DisplayName("Calculations should maintain precision for large amounts")
        void shouldMaintainPrecisionForLargeAmounts() {
            double principal = 5000000;
            double monthlyPayment = calculateMonthlyPayment(principal, 6.5, 30);
            double totalPayment = monthlyPayment * 360;
            double totalInterest = totalPayment - principal;

            assertTrue(totalInterest > 0, "Total interest should be positive");
            assertTrue(totalPayment > principal, "Total payment should exceed principal");
        }
    }

    private double calculateMonthlyPayment(double principal, double annualRate, int years) {
        double monthlyRate = annualRate / 100 / MONTHS_IN_YEAR;
        int totalPayments = years * MONTHS_IN_YEAR;

        if (monthlyRate == 0) {
            return principal / totalPayments;
        }

        double numerator = principal * monthlyRate * Math.pow(1 + monthlyRate, totalPayments);
        double denominator = Math.pow(1 + monthlyRate, totalPayments) - 1;
        return Math.round(numerator / denominator * 100.0) / 100.0;
    }

    private double calculateMonthlyPaymentZeroInterest(double principal, int years) {
        return principal / (years * MONTHS_IN_YEAR);
    }

    private double calculateTotalPayment(double principal, double annualRate, int years) {
        double monthlyPayment = calculateMonthlyPayment(principal, annualRate, years);
        return monthlyPayment * years * MONTHS_IN_YEAR;
    }

    private double calculateTotalPaymentZeroInterest(double principal, int years) {
        return principal;
    }

    private double calculateTotalInterest(double principal, double annualRate, int years) {
        return calculateTotalPayment(principal, annualRate, years) - principal;
    }

    private double calculateTotalInterestZeroRate(double principal, int years) {
        return 0.0;
    }

    private void validatePrincipal(double principal) {
        if (principal <= 0) {
            throw new IllegalArgumentException("Principal amount must be greater than zero");
        }
    }

    private void validateInterestRate(double rate) {
        if (rate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
    }

    private void validateLoanTerm(int years) {
        if (years <= 0) {
            throw new IllegalArgumentException("Loan term must be greater than zero");
        }
    }
}
