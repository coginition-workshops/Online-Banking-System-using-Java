package com.mishra;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CheckingAccount Tests")
class CheckingAccountTest {
    
    @BeforeAll
    static void setupDatabase() throws SQLException {
        TestDatabaseSetup.initializeDatabase();
    }
    
    @BeforeEach
    void resetData() throws SQLException {
        TestDatabaseSetup.resetDatabase();
    }
    
    @Test
    @DisplayName("openAcct should create new checking account")
    void openAcct_withValidData_shouldCreateAccount() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "CUST001", "1000.00");
        boolean result = account.openAcct();
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("openAcct should fail with duplicate account number")
    void openAcct_withDuplicateAccountNumber_shouldFail() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK001");
            pstmt.setString(2, "Existing User");
            pstmt.setFloat(3, 500.00f);
            pstmt.setString(4, "CUST001");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "CUST002", "1000.00");
        boolean result = account.openAcct();
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("getBalance should return correct balance")
    void getBalance_withExistingAccount_shouldReturnBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK001");
            pstmt.setString(2, "John Doe");
            pstmt.setFloat(3, 1500.50f);
            pstmt.setString(4, "CUST001");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount("CHK001");
        float balance = account.getBalance();
        assertThat(balance).isEqualTo(1500.50f);
    }
    
    @Test
    @DisplayName("getBalance with account number parameter should return correct balance")
    void getBalance_withAccountNumberParam_shouldReturnBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK002");
            pstmt.setString(2, "Jane Doe");
            pstmt.setFloat(3, 2500.75f);
            pstmt.setString(4, "CUST002");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount();
        float balance = account.getBalance("CHK002");
        assertThat(balance).isEqualTo(2500.75f);
    }
    
    @Test
    @DisplayName("getAccno should return account number for customer")
    void getAccno_withExistingCustomer_shouldReturnAccountNumber() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK003");
            pstmt.setString(2, "Bob Smith");
            pstmt.setFloat(3, 3000.00f);
            pstmt.setString(4, "CUST003");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount();
        String accNo = account.getAccno("CUST003");
        assertThat(accNo).isEqualTo("CHK003");
    }
    
    @Test
    @DisplayName("deposit should increase balance")
    void deposit_withValidAmount_shouldIncreaseBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK004");
            pstmt.setString(2, "Alice Johnson");
            pstmt.setFloat(3, 1000.00f);
            pstmt.setString(4, "CUST004");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount("CHK004", "Alice Johnson", "CUST004", "500.00");
        boolean result = account.deposit("CUST004");
        assertThat(result).isTrue();
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK004");
        float newBalance = verifyAccount.getBalance();
        assertThat(newBalance).isEqualTo(1500.00f);
    }
    
    @Test
    @DisplayName("Withdraw should decrease balance with sufficient funds")
    void withdraw_withSufficientFunds_shouldDecreaseBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK005");
            pstmt.setString(2, "Charlie Brown");
            pstmt.setFloat(3, 2000.00f);
            pstmt.setString(4, "CUST005");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount("CHK005", "Charlie Brown", "CUST005", "500.00");
        boolean result = account.Withdraw("CUST005");
        assertThat(result).isTrue();
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK005");
        float newBalance = verifyAccount.getBalance();
        assertThat(newBalance).isEqualTo(1500.00f);
    }
    
    @Test
    @DisplayName("Withdraw should not decrease balance with insufficient funds")
    void withdraw_withInsufficientFunds_shouldNotDecreaseBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "CHK006");
            pstmt.setString(2, "David Lee");
            pstmt.setFloat(3, 100.00f);
            pstmt.setString(4, "CUST006");
            pstmt.executeUpdate();
        }
        
        CheckingAccount account = new CheckingAccount("CHK006", "David Lee", "CUST006", "500.00");
        account.Withdraw("CUST006");
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK006");
        float balance = verifyAccount.getBalance();
        assertThat(balance).isEqualTo(100.00f);
    }
}
