package com.mishra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer;

import java.sql.Connection;
import java.sql.Statement;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Database Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DatabaseIntegrationIT {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:integration_testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
        config.setDriverClassName("org.h2.Driver");
        config.setMaximumPoolSize(10);
        testDataSource = new HikariDataSource(config);

        DBConnection.initializeDataSourceForTesting(testDataSource);

        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS Account (" +
                    "Username VARCHAR(255) PRIMARY KEY, " +
                    "Password VARCHAR(255), " +
                    "Name VARCHAR(255))");

            stmt.execute("CREATE TABLE IF NOT EXISTS CheckingAccount (" +
                    "CheckingAccountNumber VARCHAR(255) PRIMARY KEY, " +
                    "CustomerName VARCHAR(255), " +
                    "Balance FLOAT, " +
                    "CustomerID VARCHAR(255))");

            stmt.execute("CREATE TABLE IF NOT EXISTS SavingAccount (" +
                    "SavingAccountNumber VARCHAR(255) PRIMARY KEY, " +
                    "CustomerName VARCHAR(255), " +
                    "Balance FLOAT, " +
                    "CustomerID VARCHAR(255))");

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
            stmt.execute("DELETE FROM CheckingAccount");
            stmt.execute("DELETE FROM SavingAccount");
            stmt.execute("DELETE FROM Account");
        }
    }

    @Test
    @Order(1)
    @DisplayName("Integration: Complete user registration and login flow")
    void testUserRegistrationAndLoginFlow() {
        Account signUpAccount = new Account("integration_user", "securePass123", "securePass123", "Integration Test User");
        assertTrue(signUpAccount.signUp(), "User registration should succeed");

        Account signInAccount = new Account("integration_user", "securePass123");
        String name = signInAccount.signIn();
        assertEquals("Integration Test User", name, "Login should return correct user name");

        Account wrongPassAccount = new Account("integration_user", "wrongPassword");
        String wrongResult = wrongPassAccount.signIn();
        assertEquals("", wrongResult, "Login with wrong password should fail");
    }

    @Test
    @Order(2)
    @DisplayName("Integration: Complete checking account lifecycle")
    void testCheckingAccountLifecycle() {
        Account user = new Account("checking_user", "pass123", "pass123", "Checking User");
        user.signUp();

        CheckingAccount newAccount = new CheckingAccount("CHK_INT_001", "Checking User", "checking_user", "1000.00");
        assertTrue(newAccount.openAcct(), "Account creation should succeed");

        CheckingAccount queryAccount = new CheckingAccount("CHK_INT_001");
        float initialBalance = queryAccount.getBalance();
        assertEquals(1000.00f, initialBalance, 0.01f, "Initial balance should be 1000");

        CheckingAccount depositAccount = new CheckingAccount("CHK_INT_001", "Checking User", "checking_user", "500.00");
        assertTrue(depositAccount.deposit("checking_user"), "Deposit should succeed");

        float afterDeposit = queryAccount.getBalance();
        assertEquals(1500.00f, afterDeposit, 0.01f, "Balance after deposit should be 1500");

        CheckingAccount withdrawAccount = new CheckingAccount("CHK_INT_001", "Checking User", "checking_user", "200.00");
        assertTrue(withdrawAccount.Withdraw("checking_user"), "Withdrawal should succeed");

        float afterWithdraw = queryAccount.getBalance();
        assertEquals(1300.00f, afterWithdraw, 0.01f, "Balance after withdrawal should be 1300");
    }

    @Test
    @Order(3)
    @DisplayName("Integration: Complete saving account lifecycle")
    void testSavingAccountLifecycle() {
        Account user = new Account("saving_user", "pass123", "pass123", "Saving User");
        user.signUp();

        SavingAccount newAccount = new SavingAccount("SAV_INT_001", "Saving User", "saving_user", "2000.00");
        assertTrue(newAccount.openAcct(), "Account creation should succeed");

        SavingAccount queryAccount = new SavingAccount("SAV_INT_001");
        float initialBalance = queryAccount.getBalance();
        assertEquals(2000.00f, initialBalance, 0.01f, "Initial balance should be 2000");

        SavingAccount depositAccount = new SavingAccount("SAV_INT_001", "Saving User", "saving_user", "750.00");
        assertTrue(depositAccount.deposit("saving_user"), "Deposit should succeed");

        float afterDeposit = queryAccount.getBalance();
        assertEquals(2750.00f, afterDeposit, 0.01f, "Balance after deposit should be 2750");

        SavingAccount withdrawAccount = new SavingAccount("SAV_INT_001", "Saving User", "saving_user", "500.00");
        withdrawAccount.getBalance();
        assertTrue(withdrawAccount.Withdraw("saving_user"), "Withdrawal should succeed");

        float afterWithdraw = queryAccount.getBalance();
        assertEquals(2250.00f, afterWithdraw, 0.01f, "Balance after withdrawal should be 2250");
    }

    @Test
    @Order(4)
    @DisplayName("Integration: Transaction recording and retrieval")
    void testTransactionRecordingAndRetrieval() {
        Transaction deposit = new Transaction("CHK001", "SAV001", "CUST001", "500.00", "Deposit");
        String transNum1 = deposit.recordTransaction();
        assertNotNull(transNum1, "Transaction number should not be null");

        Transaction withdraw = new Transaction("SAV001", "CHK001", "CUST001", "200.00", "Withdraw");
        String transNum2 = withdraw.recordTransaction();
        assertNotNull(transNum2, "Transaction number should not be null");

        Transaction transfer = new Transaction("CHK002", "SAV002", "CUST001", "300.00", "Transfer");
        String transNum3 = transfer.recordTransaction();
        assertNotNull(transNum3, "Transaction number should not be null");

        assertNotEquals(transNum1, transNum2, "Transaction numbers should be unique");
        assertNotEquals(transNum2, transNum3, "Transaction numbers should be unique");
    }

    @Test
    @Order(5)
    @DisplayName("Integration: Password change flow")
    void testPasswordChangeFlow() {
        Account user = new Account("password_user", "oldPass123", "oldPass123", "Password User");
        assertTrue(user.signUp(), "User registration should succeed");

        Account changePass = new Account("password_user", "oldPass123");
        assertTrue(changePass.changePassword("newPass456"), "Password change should succeed");

        Account oldPassLogin = new Account("password_user", "oldPass123");
        assertEquals("", oldPassLogin.signIn(), "Login with old password should fail");

        Account newPassLogin = new Account("password_user", "newPass456");
        assertEquals("Password User", newPassLogin.signIn(), "Login with new password should succeed");
    }

    @Test
    @Order(6)
    @DisplayName("Integration: Multiple accounts for same customer")
    void testMultipleAccountsForCustomer() {
        Account user = new Account("multi_acc_user", "pass123", "pass123", "Multi Account User");
        user.signUp();

        CheckingAccount checking = new CheckingAccount("CHK_MULTI_001", "Multi Account User", "multi_acc_user", "1000.00");
        assertTrue(checking.openAcct(), "Checking account creation should succeed");

        SavingAccount saving = new SavingAccount("SAV_MULTI_001", "Multi Account User", "multi_acc_user", "2000.00");
        assertTrue(saving.openAcct(), "Saving account creation should succeed");

        CheckingAccount checkQuery = new CheckingAccount();
        String checkAccNo = checkQuery.getAccno("multi_acc_user");
        assertEquals("CHK_MULTI_001", checkAccNo, "Should retrieve correct checking account number");

        SavingAccount saveQuery = new SavingAccount();
        String saveAccNo = saveQuery.getAccno("multi_acc_user");
        assertEquals("SAV_MULTI_001", saveAccNo, "Should retrieve correct saving account number");
    }

    @Test
    @Order(7)
    @DisplayName("Integration: Sequential account operations")
    void testSequentialAccountOperations() {
        CheckingAccount account = new CheckingAccount("CHK_SEQ", "Sequential User", "seq_user", "1000.00");
        account.openAcct();

        for (int i = 0; i < 5; i++) {
            CheckingAccount dep = new CheckingAccount("CHK_SEQ", "Sequential User", "seq_user", "100.00");
            dep.deposit("seq_user");
        }

        for (int i = 0; i < 3; i++) {
            CheckingAccount wit = new CheckingAccount("CHK_SEQ", "Sequential User", "seq_user", "50.00");
            wit.Withdraw("seq_user");
        }

        CheckingAccount query = new CheckingAccount("CHK_SEQ");
        float finalBalance = query.getBalance();
        assertEquals(1350.00f, finalBalance, 0.01f, "Final balance should reflect all operations");
    }

    @Test
    @Order(8)
    @DisplayName("Integration: EnquireTransaction with multiple records")
    void testEnquireTransactionIntegration() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Transactions VALUES ('INT_T001', 'Deposit', 100.00, '10:00:00', '2024-06-15', 'CHK001', 'SAV001', 'enquire_user')");
            stmt.execute("INSERT INTO Transactions VALUES ('INT_T002', 'Withdraw', 50.00, '11:00:00', '2024-06-16', 'SAV001', 'CHK001', 'enquire_user')");
            stmt.execute("INSERT INTO Transactions VALUES ('INT_T003', 'Transfer', 200.00, '12:00:00', '2024-06-17', 'CHK002', 'SAV002', 'enquire_user')");
            stmt.execute("INSERT INTO Transactions VALUES ('INT_T004', 'Deposit', 300.00, '13:00:00', '2024-07-01', 'CHK001', 'SAV001', 'enquire_user')");
        }

        EnquireTransaction enquire = new EnquireTransaction();
        Vector<?>[] juneResults = enquire.FetchTransaction("enquire_user", "2024-06-01", "2024-06-30");
        assertEquals(3, ((Vector<?>) juneResults[1]).size(), "Should find 3 transactions in June");

        Vector<?>[] julyResults = enquire.FetchTransaction("enquire_user", "2024-07-01", "2024-07-31");
        assertEquals(1, ((Vector<?>) julyResults[1]).size(), "Should find 1 transaction in July");

        Vector<?>[] allResults = enquire.FetchTransaction("enquire_user", "2024-01-01", "2024-12-31");
        assertEquals(4, ((Vector<?>) allResults[1]).size(), "Should find all 4 transactions");
    }

    @Test
    @Order(9)
    @DisplayName("Integration: End-to-end banking workflow")
    void testEndToEndBankingWorkflow() {
        Account user = new Account("e2e_user", "e2ePass123", "e2ePass123", "End to End User");
        assertTrue(user.signUp(), "User registration should succeed");

        Account login = new Account("e2e_user", "e2ePass123");
        assertEquals("End to End User", login.signIn(), "Login should succeed");

        CheckingAccount checking = new CheckingAccount("CHK_E2E", "End to End User", "e2e_user", "5000.00");
        assertTrue(checking.openAcct(), "Checking account creation should succeed");

        SavingAccount saving = new SavingAccount("SAV_E2E", "End to End User", "e2e_user", "10000.00");
        assertTrue(saving.openAcct(), "Saving account creation should succeed");

        CheckingAccount deposit = new CheckingAccount("CHK_E2E", "End to End User", "e2e_user", "1000.00");
        assertTrue(deposit.deposit("e2e_user"), "Deposit should succeed");

        Transaction depositTrans = new Transaction("CHK_E2E", "", "e2e_user", "1000.00", "Deposit");
        assertNotNull(depositTrans.recordTransaction(), "Transaction should be recorded");

        SavingAccount withdraw = new SavingAccount("SAV_E2E", "End to End User", "e2e_user", "500.00");
        withdraw.getBalance();
        assertTrue(withdraw.Withdraw("e2e_user"), "Withdrawal should succeed");

        Transaction withdrawTrans = new Transaction("", "SAV_E2E", "e2e_user", "500.00", "Withdraw");
        assertNotNull(withdrawTrans.recordTransaction(), "Transaction should be recorded");

        CheckingAccount checkQuery = new CheckingAccount("CHK_E2E");
        assertEquals(6000.00f, checkQuery.getBalance(), 0.01f, "Checking balance should be 6000");

        SavingAccount saveQuery = new SavingAccount("SAV_E2E");
        assertEquals(9500.00f, saveQuery.getBalance(), 0.01f, "Saving balance should be 9500");
    }

    @Test
    @Order(10)
    @DisplayName("Integration: Connection pool stress test")
    void testConnectionPoolStress() throws InterruptedException {
        Thread[] threads = new Thread[20];
        
        for (int i = 0; i < 20; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                DBConnection dbConn = new DBConnection();
                Connection conn = dbConn.openConn();
                assertNotNull(conn, "Connection " + index + " should not be null");
                
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                dbConn.closeConn(conn);
            });
        }

        for (Thread thread : threads) {
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        assertTrue(DBConnection.isPoolActive(), "Pool should still be active after stress test");
    }
}
