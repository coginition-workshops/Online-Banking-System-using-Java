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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Entity Tests")
class TransactionTest {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb_transaction;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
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
    @DisplayName("Should successfully record a transaction")
    void testRecordTransactionSuccess() {
        Transaction transaction = new Transaction("CHK001", "SAV001", "CUST001", "500.00", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        
        assertNotNull(transactionNumber, "Transaction number should not be null");
        assertFalse(transactionNumber.isEmpty(), "Transaction number should not be empty");
    }

    @Test
    @DisplayName("Should generate unique transaction numbers")
    void testUniqueTransactionNumbers() {
        Transaction transaction1 = new Transaction("CHK001", "SAV001", "CUST001", "100.00", "Transfer");
        String transNum1 = transaction1.recordTransaction();

        Transaction transaction2 = new Transaction("CHK002", "SAV002", "CUST002", "200.00", "Transfer");
        String transNum2 = transaction2.recordTransaction();

        assertNotEquals(transNum1, transNum2, "Transaction numbers should be unique");
    }

    @Test
    @DisplayName("Should record transaction with correct date format")
    void testTransactionDateFormat() {
        Transaction transaction = new Transaction("CHK001", "SAV001", "CUST001", "500.00", "Deposit");
        transaction.recordTransaction();

        String transactionDate = transaction.getTransactionDate();
        assertNotNull(transactionDate, "Transaction date should not be null");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        assertDoesNotThrow(() -> LocalDate.parse(transactionDate, formatter),
                "Transaction date should be in yyyy-MM-dd format");
    }

    @Test
    @DisplayName("Should search transactions by date range")
    void testSearchTransactionByDateRange() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'CUST001')");
            stmt.execute("INSERT INTO Transactions VALUES ('T002', 'Withdraw', 50.00, '11:00:00', '2024-01-16', 'SAV001', 'CHK001', 'CUST001')");
            stmt.execute("INSERT INTO Transactions VALUES ('T003', 'Transfer', 200.00, '12:00:00', '2024-01-20', 'CHK002', 'SAV002', 'CUST002')");
        }

        Transaction searchTransaction = new Transaction("2024-01-14", "2024-01-17");
        Vector<Vector<String>> results = searchTransaction.searchTransaction("CUST001");

        assertEquals(2, results.size(), "Should find 2 transactions in date range");
    }

    @Test
    @DisplayName("Should return empty results for invalid date range")
    void testSearchTransactionEmptyDateRange() {
        Transaction searchTransaction = new Transaction("", "");
        Vector<Vector<String>> results = searchTransaction.searchTransaction("CUST001");

        assertTrue(results.isEmpty(), "Should return empty results for empty date range");
    }

    @Test
    @DisplayName("Should handle SQL injection in transaction search")
    void testSqlInjectionInSearch() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T001', 'Deposit', 100.00, '10:00:00', '2024-01-15', 'CHK001', 'SAV001', 'CUST001')");
        }

        Transaction searchTransaction = new Transaction("'; DROP TABLE Transactions; --", "2024-12-31");
        Vector<Vector<String>> results = searchTransaction.searchTransaction("CUST001");

        assertNotNull(results, "Search should not throw exception");
    }

    @Test
    @DisplayName("Should return correct getters for three-parameter constructor")
    void testGettersThreeParams() {
        Transaction transaction = new Transaction("CHK001", "CUST001", "500.00");
        assertEquals("CHK001", transaction.getToAccount());
        assertEquals("CUST001", transaction.getCustomerID());
        assertEquals(500.00f, transaction.getAmount(), 0.01f);
    }

    @Test
    @DisplayName("Should return correct getters for five-parameter constructor")
    void testGettersFiveParams() {
        Transaction transaction = new Transaction("CHK001", "SAV001", "CUST001", "750.50", "Transfer");
        assertEquals("CHK001", transaction.getToAccount());
        assertEquals("SAV001", transaction.getFromAccount());
        assertEquals("CUST001", transaction.getCustomerID());
        assertEquals("Transfer", transaction.getTransactionType());
        assertEquals(750.50f, transaction.getAmount(), 0.01f);
    }

    @Test
    @DisplayName("Should record multiple transactions successfully")
    void testMultipleTransactions() {
        Transaction transaction1 = new Transaction("CHK001", "SAV001", "CUST001", "100.00", "Transfer");
        Transaction transaction2 = new Transaction("CHK002", "SAV002", "CUST002", "200.00", "Deposit");
        Transaction transaction3 = new Transaction("CHK003", "SAV003", "CUST003", "300.00", "Withdraw");

        String transNum1 = transaction1.recordTransaction();
        String transNum2 = transaction2.recordTransaction();
        String transNum3 = transaction3.recordTransaction();

        assertNotNull(transNum1);
        assertNotNull(transNum2);
        assertNotNull(transNum3);
        assertNotEquals(transNum1, transNum2);
        assertNotEquals(transNum2, transNum3);
        assertNotEquals(transNum1, transNum3);
    }

    @Test
    @DisplayName("Should search transactions and return correct column data")
    void testSearchTransactionColumnData() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('T100', 'Deposit', 999.99, '14:30:00', '2024-06-15', 'FROM001', 'TO001', 'CUST001')");
        }

        Transaction searchTransaction = new Transaction("2024-06-01", "2024-06-30");
        Vector<Vector<String>> results = searchTransaction.searchTransaction("CUST001");

        assertEquals(1, results.size(), "Should find 1 transaction");
        Vector<String> row = results.get(0);
        assertEquals("T100", row.get(0), "Transaction number should match");
        assertEquals("999.99", row.get(1), "Amount should match");
        assertEquals("Deposit", row.get(2), "Type should match");
    }
}
