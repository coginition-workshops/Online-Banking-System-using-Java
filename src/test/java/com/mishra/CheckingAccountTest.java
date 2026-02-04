package com.mishra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckingAccount Entity Tests")
class CheckingAccountTest {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb_checking;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
        config.setDriverClassName("org.h2.Driver");
        config.setMaximumPoolSize(5);
        testDataSource = new HikariDataSource(config);

        DBConnection.initializeDataSourceForTesting(testDataSource);

        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS CheckingAccount (" +
                    "CheckingAccountNumber VARCHAR(255) PRIMARY KEY, " +
                    "CustomerName VARCHAR(255), " +
                    "Balance FLOAT, " +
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
            stmt.execute("DELETE FROM CheckingAccount");
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM CheckingAccount");
        }
    }

    @Test
    @DisplayName("Should successfully open a new checking account")
    void testOpenAcctSuccess() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "CUST001", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening new checking account should succeed");
    }

    @Test
    @DisplayName("Should fail to open account with duplicate account number")
    void testOpenAcctDuplicate() {
        CheckingAccount account1 = new CheckingAccount("CHK002", "John Doe", "CUST001", "1000.00");
        assertTrue(account1.openAcct(), "First account creation should succeed");

        CheckingAccount account2 = new CheckingAccount("CHK002", "Jane Doe", "CUST002", "2000.00");
        assertFalse(account2.openAcct(), "Duplicate account creation should fail");
    }

    @Test
    @DisplayName("Should get correct account number by customer ID")
    void testGetAccno() {
        CheckingAccount account = new CheckingAccount("CHK003", "John Doe", "CUST003", "1000.00");
        account.openAcct();

        CheckingAccount queryAccount = new CheckingAccount();
        String accNo = queryAccount.getAccno("CUST003");
        assertEquals("CHK003", accNo, "Should return correct account number");
    }

    @Test
    @DisplayName("Should get correct balance for account")
    void testGetBalance() {
        CheckingAccount account = new CheckingAccount("CHK004", "John Doe", "CUST004", "1500.50");
        account.openAcct();

        CheckingAccount queryAccount = new CheckingAccount("CHK004");
        float balance = queryAccount.getBalance();
        assertEquals(1500.50f, balance, 0.01f, "Should return correct balance");
    }

    @Test
    @DisplayName("Should get correct balance by account number parameter")
    void testGetBalanceWithParameter() {
        CheckingAccount account = new CheckingAccount("CHK005", "John Doe", "CUST005", "2500.75");
        account.openAcct();

        CheckingAccount queryAccount = new CheckingAccount();
        float balance = queryAccount.getBalance("CHK005");
        assertEquals(2500.75f, balance, 0.01f, "Should return correct balance");
    }

    @Test
    @DisplayName("Should successfully deposit to checking account")
    void testDepositSuccess() {
        CheckingAccount account = new CheckingAccount("CHK006", "John Doe", "CUST006", "1000.00");
        account.openAcct();

        CheckingAccount depositAccount = new CheckingAccount("CHK006", "John Doe", "CUST006", "500.00");
        boolean result = depositAccount.deposit("CUST006");
        assertTrue(result, "Deposit should succeed");

        CheckingAccount queryAccount = new CheckingAccount("CHK006");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be updated after deposit");
    }

    @Test
    @DisplayName("Should successfully withdraw from checking account")
    void testWithdrawSuccess() {
        CheckingAccount account = new CheckingAccount("CHK007", "John Doe", "CUST007", "1000.00");
        account.openAcct();

        CheckingAccount withdrawAccount = new CheckingAccount("CHK007", "John Doe", "CUST007", "300.00");
        boolean result = withdrawAccount.Withdraw("CUST007");
        assertTrue(result, "Withdraw should succeed");

        CheckingAccount queryAccount = new CheckingAccount("CHK007");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should be updated after withdrawal");
    }

    @Test
    @DisplayName("Should fail withdraw when insufficient funds")
    void testWithdrawInsufficientFunds() {
        CheckingAccount account = new CheckingAccount("CHK008", "John Doe", "CUST008", "100.00");
        account.openAcct();

        CheckingAccount withdrawAccount = new CheckingAccount("CHK008", "John Doe", "CUST008", "500.00");
        boolean result = withdrawAccount.Withdraw("CUST008");
        assertFalse(result, "Withdraw should fail with insufficient funds");

        CheckingAccount queryAccount = new CheckingAccount("CHK008");
        float balance = queryAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain unchanged");
    }

    @Test
    @DisplayName("Should handle SQL injection in account number")
    void testSqlInjectionInAccountNumber() {
        CheckingAccount account = new CheckingAccount("'; DROP TABLE CheckingAccount; --", "Hacker", "HACK001", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Account creation should succeed with special characters");

        CheckingAccount queryAccount = new CheckingAccount("'; DROP TABLE CheckingAccount; --");
        float balance = queryAccount.getBalance();
        assertEquals(1000.00f, balance, 0.01f, "Should retrieve balance correctly");
    }

    @Test
    @DisplayName("Should handle SQL injection in customer ID")
    void testSqlInjectionInCustomerId() {
        CheckingAccount account = new CheckingAccount("CHK009", "Normal User", "' OR '1'='1", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Account creation should succeed with special characters in customer ID");
    }

    @Test
    @DisplayName("Should return correct getters")
    void testGetters() {
        CheckingAccount account = new CheckingAccount("CHK010", "Test User", "CUST010", "999.99");
        assertEquals("CHK010", account.getCheckingAccountNumber());
        assertEquals("Test User", account.getCustomerName());
        assertEquals("CUST010", account.getCustomerID());
        assertEquals(999.99f, account.getAmount(), 0.01f);
    }

    @Test
    @DisplayName("Should handle multiple deposits")
    void testMultipleDeposits() {
        CheckingAccount account = new CheckingAccount("CHK011", "John Doe", "CUST011", "1000.00");
        account.openAcct();

        CheckingAccount deposit1 = new CheckingAccount("CHK011", "John Doe", "CUST011", "100.00");
        deposit1.deposit("CUST011");

        CheckingAccount deposit2 = new CheckingAccount("CHK011", "John Doe", "CUST011", "200.00");
        deposit2.deposit("CUST011");

        CheckingAccount queryAccount = new CheckingAccount("CHK011");
        float balance = queryAccount.getBalance();
        assertEquals(1300.00f, balance, 0.01f, "Balance should reflect all deposits");
    }

    @Test
    @DisplayName("Should handle multiple withdrawals")
    void testMultipleWithdrawals() {
        CheckingAccount account = new CheckingAccount("CHK012", "John Doe", "CUST012", "1000.00");
        account.openAcct();

        CheckingAccount withdraw1 = new CheckingAccount("CHK012", "John Doe", "CUST012", "100.00");
        withdraw1.Withdraw("CUST012");

        CheckingAccount withdraw2 = new CheckingAccount("CHK012", "John Doe", "CUST012", "200.00");
        withdraw2.Withdraw("CUST012");

        CheckingAccount queryAccount = new CheckingAccount("CHK012");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should reflect all withdrawals");
    }

    @Test
    @DisplayName("Should handle deposit and withdrawal sequence")
    void testDepositAndWithdrawSequence() {
        CheckingAccount account = new CheckingAccount("CHK013", "John Doe", "CUST013", "500.00");
        account.openAcct();

        CheckingAccount deposit = new CheckingAccount("CHK013", "John Doe", "CUST013", "300.00");
        deposit.deposit("CUST013");

        CheckingAccount withdraw = new CheckingAccount("CHK013", "John Doe", "CUST013", "200.00");
        withdraw.Withdraw("CUST013");

        CheckingAccount queryAccount = new CheckingAccount("CHK013");
        float balance = queryAccount.getBalance();
        assertEquals(600.00f, balance, 0.01f, "Balance should reflect deposit and withdrawal");
    }
}
