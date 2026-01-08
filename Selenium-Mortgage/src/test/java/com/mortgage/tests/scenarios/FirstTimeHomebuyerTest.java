package com.mortgage.tests.scenarios;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@Tag("first-time-buyer")
@DisplayName("First-Time Homebuyer Mortgage Scenarios")
public class FirstTimeHomebuyerTest {

    private static final double TOLERANCE = 1.0;
    private static final int MONTHS_IN_YEAR = 12;

    @ParameterizedTest(name = "TC{0}: {5} - Principal: ${1}, Rate: {2}%, Term: {3} years")
    @DisplayName("First-Time Homebuyer Scenarios")
    @CsvSource({
            "006, 250000, 6.25, 30, 1539.29, First-time buyer starter home",
            "007, 180000, 5.75, 30, 1050.54, Affordable starter home",
            "008, 220000, 6.0, 30, 1319.01, Entry-level home purchase"
    })
    void testFirstTimeHomebuyerScenarios(String testId, double principal, double rate, 
                                          int years, double expectedPayment, String description) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("Executing Test Case: TC" + testId);
        System.out.println("Description: " + description);
        System.out.println("=".repeat(70));

        // Calculate monthly payment
        double actualPayment = calculateMonthlyPayment(principal, rate, years);
        
        // Calculate total payment and interest
        double totalPayment = actualPayment * years * MONTHS_IN_YEAR;
        double totalInterest = totalPayment - principal;

        // Display results
        System.out.println("\nInput Parameters:");
        System.out.printf("  Principal Amount:     $%,.2f%n", principal);
        System.out.printf("  Annual Interest Rate: %.2f%%%n", rate);
        System.out.printf("  Loan Term:            %d years (%d months)%n", years, years * MONTHS_IN_YEAR);

        System.out.println("\nCalculation Results:");
        System.out.printf("  Monthly Payment:      $%,.2f%n", actualPayment);
        System.out.printf("  Expected Payment:     $%,.2f%n", expectedPayment);
        System.out.printf("  Total Payment:        $%,.2f%n", totalPayment);
        System.out.printf("  Total Interest:       $%,.2f%n", totalInterest);
        System.out.printf("  Interest %% of Loan:   %.2f%%%n", (totalInterest / principal) * 100);

        // Assertions
        assertEquals(expectedPayment, actualPayment, TOLERANCE,
                "Monthly payment should match expected value for " + description);
        
        assertTrue(actualPayment > 0, "Monthly payment should be positive");
        assertTrue(totalPayment > principal, "Total payment should exceed principal");
        assertTrue(totalInterest > 0, "Total interest should be positive");

