package com.mishra;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SavingAccount Tests")
class SavingAccountTest {
    
    @BeforeAll
    static void setupDatabase() throws SQLException {
        TestDatabaseSetup.initializeDatabase();
    }
    
    @BeforeEach
    void resetData() throws SQLException {
        TestDatabaseSetup.resetDatabase();
    }
    
    @Test
    @DisplayName("openAcct should create new saving account")
    void openAcct_withValidData_shouldCreateAccount() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "CUST001", "1000.00");
        boolean result = account.openAcct();
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("openAcct should fail with duplicate account number")
    void openAcct_withDuplicateAccountNumber_shouldFail() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV001");
            pstmt.setString(2, "Existing User");
            pstmt.setFloat(3, 500.00f);
            pstmt.setString(4, "CUST001");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "CUST002", "1000.00");
        boolean result = account.openAcct();
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("getBalance should return correct balance")
    void getBalance_withExistingAccount_shouldReturnBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV001");
            pstmt.setString(2, "John Doe");
            pstmt.setFloat(3, 1500.50f);
            pstmt.setString(4, "CUST001");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount("SAV001");
        float balance = account.getBalance();
        assertThat(balance).isEqualTo(1500.50f);
    }
    
    @Test
    @DisplayName("getBalance with account number parameter should return correct balance")
    void getBalance_withAccountNumberParam_shouldReturnBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV002");
            pstmt.setString(2, "Jane Doe");
            pstmt.setFloat(3, 2500.75f);
            pstmt.setString(4, "CUST002");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("SAV002");
        assertThat(balance).isEqualTo(2500.75f);
    }
    
    @Test
    @DisplayName("getAccno should return account number for customer")
    void getAccno_withExistingCustomer_shouldReturnAccountNumber() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV003");
            pstmt.setString(2, "Bob Smith");
            pstmt.setFloat(3, 3000.00f);
            pstmt.setString(4, "CUST003");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("CUST003");
        assertThat(accNo).isEqualTo("SAV003");
    }
    
    @Test
    @DisplayName("deposit should increase balance")
    void deposit_withValidAmount_shouldIncreaseBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV004");
            pstmt.setString(2, "Alice Johnson");
            pstmt.setFloat(3, 1000.00f);
            pstmt.setString(4, "CUST004");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount("SAV004", "Alice Johnson", "CUST004", "500.00");
        boolean result = account.deposit("CUST004");
        assertThat(result).isTrue();
        
        SavingAccount verifyAccount = new SavingAccount("SAV004");
        float newBalance = verifyAccount.getBalance();
        assertThat(newBalance).isEqualTo(1500.00f);
    }
    
    @Test
    @DisplayName("Withdraw should decrease balance with sufficient funds")
    void withdraw_withSufficientFunds_shouldDecreaseBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV005");
            pstmt.setString(2, "Charlie Brown");
            pstmt.setFloat(3, 2000.00f);
            pstmt.setString(4, "CUST005");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount("SAV005", "Charlie Brown", "CUST005", "500.00");
        boolean result = account.Withdraw("CUST005");
        assertThat(result).isTrue();
        
        SavingAccount verifyAccount = new SavingAccount("SAV005");
        float newBalance = verifyAccount.getBalance();
        assertThat(newBalance).isEqualTo(1500.00f);
    }
    
    @Test
    @DisplayName("Withdraw should not decrease balance with insufficient funds")
    void withdraw_withInsufficientFunds_shouldNotDecreaseBalance() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)")) {
            pstmt.setString(1, "SAV006");
            pstmt.setString(2, "David Lee");
            pstmt.setFloat(3, 100.00f);
            pstmt.setString(4, "CUST006");
            pstmt.executeUpdate();
        }
        
        SavingAccount account = new SavingAccount("SAV006", "David Lee", "CUST006", "500.00");
        account.Withdraw("CUST006");
        
        SavingAccount verifyAccount = new SavingAccount("SAV006");
        float balance = verifyAccount.getBalance();
        assertThat(balance).isEqualTo(100.00f);
    }
}
