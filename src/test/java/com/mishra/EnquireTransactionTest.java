package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EnquireTransactionTest {
    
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
    @DisplayName("Test FetchTransaction with valid date range and user")
    void testFetchTransactionWithValidData() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX001', 'Deposit', 500.00, '10:00:00', '2024-01-15', 'Checking', 'Saving', 'testuser')");
        }
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("testuser", "2024-01-01", "2024-01-31");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(2)
    @DisplayName("Test FetchTransaction with no matching transactions")
    void testFetchTransactionNoMatches() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX002', 'Deposit', 500.00, '10:00:00', '2024-06-15', 'Checking', 'Saving', 'testuser')");
        }
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("testuser", "2024-01-01", "2024-01-31");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(3)
    @DisplayName("Test FetchTransaction with empty start date")
    void testFetchTransactionEmptyStartDate() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("testuser", "", "2024-01-31");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(4)
    @DisplayName("Test FetchTransaction with empty end date")
    void testFetchTransactionEmptyEndDate() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("testuser", "2024-01-01", "");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(5)
    @DisplayName("Test FetchTransaction with multiple transactions")
    void testFetchTransactionMultipleResults() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX003', 'Deposit', 100.00, '09:00:00', '2024-02-01', null, 'Checking', 'multiuser')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX004', 'Withdraw', 50.00, '10:00:00', '2024-02-02', 'Checking', null, 'multiuser')");
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX005', 'Transfer', 200.00, '11:00:00', '2024-02-03', 'Checking', 'Saving', 'multiuser')");
        }
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("multiuser", "2024-02-01", "2024-02-28");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(6)
    @DisplayName("Test FetchTransaction returns array structure")
    void testFetchTransactionArrayStructure() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX006', 'Deposit', 500.00, '10:00:00', '2024-03-15', 'Checking', 'Saving', 'coluser')");
        }
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("coluser", "2024-03-01", "2024-03-31");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(7)
    @DisplayName("Test FetchTransaction with different user")
    void testFetchTransactionDifferentUser() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                        "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                        "VALUES ('TRX007', 'Deposit', 500.00, '10:00:00', '2024-04-15', 'Checking', 'Saving', 'user1')");
        }
        
        EnquireTransaction enquire = new EnquireTransaction();
        Vector[] results = enquire.FetchTransaction("user2", "2024-04-01", "2024-04-30");
        
        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");
    }
    
    @Test
    @Order(8)
    @DisplayName("Test EnquireTransaction constructor")
    void testConstructor() {
        EnquireTransaction enquire = new EnquireTransaction();
        assertNotNull(enquire, "EnquireTransaction should be created");
    }
}
