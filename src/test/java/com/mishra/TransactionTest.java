package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionTest extends BaseTest {

    @Test
    @DisplayName("Test Transaction constructor with 3 parameters")
    public void testTransactionConstructorThreeParams() {
        Transaction transaction = new Transaction("Checking", "user1", "500.0");
        assertEquals("Checking", transaction.getToAccount());
        assertEquals("user1", transaction.getCustomerID());
        assertEquals(500.0f, transaction.getAmount(), 0.01);
    }

    @Test
    @DisplayName("Test Transaction constructor with 5 parameters")
    public void testTransactionConstructorFiveParams() {
        Transaction transaction = new Transaction("Checking", "Saving", "user1", "500.0", "Transfer");
        assertEquals("Checking", transaction.getToAccount());
        assertEquals("Saving", transaction.getFromAccount());
        assertEquals("user1", transaction.getCustomerID());
        assertEquals("Transfer", transaction.getTransactionType());
        assertEquals(500.0f, transaction.getAmount(), 0.01);
    }

    @Test
    @DisplayName("Test Transaction constructor with 2 parameters for date range")
    public void testTransactionConstructorTwoParams() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertEquals("2024-01-01", transaction.getStartdate());
        assertEquals("2024-12-31", transaction.getEnddate());
    }

    @Test
    @DisplayName("Test record transaction success")
    public void testRecordTransactionSuccess() throws Exception {
        Transaction transaction = new Transaction("Checking", "Saving", "user1", "500.0", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber);
        assertTrue(transactionNumber.length() > 0);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM Transactions WHERE TransactionNumber = '" + transactionNumber + "'");
        assertTrue(rs.next());
        assertEquals("Transfer", rs.getString("TransactionType"));
        assertEquals("user1", rs.getString("CustomerID"));
        stmt.close();
    }

    @Test
    @DisplayName("Test search transaction with valid date range")
    public void testSearchTransactionSuccess() throws Exception {
        insertTestTransaction("TXN001", "Deposit", 500.0f, "10:00:00", "2024-06-15", "External", "Checking", "user1");
        insertTestTransaction("TXN002", "Withdrawal", 200.0f, "11:00:00", "2024-06-16", "Checking", "External", "user1");
        
        Transaction transaction = new Transaction("2024-06-01", "2024-06-30");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results);
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Test search transaction with no results")
    public void testSearchTransactionNoResults() throws Exception {
        Transaction transaction = new Transaction("2024-01-01", "2024-01-31");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    @DisplayName("Test search transaction with empty start date")
    public void testSearchTransactionEmptyStartDate() throws Exception {
        Transaction transaction = new Transaction("", "2024-12-31");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    @DisplayName("Test search transaction with empty end date")
    public void testSearchTransactionEmptyEndDate() throws Exception {
        Transaction transaction = new Transaction("2024-01-01", "");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    @DisplayName("Test getters return correct values")
    public void testGetters() {
        Transaction transaction = new Transaction("ToAcc", "FromAcc", "custID", "100.0", "Deposit");
        
        assertEquals("ToAcc", transaction.getToAccount());
        assertEquals("FromAcc", transaction.getFromAccount());
        assertEquals("custID", transaction.getCustomerID());
        assertEquals("Deposit", transaction.getTransactionType());
        assertEquals(100.0f, transaction.getAmount(), 0.01);
        assertNull(transaction.getTransactionNumber());
    }

    @Test
    @DisplayName("Test record deposit transaction")
    public void testRecordDepositTransaction() throws Exception {
        Transaction transaction = new Transaction("Checking", "user1", "1000.0");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM Transactions WHERE TransactionNumber = '" + transactionNumber + "'");
        assertTrue(rs.next());
        assertEquals(1000.0f, rs.getFloat("TransactionAmount"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test record withdrawal transaction")
    public void testRecordWithdrawalTransaction() throws Exception {
        Transaction transaction = new Transaction("External", "Checking", "user1", "250.0", "Withdrawal");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber);
        assertTrue(transactionNumber.length() > 0);
    }

    @Test
    @DisplayName("Test search transaction with specific customer")
    public void testSearchTransactionSpecificCustomer() throws Exception {
        insertTestTransaction("TXN001", "Deposit", 500.0f, "10:00:00", "2024-06-15", "External", "Checking", "user1");
        insertTestTransaction("TXN002", "Deposit", 300.0f, "11:00:00", "2024-06-16", "External", "Checking", "user2");
        
        Transaction transaction = new Transaction("2024-06-01", "2024-06-30");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results);
        assertTrue(results.size() >= 1);
    }

    @Test
    @DisplayName("Test multiple transactions record")
    public void testMultipleTransactionsRecord() throws Exception {
        Transaction t1 = new Transaction("Checking", "user1", "100.0");
        Transaction t2 = new Transaction("Saving", "user1", "200.0");
        
        String txn1 = t1.recordTransaction();
        String txn2 = t2.recordTransaction();
        
        assertNotNull(txn1);
        assertNotNull(txn2);
        assertNotEquals(txn1, txn2);
    }

    @Test
    @DisplayName("Test search transaction with null customer")
    public void testSearchTransactionNullCustomer() throws Exception {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        Vector results = transaction.searchTransaction(null);
        
        assertNotNull(results);
        assertEquals(0, results.size());
    }

    @Test
    @DisplayName("Test transaction with zero amount")
    public void testTransactionZeroAmount() throws Exception {
        Transaction transaction = new Transaction("Checking", "user1", "0.0");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber);
    }

    @Test
    @DisplayName("Test transaction with large amount")
    public void testTransactionLargeAmount() throws Exception {
        Transaction transaction = new Transaction("Checking", "user1", "999999.99");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT TransactionAmount FROM Transactions WHERE TransactionNumber = '" + transactionNumber + "'");
        assertTrue(rs.next());
        assertEquals(999999.99f, rs.getFloat("TransactionAmount"), 0.01);
        stmt.close();
    }
}
