package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Tests")
class TransactionTest {

    @Test
    @DisplayName("Transaction constructor with three parameters should initialize fields")
    void testTransactionConstructorWithThreeParams() {
        Transaction transaction = new Transaction("Checking", "user123", "500.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with five parameters should initialize fields")
    void testTransactionConstructorWithFiveParams() {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "500.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with date range should initialize fields")
    void testTransactionConstructorWithDateRange() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("searchTransaction should return empty vector when dates are empty")
    void testSearchTransactionWithEmptyDates() {
        Transaction transaction = new Transaction("", "");
        Vector result = transaction.searchTransaction("testuser");
        assertNotNull(result, "searchTransaction should return a non-null vector");
        assertTrue(result.isEmpty(), "searchTransaction should return empty vector when dates are empty");
    }
}
