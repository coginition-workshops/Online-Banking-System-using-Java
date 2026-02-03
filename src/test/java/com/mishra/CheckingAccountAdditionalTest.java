package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CheckingAccountAdditionalTest {
    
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
    @DisplayName("Test multiple deposits to same account")
    void testMultipleDeposits() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK100', 'Test User', 100.00, 'multiuser')");
        }
        
        CheckingAccount deposit1 = new CheckingAccount("CHK100", "Test User", "multiuser", "50.00");
        assertTrue(deposit1.deposit("multiuser"), "First deposit should succeed");
        
        CheckingAccount deposit2 = new CheckingAccount("CHK100", "Test User", "multiuser", "75.00");
        assertTrue(deposit2.deposit("multiuser"), "Second deposit should succeed");
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK100");
        float balance = verifyAccount.getBalance();
        assertEquals(225.00f, balance, 0.01f, "Balance should reflect all deposits");
    }
    
    @Test
    @DisplayName("Test multiple withdrawals from same account")
    void testMultipleWithdrawals() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK101', 'Test User', 500.00, 'withdrawuser')");
        }
        
        CheckingAccount withdraw1 = new CheckingAccount("CHK101", "Test User", "withdrawuser", "100.00");
        assertTrue(withdraw1.Withdraw("withdrawuser"), "First withdrawal should succeed");
        
        CheckingAccount withdraw2 = new CheckingAccount("CHK101", "Test User", "withdrawuser", "150.00");
        assertTrue(withdraw2.Withdraw("withdrawuser"), "Second withdrawal should succeed");
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK101");
        float balance = verifyAccount.getBalance();
        assertEquals(250.00f, balance, 0.01f, "Balance should reflect all withdrawals");
    }
    
    @Test
    @DisplayName("Test deposit and withdrawal sequence")
    void testDepositWithdrawSequence() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK102', 'Test User', 200.00, 'sequser')");
        }
        
        CheckingAccount deposit = new CheckingAccount("CHK102", "Test User", "sequser", "300.00");
        assertTrue(deposit.deposit("sequser"), "Deposit should succeed");
        
        CheckingAccount withdraw = new CheckingAccount("CHK102", "Test User", "sequser", "150.00");
        assertTrue(withdraw.Withdraw("sequser"), "Withdrawal should succeed");
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK102");
        float balance = verifyAccount.getBalance();
        assertEquals(350.00f, balance, 0.01f, "Balance should be correct after deposit and withdrawal");
    }
    
    @Test
    @DisplayName("Test opening account with zero balance")
    void testOpenAccountWithZeroBalance() {
        CheckingAccount account = new CheckingAccount("CHK103", "Test User", "zerouser", "0.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account with zero balance should succeed");
    }
    
    @Test
    @DisplayName("Test opening account with large balance")
    void testOpenAccountWithLargeBalance() {
        CheckingAccount account = new CheckingAccount("CHK104", "Test User", "largeuser", "999999.99");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account with large balance should succeed");
    }
    
    @Test
    @DisplayName("Test get balance for multiple accounts")
    void testGetBalanceMultipleAccounts() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK105', 'User 1', 100.00, 'user1')");
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK106', 'User 2', 200.00, 'user2')");
        }
        
        CheckingAccount account1 = new CheckingAccount("CHK105");
        CheckingAccount account2 = new CheckingAccount("CHK106");
        
        assertEquals(100.00f, account1.getBalance(), 0.01f, "First account balance should be correct");
        assertEquals(200.00f, account2.getBalance(), 0.01f, "Second account balance should be correct");
    }
    
    @Test
    @DisplayName("Test withdrawal exactly equal to balance")
    void testWithdrawExactBalance() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK107', 'Test User', 100.00, 'exactuser')");
        }
        
        CheckingAccount withdraw = new CheckingAccount("CHK107", "Test User", "exactuser", "100.00");
        assertTrue(withdraw.Withdraw("exactuser"), "Withdrawal of exact balance should succeed");
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK107");
        float balance = verifyAccount.getBalance();
        assertEquals(0.00f, balance, 0.01f, "Balance should be zero after withdrawing exact amount");
    }
    
    @Test
    @DisplayName("Test deposit with decimal amount")
    void testDepositDecimalAmount() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK108', 'Test User', 100.00, 'decimaluser')");
        }
        
        CheckingAccount deposit = new CheckingAccount("CHK108", "Test User", "decimaluser", "50.75");
        assertTrue(deposit.deposit("decimaluser"), "Deposit with decimal should succeed");
        
        CheckingAccount verifyAccount = new CheckingAccount("CHK108");
        float balance = verifyAccount.getBalance();
        assertEquals(150.75f, balance, 0.01f, "Balance should include decimal amount");
    }
    
    @Test
    @DisplayName("Test getBalance with account number parameter")
    void testGetBalanceWithParameter() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('CHK109', 'Test User', 350.00, 'paramuser')");
        }
        
        CheckingAccount account = new CheckingAccount();
        float balance = account.getBalance("CHK109");
        assertEquals(350.00f, balance, 0.01f, "Balance should be retrieved with parameter");
    }
    
    @Test
    @DisplayName("Test getAccno returns null for non-existent customer")
    void testGetAccnoNonExistentCustomer() {
        CheckingAccount account = new CheckingAccount();
        String accNo = account.getAccno("nonexistentcustomer");
        assertNull(accNo, "Account number should be null for non-existent customer");
    }
    
    @Test
    @DisplayName("Test deposit with empty account number fails")
    void testDepositEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "Test User", "testuser", "100.00");
        boolean result = account.deposit("testuser");
        assertFalse(result, "Deposit should fail with empty account number");
    }
    
    @Test
    @DisplayName("Test deposit with empty customer ID fails")
    void testDepositEmptyCustomerID() {
        CheckingAccount account = new CheckingAccount("CHK110", "Test User", "", "100.00");
        boolean result = account.deposit("testuser");
        assertFalse(result, "Deposit should fail with empty customer ID");
    }
    
    @Test
    @DisplayName("Test withdraw with empty account number fails")
    void testWithdrawEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "Test User", "testuser", "100.00");
        boolean result = account.Withdraw("testuser");
        assertFalse(result, "Withdraw should fail with empty account number");
    }
    
    @Test
    @DisplayName("Test withdraw with empty customer ID fails")
    void testWithdrawEmptyCustomerID() {
        CheckingAccount account = new CheckingAccount("CHK111", "Test User", "", "100.00");
        boolean result = account.Withdraw("testuser");
        assertFalse(result, "Withdraw should fail with empty customer ID");
    }
}