        System.out.println("\nTest Result: PASSED");
        System.out.println("=".repeat(70));
    }

    @Test
    @DisplayName("TC006: First-time buyer starter home - $250,000 at 6.25% for 30 years")
    void testTC006_StarterHome() {
        double principal = 250000;
        double rate = 6.25;
        int years = 30;
        double expectedPayment = 1539.29;

        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEST CASE TC006: First-Time Buyer Starter Home");
        System.out.println("=".repeat(70));

        double actualPayment = calculateMonthlyPayment(principal, rate, years);
        double totalPayment = actualPayment * years * MONTHS_IN_YEAR;
        double totalInterest = totalPayment - principal;

        printResults(principal, rate, years, actualPayment, totalPayment, totalInterest);

        // Affordability check (28% DTI rule)
        double requiredMonthlyIncome = actualPayment / 0.28;
        double requiredAnnualIncome = requiredMonthlyIncome * 12;
        System.out.printf("\nAffordability Analysis (28%% DTI Rule):%n");
        System.out.printf("  Required Monthly Income: $%,.2f%n", requiredMonthlyIncome);
        System.out.printf("  Required Annual Income:  $%,.2f%n", requiredAnnualIncome);

        assertEquals(expectedPayment, actualPayment, TOLERANCE);
        System.out.println("\nTest Result: PASSED");
    }

    @Test
    @DisplayName("TC007: Affordable starter home - $180,000 at 5.75% for 30 years")
    void testTC007_AffordableStarterHome() {
        double principal = 180000;
        double rate = 5.75;
        int years = 30;
        double expectedPayment = 1050.54;

        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEST CASE TC007: Affordable Starter Home");
        System.out.println("=".repeat(70));

        double actualPayment = calculateMonthlyPayment(principal, rate, years);
        double totalPayment = actualPayment * years * MONTHS_IN_YEAR;
        double totalInterest = totalPayment - principal;

        printResults(principal, rate, years, actualPayment, totalPayment, totalInterest);

        // Affordability check
        double requiredMonthlyIncome = actualPayment / 0.28;
        double requiredAnnualIncome = requiredMonthlyIncome * 12;
        System.out.printf("\nAffordability Analysis (28%% DTI Rule):%n");
        System.out.printf("  Required Monthly Income: $%,.2f%n", requiredMonthlyIncome);
        System.out.printf("  Required Annual Income:  $%,.2f%n", requiredAnnualIncome);

        assertEquals(expectedPayment, actualPayment, TOLERANCE);
        System.out.println("\nTest Result: PASSED");
    }

    @Test
    @DisplayName("TC008: Entry-level home purchase - $220,000 at 6.0% for 30 years")
    void testTC008_EntryLevelHome() {
        double principal = 220000;
        double rate = 6.0;
        int years = 30;
        double expectedPayment = 1319.01;

        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEST CASE TC008: Entry-Level Home Purchase");
        System.out.println("=".repeat(70));

        double actualPayment = calculateMonthlyPayment(principal, rate, years);
        double totalPayment = actualPayment * years * MONTHS_IN_YEAR;
        double totalInterest = totalPayment - principal;

        printResults(principal, rate, years, actualPayment, totalPayment, totalInterest);

        // Affordability check
        double requiredMonthlyIncome = actualPayment / 0.28;
        double requiredAnnualIncome = requiredMonthlyIncome * 12;
        System.out.printf("\nAffordability Analysis (28%% DTI Rule):%n");
        System.out.printf("  Required Monthly Income: $%,.2f%n", requiredMonthlyIncome);
        System.out.printf("  Required Annual Income:  $%,.2f%n", requiredAnnualIncome);

        assertEquals(expectedPayment, actualPayment, TOLERANCE);
        System.out.println("\nTest Result: PASSED");
    }

    @Test
    @DisplayName("Compare all First-Time Homebuyer scenarios")
    void testCompareAllFirstTimeBuyerScenarios() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("COMPARISON: All First-Time Homebuyer Scenarios");
        System.out.println("=".repeat(70));

        // Scenario 1: Starter home
        double payment1 = calculateMonthlyPayment(250000, 6.25, 30);
        double total1 = payment1 * 360;
        double interest1 = total1 - 250000;

        // Scenario 2: Affordable starter
        double payment2 = calculateMonthlyPayment(180000, 5.75, 30);
        double total2 = payment2 * 360;
        double interest2 = total2 - 180000;

        // Scenario 3: Entry-level
        double payment3 = calculateMonthlyPayment(220000, 6.0, 30);
        double total3 = payment3 * 360;
        double interest3 = total3 - 220000;

        System.out.println("\n" + "-".repeat(90));
        System.out.printf("%-25s %15s %15s %15s %15s%n", 
                "Scenario", "Principal", "Monthly Pmt", "Total Pmt", "Total Interest");
        System.out.println("-".repeat(90));
        System.out.printf("%-25s $%,14.2f $%,14.2f $%,14.2f $%,14.2f%n",
                "TC006: Starter Home", 250000.0, payment1, total1, interest1);
        System.out.printf("%-25s $%,14.2f $%,14.2f $%,14.2f $%,14.2f%n",
                "TC007: Affordable", 180000.0, payment2, total2, interest2);
        System.out.printf("%-25s $%,14.2f $%,14.2f $%,14.2f $%,14.2f%n",
                "TC008: Entry-Level", 220000.0, payment3, total3, interest3);
        System.out.println("-".repeat(90));

        // Summary
        System.out.println("\nKey Insights:");
        System.out.printf("  - Lowest monthly payment: TC007 ($%,.2f)%n", payment2);
        System.out.printf("  - Highest monthly payment: TC006 ($%,.2f)%n", payment1);
        System.out.printf("  - Payment difference (highest vs lowest): $%,.2f/month%n", payment1 - payment2);
        System.out.printf("  - Total interest savings (TC007 vs TC006): $%,.2f%n", interest1 - interest2);

        // All assertions
        assertAll("First-Time Homebuyer Scenarios",
                () -> assertEquals(1539.29, payment1, TOLERANCE, "TC006 payment"),
                () -> assertEquals(1050.54, payment2, TOLERANCE, "TC007 payment"),
                () -> assertEquals(1319.01, payment3, TOLERANCE, "TC008 payment"),
                () -> assertTrue(payment2 < payment3, "Affordable should have lowest payment"),
                () -> assertTrue(payment3 < payment1, "Entry-level should be less than starter")
        );

        System.out.println("\nAll comparisons: PASSED");
    }

    private void printResults(double principal, double rate, int years, 
                              double monthlyPayment, double totalPayment, double totalInterest) {
        System.out.println("\nInput Parameters:");
        System.out.printf("  Principal Amount:     $%,.2f%n", principal);
        System.out.printf("  Annual Interest Rate: %.2f%%%n", rate);
        System.out.printf("  Loan Term:            %d years (%d months)%n", years, years * MONTHS_IN_YEAR);

        System.out.println("\nCalculation Results:");
        System.out.printf("  Monthly Payment:      $%,.2f%n", monthlyPayment);
        System.out.printf("  Total Payment:        $%,.2f%n", totalPayment);
        System.out.printf("  Total Interest:       $%,.2f%n", totalInterest);
        System.out.printf("  Interest %% of Loan:   %.2f%%%n", (totalInterest / principal) * 100);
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
}
