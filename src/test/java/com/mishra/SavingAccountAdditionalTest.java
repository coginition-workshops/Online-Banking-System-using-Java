package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SavingAccountAdditionalTest {
    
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
    @DisplayName("Test multiple deposits to same saving account")
    void testMultipleDeposits() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV100', 'Test User', 100.00, 'multiuser')");
        }
        
        SavingAccount deposit1 = new SavingAccount("SAV100", "Test User", "multiuser", "50.00");
        assertTrue(deposit1.deposit("multiuser"), "First deposit should succeed");
        
        SavingAccount deposit2 = new SavingAccount("SAV100", "Test User", "multiuser", "75.00");
        assertTrue(deposit2.deposit("multiuser"), "Second deposit should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV100");
        float balance = verifyAccount.getBalance();
        assertEquals(225.00f, balance, 0.01f, "Balance should reflect all deposits");
    }
    
    @Test
    @DisplayName("Test multiple withdrawals from same saving account")
    void testMultipleWithdrawals() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV101', 'Test User', 500.00, 'withdrawuser')");
        }
        
        SavingAccount withdraw1 = new SavingAccount("SAV101", "Test User", "withdrawuser", "100.00");
        assertTrue(withdraw1.Withdraw("withdrawuser"), "First withdrawal should succeed");
        
        SavingAccount withdraw2 = new SavingAccount("SAV101", "Test User", "withdrawuser", "150.00");
        assertTrue(withdraw2.Withdraw("withdrawuser"), "Second withdrawal should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV101");
        float balance = verifyAccount.getBalance();
        assertEquals(250.00f, balance, 0.01f, "Balance should reflect all withdrawals");
    }
    
    @Test
    @DisplayName("Test deposit and withdrawal sequence for saving account")
    void testDepositWithdrawSequence() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV102', 'Test User', 200.00, 'sequser')");
        }
        
        SavingAccount deposit = new SavingAccount("SAV102", "Test User", "sequser", "300.00");
        assertTrue(deposit.deposit("sequser"), "Deposit should succeed");
        
        SavingAccount withdraw = new SavingAccount("SAV102", "Test User", "sequser", "150.00");
        assertTrue(withdraw.Withdraw("sequser"), "Withdrawal should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV102");
        float balance = verifyAccount.getBalance();
        assertEquals(350.00f, balance, 0.01f, "Balance should be correct after deposit and withdrawal");
    }
    
    @Test
    @DisplayName("Test opening saving account with zero balance")
    void testOpenAccountWithZeroBalance() {
        SavingAccount account = new SavingAccount("SAV103", "Test User", "zerouser", "0.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account with zero balance should succeed");
    }
    
    @Test
    @DisplayName("Test opening saving account with large balance")
    void testOpenAccountWithLargeBalance() {
        SavingAccount account = new SavingAccount("SAV104", "Test User", "largeuser", "999999.99");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account with large balance should succeed");
    }
    
    @Test
    @DisplayName("Test get balance for multiple saving accounts")
    void testGetBalanceMultipleAccounts() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV105', 'User 1', 100.00, 'user1')");
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV106', 'User 2', 200.00, 'user2')");
        }
        
        SavingAccount account1 = new SavingAccount("SAV105");
        SavingAccount account2 = new SavingAccount("SAV106");
        
        assertEquals(100.00f, account1.getBalance(), 0.01f, "First account balance should be correct");
        assertEquals(200.00f, account2.getBalance(), 0.01f, "Second account balance should be correct");
    }
    
    @Test
    @DisplayName("Test withdrawal exactly equal to balance for saving account")
    void testWithdrawExactBalance() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV107', 'Test User', 100.00, 'exactuser')");
        }
        
        SavingAccount withdraw = new SavingAccount("SAV107", "Test User", "exactuser", "100.00");
        assertTrue(withdraw.Withdraw("exactuser"), "Withdrawal of exact balance should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV107");
        float balance = verifyAccount.getBalance();
        assertEquals(0.00f, balance, 0.01f, "Balance should be zero after withdrawing exact amount");
    }
    
    @Test
    @DisplayName("Test deposit with decimal amount for saving account")
    void testDepositDecimalAmount() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV108', 'Test User', 100.00, 'decimaluser')");
        }
        
        SavingAccount deposit = new SavingAccount("SAV108", "Test User", "decimaluser", "50.75");
        assertTrue(deposit.deposit("decimaluser"), "Deposit with decimal should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV108");
        float balance = verifyAccount.getBalance();
        assertEquals(150.75f, balance, 0.01f, "Balance should include decimal amount");
    }
    
    @Test
    @DisplayName("Test getBalance with account number parameter")
    void testGetBalanceWithParameter() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV109', 'Test User', 350.00, 'paramuser')");
        }
        
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("SAV109");
        assertEquals(350.00f, balance, 0.01f, "Balance should be retrieved with parameter");
    }
    
    @Test
    @DisplayName("Test getAccno returns null for non-existent customer")
    void testGetAccnoNonExistentCustomer() {
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("nonexistentcustomer");
        assertNull(accNo, "Account number should be null for non-existent customer");
    }
    
    @Test
    @DisplayName("Test deposit with empty account number fails")
    void testDepositEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "Test User", "testuser", "100.00");
        boolean result = account.deposit("testuser");
        assertFalse(result, "Deposit should fail with empty account number");
    }
    
    @Test
    @DisplayName("Test deposit with empty customer ID fails")
    void testDepositEmptyCustomerID() {
        SavingAccount account = new SavingAccount("SAV110", "Test User", "", "100.00");
        boolean result = account.deposit("testuser");
        assertFalse(result, "Deposit should fail with empty customer ID");
    }
    
    @Test
    @DisplayName("Test withdraw with empty account number fails")
    void testWithdrawEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "Test User", "testuser", "100.00");
        boolean result = account.Withdraw("testuser");
        assertFalse(result, "Withdraw should fail with empty account number");
    }
    
    @Test
    @DisplayName("Test withdraw with empty customer ID fails")
    void testWithdrawEmptyCustomerID() {
        SavingAccount account = new SavingAccount("SAV111", "Test User", "", "100.00");
        boolean result = account.Withdraw("testuser");
        assertFalse(result, "Withdraw should fail with empty customer ID");
    }
}
