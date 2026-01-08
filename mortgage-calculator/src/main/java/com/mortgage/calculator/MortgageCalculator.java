package com.mortgage.calculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class MortgageCalculator {

    private static final int MONTHS_IN_YEAR = 12;
    private static final int SCALE = 2;
    private static final MathContext MATH_CONTEXT = new MathContext(10, RoundingMode.HALF_UP);

    private final BigDecimal principal;
    private final BigDecimal annualInterestRate;
    private final int loanTermYears;

    public MortgageCalculator(double principal, double annualInterestRate, int loanTermYears) {
        validateInputs(principal, annualInterestRate, loanTermYears);
        this.principal = BigDecimal.valueOf(principal);
        this.annualInterestRate = BigDecimal.valueOf(annualInterestRate);
        this.loanTermYears = loanTermYears;
    }

    private void validateInputs(double principal, double annualInterestRate, int loanTermYears) {
        if (principal <= 0) {
            throw new IllegalArgumentException("Principal amount must be greater than zero");
        }
        if (annualInterestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        if (loanTermYears <= 0) {
            throw new IllegalArgumentException("Loan term must be greater than zero");
        }
    }

    public BigDecimal calculateMonthlyPayment() {
        if (annualInterestRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(getTotalPayments()), SCALE, RoundingMode.HALF_UP);
        }

        BigDecimal monthlyRate = getMonthlyInterestRate();
        int totalPayments = getTotalPayments();

        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal powerFactor = onePlusRate.pow(totalPayments, MATH_CONTEXT);

        BigDecimal numerator = principal.multiply(monthlyRate).multiply(powerFactor);
        BigDecimal denominator = powerFactor.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalPayment() {
        BigDecimal monthlyPayment = calculateMonthlyPayment();
        return monthlyPayment.multiply(BigDecimal.valueOf(getTotalPayments()))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotalInterest() {
        return calculateTotalPayment().subtract(principal).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public List<AmortizationEntry> generateAmortizationSchedule() {
        List<AmortizationEntry> schedule = new ArrayList<>();
        BigDecimal balance = principal;
        BigDecimal monthlyPayment = calculateMonthlyPayment();
        BigDecimal monthlyRate = getMonthlyInterestRate();
        int totalPayments = getTotalPayments();

        for (int month = 1; month <= totalPayments; month++) {
            BigDecimal interestPayment = balance.multiply(monthlyRate)
                    .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal principalPayment;
            if (month == totalPayments) {
                principalPayment = balance;
                monthlyPayment = principalPayment.add(interestPayment);
            } else {
                principalPayment = monthlyPayment.subtract(interestPayment);
            }

            balance = balance.subtract(principalPayment);
            if (balance.compareTo(BigDecimal.ZERO) < 0) {
                balance = BigDecimal.ZERO;
            }

            schedule.add(new AmortizationEntry(
                    month,
                    monthlyPayment.setScale(SCALE, RoundingMode.HALF_UP),
                    principalPayment.setScale(SCALE, RoundingMode.HALF_UP),
                    interestPayment,
                    balance.setScale(SCALE, RoundingMode.HALF_UP)
            ));
        }

        return schedule;
    }

    public BigDecimal getMonthlyInterestRate() {
        return annualInterestRate
                .divide(BigDecimal.valueOf(100), MATH_CONTEXT.getPrecision(), RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(MONTHS_IN_YEAR), MATH_CONTEXT.getPrecision(), RoundingMode.HALF_UP);
    }

    public int getTotalPayments() {
        return loanTermYears * MONTHS_IN_YEAR;
    }

    public BigDecimal getPrincipal() {
        return principal;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public int getLoanTermYears() {
        return loanTermYears;
    }

    public record AmortizationEntry(
            int month,
            BigDecimal payment,
            BigDecimal principalPayment,
            BigDecimal interestPayment,
            BigDecimal remainingBalance
    ) {
        @Override
        public String toString() {
            return String.format("Month %3d: Payment: $%,10.2f | Principal: $%,10.2f | Interest: $%,10.2f | Balance: $%,12.2f",
                    month, payment, principalPayment, interestPayment, remainingBalance);
        }
    }
}
