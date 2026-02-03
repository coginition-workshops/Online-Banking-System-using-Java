package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TransactionTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_transaction;DB_CLOSE_DELAY=-1";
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
    @DisplayName("Record transaction should return a transaction number")
    void testRecordTransaction() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber, "Transaction number should not be null");
        assertFalse(transactionNumber.isEmpty(), "Transaction number should not be empty");
    }

    @Test
    @DisplayName("Record multiple transactions should return unique transaction numbers")
    void testRecordMultipleTransactions() {
        Transaction transaction1 = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        Transaction transaction2 = new Transaction("Savings", "Checking", TEST_CUSTOMER_ID, "50.00", "Transfer");
        
        String transNum1 = transaction1.recordTransaction();
        String transNum2 = transaction2.recordTransaction();
        
        assertNotNull(transNum1, "First transaction number should not be null");
        assertNotNull(transNum2, "Second transaction number should not be null");
        assertNotEquals(transNum1, transNum2, "Transaction numbers should be unique");
    }

    @Test
    @DisplayName("Record deposit transaction should succeed")
    void testRecordDepositTransaction() {
        Transaction transaction = new Transaction("Checking", TEST_CUSTOMER_ID, "500.00");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber, "Transaction number should not be null");
    }

    @Test
    @DisplayName("Search transactions by date range should return results")
    void testSearchTransactionsByDateRange() {
        Transaction transaction1 = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        transaction1.recordTransaction();
        
        Transaction transaction2 = new Transaction("Savings", "Checking", TEST_CUSTOMER_ID, "50.00", "Transfer");
        transaction2.recordTransaction();
        
        Transaction searchTransaction = new Transaction("2020-01-01", "2030-12-31");
        Vector results = searchTransaction.searchTransaction(TEST_CUSTOMER_ID);
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(2, results.size(), "Should find 2 transactions");
    }

    @Test
    @DisplayName("Search transactions with no matching date range should return empty")
    void testSearchTransactionsNoMatch() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        transaction.recordTransaction();
        
        Transaction searchTransaction = new Transaction("2010-01-01", "2010-12-31");
        Vector results = searchTransaction.searchTransaction(TEST_CUSTOMER_ID);
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(0, results.size(), "Should find 0 transactions for old date range");
    }

    @Test
    @DisplayName("Search transactions should return correct data structure")
    void testSearchTransactionDataStructure() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "250.00", "Transfer");
        transaction.recordTransaction();
        
        Transaction searchTransaction = new Transaction("2020-01-01", "2030-12-31");
        Vector results = searchTransaction.searchTransaction(TEST_CUSTOMER_ID);
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(1, results.size(), "Should find 1 transaction");
        
        Vector row = (Vector) results.get(0);
        assertNotNull(row, "Row should not be null");
        assertEquals(7, row.size(), "Row should have 7 columns");
    }

    @Test
    @DisplayName("Transaction number should be numeric")
    void testTransactionNumberIsNumeric() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "100.00", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber, "Transaction number should not be null");
        assertTrue(transactionNumber.matches("\\d+"), "Transaction number should be numeric");
    }
}
