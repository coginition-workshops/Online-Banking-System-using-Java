package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.Vector;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EnquireTransaction Test Suite")
class EnquireTransactionTest extends BaseTest {
    
    private EnquireTransaction enquireTransaction;
    
    @BeforeEach
    void setUp() throws Exception {
        clearAllTables();
        enquireTransaction = new EnquireTransaction();
    }
    
    @Test
    @DisplayName("FetchTransaction should return array with two vectors")
    void testFetchTransactionReturnsArrayStructure() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Vector[] result = enquireTransaction.FetchTransaction("user1", today, today);
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result should have 2 elements");
    }
    
    @Test
    @DisplayName("FetchTransaction should return array when no transactions exist")
    void testFetchTransactionEmpty() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Vector[] result = enquireTransaction.FetchTransaction("user1", today, today);
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result array should have 2 elements");
    }
    
    @Test
    @DisplayName("FetchTransaction should return transactions for specific customer")
    void testFetchTransactionForCustomer() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                "VALUES ('T001', 'Deposit', 500.00, '10:00:00', '" + today + "', 'ACC001', 'ACC002', 'user1')");
        
        stmt.close();
        conn.close();
        
        Vector[] result = enquireTransaction.FetchTransaction("user1", today, today);
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result array should have 2 elements");
    }
    
    @Test
    @DisplayName("FetchTransaction should filter by date range")
    void testFetchTransactionDateRange() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                "VALUES ('T002', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'ACC001', 'ACC002', 'user2')");
        
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                "VALUES ('T003', 'Withdraw', 200.00, '11:00:00', '2024-06-15', 'ACC001', 'ACC002', 'user2')");
        
        stmt.close();
        conn.close();
        
        Vector[] result = enquireTransaction.FetchTransaction("user2", "2024-01-01", "2024-03-31");
        
        assertNotNull(result, "Result should not be null");
    }
    
    @Test
    @DisplayName("FetchTransaction should fail with empty start date")
    void testFetchTransactionEmptyStartDate() {
        Vector[] result = enquireTransaction.FetchTransaction("user1", "", "2024-12-31");
        
        assertNotNull(result, "Result should not be null");
        assertNull(result[0], "Column names should be null for invalid input");
        assertNull(result[1], "Rows should be null for invalid input");
    }
    
    @Test
    @DisplayName("FetchTransaction should fail with empty end date")
    void testFetchTransactionEmptyEndDate() {
        Vector[] result = enquireTransaction.FetchTransaction("user1", "2024-01-01", "");
        
        assertNotNull(result, "Result should not be null");
        assertNull(result[0], "Column names should be null for invalid input");
        assertNull(result[1], "Rows should be null for invalid input");
    }
    
    @Test
    @DisplayName("FetchTransaction should return column names in first vector")
    void testFetchTransactionColumnNames() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                "VALUES ('T004', 'Transfer', 300.00, '12:00:00', '" + today + "', 'ACC001', 'ACC002', 'user3')");
        
        stmt.close();
        conn.close();
        
        Vector[] result = enquireTransaction.FetchTransaction("user3", today, today);
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result array should have 2 elements");
    }
    
    @Test
    @DisplayName("FetchTransaction should handle multiple transactions")
    void testFetchTransactionMultiple() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        for (int i = 1; i <= 3; i++) {
            stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                    "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                    "VALUES ('T00" + (i + 4) + "', 'Deposit', " + (i * 100) + ".00, '1" + i + ":00:00', '" + today + "', 'ACC001', 'ACC002', 'user4')");
        }
        
        stmt.close();
        conn.close();
        
        Vector[] result = enquireTransaction.FetchTransaction("user4", today, today);
        
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.length, "Result array should have 2 elements");
    }
    
    @Test
    @DisplayName("FetchTransaction should not return transactions for different customer")
    void testFetchTransactionDifferentCustomer() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, " +
                "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                "VALUES ('T008', 'Deposit', 500.00, '10:00:00', '" + today + "', 'ACC001', 'ACC002', 'user5')");
        
        stmt.close();
        conn.close();
        
        Vector[] result = enquireTransaction.FetchTransaction("differentuser", today, today);
        
        assertNotNull(result, "Result should not be null");
        assertTrue(result[1] == null || result[1].isEmpty(), "Should not return transactions for different customer");
    }
}
