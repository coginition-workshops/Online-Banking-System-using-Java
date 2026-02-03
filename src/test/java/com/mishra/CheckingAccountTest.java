package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CheckingAccountTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_checking;DB_CLOSE_DELAY=-1";
    private static final String TEST_CUSTOMER_ID = "testuser";
    private static final String TEST_CUSTOMER_NAME = "Test User";

    @BeforeAll
    void setupDatabase() {
        DBConnection.setTestMode(TEST_DB_URL);
    }

    @BeforeEach
    void cleanDatabase() {
        try {
            DBConnection db = new DBConnection();
            Connection conn = db.openConn();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("DELETE FROM CheckingAccount");
            stmt.executeUpdate("DELETE FROM Transactions");
            stmt.close();
            db.closeConn();
        } catch (Exception e) {
            fail("Failed to clean database: " + e.getMessage());
        }
    }

    @AfterAll
    void tearDown() {
        DBConnection.resetTestMode();
    }

    @Test
    @DisplayName("Open checking account should succeed with valid data")
    void testOpenAccountWithValidData() {
        CheckingAccount account = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account should succeed");
    }

    @Test
    @DisplayName("Open checking account with duplicate number should fail")
    void testOpenAccountWithDuplicateNumber() {
        CheckingAccount account1 = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        CheckingAccount account2 = new CheckingAccount("CHK001", "Another User", "anotheruser", "500.00");
        
        assertTrue(account1.openAcct(), "First account should be created");
        assertFalse(account2.openAcct(), "Duplicate account number should fail");
    }

    @Test
    @DisplayName("Get account number by customer ID should return correct account")
    void testGetAccnoByCustomerId() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount queryAccount = new CheckingAccount();
        String accountNumber = queryAccount.getAccno(TEST_CUSTOMER_ID);
        assertEquals("CHK001", accountNumber, "Should return correct account number");
    }

    @Test
    @DisplayName("Get account number for non-existent customer should return null")
    void testGetAccnoForNonExistentCustomer() {
        CheckingAccount queryAccount = new CheckingAccount();
        String accountNumber = queryAccount.getAccno("nonexistent");
        assertNull(accountNumber, "Should return null for non-existent customer");
    }

    @Test
    @DisplayName("Get balance should return correct balance")
    void testGetBalance() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1000.00f, balance, 0.01f, "Balance should be 1000.00");
    }

    @Test
    @DisplayName("Get balance with account number parameter should return correct balance")
    void testGetBalanceWithParameter() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1500.00");
        createAccount.openAcct();
        
        CheckingAccount queryAccount = new CheckingAccount();
        float balance = queryAccount.getBalance("CHK001");
        assertEquals(1500.00f, balance, 0.01f, "Balance should be 1500.00");
    }

    @Test
    @DisplayName("Get balance for non-existent account should return -1")
    void testGetBalanceForNonExistentAccount() {
        CheckingAccount queryAccount = new CheckingAccount("NONEXISTENT");
        float balance = queryAccount.getBalance();
        assertEquals(-1.0f, balance, 0.01f, "Balance should be -1 for non-existent account");
    }

    @Test
    @DisplayName("Deposit should increase balance")
    void testDeposit() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount depositAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        boolean result = depositAccount.deposit(TEST_CUSTOMER_ID);
        assertTrue(result, "Deposit should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be 1500.00 after deposit");
    }

    @Test
    @DisplayName("Multiple deposits should accumulate correctly")
    void testMultipleDeposits() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount deposit1 = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "200.00");
        deposit1.deposit(TEST_CUSTOMER_ID);
        
        CheckingAccount deposit2 = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "300.00");
        deposit2.deposit(TEST_CUSTOMER_ID);
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be 1500.00 after multiple deposits");
    }

    @Test
    @DisplayName("Withdraw with sufficient balance should succeed")
    void testWithdrawWithSufficientBalance() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "300.00");
        boolean result = withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        assertTrue(result, "Withdraw should succeed with sufficient balance");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should be 700.00 after withdrawal");
    }

    @Test
    @DisplayName("Withdraw with insufficient balance should not change balance")
    void testWithdrawWithInsufficientBalance() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "100.00");
        createAccount.openAcct();
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain 100.00 when withdrawal exceeds balance");
    }

    @Test
    @DisplayName("Withdraw exact balance should succeed")
    void testWithdrawExactBalance() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        createAccount.openAcct();
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        boolean result = withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        assertTrue(result, "Withdraw of exact balance should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(0.00f, balance, 0.01f, "Balance should be 0.00 after withdrawing exact balance");
    }

    @Test
    @DisplayName("Deposit and withdraw sequence should maintain correct balance")
    void testDepositAndWithdrawSequence() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount deposit = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        deposit.deposit(TEST_CUSTOMER_ID);
        
        CheckingAccount withdraw = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "300.00");
        withdraw.Withdraw(TEST_CUSTOMER_ID);
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1200.00f, balance, 0.01f, "Balance should be 1200.00 after deposit and withdrawal");
    }

    @Test
    @DisplayName("Constructor with single parameter should set account number")
    void testConstructorWithSingleParameter() {
        CheckingAccount account = new CheckingAccount("CHK002");
        assertNotNull(account, "Account should be created");
    }

    @Test
    @DisplayName("Constructor with no parameters should create empty account")
    void testConstructorWithNoParameters() {
        CheckingAccount account = new CheckingAccount();
        assertNotNull(account, "Account should be created with no parameters");
    }

    @Test
    @DisplayName("Get balance with parameter for non-existent account should return -1")
    void testGetBalanceWithParameterForNonExistentAccount() {
        CheckingAccount queryAccount = new CheckingAccount();
        float balance = queryAccount.getBalance("NONEXISTENT");
        assertEquals(-1.0f, balance, 0.01f, "Balance should be -1 for non-existent account");
    }

    @Test
    @DisplayName("Deposit with zero amount should succeed")
    void testDepositWithZeroAmount() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount depositAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "0.00");
        boolean result = depositAccount.deposit(TEST_CUSTOMER_ID);
        assertTrue(result, "Deposit of zero should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1000.00f, balance, 0.01f, "Balance should remain 1000.00");
    }

    @Test
    @DisplayName("Withdraw with zero amount should succeed")
    void testWithdrawWithZeroAmount() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "0.00");
        boolean result = withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        assertTrue(result, "Withdraw of zero should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1000.00f, balance, 0.01f, "Balance should remain 1000.00");
    }

    @Test
    @DisplayName("Multiple accounts for same customer should work")
    void testMultipleAccountsForSameCustomer() {
        CheckingAccount account1 = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        CheckingAccount account2 = new CheckingAccount("CHK002", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        
        assertTrue(account1.openAcct(), "First account should be created");
        assertTrue(account2.openAcct(), "Second account should be created");
        
        CheckingAccount query1 = new CheckingAccount("CHK001");
        CheckingAccount query2 = new CheckingAccount("CHK002");
        
        assertEquals(1000.00f, query1.getBalance(), 0.01f, "First account balance should be 1000");
        assertEquals(2000.00f, query2.getBalance(), 0.01f, "Second account balance should be 2000");
    }

    @Test
    @DisplayName("Large deposit amount should work correctly")
    void testLargeDepositAmount() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount depositAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "999999.99");
        boolean result = depositAccount.deposit(TEST_CUSTOMER_ID);
        assertTrue(result, "Large deposit should succeed");
        
        CheckingAccount queryAccount = new CheckingAccount("CHK001");
        float balance = queryAccount.getBalance();
        assertEquals(1000999.99f, balance, 0.01f, "Balance should include large deposit");
    }

    @Test
    @DisplayName("Deposit with different customer ID should still update balance")
    void testDepositWithDifferentCustomerId() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount depositAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        boolean result = depositAccount.deposit("differentuser");
        assertTrue(result, "Deposit should return true even with different customer ID");
    }

    @Test
    @DisplayName("Withdraw with different customer ID should still process")
    void testWithdrawWithDifferentCustomerId() {
        CheckingAccount createAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        CheckingAccount withdrawAccount = new CheckingAccount("CHK001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "300.00");
        boolean result = withdrawAccount.Withdraw("differentuser");
        assertTrue(result, "Withdraw should return true even with different customer ID");
    }
}
