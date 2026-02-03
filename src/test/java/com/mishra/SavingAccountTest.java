package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SavingAccountTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_saving;DB_CLOSE_DELAY=-1";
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
            stmt.executeUpdate("DELETE FROM SavingAccount");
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
    @DisplayName("Open saving account should succeed with valid data")
    void testOpenAccountWithValidData() {
        SavingAccount account = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening account should succeed");
    }

    @Test
    @DisplayName("Open saving account with duplicate number should fail")
    void testOpenAccountWithDuplicateNumber() {
        SavingAccount account1 = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        SavingAccount account2 = new SavingAccount("SAV001", "Another User", "anotheruser", "1000.00");
        
        assertTrue(account1.openAcct(), "First account should be created");
        assertFalse(account2.openAcct(), "Duplicate account number should fail");
    }

    @Test
    @DisplayName("Get account number by customer ID should return correct account")
    void testGetAccnoByCustomerId() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        createAccount.openAcct();
        
        SavingAccount queryAccount = new SavingAccount();
        String accountNumber = queryAccount.getAccno(TEST_CUSTOMER_ID);
        assertEquals("SAV001", accountNumber, "Should return correct account number");
    }

    @Test
    @DisplayName("Get account number for non-existent customer should return null")
    void testGetAccnoForNonExistentCustomer() {
        SavingAccount queryAccount = new SavingAccount();
        String accountNumber = queryAccount.getAccno("nonexistent");
        assertNull(accountNumber, "Should return null for non-existent customer");
    }

    @Test
    @DisplayName("Get balance should return correct balance")
    void testGetBalance() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        createAccount.openAcct();
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(2000.00f, balance, 0.01f, "Balance should be 2000.00");
    }

    @Test
    @DisplayName("Get balance with account number parameter should return correct balance")
    void testGetBalanceWithParameter() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2500.00");
        createAccount.openAcct();
        
        SavingAccount queryAccount = new SavingAccount();
        float balance = queryAccount.getBalance("SAV001");
        assertEquals(2500.00f, balance, 0.01f, "Balance should be 2500.00");
    }

    @Test
    @DisplayName("Get balance for non-existent account should return -1")
    void testGetBalanceForNonExistentAccount() {
        SavingAccount queryAccount = new SavingAccount("NONEXISTENT");
        float balance = queryAccount.getBalance();
        assertEquals(-1.0f, balance, 0.01f, "Balance should be -1 for non-existent account");
    }

    @Test
    @DisplayName("Deposit should increase balance")
    void testDeposit() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        createAccount.openAcct();
        
        SavingAccount depositAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        boolean result = depositAccount.deposit(TEST_CUSTOMER_ID);
        assertTrue(result, "Deposit should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(2500.00f, balance, 0.01f, "Balance should be 2500.00 after deposit");
    }

    @Test
    @DisplayName("Multiple deposits should accumulate correctly")
    void testMultipleDeposits() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        createAccount.openAcct();
        
        SavingAccount deposit1 = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "300.00");
        deposit1.deposit(TEST_CUSTOMER_ID);
        
        SavingAccount deposit2 = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "200.00");
        deposit2.deposit(TEST_CUSTOMER_ID);
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be 1500.00 after multiple deposits");
    }

    @Test
    @DisplayName("Withdraw with sufficient balance should succeed")
    void testWithdrawWithSufficientBalance() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        createAccount.openAcct();
        
        SavingAccount withdrawAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        boolean result = withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        assertTrue(result, "Withdraw should succeed with sufficient balance");
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be 1500.00 after withdrawal");
    }

    @Test
    @DisplayName("Withdraw with insufficient balance should not change balance")
    void testWithdrawWithInsufficientBalance() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "100.00");
        createAccount.openAcct();
        
        SavingAccount withdrawAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain 100.00 when withdrawal exceeds balance");
    }

    @Test
    @DisplayName("Withdraw exact balance should succeed")
    void testWithdrawExactBalance() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        createAccount.openAcct();
        
        SavingAccount withdrawAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        boolean result = withdrawAccount.Withdraw(TEST_CUSTOMER_ID);
        assertTrue(result, "Withdraw of exact balance should succeed");
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(0.00f, balance, 0.01f, "Balance should be 0.00 after withdrawing exact balance");
    }

    @Test
    @DisplayName("Deposit and withdraw sequence should maintain correct balance")
    void testDepositAndWithdrawSequence() {
        SavingAccount createAccount = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "2000.00");
        createAccount.openAcct();
        
        SavingAccount deposit = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "1000.00");
        deposit.deposit(TEST_CUSTOMER_ID);
        
        SavingAccount withdraw = new SavingAccount("SAV001", TEST_CUSTOMER_NAME, TEST_CUSTOMER_ID, "500.00");
        withdraw.Withdraw(TEST_CUSTOMER_ID);
        
        SavingAccount queryAccount = new SavingAccount("SAV001");
        float balance = queryAccount.getBalance();
        assertEquals(2500.00f, balance, 0.01f, "Balance should be 2500.00 after deposit and withdrawal");
    }
}
