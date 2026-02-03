package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TransactionTest {
    
    @BeforeAll
    static void setUpDatabase() throws Exception {
        TestDatabaseSetup.initializeDatabase();
        DBConnection.setTestConnection(
            "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer",
            "sa",
            ""
        );
    }
    
    @BeforeEach
    void clearData() throws Exception {
        TestDatabaseSetup.clearAllTables();
    }
    
    @AfterAll
    static void tearDown() {
        DBConnection.clearTestConnection();
    }
    
    @Test
    @Order(1)
    @DisplayName("Test successful transaction recording")
    void testRecordTransactionSuccess() {
        Transaction transaction = new Transaction("Checking", "Saving", "user1", "500.00", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Transaction number should be generated");
        assertFalse(transactionNumber.isEmpty(), "Transaction number should not be empty");
    }
    
    @Test
    @Order(2)
    @DisplayName("Test transaction recording generates unique numbers")
    void testRecordTransactionGeneratesUniqueNumbers() {
        Transaction transaction1 = new Transaction("Checking", "Saving", "user1", "100.00", "Transfer");
        String transNum1 = transaction1.recordTransaction();
        
        Transaction transaction2 = new Transaction("Checking", "Saving", "user1", "200.00", "Transfer");
        String transNum2 = transaction2.recordTransaction();
        
        assertNotNull(transNum1, "First transaction number should be generated");
        assertNotNull(transNum2, "Second transaction number should be generated");
        assertNotEquals(transNum1, transNum2, "Transaction numbers should be unique");
    }
    
    @Test
    @Order(3)
    @DisplayName("Test search transaction with valid date range")
    void testSearchTransactionWithValidDateRange() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX001', 'Deposit', 500.00, '10:00:00', '2024-01-15', 'Checking', 'Saving', 'user1')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX002', 'Withdraw', 200.00, '11:00:00', '2024-01-16', 'Saving', 'Checking', 'user1')");
        }
        
        Transaction transaction = new Transaction("2024-01-01", "2024-01-31");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(2, results.size(), "Should find 2 transactions");
    }
    
    @Test
    @Order(4)
    @DisplayName("Test search transaction with no matching results")
    void testSearchTransactionNoResults() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX003', 'Deposit', 500.00, '10:00:00', '2024-06-15', 'Checking', 'Saving', 'user1')");
        }
        
        Transaction transaction = new Transaction("2024-01-01", "2024-01-31");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(0, results.size(), "Should find 0 transactions outside date range");
    }
    
    @Test
    @Order(5)
    @DisplayName("Test search transaction with empty start date")
    void testSearchTransactionEmptyStartDate() {
        Transaction transaction = new Transaction("", "2024-01-31");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(0, results.size(), "Should return empty results for empty start date");
    }
    
    @Test
    @Order(6)
    @DisplayName("Test search transaction with empty end date")
    void testSearchTransactionEmptyEndDate() {
        Transaction transaction = new Transaction("2024-01-01", "");
        Vector results = transaction.searchTransaction("user1");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(0, results.size(), "Should return empty results for empty end date");
    }
    
    @Test
    @Order(7)
    @DisplayName("Test constructor with three parameters")
    void testThreeParameterConstructor() {
        Transaction transaction = new Transaction("Checking", "user1", "500.00");
        assertNotNull(transaction, "Transaction should be created with three parameters");
    }
    
    @Test
    @Order(8)
    @DisplayName("Test constructor with five parameters")
    void testFiveParameterConstructor() {
        Transaction transaction = new Transaction("ToAccount", "FromAccount", "user1", "500.00", "Transfer");
        assertNotNull(transaction, "Transaction should be created with five parameters");
    }
    
    @Test
    @Order(9)
    @DisplayName("Test constructor with two parameters for search")
    void testTwoParameterConstructor() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertNotNull(transaction, "Transaction should be created with two parameters");
    }
    
    @Test
    @Order(10)
    @DisplayName("Test transaction recording with deposit type")
    void testRecordDepositTransaction() {
        Transaction transaction = new Transaction("Checking", null, "user1", "1000.00", "Deposit");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Deposit transaction number should be generated");
    }
    
    @Test
    @Order(11)
    @DisplayName("Test transaction recording with withdrawal type")
    void testRecordWithdrawTransaction() {
        Transaction transaction = new Transaction(null, "Saving", "user1", "250.00", "Withdraw");
        String transactionNumber = transaction.recordTransaction();
        assertNotNull(transactionNumber, "Withdrawal transaction number should be generated");
    }
    
    @Test
    @Order(12)
    @DisplayName("Test search transaction returns correct data structure")
    void testSearchTransactionDataStructure() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX004', 'Transfer', 300.00, '14:30:00', '2024-02-10', 'Checking', 'Saving', 'user2')");
        }
        
        Transaction transaction = new Transaction("2024-02-01", "2024-02-28");
        Vector results = transaction.searchTransaction("user2");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(1, results.size(), "Should find 1 transaction");
        
        Vector row = (Vector) results.get(0);
        assertEquals(7, row.size(), "Each row should have 7 columns");
        assertEquals("TRX004", row.get(0), "Transaction number should match");
    }
    
    @Test
    @Order(13)
    @DisplayName("Test multiple transactions for same user")
    void testMultipleTransactionsForSameUser() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX005', 'Deposit', 100.00, '09:00:00', '2024-03-01', null, 'Checking', 'user3')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX006', 'Deposit', 200.00, '10:00:00', '2024-03-02', null, 'Checking', 'user3')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX007', 'Withdraw', 50.00, '11:00:00', '2024-03-03', 'Checking', null, 'user3')");
        }
        
        Transaction transaction = new Transaction("2024-03-01", "2024-03-31");
        Vector results = transaction.searchTransaction("user3");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(3, results.size(), "Should find 3 transactions");
    }
}
