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

    @Test
    @DisplayName("Constructor with three parameters should work")
    void testConstructorWithThreeParameters() {
        Transaction transaction = new Transaction("Checking", TEST_CUSTOMER_ID, "100.00");
        assertNotNull(transaction, "Transaction should be created");
    }

    @Test
    @DisplayName("Constructor with five parameters should work")
    void testConstructorWithFiveParameters() {
        Transaction transaction = new Transaction("ToAcc", "FromAcc", TEST_CUSTOMER_ID, "100.00", "Deposit");
        assertNotNull(transaction, "Transaction should be created");
    }

    @Test
    @DisplayName("Constructor with two parameters for date range should work")
    void testConstructorWithTwoParameters() {
        Transaction transaction = new Transaction("2020-01-01", "2020-12-31");
        assertNotNull(transaction, "Transaction should be created");
    }

    @Test
    @DisplayName("Record transaction with deposit type should succeed")
    void testRecordDepositTypeTransaction() {
        Transaction transaction = new Transaction("Checking", "External", TEST_CUSTOMER_ID, "1000.00", "Deposit");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Transaction number should not be null");
    }

    @Test
    @DisplayName("Record transaction with withdraw type should succeed")
    void testRecordWithdrawTypeTransaction() {
        Transaction transaction = new Transaction("External", "Checking", TEST_CUSTOMER_ID, "500.00", "Withdraw");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Transaction number should not be null");
    }

    @Test
    @DisplayName("Search transactions with empty start date should handle gracefully")
    void testSearchTransactionsEmptyStartDate() {
        Transaction searchTransaction = new Transaction("", "2030-12-31");
        Vector results = searchTransaction.searchTransaction(TEST_CUSTOMER_ID);
        assertNotNull(results, "Search results should not be null");
    }

    @Test
    @DisplayName("Search transactions with empty end date should handle gracefully")
    void testSearchTransactionsEmptyEndDate() {
        Transaction searchTransaction = new Transaction("2020-01-01", "");
        Vector results = searchTransaction.searchTransaction(TEST_CUSTOMER_ID);
        assertNotNull(results, "Search results should not be null");
    }

    @Test
    @DisplayName("Record many transactions should all have unique numbers")
    void testRecordManyTransactions() {
        java.util.Set<String> transactionNumbers = new java.util.HashSet<>();
        for (int i = 0; i < 10; i++) {
            Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, String.valueOf(i * 10), "Transfer");
            String transNum = transaction.recordTransaction();
            assertNotNull(transNum, "Transaction number should not be null");
            transactionNumbers.add(transNum);
        }
        assertEquals(10, transactionNumbers.size(), "All transaction numbers should be unique");
    }

    @Test
    @DisplayName("Search transactions should return vector with correct column data")
    void testSearchTransactionColumnData() {
        Transaction transaction = new Transaction("ToAccount", "FromAccount", TEST_CUSTOMER_ID, "123.45", "TestType");
        transaction.recordTransaction();
        
        Transaction searchTransaction = new Transaction("2020-01-01", "2030-12-31");
        Vector results = searchTransaction.searchTransaction(TEST_CUSTOMER_ID);
        
        assertNotNull(results, "Search results should not be null");
        assertTrue(results.size() > 0, "Should find at least one transaction");
        
        Vector row = (Vector) results.get(0);
        assertEquals("123.45", row.get(1), "Amount should match");
        assertEquals("TestType", row.get(2), "Type should match");
        assertEquals("FromAccount", row.get(5), "FromAccount should match");
        assertEquals("ToAccount", row.get(6), "ToAccount should match");
    }

    @Test
    @DisplayName("Record transaction with large amount should succeed")
    void testRecordTransactionLargeAmount() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "999999.99", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Transaction number should not be null");
    }

    @Test
    @DisplayName("Record transaction with zero amount should succeed")
    void testRecordTransactionZeroAmount() {
        Transaction transaction = new Transaction("Checking", "Savings", TEST_CUSTOMER_ID, "0.00", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Transaction number should not be null");
    }
}
