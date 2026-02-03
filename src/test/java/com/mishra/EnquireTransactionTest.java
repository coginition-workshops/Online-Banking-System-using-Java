package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Vector;

@DisplayName("EnquireTransaction Class Tests")
class EnquireTransactionTest {

    private EnquireTransaction enquireTransaction;

    @BeforeEach
    void setUp() {
        enquireTransaction = new EnquireTransaction();
    }

    @Test
    @DisplayName("EnquireTransaction should be instantiable")
    void testEnquireTransactionInstantiation() {
        assertDoesNotThrow(() -> new EnquireTransaction());
    }

    @Test
    @DisplayName("FetchTransaction should return array of two Vectors")
    void testFetchTransactionReturnsVectorArray() {
        Vector[] result = enquireTransaction.FetchTransaction("testUser", "2024-01-01", "2024-12-31");
        assertNotNull(result);
        assertEquals(2, result.length);
    }

    @Test
    @DisplayName("FetchTransaction should return null Vectors when dates are empty")
    void testFetchTransactionWithEmptyDates() {
        Vector[] result = enquireTransaction.FetchTransaction("testUser", "", "");
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    @DisplayName("FetchTransaction should return null Vectors when start date is empty")
    void testFetchTransactionWithEmptyStartDate() {
        Vector[] result = enquireTransaction.FetchTransaction("testUser", "", "2024-12-31");
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    @DisplayName("FetchTransaction should return null Vectors when end date is empty")
    void testFetchTransactionWithEmptyEndDate() {
        Vector[] result = enquireTransaction.FetchTransaction("testUser", "2024-01-01", "");
        assertNotNull(result);
        assertNull(result[0]);
        assertNull(result[1]);
    }

    @Test
    @DisplayName("FetchTransaction should handle valid date range")
    void testFetchTransactionWithValidDates() {
        Vector[] result = enquireTransaction.FetchTransaction("testUser", "2024-01-01", "2024-12-31");
        assertNotNull(result);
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

    @Test
    @DisplayName("Multiple EnquireTransaction instances should be independent")
    void testMultipleInstances() {
        EnquireTransaction et1 = new EnquireTransaction();
        EnquireTransaction et2 = new EnquireTransaction();
        assertNotSame(et1, et2);
    }

    @Test
    @DisplayName("FetchTransaction should handle various date formats")
    void testFetchTransactionWithVariousDateFormats() {
        Vector[] result1 = enquireTransaction.FetchTransaction("user", "2024-01-01", "2024-12-31");
        Vector[] result2 = enquireTransaction.FetchTransaction("user", "01/01/2024", "12/31/2024");
        
        assertNotNull(result1);
        assertNotNull(result2);
    }

    @Test
    @DisplayName("FetchTransaction result array should have correct structure")
    void testFetchTransactionResultStructure() {
        Vector[] result = enquireTransaction.FetchTransaction("testUser", "2024-01-01", "2024-12-31");
        
        assertNotNull(result);
        assertEquals(2, result.length);
    }
}
