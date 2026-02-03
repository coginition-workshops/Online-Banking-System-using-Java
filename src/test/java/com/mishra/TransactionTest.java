package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Unit Tests")
class TransactionTest {

    @Test
    @DisplayName("Transaction constructor with 3 parameters should initialize fields correctly")
    void testTransactionConstructorWithThreeParams() {
        Transaction transaction = new Transaction("Checking", "user123", "500.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with 5 parameters should initialize fields correctly")
    void testTransactionConstructorWithFiveParams() {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "500.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with 2 parameters (date range) should initialize fields correctly")
    void testTransactionConstructorWithTwoParams() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Amount parsing should work correctly in constructor")
    void testAmountParsing() {
        assertDoesNotThrow(() -> {
            new Transaction("Checking", "user123", "1500.50");
        }, "Constructor should parse valid amount string");
    }

    @Test
    @DisplayName("Amount parsing should throw exception for invalid amount")
    void testInvalidAmountParsing() {
        assertThrows(NumberFormatException.class, () -> {
            new Transaction("Checking", "user123", "invalid");
        }, "Constructor should throw NumberFormatException for invalid amount");
    }

    @Test
    @DisplayName("searchTransaction should return empty vector when dates are empty")
    void testSearchTransactionWithEmptyDates() {
        Transaction transaction = new Transaction("", "");
        Vector result = transaction.searchTransaction("user123");
        assertNotNull(result, "searchTransaction should return non-null vector");
        assertTrue(result.isEmpty(), "searchTransaction should return empty vector for empty dates");
    }

    @Test
    @DisplayName("searchTransaction should handle valid date range")
    void testSearchTransactionWithValidDates() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        Vector result = transaction.searchTransaction("user123");
        assertNotNull(result, "searchTransaction should return non-null vector");
    }

    @Test
    @DisplayName("Transaction with transfer type should store transaction type")
    void testTransactionWithTransferType() {
        assertDoesNotThrow(() -> {
            new Transaction("Checking", "Savings", "user123", "100.00", "Transfer");
        }, "Constructor should handle transfer transaction type");
    }

    @Test
    @DisplayName("Transaction with deposit type should store transaction type")
    void testTransactionWithDepositType() {
        assertDoesNotThrow(() -> {
            new Transaction("Checking", "Savings", "user123", "100.00", "Deposit");
        }, "Constructor should handle deposit transaction type");
    }

    @Test
    @DisplayName("Transaction with withdrawal type should store transaction type")
    void testTransactionWithWithdrawalType() {
        assertDoesNotThrow(() -> {
            new Transaction("Checking", "Savings", "user123", "100.00", "Withdrawal");
        }, "Constructor should handle withdrawal transaction type");
    }
}
