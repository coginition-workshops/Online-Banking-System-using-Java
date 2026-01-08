package com.mortgage.calculator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MortgageCalculatorTest {

    @Nested
    @DisplayName("Constructor Validation Tests")
    class ConstructorValidationTests {

        @Test
        @DisplayName("Should throw exception for zero principal")
        void shouldThrowExceptionForZeroPrincipal() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MortgageCalculator(0, 6.5, 30)
            );
            assertEquals("Principal amount must be greater than zero", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for negative principal")
        void shouldThrowExceptionForNegativePrincipal() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MortgageCalculator(-100000, 6.5, 30)
            );
            assertEquals("Principal amount must be greater than zero", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for negative interest rate")
        void shouldThrowExceptionForNegativeInterestRate() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MortgageCalculator(300000, -1, 30)
            );
            assertEquals("Interest rate cannot be negative", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for zero loan term")
        void shouldThrowExceptionForZeroLoanTerm() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MortgageCalculator(300000, 6.5, 0)
            );
            assertEquals("Loan term must be greater than zero", exception.getMessage());
        }

        @Test
        @DisplayName("Should throw exception for negative loan term")
        void shouldThrowExceptionForNegativeLoanTerm() {
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> new MortgageCalculator(300000, 6.5, -5)
            );
            assertEquals("Loan term must be greater than zero", exception.getMessage());
        }

        @Test
        @DisplayName("Should accept zero interest rate")
        void shouldAcceptZeroInterestRate() {
            assertDoesNotThrow(() -> new MortgageCalculator(300000, 0, 30));
        }
    }

    @Nested
    @DisplayName("Monthly Payment Calculation Tests")
    class MonthlyPaymentTests {

        @ParameterizedTest
        @DisplayName("Should calculate correct monthly payment for various scenarios")
        @CsvSource({
                "300000, 6.5, 30, 1896.20",
                "200000, 5.0, 15, 1581.59",
                "500000, 7.0, 30, 3326.51",
                "150000, 4.5, 20, 948.97",
                "400000, 6.0, 25, 2577.10"
        })
        void shouldCalculateCorrectMonthlyPayment(double principal, double rate, int years, double expectedPayment) {
            MortgageCalculator calculator = new MortgageCalculator(principal, rate, years);
            BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();

            assertEquals(expectedPayment, monthlyPayment.doubleValue(), 1.0,
                    String.format("Monthly payment for $%.0f at %.1f%% for %d years", principal, rate, years));
        }

        @Test
        @DisplayName("Should calculate correct payment for zero interest rate")
        void shouldCalculateCorrectPaymentForZeroInterest() {
            MortgageCalculator calculator = new MortgageCalculator(120000, 0, 10);
            BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();

            assertEquals(1000.00, monthlyPayment.doubleValue(), 0.01);
        }
    }

    @Nested
    @DisplayName("Total Payment and Interest Tests")
    class TotalPaymentTests {

        @Test
        @DisplayName("Should calculate correct total payment")
        void shouldCalculateCorrectTotalPayment() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            BigDecimal totalPayment = calculator.calculateTotalPayment();

            assertTrue(totalPayment.doubleValue() > 300000,
                    "Total payment should be greater than principal");
            assertEquals(682632.00, totalPayment.doubleValue(), 100.0);
        }

        @Test
        @DisplayName("Should calculate correct total interest")
        void shouldCalculateCorrectTotalInterest() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            BigDecimal totalInterest = calculator.calculateTotalInterest();

            assertTrue(totalInterest.doubleValue() > 0,
                    "Total interest should be positive");
            assertEquals(382632.00, totalInterest.doubleValue(), 100.0);
        }

        @Test
        @DisplayName("Total interest should be zero for zero interest rate")
        void shouldHaveZeroInterestForZeroRate() {
            MortgageCalculator calculator = new MortgageCalculator(120000, 0, 10);
            BigDecimal totalInterest = calculator.calculateTotalInterest();

            assertEquals(0.00, totalInterest.doubleValue(), 0.01);
        }

        @Test
        @DisplayName("Total payment should equal principal for zero interest rate")
        void shouldEqualPrincipalForZeroRate() {
            MortgageCalculator calculator = new MortgageCalculator(120000, 0, 10);
            BigDecimal totalPayment = calculator.calculateTotalPayment();

            assertEquals(120000.00, totalPayment.doubleValue(), 0.01);
        }
    }

    @Nested
    @DisplayName("Amortization Schedule Tests")
    class AmortizationScheduleTests {

        @Test
        @DisplayName("Should generate correct number of entries")
        void shouldGenerateCorrectNumberOfEntries() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            assertEquals(360, schedule.size());
        }

        @Test
        @DisplayName("First payment should have higher interest than principal")
        void firstPaymentShouldHaveHigherInterest() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            MortgageCalculator.AmortizationEntry firstEntry = schedule.get(0);
            assertTrue(firstEntry.interestPayment().compareTo(firstEntry.principalPayment()) > 0,
                    "First payment should have more interest than principal");
        }

        @Test
        @DisplayName("Last payment should have higher principal than interest")
        void lastPaymentShouldHaveHigherPrincipal() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            MortgageCalculator.AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertTrue(lastEntry.principalPayment().compareTo(lastEntry.interestPayment()) > 0,
                    "Last payment should have more principal than interest");
        }

        @Test
        @DisplayName("Final balance should be zero")
        void finalBalanceShouldBeZero() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            MortgageCalculator.AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertEquals(0, lastEntry.remainingBalance().compareTo(BigDecimal.ZERO),
                    "Final balance should be zero");
        }

        @Test
        @DisplayName("Balance should decrease with each payment")
        void balanceShouldDecreaseWithEachPayment() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            BigDecimal previousBalance = calculator.getPrincipal();
            for (MortgageCalculator.AmortizationEntry entry : schedule) {
                assertTrue(entry.remainingBalance().compareTo(previousBalance) < 0,
                        "Balance should decrease with each payment");
                previousBalance = entry.remainingBalance();
            }
        }

        @Test
        @DisplayName("Sum of principal payments should equal original principal")
        void sumOfPrincipalPaymentsShouldEqualPrincipal() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            BigDecimal totalPrincipalPaid = schedule.stream()
                    .map(MortgageCalculator.AmortizationEntry::principalPayment)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            assertEquals(300000.00, totalPrincipalPaid.doubleValue(), 1.0,
                    "Sum of principal payments should equal original principal");
        }
    }

    @Nested
    @DisplayName("Getter Methods Tests")
    class GetterMethodsTests {

        @Test
        @DisplayName("Should return correct principal")
        void shouldReturnCorrectPrincipal() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            assertEquals(BigDecimal.valueOf(300000.0), calculator.getPrincipal());
        }

        @Test
        @DisplayName("Should return correct annual interest rate")
        void shouldReturnCorrectAnnualInterestRate() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            assertEquals(BigDecimal.valueOf(6.5), calculator.getAnnualInterestRate());
        }

        @Test
        @DisplayName("Should return correct loan term years")
        void shouldReturnCorrectLoanTermYears() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            assertEquals(30, calculator.getLoanTermYears());
        }

        @Test
        @DisplayName("Should return correct total payments")
        void shouldReturnCorrectTotalPayments() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.5, 30);
            assertEquals(360, calculator.getTotalPayments());
        }

        @Test
        @DisplayName("Should return correct monthly interest rate")
        void shouldReturnCorrectMonthlyInterestRate() {
            MortgageCalculator calculator = new MortgageCalculator(300000, 6.0, 30);
            BigDecimal monthlyRate = calculator.getMonthlyInterestRate();

            assertEquals(0.005, monthlyRate.doubleValue(), 0.0001);
        }
    }

    @Nested
    @DisplayName("Edge Cases Tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle very small principal")
        void shouldHandleVerySmallPrincipal() {
            MortgageCalculator calculator = new MortgageCalculator(1000, 6.5, 1);
            BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();

            assertTrue(monthlyPayment.doubleValue() > 0);
            assertTrue(monthlyPayment.doubleValue() < 1000);
        }

        @Test
        @DisplayName("Should handle very large principal")
        void shouldHandleVeryLargePrincipal() {
            MortgageCalculator calculator = new MortgageCalculator(10000000, 6.5, 30);
            BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();

            assertTrue(monthlyPayment.doubleValue() > 0);
        }

        @Test
        @DisplayName("Should handle very high interest rate")
        void shouldHandleVeryHighInterestRate() {
            MortgageCalculator calculator = new MortgageCalculator(100000, 25.0, 15);
            BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();

            assertTrue(monthlyPayment.doubleValue() > 0);
        }

        @Test
        @DisplayName("Should handle short loan term")
        void shouldHandleShortLoanTerm() {
            MortgageCalculator calculator = new MortgageCalculator(50000, 5.0, 1);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            assertEquals(12, schedule.size());
        }

        @ParameterizedTest
        @DisplayName("Should handle various loan terms")
        @ValueSource(ints = {1, 5, 10, 15, 20, 25, 30, 40})
        void shouldHandleVariousLoanTerms(int years) {
            MortgageCalculator calculator = new MortgageCalculator(200000, 6.0, years);
            List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

            assertEquals(years * 12, schedule.size());
        }
    }

    @Nested
    @DisplayName("AmortizationEntry Record Tests")
    class AmortizationEntryTests {

        @Test
        @DisplayName("AmortizationEntry toString should format correctly")
        void toStringShouldFormatCorrectly() {
            MortgageCalculator.AmortizationEntry entry = new MortgageCalculator.AmortizationEntry(
                    1,
                    BigDecimal.valueOf(1896.20),
                    BigDecimal.valueOf(271.20),
                    BigDecimal.valueOf(1625.00),
                    BigDecimal.valueOf(299728.80)
            );

            String result = entry.toString();
            assertTrue(result.contains("Month"));
            assertTrue(result.contains("Payment"));
            assertTrue(result.contains("Principal"));
            assertTrue(result.contains("Interest"));
            assertTrue(result.contains("Balance"));
        }
    }
}
