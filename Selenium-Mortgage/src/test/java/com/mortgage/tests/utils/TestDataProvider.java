package com.mortgage.tests.utils;

import java.math.BigDecimal;
import java.util.stream.Stream;

import org.junit.jupiter.params.provider.Arguments;

public class TestDataProvider {

    private TestDataProvider() {
    }

    public static Stream<Arguments> validMortgageScenarios() {
        return Stream.of(
                Arguments.of(300000.0, 6.5, 30, 1896.20, 682632.00, 382632.00),
                Arguments.of(200000.0, 5.0, 15, 1581.59, 284686.20, 84686.20),
                Arguments.of(500000.0, 7.0, 30, 3326.51, 1197543.60, 697543.60),
                Arguments.of(150000.0, 4.5, 20, 948.97, 227752.80, 77752.80),
                Arguments.of(400000.0, 6.0, 25, 2577.10, 773130.00, 373130.00),
                Arguments.of(250000.0, 5.5, 30, 1419.47, 511009.20, 261009.20),
                Arguments.of(100000.0, 4.0, 10, 1012.45, 121494.00, 21494.00),
                Arguments.of(750000.0, 6.25, 30, 4617.38, 1662256.80, 912256.80)
        );
    }

    public static Stream<Arguments> invalidPrincipalValues() {
        return Stream.of(
                Arguments.of(0.0, 6.5, 30, "Principal amount must be greater than zero"),
                Arguments.of(-100000.0, 6.5, 30, "Principal amount must be greater than zero"),
                Arguments.of(-1.0, 5.0, 15, "Principal amount must be greater than zero")
        );
    }

    public static Stream<Arguments> invalidInterestRateValues() {
        return Stream.of(
                Arguments.of(300000.0, -1.0, 30, "Interest rate cannot be negative"),
                Arguments.of(200000.0, -5.0, 15, "Interest rate cannot be negative"),
                Arguments.of(100000.0, -0.1, 10, "Interest rate cannot be negative")
        );
    }

    public static Stream<Arguments> invalidLoanTermValues() {
        return Stream.of(
                Arguments.of(300000.0, 6.5, 0, "Loan term must be greater than zero"),
                Arguments.of(200000.0, 5.0, -5, "Loan term must be greater than zero"),
                Arguments.of(100000.0, 4.0, -1, "Loan term must be greater than zero")
        );
    }

    public static Stream<Arguments> zeroInterestRateScenarios() {
        return Stream.of(
                Arguments.of(120000.0, 0.0, 10, 1000.00, 120000.00, 0.00),
                Arguments.of(60000.0, 0.0, 5, 1000.00, 60000.00, 0.00),
                Arguments.of(240000.0, 0.0, 20, 1000.00, 240000.00, 0.00)
        );
    }

    public static Stream<Arguments> edgeCaseLoanTerms() {
        return Stream.of(
                Arguments.of(1),
                Arguments.of(5),
                Arguments.of(10),
                Arguments.of(15),
                Arguments.of(20),
                Arguments.of(25),
                Arguments.of(30),
                Arguments.of(40)
        );
    }

    public static Stream<Arguments> amortizationScheduleScenarios() {
        return Stream.of(
                Arguments.of(300000.0, 6.5, 30, 360),
                Arguments.of(200000.0, 5.0, 15, 180),
                Arguments.of(100000.0, 4.0, 10, 120),
                Arguments.of(50000.0, 5.0, 1, 12)
        );
    }

    public static Stream<Arguments> boundaryValueScenarios() {
        return Stream.of(
                Arguments.of(1000.0, 6.5, 1),
                Arguments.of(10000000.0, 6.5, 30),
                Arguments.of(100000.0, 0.01, 30),
                Arguments.of(100000.0, 25.0, 15),
                Arguments.of(100000.0, 6.5, 1),
                Arguments.of(100000.0, 6.5, 40)
        );
    }

    public static class MortgageTestData {
        public final double principal;
        public final double interestRate;
        public final int loanTermYears;
        public final double expectedMonthlyPayment;
        public final double expectedTotalPayment;
        public final double expectedTotalInterest;

        public MortgageTestData(double principal, double interestRate, int loanTermYears,
                                double expectedMonthlyPayment, double expectedTotalPayment,
                                double expectedTotalInterest) {
            this.principal = principal;
            this.interestRate = interestRate;
            this.loanTermYears = loanTermYears;
            this.expectedMonthlyPayment = expectedMonthlyPayment;
            this.expectedTotalPayment = expectedTotalPayment;
            this.expectedTotalInterest = expectedTotalInterest;
        }

        public static MortgageTestData standard30YearMortgage() {
            return new MortgageTestData(300000.0, 6.5, 30, 1896.20, 682632.00, 382632.00);
        }

        public static MortgageTestData standard15YearMortgage() {
            return new MortgageTestData(200000.0, 5.0, 15, 1581.59, 284686.20, 84686.20);
        }

        public static MortgageTestData highValueMortgage() {
            return new MortgageTestData(1000000.0, 7.0, 30, 6653.02, 2395087.20, 1395087.20);
        }

        public static MortgageTestData lowValueMortgage() {
            return new MortgageTestData(50000.0, 4.5, 10, 518.15, 62178.00, 12178.00);
        }
    }
}
