package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TransactionAdditionalTest {
    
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
    @DisplayName("Test recording multiple transactions")
    void testRecordMultipleTransactions() {
        Transaction trans1 = new Transaction("Checking", "Saving", "user1", "100.00", "Transfer");
        Transaction trans2 = new Transaction("Checking", "Saving", "user1", "200.00", "Transfer");
        Transaction trans3 = new Transaction("Checking", "Saving", "user1", "300.00", "Transfer");
        
        String num1 = trans1.recordTransaction();
        String num2 = trans2.recordTransaction();
        String num3 = trans3.recordTransaction();
        
        assertNotNull(num1, "First transaction should be recorded");
        assertNotNull(num2, "Second transaction should be recorded");
        assertNotNull(num3, "Third transaction should be recorded");
        
        assertNotEquals(num1, num2, "Transaction numbers should be unique");
        assertNotEquals(num2, num3, "Transaction numbers should be unique");
        assertNotEquals(num1, num3, "Transaction numbers should be unique");
    }
    
    @Test
    @DisplayName("Test search transaction with exact date match")
    void testSearchTransactionExactDate() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX100', 'Deposit', 500.00, '10:00:00', '2024-05-15', 'Checking', 'Saving', 'exactuser')");
        }
        
        Transaction transaction = new Transaction("2024-05-15", "2024-05-15");
        Vector results = transaction.searchTransaction("exactuser");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(1, results.size(), "Should find exactly 1 transaction");
    }
    
    @Test
    @DisplayName("Test search transaction with wide date range")
    void testSearchTransactionWideDateRange() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX101', 'Deposit', 100.00, '09:00:00', '2024-01-15', null, 'Checking', 'wideuser')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX102', 'Withdraw', 50.00, '10:00:00', '2024-06-15', 'Checking', null, 'wideuser')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX103', 'Transfer', 200.00, '11:00:00', '2024-12-15', 'Checking', 'Saving', 'wideuser')");
        }
        
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        Vector results = transaction.searchTransaction("wideuser");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(3, results.size(), "Should find all 3 transactions");
    }
    
    @Test
    @DisplayName("Test transaction with large amount")
    void testTransactionLargeAmount() {
        Transaction transaction = new Transaction("Checking", "Saving", "largeuser", "999999.99", "Transfer");
        String transNum = transaction.recordTransaction();
        assertNotNull(transNum, "Transaction with large amount should be recorded");
    }
    
    @Test
    @DisplayName("Test transaction with small amount")
    void testTransactionSmallAmount() {
        Transaction transaction = new Transaction("Checking", "Saving", "smalluser", "0.01", "Transfer");
        String transNum = transaction.recordTransaction();
        assertNotNull(transNum, "Transaction with small amount should be recorded");
    }
    
    @Test
    @DisplayName("Test search returns correct transaction details")
    void testSearchReturnsCorrectDetails() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX104', 'Deposit', 750.50, '14:30:00', '2024-07-20', 'External', 'Checking', 'detailuser')");
        }
        
        Transaction transaction = new Transaction("2024-07-01", "2024-07-31");
        Vector results = transaction.searchTransaction("detailuser");
        
        assertNotNull(results, "Search results should not be null");
        assertEquals(1, results.size(), "Should find 1 transaction");
        
        Vector row = (Vector) results.get(0);
        assertEquals("TRX104", row.get(0), "Transaction number should match");
    }
    
    @Test
    @DisplayName("Test three parameter constructor")
    void testThreeParamConstructorAndRecord() {
        Transaction transaction = new Transaction("Checking", "user1", "250.00");
        assertNotNull(transaction, "Transaction should be created");
        String transNum = transaction.recordTransaction();
        assertNotNull(transNum, "Transaction should be recorded");
    }
}
