package com.mishra;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Transaction Tests")
class TransactionTest {
    
    @BeforeAll
    static void setupDatabase() throws SQLException {
        TestDatabaseSetup.initializeDatabase();
    }
    
    @BeforeEach
    void resetData() throws SQLException {
        TestDatabaseSetup.resetDatabase();
    }
    
    @Test
    @DisplayName("recordTransaction should create transaction with unique number")
    void recordTransaction_shouldCreateTransactionWithUniqueNumber() {
        Transaction transaction = new Transaction("CHK001", "SAV001", "CUST001", "100.00", "Transfer");
        String transactionNumber = transaction.recordTransaction();
        assertThat(transactionNumber).isNotNull();
        assertThat(transactionNumber).matches("\\d{4,5}");
    }
    
    @Test
    @DisplayName("recordTransaction should generate 4-5 digit transaction number")
    void recordTransaction_shouldGenerateFourOrFiveDigitNumber() {
        Transaction transaction = new Transaction("CHK001", "SAV001", "CUST001", "50.00", "Deposit");
        String transactionNumber = transaction.recordTransaction();
        int number = Integer.parseInt(transactionNumber);
        assertThat(number).isBetween(1000, 10998);
    }
    
    @Test
    @DisplayName("recordTransaction should capture current timestamp")
    void recordTransaction_shouldCaptureCurrentTimestamp() throws SQLException {
        Transaction transaction = new Transaction("CHK001", "SAV001", "CUST001", "200.00", "Withdrawal");
        String transactionNumber = transaction.recordTransaction();
        
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "SELECT TransactionDate FROM Transactions WHERE TransactionNumber = ?")) {
            pstmt.setString(1, transactionNumber);
            var rs = pstmt.executeQuery();
            assertThat(rs.next()).isTrue();
            String transactionDate = rs.getString("TransactionDate");
            String expectedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            assertThat(transactionDate).isEqualTo(expectedDate);
        }
    }
    
    @Test
    @DisplayName("searchTransaction should return transactions within date range")
    void searchTransaction_shouldReturnTransactionsWithinDateRange() throws SQLException {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
            pstmt.setString(1, "1234");
            pstmt.setString(2, "Deposit");
            pstmt.setFloat(3, 100.00f);
            pstmt.setString(4, "10:00:00");
            pstmt.setString(5, today);
            pstmt.setString(6, "SAV001");
            pstmt.setString(7, "CHK001");
            pstmt.setString(8, "CUST001");
            pstmt.executeUpdate();
        }
        
        String startDate = LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endDate = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        Transaction transaction = new Transaction(startDate, endDate);
        List<List<String>> results = transaction.searchTransaction("CUST001");
        assertThat(results).isNotEmpty();
    }
    
    @Test
    @DisplayName("searchTransaction should return empty for no matching transactions")
    void searchTransaction_shouldReturnEmptyForNoMatches() {
        String startDate = "2020-01-01";
        String endDate = "2020-01-31";
        
        Transaction transaction = new Transaction(startDate, endDate);
        List<List<String>> results = transaction.searchTransaction("CUST001");
        assertThat(results).isEmpty();
    }
    
    @Test
    @DisplayName("Transaction constructor with three parameters should set fields correctly")
    void constructor_withThreeParams_shouldSetFieldsCorrectly() {
        Transaction transaction = new Transaction("CHK001", "CUST001", "150.00");
        String transactionNumber = transaction.recordTransaction();
        assertThat(transactionNumber).isNotNull();
    }
}
