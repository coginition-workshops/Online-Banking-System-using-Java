package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EnquireTransaction Unit Tests")
class EnquireTransactionTest {

    private EnquireTransaction enquireTransaction;

    @BeforeEach
    void setUp() {
        enquireTransaction = new EnquireTransaction();
    }

    @Test
    @DisplayName("EnquireTransaction constructor should create instance")
    void testEnquireTransactionConstructor() {
        assertNotNull(enquireTransaction, "EnquireTransaction should be created successfully");
    }

    @Test
    @DisplayName("FetchTransaction should return array with two vectors")
    void testFetchTransactionReturnsArrayWithTwoVectors() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "2024-01-01", "2024-12-31");
        assertNotNull(result, "FetchTransaction should return non-null array");
        assertEquals(2, result.length, "FetchTransaction should return array with 2 elements");
    }

    @Test
    @DisplayName("FetchTransaction should return null vectors when dates are empty")
    void testFetchTransactionWithEmptyDates() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "", "");
        assertNotNull(result, "FetchTransaction should return non-null array");
        assertNull(result[0], "Column names vector should be null for empty dates");
        assertNull(result[1], "Rows vector should be null for empty dates");
    }

    @Test
    @DisplayName("FetchTransaction should handle valid date range")
    void testFetchTransactionWithValidDates() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "2024-01-01", "2024-12-31");
        assertNotNull(result, "FetchTransaction should return non-null array");
    }

    @Test
    @DisplayName("FetchTransaction should handle empty username")
    void testFetchTransactionWithEmptyUsername() {
        Vector[] result = enquireTransaction.FetchTransaction("", "2024-01-01", "2024-12-31");
        assertNotNull(result, "FetchTransaction should return non-null array even with empty username");
    }
}
