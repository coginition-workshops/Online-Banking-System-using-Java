package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckingAccount Test Suite")
class CheckingAccountTest extends BaseTest {
    
    @BeforeEach
    void setUp() throws Exception {
        clearAllTables();
    }
    
    @Test
    @DisplayName("Constructor with 4 parameters should initialize all fields")
    void testConstructorWithFourParams() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "1000.00");
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("Constructor with 1 parameter should initialize account number")
    void testConstructorWithOneParam() {
        CheckingAccount account = new CheckingAccount("CHK001");
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("Default constructor should work")
    void testDefaultConstructor() {
        CheckingAccount account = new CheckingAccount();
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("openAcct should create a new checking account")
    void testOpenAcctSuccess() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account should succeed");
    }
    
    @Test
    @DisplayName("openAcct should fail for duplicate account number")
    void testOpenAcctFailsForDuplicate() {
        CheckingAccount account1 = new CheckingAccount("CHK002", "John Doe", "user1", "1000.00");
        assertTrue(account1.openAcct(), "First account creation should succeed");
        
        CheckingAccount account2 = new CheckingAccount("CHK002", "Jane Doe", "user2", "2000.00");
        assertFalse(account2.openAcct(), "Duplicate account number should fail");
    }
    
    @Test
    @DisplayName("getAccno should return account number for customer")
    void testGetAccno() {
        CheckingAccount createAccount = new CheckingAccount("CHK003", "John Doe", "user3", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount();
        String accNo = queryAccount.getAccno("user3");
        assertEquals("CHK003", accNo, "Should return correct account number");
    }
    
    @Test
    @DisplayName("getAccno should return null for non-existent customer")
    void testGetAccnoForNonExistentCustomer() {
        CheckingAccount account = new CheckingAccount();
        String accNo = account.getAccno("nonexistent");
        assertNull(accNo, "Should return null for non-existent customer");
    }
    
    @Test
    @DisplayName("getBalance should return correct balance")
    void testGetBalance() {
        CheckingAccount createAccount = new CheckingAccount("CHK004", "John Doe", "user4", "1500.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK004");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Should return correct balance");
    }
    
    @Test
    @DisplayName("getBalance with account number parameter should return correct balance")
    void testGetBalanceWithParam() {
        CheckingAccount createAccount = new CheckingAccount("CHK005", "John Doe", "user5", "2000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount();
        float balance = queryAccount.getBalance("CHK005");
        assertEquals(2000.00f, balance, 0.01f, "Should return correct balance");
    }
    
    @Test
    @DisplayName("getBalance should return -1 for non-existent account")
    void testGetBalanceForNonExistentAccount() {
        CheckingAccount account = new CheckingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, 0.01f, "Should return -1 for non-existent account");
    }
    
    @Test
    @DisplayName("deposit should increase balance")
    void testDepositSuccess() {
        CheckingAccount createAccount = new CheckingAccount("CHK006", "John Doe", "user6", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount depositAccount = new CheckingAccount("CHK006", "John Doe", "user6", "500.00");
        boolean result = depositAccount.deposit("user6");
        assertTrue(result, "Deposit should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK006");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be increased by deposit amount");
    }
    
    @Test
    @DisplayName("deposit should fail with empty account number")
    void testDepositFailsWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user7", "500.00");
        boolean result = account.deposit("user7");
        assertFalse(result, "Deposit should fail with empty account number");
    }
    
    @Test
    @DisplayName("Withdraw should decrease balance when sufficient funds")
    void testWithdrawSuccess() {
        CheckingAccount createAccount = new CheckingAccount("CHK007", "John Doe", "user8", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK007", "John Doe", "user8", "300.00");
        boolean result = withdrawAccount.Withdraw("user8");
        assertTrue(result, "Withdraw should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK007");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should be decreased by withdraw amount");
    }
    
    @Test
    @DisplayName("Withdraw should not decrease balance when insufficient funds")
    void testWithdrawInsufficientFunds() {
        CheckingAccount createAccount = new CheckingAccount("CHK008", "John Doe", "user9", "100.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK008", "John Doe", "user9", "500.00");
        withdrawAccount.Withdraw("user9");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK008");
        float balance = queryAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain unchanged for insufficient funds");
    }
    
    @Test
    @DisplayName("Withdraw should fail with empty account number")
    void testWithdrawFailsWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user10", "500.00");
        boolean result = account.Withdraw("user10");
        assertFalse(result, "Withdraw should fail with empty account number");
    }
    
    @Test
    @DisplayName("Multiple deposits should accumulate correctly")
    void testMultipleDeposits() {
        CheckingAccount createAccount = new CheckingAccount("CHK009", "John Doe", "user11", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount deposit1 = new CheckingAccount("CHK009", "John Doe", "user11", "200.00");
        assertTrue(deposit1.deposit("user11"), "First deposit should succeed");
        
        CheckingAccount deposit2 = new CheckingAccount("CHK009", "John Doe", "user11", "300.00");
        assertTrue(deposit2.deposit("user11"), "Second deposit should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK009");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should reflect all deposits");
    }
    
    @Test
    @DisplayName("withdraw exact balance")
    void testWithdrawExactBalance() {
        CheckingAccount createAccount = new CheckingAccount("CHK010", "Test User", "user12", "500.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK010", "Test User", "user12", "500.00");
        boolean result = withdrawAccount.Withdraw("user12");
        assertTrue(result, "Withdraw of exact balance should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK010");
        float balance = queryAccount.getBalance();
        assertEquals(0.0f, balance, 0.01f, "Balance should be zero after exact withdrawal");
    }
    
    @Test
    @DisplayName("multiple operations on same account")
    void testMultipleOperations() {
        CheckingAccount createAccount = new CheckingAccount("CHK011", "Multi User", "user13", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount deposit1 = new CheckingAccount("CHK011", "Multi User", "user13", "200.00");
        assertTrue(deposit1.deposit("user13"), "First deposit should succeed");
        
        CheckingAccount withdraw1 = new CheckingAccount("CHK011", "Multi User", "user13", "300.00");
        assertTrue(withdraw1.Withdraw("user13"), "First withdraw should succeed");
        
        CheckingAccount deposit2 = new CheckingAccount("CHK011", "Multi User", "user13", "500.00");
        assertTrue(deposit2.deposit("user13"), "Second deposit should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK011");
        float balance = queryAccount.getBalance();
        assertEquals(1400.0f, balance, 0.01f, "Balance should be 1400 after operations");
    }
    
    @Test
    @DisplayName("deposit with zero amount")
    void testDepositZeroAmount() {
        CheckingAccount createAccount = new CheckingAccount("CHK012", "Test User", "user14", "1000.00");
        assertTrue(createAccount.openAcct(), "Account creation should succeed");
        
        CheckingAccount depositAccount = new CheckingAccount("CHK012", "Test User", "user14", "0.00");
        boolean result = depositAccount.deposit("user14");
        assertTrue(result, "Deposit of zero should succeed");
    }
    
    @Test
    @DisplayName("openAcct with empty customer name should still work")
    void testOpenAcctEmptyCustomerName() {
        CheckingAccount account = new CheckingAccount("CHK013", "", "user15", "500.00");
        boolean result = account.openAcct();
        assertTrue(result, "Open account should succeed even with empty customer name");
    }
}
