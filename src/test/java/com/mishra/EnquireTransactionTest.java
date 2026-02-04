package com.mishra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("EnquireTransaction Entity Tests")
class EnquireTransactionTest {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb_enquire;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
        config.setDriverClassName("org.h2.Driver");
        config.setMaximumPoolSize(5);
        testDataSource = new HikariDataSource(config);

        DBConnection.initializeDataSourceForTesting(testDataSource);

        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Transactions (" +
                    "TransactionNumber VARCHAR(255) PRIMARY KEY, " +
                    "TransactionType VARCHAR(255), " +
                    "TransactionAmount FLOAT, " +
                    "TransactionTime VARCHAR(255), " +
                    "TransactionDate VARCHAR(255), " +
                    "FromAccount VARCHAR(255), " +
                    "ToAccount VARCHAR(255), " +
                    "CustomerID VARCHAR(255))");
        }
    }

    @AfterAll
    static void tearDownDatabase() {
        if (testDataSource != null && !testDataSource.isClosed()) {
            testDataSource.close();
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Transactions");
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Transactions");
        }
    }

    @Test
    @DisplayName("Should fetch transactions for valid user and date range")
    void testFetchTransactionSuccess() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
            stmt.execute("INSERT INTO Transactions VALUES ('T002', 'Withdraw', 50.00, '11:00:00', '2024-01-16', 'SAV001', 'CHK001', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "2024-01-01", "2024-01-31");

        assertNotNull(results, "Results should not be null");
        assertEquals(2, results.length, "Should return array of 2 vectors");

        Vector<?> columnNames = results[0];
        Vector<?> rows = results[1];

        assertFalse(columnNames.isEmpty(), "Column names should not be empty");
        assertEquals(2, rows.size(), "Should find 2 transactions");
    }

    @Test
    @DisplayName("Should return empty results for non-existent user")
    void testFetchTransactionNonExistentUser() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("NONEXISTENT", "2024-01-01", "2024-01-31");

        assertNotNull(results, "Results should not be null");
        Vector<?> rows = results[1];
        assertTrue(rows.isEmpty(), "Should return empty rows for non-existent user");
    }

    @Test
    @DisplayName("Should return empty results for empty date range")
    void testFetchTransactionEmptyDateRange() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "", "");

        assertNotNull(results, "Results should not be null");
        Vector<?> rows = results[1];
        assertTrue(rows.isEmpty(), "Should return empty rows for empty date range");
    }

    @Test
    @DisplayName("Should return correct column headers")
    void testFetchTransactionColumnHeaders() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "2024-01-01", "2024-01-31");

        Vector<?> columnNames = results[0];
        assertTrue(columnNames.contains("Trans_Number"), "Should contain Trans_Number column");
        assertTrue(columnNames.contains("Trans_Amount"), "Should contain Trans_Amount column");
        assertTrue(columnNames.contains("Trans_Time"), "Should contain Trans_Time column");
        assertTrue(columnNames.contains("Trans_Date"), "Should contain Trans_Date column");
        assertTrue(columnNames.contains("From_Acc"), "Should contain From_Acc column");
        assertTrue(columnNames.contains("To_Acc"), "Should contain To_Acc column");
        assertTrue(columnNames.contains("Trans_Type"), "Should contain Trans_Type column");
    }

    @Test
    @DisplayName("Should filter transactions by date range correctly")
    void testFetchTransactionDateFiltering() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
            stmt.execute("INSERT INTO Transactions VALUES ('T002', 'Withdraw', 50.00, '11:00:00', '2024-02-15', 'SAV001', 'CHK001', 'USER001')");
            stmt.execute("INSERT INTO Transactions VALUES ('T003', 'Transfer', 200.00, '12:00:00', '2024-03-15', 'CHK002', 'SAV002', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "2024-01-01", "2024-01-31");

        Vector<?> rows = results[1];
        assertEquals(1, rows.size(), "Should find only 1 transaction in January");
    }

    @Test
    @DisplayName("Should handle SQL injection in username")
    void testSqlInjectionInUsername() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("'; DROP TABLE Transactions; --", "2024-01-01", "2024-01-31");

        assertNotNull(results, "Should not throw exception for SQL injection attempt");
    }

    @Test
    @DisplayName("Should handle SQL injection in date parameters")
    void testSqlInjectionInDates() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "'; DROP TABLE Transactions; --", "2024-01-31");

        assertNotNull(results, "Should not throw exception for SQL injection attempt in dates");
    }

    @Test
    @DisplayName("Should return transactions only for specified customer")
    void testFetchTransactionCustomerFiltering() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'USER001')");
            stmt.execute("INSERT INTO Transactions VALUES ('T002', 'Withdraw', 50.00, '11:00:00', '2024-01-16', 'SAV001', 'CHK001', 'USER002')");
            stmt.execute("INSERT INTO Transactions VALUES ('T003', 'Transfer', 200.00, '12:00:00', '2024-01-17', 'CHK002', 'SAV002', 'USER001')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "2024-01-01", "2024-01-31");

        Vector<?> rows = results[1];
        assertEquals(2, rows.size(), "Should find only 2 transactions for USER001");
    }

    @Test
    @DisplayName("Should handle empty start date")
    void testFetchTransactionEmptyStartDate() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "", "2024-01-31");

        assertNotNull(results, "Results should not be null");
        Vector<?> rows = results[1];
        assertTrue(rows.isEmpty(), "Should return empty rows for empty start date");
    }

    @Test
    @DisplayName("Should handle empty end date")
    void testFetchTransactionEmptyEndDate() {
        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] results = enquire.FetchTransaction("USER001", "2024-01-01", "");

        assertNotNull(results, "Results should not be null");
        Vector<?> rows = results[1];
        assertTrue(rows.isEmpty(), "Should return empty rows for empty end date");
    }
}
