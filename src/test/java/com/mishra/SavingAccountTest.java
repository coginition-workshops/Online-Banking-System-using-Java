package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SavingAccount Test Suite")
class SavingAccountTest extends BaseTest {
    
    @BeforeEach
    void setUp() throws Exception {
        clearAllTables();
    }
    
    @Test
    @DisplayName("Constructor with 4 parameters should initialize all fields")
    void testConstructorWithFourParams() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.00");
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("Constructor with 1 parameter should initialize account number")
    void testConstructorWithOneParam() {
        SavingAccount account = new SavingAccount("SAV001");
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("Default constructor should work")
    void testDefaultConstructor() {
        SavingAccount account = new SavingAccount();
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("openAcct should create a new saving account")
    void testOpenAcctSuccess() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account should succeed");
    }
    
    @Test
    @DisplayName("openAcct should fail for duplicate account number")
    void testOpenAcctFailsForDuplicate() {
        SavingAccount account1 = new SavingAccount("SAV002", "John Doe", "user1", "1000.00");
        assertTrue(account1.openAcct(), "First account creation should succeed");
        
        SavingAccount account2 = new SavingAccount("SAV002", "Jane Doe", "user2", "2000.00");
        assertFalse(account2.openAcct(), "Duplicate account number should fail");
    }
    
    @Test
    @DisplayName("getAccno should return account number for customer")
    void testGetAccno() {
        SavingAccount createAccount = new SavingAccount("SAV003", "John Doe", "user3", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount queryAccount = new SavingAccount();
        String accNo = queryAccount.getAccno("user3");
        assertEquals("SAV003", accNo, "Should return correct account number");
    }
    
    @Test
    @DisplayName("getAccno should return null for non-existent customer")
    void testGetAccnoForNonExistentCustomer() {
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("nonexistent");
        assertNull(accNo, "Should return null for non-existent customer");
    }
    
    @Test
    @DisplayName("getBalance should return correct balance")
    void testGetBalance() {
        SavingAccount createAccount = new SavingAccount("SAV004", "John Doe", "user4", "1500.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV004");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Should return correct balance");
    }
    
    @Test
    @DisplayName("getBalance with account number parameter should return correct balance")
    void testGetBalanceWithParam() {
        SavingAccount createAccount = new SavingAccount("SAV005", "John Doe", "user5", "2000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount queryAccount = new SavingAccount();
        float balance = queryAccount.getBalance("SAV005");
        assertEquals(2000.00f, balance, 0.01f, "Should return correct balance");
    }
    
    @Test
    @DisplayName("getBalance should return -1 for non-existent account")
    void testGetBalanceForNonExistentAccount() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, 0.01f, "Should return -1 for non-existent account");
    }
    
    @Test
    @DisplayName("deposit should increase balance")
    void testDepositSuccess() {
        SavingAccount createAccount = new SavingAccount("SAV006", "John Doe", "user6", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount depositAccount = new SavingAccount("SAV006", "John Doe", "user6", "500.00");
        boolean result = depositAccount.deposit("user6");
        assertTrue(result, "Deposit should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV006");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be increased by deposit amount");
    }
    
    @Test
    @DisplayName("deposit should fail with empty account number")
    void testDepositFailsWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user7", "500.00");
        boolean result = account.deposit("user7");
        assertFalse(result, "Deposit should fail with empty account number");
    }
    
    @Test
    @DisplayName("Withdraw should decrease balance when sufficient funds")
    void testWithdrawSuccess() {
        SavingAccount createAccount = new SavingAccount("SAV007", "John Doe", "user8", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount withdrawAccount = new SavingAccount("SAV007", "John Doe", "user8", "300.00");
        boolean result = withdrawAccount.Withdraw("user8");
        assertTrue(result, "Withdraw should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV007");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should be decreased by withdraw amount");
    }
    
    @Test
    @DisplayName("Withdraw should not decrease balance when insufficient funds")
    void testWithdrawInsufficientFunds() {
        SavingAccount createAccount = new SavingAccount("SAV008", "John Doe", "user9", "100.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount withdrawAccount = new SavingAccount("SAV008", "John Doe", "user9", "500.00");
        withdrawAccount.Withdraw("user9");
        
        SavingAccount queryAccount = new SavingAccount("SAV008");
        float balance = queryAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain unchanged for insufficient funds");
    }
    
    @Test
    @DisplayName("Withdraw should fail with empty account number")
    void testWithdrawFailsWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user10", "500.00");
        boolean result = account.Withdraw("user10");
        assertFalse(result, "Withdraw should fail with empty account number");
    }
    
    @Test
    @DisplayName("Multiple deposits should accumulate correctly")
    void testMultipleDeposits() {
        SavingAccount createAccount = new SavingAccount("SAV009", "John Doe", "user11", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount deposit1 = new SavingAccount("SAV009", "John Doe", "user11", "200.00");
        assertTrue(deposit1.deposit("user11"), "First deposit should succeed");
        
        SavingAccount deposit2 = new SavingAccount("SAV009", "John Doe", "user11", "300.00");
        assertTrue(deposit2.deposit("user11"), "Second deposit should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV009");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should reflect all deposits");
    }
    
    @Test
    @DisplayName("Withdraw with zero balance should handle correctly")
    void testWithdrawWithZeroBalance() {
        SavingAccount createAccount = new SavingAccount("SAV010", "John Doe", "user12", "0.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount withdrawAccount = new SavingAccount("SAV010", "John Doe", "user12", "100.00");
        boolean result = withdrawAccount.Withdraw("user12");
        
        SavingAccount queryAccount = new SavingAccount("SAV010");
        float balance = queryAccount.getBalance();
        assertEquals(0.00f, balance, 0.01f, "Balance should remain zero when insufficient funds");
    }
    
    @Test
    @DisplayName("withdraw exact balance")
    void testWithdrawExactBalance() {
        SavingAccount createAccount = new SavingAccount("SAV011", "Test User", "user13", "500.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount withdrawAccount = new SavingAccount("SAV011", "Test User", "user13", "500.00");
        boolean result = withdrawAccount.Withdraw("user13");
        assertTrue(result, "Withdraw of exact balance should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV011");
        float balance = queryAccount.getBalance();
        assertEquals(0.0f, balance, 0.01f, "Balance should be zero after exact withdrawal");
    }
    
    @Test
    @DisplayName("multiple operations on same account")
    void testMultipleOperations() {
        SavingAccount createAccount = new SavingAccount("SAV012", "Multi User", "user14", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount deposit1 = new SavingAccount("SAV012", "Multi User", "user14", "200.00");
        assertTrue(deposit1.deposit("user14"), "First deposit should succeed");
        
        SavingAccount withdraw1 = new SavingAccount("SAV012", "Multi User", "user14", "300.00");
        assertTrue(withdraw1.Withdraw("user14"), "First withdraw should succeed");
        
        SavingAccount deposit2 = new SavingAccount("SAV012", "Multi User", "user14", "500.00");
        assertTrue(deposit2.deposit("user14"), "Second deposit should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV012");
        float balance = queryAccount.getBalance();
        assertEquals(1400.0f, balance, 0.01f, "Balance should be 1400 after operations");
    }
    
    @Test
    @DisplayName("deposit with zero amount")
    void testDepositZeroAmount() {
        SavingAccount createAccount = new SavingAccount("SAV013", "Test User", "user15", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        SavingAccount depositAccount = new SavingAccount("SAV013", "Test User", "user15", "0.00");
        boolean result = depositAccount.deposit("user15");
        assertTrue(result, "Deposit of zero should succeed");
    }
    
    @Test
    @DisplayName("openAcct with empty customer name should still work")
    void testOpenAcctEmptyCustomerName() {
        SavingAccount account = new SavingAccount("SAV014", "", "user16", "500.00");
        boolean result = account.openAcct();
        assertTrue(result, "Open account should succeed even with empty customer name");
    }
}
