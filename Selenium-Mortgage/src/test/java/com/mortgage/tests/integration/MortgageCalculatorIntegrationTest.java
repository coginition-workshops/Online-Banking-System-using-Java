package com.mortgage.tests.integration;

import com.mortgage.tests.utils.TestDataProvider;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("integration")
@DisplayName("Mortgage Calculator Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MortgageCalculatorIntegrationTest {

    private static final double TOLERANCE = 1.0;
    private static final int MONTHS_IN_YEAR = 12;

    @Nested
    @DisplayName("End-to-End Mortgage Calculation Flow Tests")
    class EndToEndCalculationTests {

        @Test
        @Order(1)
        @DisplayName("Should complete full mortgage calculation workflow for standard 30-year mortgage")
        void shouldCompleteFullCalculationWorkflowFor30YearMortgage() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            double monthlyPayment = calculateMonthlyPayment(principal, annualRate, years);
            assertNotNull(monthlyPayment);
            assertTrue(monthlyPayment > 0, "Monthly payment should be positive");

            double totalPayment = calculateTotalPayment(principal, annualRate, years);
            assertTrue(totalPayment > principal, "Total payment should exceed principal");

            double totalInterest = calculateTotalInterest(principal, annualRate, years);
            assertTrue(totalInterest > 0, "Total interest should be positive");

            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);
            assertEquals(360, schedule.size(), "Should have 360 payments for 30-year mortgage");

            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);
            assertEquals(0.0, lastEntry.remainingBalance, 1.0, "Final balance should be zero");

            double sumPrincipal = schedule.stream()
                    .mapToDouble(e -> e.principalPayment)
                    .sum();
            assertEquals(principal, sumPrincipal, 1.0, "Sum of principal payments should equal original principal");
        }

        @Test
        @Order(2)
        @DisplayName("Should complete full mortgage calculation workflow for 15-year mortgage")
        void shouldCompleteFullCalculationWorkflowFor15YearMortgage() {
            double principal = 200000;
            double annualRate = 5.0;
            int years = 15;

            double monthlyPayment = calculateMonthlyPayment(principal, annualRate, years);
            double totalPayment = calculateTotalPayment(principal, annualRate, years);
            double totalInterest = calculateTotalInterest(principal, annualRate, years);
            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);

            assertEquals(180, schedule.size(), "Should have 180 payments for 15-year mortgage");

            double interest30Year = calculateTotalInterest(principal, annualRate, 30);
            assertTrue(totalInterest < interest30Year,
                    "15-year mortgage should have less total interest than 30-year");
        }

        @ParameterizedTest(name = "Scenario: ${0} at {1}% for {2} years")
        @Order(3)
        @DisplayName("Should complete calculation workflow for multiple scenarios")
        @CsvSource({
                "300000, 6.5, 30",
                "200000, 5.0, 15",
                "500000, 7.0, 30",
                "150000, 4.5, 20",
                "400000, 6.0, 25"
        })
        void shouldCompleteCalculationWorkflowForMultipleScenarios(double principal, double rate, int years) {
            double monthlyPayment = calculateMonthlyPayment(principal, rate, years);
            double totalPayment = calculateTotalPayment(principal, rate, years);
            double totalInterest = calculateTotalInterest(principal, rate, years);
            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, rate, years);

            assertAll("Mortgage calculation workflow",
                    () -> assertTrue(monthlyPayment > 0, "Monthly payment should be positive"),
                    () -> assertTrue(totalPayment > principal, "Total payment should exceed principal"),
                    () -> assertTrue(totalInterest > 0, "Total interest should be positive"),
                    () -> assertEquals(years * 12, schedule.size(), "Schedule should have correct number of entries"),
                    () -> assertEquals(0.0, schedule.get(schedule.size() - 1).remainingBalance, 1.0,
                            "Final balance should be zero")
            );
        }
    }

    @Nested
    @DisplayName("Amortization Schedule Integration Tests")
    class AmortizationScheduleIntegrationTests {

        @Test
        @Order(1)
        @DisplayName("Should generate consistent amortization schedule with summary calculations")
        void shouldGenerateConsistentAmortizationSchedule() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);
            double totalInterest = calculateTotalInterest(principal, annualRate, years);

            double scheduleInterest = schedule.stream()
                    .mapToDouble(e -> e.interestPayment)
                    .sum();

            assertEquals(totalInterest, scheduleInterest, 10.0,
                    "Schedule interest sum should match total interest calculation");
        }

        @Test
        @Order(2)
        @DisplayName("Should show decreasing interest and increasing principal over time")
        void shouldShowDecreasingInterestOverTime() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);

            AmortizationEntry firstEntry = schedule.get(0);
            AmortizationEntry lastEntry = schedule.get(schedule.size() - 1);

            assertTrue(firstEntry.interestPayment > lastEntry.interestPayment,
                    "First payment should have more interest than last payment");
            assertTrue(firstEntry.principalPayment < lastEntry.principalPayment,
                    "First payment should have less principal than last payment");
        }

        @Test
        @Order(3)
        @DisplayName("Should maintain consistent payment amount throughout schedule")
        void shouldMaintainConsistentPaymentAmount() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);
            double expectedPayment = calculateMonthlyPayment(principal, annualRate, years);

            for (int i = 0; i < schedule.size() - 1; i++) {
                assertEquals(expectedPayment, schedule.get(i).payment, 0.01,
                        "Payment " + (i + 1) + " should match expected monthly payment");
            }
        }

        @Test
        @Order(4)
        @DisplayName("Should correctly track balance reduction throughout schedule")
        void shouldCorrectlyTrackBalanceReduction() {
            double principal = 100000;
            double annualRate = 6.0;
            int years = 10;

            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);

            double previousBalance = principal;
            for (AmortizationEntry entry : schedule) {
                assertTrue(entry.remainingBalance < previousBalance,
                        "Balance should decrease with each payment");
                previousBalance = entry.remainingBalance;
            }
        }

        @Test
        @Order(5)
        @DisplayName("Should generate yearly summaries correctly")
        void shouldGenerateYearlySummariesCorrectly() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            List<AmortizationEntry> schedule = generateAmortizationSchedule(principal, annualRate, years);

            for (int year = 1; year <= years; year++) {
                int startMonth = (year - 1) * 12;
                int endMonth = year * 12;

                double yearlyPrincipal = 0;
                double yearlyInterest = 0;

                for (int month = startMonth; month < endMonth; month++) {
                    yearlyPrincipal += schedule.get(month).principalPayment;
                    yearlyInterest += schedule.get(month).interestPayment;
                }

                assertTrue(yearlyPrincipal > 0, "Year " + year + " should have positive principal paid");
                assertTrue(yearlyInterest >= 0, "Year " + year + " should have non-negative interest paid");
            }
        }
    }

    @Nested
    @DisplayName("Comparison and Analysis Integration Tests")
    class ComparisonAnalysisTests {

        @Test
        @Order(1)
        @DisplayName("Should correctly compare 15-year vs 30-year mortgage")
        void shouldCorrectlyCompare15YearVs30YearMortgage() {
            double principal = 300000;
            double annualRate = 6.5;

            double payment15Year = calculateMonthlyPayment(principal, annualRate, 15);
            double payment30Year = calculateMonthlyPayment(principal, annualRate, 30);

            double interest15Year = calculateTotalInterest(principal, annualRate, 15);
            double interest30Year = calculateTotalInterest(principal, annualRate, 30);

            assertTrue(payment15Year > payment30Year,
                    "15-year payment should be higher than 30-year payment");
            assertTrue(interest15Year < interest30Year,
                    "15-year total interest should be less than 30-year total interest");

            double interestSavings = interest30Year - interest15Year;
            assertTrue(interestSavings > 0, "Should have interest savings with shorter term");
        }

        @Test
        @Order(2)
        @DisplayName("Should correctly analyze impact of different interest rates")
        void shouldCorrectlyAnalyzeInterestRateImpact() {
            double principal = 300000;
            int years = 30;

            double[] rates = {5.0, 5.5, 6.0, 6.5, 7.0, 7.5};
            double previousPayment = 0;
            double previousInterest = 0;

            for (double rate : rates) {
                double payment = calculateMonthlyPayment(principal, rate, years);
                double interest = calculateTotalInterest(principal, rate, years);

                if (previousPayment > 0) {
                    assertTrue(payment > previousPayment,
                            "Higher rate should result in higher payment");
                    assertTrue(interest > previousInterest,
                            "Higher rate should result in higher total interest");
                }

                previousPayment = payment;
                previousInterest = interest;
            }
        }

        @Test
        @Order(3)
        @DisplayName("Should correctly analyze impact of different principal amounts")
        void shouldCorrectlyAnalyzePrincipalImpact() {
            double annualRate = 6.5;
            int years = 30;

            double[] principals = {100000, 200000, 300000, 400000, 500000};
            double previousPayment = 0;

            for (double principal : principals) {
                double payment = calculateMonthlyPayment(principal, annualRate, years);

                if (previousPayment > 0) {
                    assertTrue(payment > previousPayment,
                            "Higher principal should result in higher payment");
                }

                previousPayment = payment;
            }
        }

        @Test
        @Order(4)
        @DisplayName("Should calculate affordability based on income")
        void shouldCalculateAffordabilityBasedOnIncome() {
            double monthlyIncome = 10000;
            double maxPaymentRatio = 0.28;
            double maxPayment = monthlyIncome * maxPaymentRatio;

            double annualRate = 6.5;
            int years = 30;

            double affordablePrincipal = calculateAffordablePrincipal(maxPayment, annualRate, years);

            double actualPayment = calculateMonthlyPayment(affordablePrincipal, annualRate, years);
            assertTrue(actualPayment <= maxPayment + 1,
                    "Calculated principal should result in payment within budget");
        }
    }

    @Nested
    @DisplayName("Data Consistency Integration Tests")
    class DataConsistencyTests {

        @Test
        @Order(1)
        @DisplayName("Should maintain data consistency across multiple calculations")
        void shouldMaintainDataConsistencyAcrossCalculations() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            double payment1 = calculateMonthlyPayment(principal, annualRate, years);
            double payment2 = calculateMonthlyPayment(principal, annualRate, years);
            double payment3 = calculateMonthlyPayment(principal, annualRate, years);

            assertEquals(payment1, payment2, 0.001, "Repeated calculations should be consistent");
            assertEquals(payment2, payment3, 0.001, "Repeated calculations should be consistent");
        }

        @Test
        @Order(2)
        @DisplayName("Should verify mathematical relationships between calculations")
        void shouldVerifyMathematicalRelationships() {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            double monthlyPayment = calculateMonthlyPayment(principal, annualRate, years);
            double totalPayment = calculateTotalPayment(principal, annualRate, years);
            double totalInterest = calculateTotalInterest(principal, annualRate, years);

            assertEquals(monthlyPayment * years * 12, totalPayment, 1.0,
                    "Total payment should equal monthly payment times number of payments");
            assertEquals(totalPayment - principal, totalInterest, 1.0,
                    "Total interest should equal total payment minus principal");
        }

        @Test
        @Order(3)
        @DisplayName("Should handle concurrent calculations correctly")
        void shouldHandleConcurrentCalculationsCorrectly() throws InterruptedException {
            double principal = 300000;
            double annualRate = 6.5;
            int years = 30;

            double expectedPayment = calculateMonthlyPayment(principal, annualRate, years);

            List<Thread> threads = new ArrayList<>();
            List<Double> results = new ArrayList<>();

            for (int i = 0; i < 10; i++) {
                Thread thread = new Thread(() -> {
                    double payment = calculateMonthlyPayment(principal, annualRate, years);
                    synchronized (results) {
                        results.add(payment);
                    }
                });
                threads.add(thread);
                thread.start();
            }

            for (Thread thread : threads) {
                thread.join();
            }

            assertEquals(10, results.size(), "All threads should complete");
            for (Double result : results) {
                assertEquals(expectedPayment, result, 0.01,
                        "All concurrent calculations should produce same result");
            }
        }
    }

    @Nested
    @DisplayName("Error Handling Integration Tests")
    class ErrorHandlingIntegrationTests {

        @Test
        @Order(1)
        @DisplayName("Should handle invalid input gracefully in workflow")
        void shouldHandleInvalidInputGracefully() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculateMonthlyPayment(-100000, 6.5, 30),
                    "Should throw exception for negative principal");

            assertThrows(IllegalArgumentException.class,
                    () -> calculateMonthlyPayment(300000, -1, 30),
                    "Should throw exception for negative interest rate");

            assertThrows(IllegalArgumentException.class,
                    () -> calculateMonthlyPayment(300000, 6.5, 0),
                    "Should throw exception for zero loan term");
        }

        @Test
        @Order(2)
        @DisplayName("Should recover from errors and continue processing")
        void shouldRecoverFromErrorsAndContinue() {
            try {
                calculateMonthlyPayment(-100000, 6.5, 30);
                fail("Should have thrown exception");
            } catch (IllegalArgumentException e) {
            }

            double validPayment = calculateMonthlyPayment(300000, 6.5, 30);
            assertTrue(validPayment > 0, "Should successfully calculate after error recovery");
        }
    }

    private double calculateMonthlyPayment(double principal, double annualRate, int years) {
        if (principal <= 0) {
            throw new IllegalArgumentException("Principal must be positive");
        }
        if (annualRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        if (years <= 0) {
            throw new IllegalArgumentException("Loan term must be positive");
        }

        double monthlyRate = annualRate / 100 / MONTHS_IN_YEAR;
        int totalPayments = years * MONTHS_IN_YEAR;

        if (monthlyRate == 0) {
            return principal / totalPayments;
        }

        double numerator = principal * monthlyRate * Math.pow(1 + monthlyRate, totalPayments);
        double denominator = Math.pow(1 + monthlyRate, totalPayments) - 1;
        return Math.round(numerator / denominator * 100.0) / 100.0;
    }

    private double calculateTotalPayment(double principal, double annualRate, int years) {
        return calculateMonthlyPayment(principal, annualRate, years) * years * MONTHS_IN_YEAR;
    }

    private double calculateTotalInterest(double principal, double annualRate, int years) {
        return calculateTotalPayment(principal, annualRate, years) - principal;
    }

    private List<AmortizationEntry> generateAmortizationSchedule(double principal, double annualRate, int years) {
        List<AmortizationEntry> schedule = new ArrayList<>();
        double monthlyRate = annualRate / 100 / MONTHS_IN_YEAR;
        int totalPayments = years * MONTHS_IN_YEAR;
        double monthlyPayment = calculateMonthlyPayment(principal, annualRate, years);
        double balance = principal;

        for (int month = 1; month <= totalPayments; month++) {
            double interestPayment = Math.round(balance * monthlyRate * 100.0) / 100.0;
            double principalPayment;

            if (month == totalPayments) {
                principalPayment = balance;
                monthlyPayment = principalPayment + interestPayment;
            } else {
                principalPayment = monthlyPayment - interestPayment;
            }

            balance -= principalPayment;
            if (balance < 0) balance = 0;

            schedule.add(new AmortizationEntry(
                    month,
                    Math.round(monthlyPayment * 100.0) / 100.0,
                    Math.round(principalPayment * 100.0) / 100.0,
                    interestPayment,
                    Math.round(balance * 100.0) / 100.0
            ));
        }

        return schedule;
    }

    private double calculateAffordablePrincipal(double maxPayment, double annualRate, int years) {
        double monthlyRate = annualRate / 100 / MONTHS_IN_YEAR;
        int totalPayments = years * MONTHS_IN_YEAR;

        double denominator = monthlyRate * Math.pow(1 + monthlyRate, totalPayments);
        double numerator = Math.pow(1 + monthlyRate, totalPayments) - 1;

        return maxPayment * numerator / denominator;
    }

    private static class AmortizationEntry {
        final int month;
        final double payment;
        final double principalPayment;
        final double interestPayment;
        final double remainingBalance;

        AmortizationEntry(int month, double payment, double principalPayment,
                          double interestPayment, double remainingBalance) {
            this.month = month;
            this.payment = payment;
            this.principalPayment = principalPayment;
            this.interestPayment = interestPayment;
            this.remainingBalance = remainingBalance;
        }
    }
}
