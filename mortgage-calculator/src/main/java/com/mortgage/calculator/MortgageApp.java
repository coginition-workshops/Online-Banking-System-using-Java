package com.mortgage.calculator;

import java.math.BigDecimal;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class MortgageApp {

    private static final String SEPARATOR = "=".repeat(80);
    private static final String THIN_SEPARATOR = "-".repeat(80);

    public static void main(String[] args) {
        if (args.length == 3) {
            runWithArguments(args);
        } else {
            runInteractive();
        }
    }

    private static void runWithArguments(String[] args) {
        try {
            double principal = Double.parseDouble(args[0]);
            double interestRate = Double.parseDouble(args[1]);
            int loanTermYears = Integer.parseInt(args[2]);

            MortgageCalculator calculator = new MortgageCalculator(principal, interestRate, loanTermYears);
            displayResults(calculator, false);
        } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format in arguments");
            System.err.println("Usage: java MortgageApp <principal> <annual_interest_rate> <loan_term_years>");
            System.err.println("Example: java MortgageApp 300000 6.5 30");
            System.exit(1);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void runInteractive() {
        Scanner scanner = new Scanner(System.in);

        printWelcomeBanner();

        boolean continueCalculating = true;
        while (continueCalculating) {
            try {
                double principal = getDoubleInput(scanner, "Enter the loan amount (principal) in dollars: ");
                double interestRate = getDoubleInput(scanner, "Enter the annual interest rate (e.g., 6.5 for 6.5%): ");
                int loanTermYears = getIntInput(scanner, "Enter the loan term in years: ");

                MortgageCalculator calculator = new MortgageCalculator(principal, interestRate, loanTermYears);

                boolean showAmortization = getBooleanInput(scanner, "Would you like to see the full amortization schedule? (y/n): ");
                displayResults(calculator, showAmortization);

                continueCalculating = getBooleanInput(scanner, "\nWould you like to calculate another mortgage? (y/n): ");
            } catch (IllegalArgumentException e) {
                System.out.println("\nError: " + e.getMessage());
                System.out.println("Please try again.\n");
            }
        }

        System.out.println("\nThank you for using the Mortgage Calculator!");
        scanner.close();
    }

    private static void printWelcomeBanner() {
        System.out.println(SEPARATOR);
        System.out.println("                    MORTGAGE CALCULATOR");
        System.out.println(SEPARATOR);
        System.out.println("Calculate your monthly mortgage payments, total interest,");
        System.out.println("and view a complete amortization schedule.");
        System.out.println(SEPARATOR);
        System.out.println();
    }

    private static void displayResults(MortgageCalculator calculator, boolean showAmortization) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("                    MORTGAGE SUMMARY");
        System.out.println(SEPARATOR);

        System.out.printf("Loan Amount:          $%,.2f%n", calculator.getPrincipal());
        System.out.printf("Annual Interest Rate: %.3f%%%n", calculator.getAnnualInterestRate());
        System.out.printf("Loan Term:            %d years (%d months)%n",
                calculator.getLoanTermYears(), calculator.getTotalPayments());

        System.out.println(THIN_SEPARATOR);

        BigDecimal monthlyPayment = calculator.calculateMonthlyPayment();
        BigDecimal totalPayment = calculator.calculateTotalPayment();
        BigDecimal totalInterest = calculator.calculateTotalInterest();

        System.out.printf("Monthly Payment:      $%,.2f%n", monthlyPayment);
        System.out.printf("Total Payment:        $%,.2f%n", totalPayment);
        System.out.printf("Total Interest:       $%,.2f%n", totalInterest);

        BigDecimal interestPercentage = totalInterest
                .divide(calculator.getPrincipal(), 4, java.math.RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        System.out.printf("Interest as %% of Loan: %.2f%%%n", interestPercentage);

        System.out.println(SEPARATOR);

        if (showAmortization) {
            displayAmortizationSchedule(calculator);
        }
    }

    private static void displayAmortizationSchedule(MortgageCalculator calculator) {
        System.out.println();
        System.out.println(SEPARATOR);
        System.out.println("                    AMORTIZATION SCHEDULE");
        System.out.println(SEPARATOR);
        System.out.printf("%-8s %15s %15s %15s %15s%n",
                "Month", "Payment", "Principal", "Interest", "Balance");
        System.out.println(THIN_SEPARATOR);

        List<MortgageCalculator.AmortizationEntry> schedule = calculator.generateAmortizationSchedule();

        BigDecimal yearlyPrincipal = BigDecimal.ZERO;
        BigDecimal yearlyInterest = BigDecimal.ZERO;

        for (MortgageCalculator.AmortizationEntry entry : schedule) {
            System.out.printf("%-8d $%,14.2f $%,14.2f $%,14.2f $%,14.2f%n",
                    entry.month(),
                    entry.payment(),
                    entry.principalPayment(),
                    entry.interestPayment(),
                    entry.remainingBalance());

            yearlyPrincipal = yearlyPrincipal.add(entry.principalPayment());
            yearlyInterest = yearlyInterest.add(entry.interestPayment());

            if (entry.month() % 12 == 0) {
                int year = entry.month() / 12;
                System.out.println(THIN_SEPARATOR);
                System.out.printf("Year %d Summary: Principal Paid: $%,.2f | Interest Paid: $%,.2f%n",
                        year, yearlyPrincipal, yearlyInterest);
                System.out.println(THIN_SEPARATOR);
                yearlyPrincipal = BigDecimal.ZERO;
                yearlyInterest = BigDecimal.ZERO;
            }
        }

        System.out.println(SEPARATOR);
    }

    private static double getDoubleInput(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return scanner.nextDouble();
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                scanner.nextLine();
            }
        }
    }

    private static int getIntInput(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid whole number.");
                scanner.nextLine();
            }
        }
    }

    private static boolean getBooleanInput(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.next().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            } else if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }
}
