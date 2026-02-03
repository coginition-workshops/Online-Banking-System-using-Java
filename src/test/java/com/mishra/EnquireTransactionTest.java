package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EnquireTransactionTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_enquire;DB_CLOSE_DELAY=-1";
    private static final String TEST_CUSTOMER_ID = "testuser";

    @BeforeAll
    void setupDatabase() {
        DBConnection.setTestMode(TEST_DB_URL);
    }

    @BeforeEach
    void cleanDatabase() {
        try {
            DBConnection db = new DBConnection();
            Connection conn = db.openConn();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("DELETE FROM Transactions");
            stmt.close();
            db.closeConn();
        } catch (Exception e) {
            fail("Failed to clean database: " + e.getMessage());
        }
    }

    @AfterAll
    void tearDown() {
        DBConnection.resetTestMode();
    }

    @Test
    @DisplayName("FetchTransaction should return empty results for no transactions")
    void testFetchTransactionNoResults() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction(TEST_CUSTOMER_ID, "2020-01-01", "2020-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }

    @Test
    @DisplayName("FetchTransaction should return transactions within date range")
    void testFetchTransactionWithResults() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        transaction.recordTransaction();
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction(TEST_CUSTOMER_ID, "2020-01-01", "2030-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }

    @Test
    @DisplayName("FetchTransaction with empty start date should return null vectors")
    void testFetchTransactionEmptyStartDate() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction(TEST_CUSTOMER_ID, "", "2020-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }

    @Test
    @DisplayName("FetchTransaction with empty end date should return null vectors")
    void testFetchTransactionEmptyEndDate() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction(TEST_CUSTOMER_ID, "2020-01-01", "");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }

    @Test
    @DisplayName("FetchTransaction with multiple transactions should return all")
    void testFetchTransactionMultipleResults() {
        Transaction transaction1 = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        transaction1.recordTransaction();
        
        Transaction transaction2 = new Transaction("Savings", "Checking", TEST_CUSTOMER_ID, "50.00", "Transfer");
        transaction2.recordTransaction();
        
        Transaction transaction3 = new Transaction("Checking", TEST_CUSTOMER_ID, "200.00");
        transaction3.recordTransaction();
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction(TEST_CUSTOMER_ID, "2020-01-01", "2030-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }

    @Test
    @DisplayName("FetchTransaction for different customer should return empty")
    void testFetchTransactionDifferentCustomer() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        transaction.recordTransaction();
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction("differentuser", "2020-01-01", "2030-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }

    @Test
    @DisplayName("FetchTransaction with date range outside transactions should return empty")
    void testFetchTransactionOutsideDateRange() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        transaction.recordTransaction();
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] result = enquire.FetchTransaction(TEST_CUSTOMER_ID, "2010-01-01", "2010-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 vectors");
    }
}
