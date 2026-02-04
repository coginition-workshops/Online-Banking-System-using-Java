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

@DisplayName("SavingAccount Entity Tests")
class SavingAccountTest {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb_saving;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
        config.setDriverClassName("org.h2.Driver");
        config.setMaximumPoolSize(5);
        testDataSource = new HikariDataSource(config);

        DBConnection.initializeDataSourceForTesting(testDataSource);

        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS SavingAccount (" +
                    "SavingAccountNumber VARCHAR(255) PRIMARY KEY, " +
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
            stmt.execute("DELETE FROM SavingAccount");
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM SavingAccount");
        }
    }

    @Test
    @DisplayName("Should successfully open a new saving account")
    void testOpenAcctSuccess() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "CUST001", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening new saving account should succeed");
    }

    @Test
    @DisplayName("Should fail to open account with duplicate account number")
    void testOpenAcctDuplicate() {
        SavingAccount account1 = new SavingAccount("SAV002", "John Doe", "CUST001", "1000.00");
        assertTrue(account1.openAcct(), "First account creation should succeed");

        SavingAccount account2 = new SavingAccount("SAV002", "Jane Doe", "CUST002", "2000.00");
        assertFalse(account2.openAcct(), "Duplicate account creation should fail");
    }

    @Test
    @DisplayName("Should get correct account number by customer ID")
    void testGetAccno() {
        SavingAccount account = new SavingAccount("SAV003", "John Doe", "CUST003", "1000.00");
        account.openAcct();

        SavingAccount queryAccount = new SavingAccount();
        String accNo = queryAccount.getAccno("CUST003");
        assertEquals("SAV003", accNo, "Should return correct account number");
    }

    @Test
    @DisplayName("Should get correct balance for account")
    void testGetBalance() {
        SavingAccount account = new SavingAccount("SAV004", "John Doe", "CUST004", "1500.50");
        account.openAcct();

        SavingAccount queryAccount = new SavingAccount("SAV004");
        float balance = queryAccount.getBalance();
        assertEquals(1500.50f, balance, 0.01f, "Should return correct balance");
    }

    @Test
    @DisplayName("Should get correct balance by account number parameter")
    void testGetBalanceWithParameter() {
        SavingAccount account = new SavingAccount("SAV005", "John Doe", "CUST005", "2500.75");
        account.openAcct();

        SavingAccount queryAccount = new SavingAccount();
        float balance = queryAccount.getBalance("SAV005");
        assertEquals(2500.75f, balance, 0.01f, "Should return correct balance");
    }

    @Test
    @DisplayName("Should successfully deposit to saving account")
    void testDepositSuccess() {
        SavingAccount account = new SavingAccount("SAV006", "John Doe", "CUST006", "1000.00");
        account.openAcct();

        SavingAccount depositAccount = new SavingAccount("SAV006", "John Doe", "CUST006", "500.00");
        boolean result = depositAccount.deposit("CUST006");
        assertTrue(result, "Deposit should succeed");

        SavingAccount queryAccount = new SavingAccount("SAV006");
        float balance = queryAccount.getBalance();
        assertEquals(1500.00f, balance, 0.01f, "Balance should be updated after deposit");
    }

    @Test
    @DisplayName("Should successfully withdraw from saving account")
    void testWithdrawSuccess() {
        SavingAccount account = new SavingAccount("SAV007", "John Doe", "CUST007", "1000.00");
        account.openAcct();

        SavingAccount withdrawAccount = new SavingAccount("SAV007", "John Doe", "CUST007", "300.00");
        withdrawAccount.getBalance();
        boolean result = withdrawAccount.Withdraw("CUST007");
        assertTrue(result, "Withdraw should succeed");

        SavingAccount queryAccount = new SavingAccount("SAV007");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should be updated after withdrawal");
    }

    @Test
    @DisplayName("Should fail withdraw when insufficient funds")
    void testWithdrawInsufficientFunds() {
        SavingAccount account = new SavingAccount("SAV008", "John Doe", "CUST008", "100.00");
        account.openAcct();

        SavingAccount withdrawAccount = new SavingAccount("SAV008", "John Doe", "CUST008", "500.00");
        withdrawAccount.getBalance();
        boolean result = withdrawAccount.Withdraw("CUST008");
        assertFalse(result, "Withdraw should fail with insufficient funds");

        SavingAccount queryAccount = new SavingAccount("SAV008");
        float balance = queryAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain unchanged");
    }

    @Test
    @DisplayName("Should handle SQL injection in account number")
    void testSqlInjectionInAccountNumber() {
        SavingAccount account = new SavingAccount("'; DROP TABLE SavingAccount; --", "Hacker", "HACK001", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Account creation should succeed with special characters");

        SavingAccount queryAccount = new SavingAccount("'; DROP TABLE SavingAccount; --");
        float balance = queryAccount.getBalance();
        assertEquals(1000.00f, balance, 0.01f, "Should retrieve balance correctly");
    }

    @Test
    @DisplayName("Should handle SQL injection in customer ID")
    void testSqlInjectionInCustomerId() {
        SavingAccount account = new SavingAccount("SAV009", "Normal User", "' OR '1'='1", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Account creation should succeed with special characters in customer ID");
    }

    @Test
    @DisplayName("Should return correct getters")
    void testGetters() {
        SavingAccount account = new SavingAccount("SAV010", "Test User", "CUST010", "999.99");
        assertEquals("SAV010", account.getSavingAccountNumber());
        assertEquals("Test User", account.getCustomerName());
        assertEquals("CUST010", account.getCustomerID());
        assertEquals(999.99f, account.getAmount(), 0.01f);
    }

    @Test
    @DisplayName("Should handle multiple deposits")
    void testMultipleDeposits() {
        SavingAccount account = new SavingAccount("SAV011", "John Doe", "CUST011", "1000.00");
        account.openAcct();

        SavingAccount deposit1 = new SavingAccount("SAV011", "John Doe", "CUST011", "100.00");
        deposit1.deposit("CUST011");

        SavingAccount deposit2 = new SavingAccount("SAV011", "John Doe", "CUST011", "200.00");
        deposit2.deposit("CUST011");

        SavingAccount queryAccount = new SavingAccount("SAV011");
        float balance = queryAccount.getBalance();
        assertEquals(1300.00f, balance, 0.01f, "Balance should reflect all deposits");
    }

    @Test
    @DisplayName("Should handle multiple withdrawals")
    void testMultipleWithdrawals() {
        SavingAccount account = new SavingAccount("SAV012", "John Doe", "CUST012", "1000.00");
        account.openAcct();

        SavingAccount withdraw1 = new SavingAccount("SAV012", "John Doe", "CUST012", "100.00");
        withdraw1.getBalance();
        withdraw1.Withdraw("CUST012");

        SavingAccount withdraw2 = new SavingAccount("SAV012", "John Doe", "CUST012", "200.00");
        withdraw2.getBalance();
        withdraw2.Withdraw("CUST012");

        SavingAccount queryAccount = new SavingAccount("SAV012");
        float balance = queryAccount.getBalance();
        assertEquals(700.00f, balance, 0.01f, "Balance should reflect all withdrawals");
    }

    @Test
    @DisplayName("Should handle deposit and withdrawal sequence")
    void testDepositAndWithdrawSequence() {
        SavingAccount account = new SavingAccount("SAV013", "John Doe", "CUST013", "500.00");
        account.openAcct();

        SavingAccount deposit = new SavingAccount("SAV013", "John Doe", "CUST013", "300.00");
        deposit.deposit("CUST013");

        SavingAccount withdraw = new SavingAccount("SAV013", "John Doe", "CUST013", "200.00");
        withdraw.getBalance();
        withdraw.Withdraw("CUST013");

        SavingAccount queryAccount = new SavingAccount("SAV013");
        float balance = queryAccount.getBalance();
        assertEquals(600.00f, balance, 0.01f, "Balance should reflect deposit and withdrawal");
    }
}
