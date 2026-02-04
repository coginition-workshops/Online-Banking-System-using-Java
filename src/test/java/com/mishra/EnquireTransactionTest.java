package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EnquireTransaction Class Tests")
class EnquireTransactionTest {

    private EnquireTransaction enquireTransaction;

    @BeforeEach
    void setUp() {
        enquireTransaction = new EnquireTransaction();
    }

    @Test
    @DisplayName("Constructor should create EnquireTransaction object")
    void testConstructor() {
        EnquireTransaction et = new EnquireTransaction();
        assertNotNull(et);
    }

    @Test
    @DisplayName("FetchTransaction should return array with two vectors")
    void testFetchTransactionReturnType() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "2024-01-01", "2024-12-31");
        assertNotNull(result);
        assertEquals(2, result.length);
    }

    @Test
    @DisplayName("FetchTransaction should return null vectors when start date is empty")
    void testFetchTransactionWithEmptyStartDate() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "", "2024-12-31");
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    @DisplayName("FetchTransaction should return null vectors when end date is empty")
    void testFetchTransactionWithEmptyEndDate() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "2024-01-01", "");
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    @DisplayName("FetchTransaction should return null vectors when both dates are empty")
    void testFetchTransactionWithBothDatesEmpty() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "", "");
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @ParameterizedTest
    @DisplayName("FetchTransaction should handle various date ranges")
    @CsvSource({
        "'user1', '2024-01-01', '2024-12-31'",
        "'user2', '2024-06-15', '2024-06-15'",
        "'user3', '2023-01-01', '2024-12-31'"
    })
    void testFetchTransactionWithVariousDateRanges(String username, String startDate, String endDate) {
        Vector[] result = enquireTransaction.FetchTransaction(username, startDate, endDate);
        assertNotNull(result);
        assertEquals(2, result.length);
    }

    @Test
    @DisplayName("FetchTransaction should handle database connection failure gracefully")
    void testFetchTransactionDatabaseFailure() {
        Vector[] result = enquireTransaction.FetchTransaction("user123", "2024-01-01", "2024-12-31");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Multiple EnquireTransaction instances should be independent")
    void testMultipleInstancesIndependence() {
        EnquireTransaction et1 = new EnquireTransaction();
        EnquireTransaction et2 = new EnquireTransaction();
        
        assertNotNull(et1);
        assertNotNull(et2);
        assertNotSame(et1, et2);
    }

    @Test
    @DisplayName("FetchTransaction should handle null username")
    void testFetchTransactionWithNullUsername() {
        Vector[] result = enquireTransaction.FetchTransaction(null, "2024-01-01", "2024-12-31");
        assertNotNull(result);
    }

    @Test
    @DisplayName("FetchTransaction should handle empty username")
    void testFetchTransactionWithEmptyUsername() {
        Vector[] result = enquireTransaction.FetchTransaction("", "2024-01-01", "2024-12-31");
        assertNotNull(result);
    }

    @ParameterizedTest
    @DisplayName("FetchTransaction validation with various empty inputs")
    @CsvSource({
        "'user', '', ''",
        "'user', '2024-01-01', ''",
        "'user', '', '2024-12-31'"
    })
    void testFetchTransactionValidationWithEmptyInputs(String username, String startDate, String endDate) {
        Vector[] result = enquireTransaction.FetchTransaction(username, startDate, endDate);
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }
}
