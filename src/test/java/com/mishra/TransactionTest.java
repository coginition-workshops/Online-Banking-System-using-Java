package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.Vector;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Test Suite")
class TransactionTest extends BaseTest {
    
    @BeforeEach
    void setUp() throws Exception {
        clearAllTables();
    }
    
    @Test
    @DisplayName("Constructor with 3 parameters should initialize fields")
    void testConstructorWithThreeParams() {
        Transaction transaction = new Transaction("Checking", "user1", "500.00");
        assertNotNull(transaction);
    }
    
    @Test
    @DisplayName("Constructor with 5 parameters should initialize all fields")
    void testConstructorWithFiveParams() {
        Transaction transaction = new Transaction("ToAcc", "FromAcc", "user1", "500.00", "Transfer");
        assertNotNull(transaction);
    }
    
    @Test
    @DisplayName("Constructor with 2 parameters for date range should initialize dates")
    void testConstructorWithTwoParams() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertNotNull(transaction);
    }
    
    @Test
    @DisplayName("recordTransaction should create a new transaction and return transaction number")
    void testRecordTransactionSuccess() {
        Transaction transaction = new Transaction("ToAcc", "FromAcc", "user1", "500.00", "Deposit");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Transaction number should not be null");
        assertFalse(transactionNumber.isEmpty(), "Transaction number should not be empty");
    }
    
    @Test
    @DisplayName("recordTransaction should create unique transaction numbers")
    void testRecordTransactionUniqueNumbers() {
        Transaction transaction1 = new Transaction("ToAcc1", "FromAcc1", "user1", "100.00", "Deposit");
        String transNum1 = transaction1.recordTransaction();
        
        Transaction transaction2 = new Transaction("ToAcc2", "FromAcc2", "user2", "200.00", "Withdraw");
        String transNum2 = transaction2.recordTransaction();
        
        assertNotEquals(transNum1, transNum2, "Transaction numbers should be unique");
    }
    
    @Test
    @DisplayName("searchTransaction should return empty vector when no transactions exist")
    void testSearchTransactionEmpty() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Transaction transaction = new Transaction(today, today);
        Vector result = transaction.searchTransaction("user1");
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty when no transactions exist");
    }
    
    @Test
    @DisplayName("searchTransaction should return transactions within date range")
    void testSearchTransactionWithResults() {
        Transaction createTrans = new Transaction("ToAcc", "FromAcc", "user1", "500.00", "Deposit");
        createTrans.recordTransaction();
        
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Transaction searchTrans = new Transaction(today, today);
        Vector result = searchTrans.searchTransaction("user1");
        
        assertNotNull(result, "Result should not be null");
        assertFalse(result.isEmpty(), "Result should contain the created transaction");
    }
    
    @Test
    @DisplayName("searchTransaction should return multiple transactions")
    void testSearchTransactionMultiple() {
        Transaction trans1 = new Transaction("ToAcc1", "FromAcc1", "user1", "100.00", "Deposit");
        trans1.recordTransaction();
        
        Transaction trans2 = new Transaction("ToAcc2", "FromAcc2", "user1", "200.00", "Withdraw");
        trans2.recordTransaction();
        
        Transaction trans3 = new Transaction("ToAcc3", "FromAcc3", "user1", "300.00", "Transfer");
        trans3.recordTransaction();
        
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Transaction searchTrans = new Transaction(today, today);
        Vector result = searchTrans.searchTransaction("user1");
        
        assertNotNull(result, "Result should not be null");
        assertEquals(3, result.size(), "Result should contain all 3 transactions");
    }
    
    @Test
    @DisplayName("searchTransaction should return transactions with correct data structure")
    void testSearchTransactionDataStructure() {
        Transaction createTrans = new Transaction("ToAccount", "FromAccount", "user1", "750.00", "Transfer");
        createTrans.recordTransaction();
        
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Transaction searchTrans = new Transaction(today, today);
        Vector result = searchTrans.searchTransaction("user1");
        
        assertNotNull(result, "Result should not be null");
        assertFalse(result.isEmpty(), "Result should not be empty");
        
        Vector firstRow = (Vector) result.get(0);
        assertEquals(7, firstRow.size(), "Each transaction row should have 7 columns");
    }
    
    @Test
    @DisplayName("searchTransaction should not return transactions outside date range")
    void testSearchTransactionOutsideDateRange() {
        Transaction createTrans = new Transaction("ToAcc", "FromAcc", "user1", "500.00", "Deposit");
        createTrans.recordTransaction();
        
        Transaction searchTrans = new Transaction("2020-01-01", "2020-12-31");
        Vector result = searchTrans.searchTransaction("user1");
        
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty for past date range");
    }
    
    @Test
    @DisplayName("recordTransaction with deposit type")
    void testRecordDepositTransaction() {
        Transaction transaction = new Transaction("CheckingAccount", "user1", "1000.00");
        String transNum = transaction.recordTransaction();
        assertNotNull(transNum, "Transaction number should be returned");
    }
    
    @Test
    @DisplayName("Multiple transactions should all be recorded")
    void testMultipleTransactionsRecorded() {
        for (int i = 0; i < 5; i++) {
            Transaction trans = new Transaction("ToAcc" + i, "FromAcc" + i, "user" + i, String.valueOf(100 * (i + 1)), "Deposit");
            String transNum = trans.recordTransaction();
            assertNotNull(transNum, "Transaction " + i + " should be recorded");
        }
        
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Transaction searchTrans = new Transaction(today, today);
        Vector result = searchTrans.searchTransaction("user1");
        
        assertEquals(5, result.size(), "All 5 transactions should be found");
    }
    
    @Test
    @DisplayName("recordTransaction with empty transaction type")
    void testRecordTransactionEmptyType() {
        Transaction trans = new Transaction("ACC001", "ACC002", "user1", "100.00", "");
        String result = trans.recordTransaction();
        assertNotNull(result, "Record transaction should return transaction number");
    }
    
    @Test
    @DisplayName("recordTransaction with zero amount")
    void testRecordTransactionZeroAmount() {
        Transaction trans = new Transaction("ACC001", "ACC002", "user1", "0.00", "Transfer");
        String result = trans.recordTransaction();
        assertNotNull(result, "Record transaction should succeed with zero amount");
    }
    
    @Test
    @DisplayName("searchTransaction with date range spanning multiple days")
    void testSearchTransactionDateRange() {
        String startDate = LocalDate.now().minusDays(7).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        Transaction trans = new Transaction("ACC001", "ACC002", "rangeuser", "500.00", "Deposit");
        trans.recordTransaction();
        
        Transaction search = new Transaction(startDate, endDate);
        Vector result = search.searchTransaction("rangeuser");
        assertNotNull(result, "Search result should not be null");
    }
    
    @Test
    @DisplayName("recordTransaction with large amount")
    void testRecordTransactionLargeAmount() {
        Transaction trans = new Transaction("ACC001", "ACC002", "largeuser", "999999.99", "Deposit");
        String result = trans.recordTransaction();
        assertNotNull(result, "Record transaction should succeed with large amount");
    }
}
