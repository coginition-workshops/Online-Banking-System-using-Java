package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SavingAccountTest {
    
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
    @Order(1)
    @DisplayName("Test successful saving account opening")
    void testOpenAccountSuccess() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.00");
        boolean result = account.openAcct();
        assertTrue(result, "Opening saving account should succeed");
    }
    
    @Test
    @Order(2)
    @DisplayName("Test opening duplicate saving account fails")
    void testOpenDuplicateAccountFails() {
        SavingAccount account1 = new SavingAccount("SAV002", "John Doe", "user1", "1000.00");
        assertTrue(account1.openAcct(), "First account opening should succeed");
        
        SavingAccount account2 = new SavingAccount("SAV002", "Jane Doe", "user2", "2000.00");
        boolean result = account2.openAcct();
        assertFalse(result, "Opening duplicate account should fail");
    }
    
    @Test
    @Order(3)
    @DisplayName("Test get account number by customer ID")
    void testGetAccountNumber() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV003', 'Test User', 500.00, 'testcustomer')");
        }
        
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("testcustomer");
        assertEquals("SAV003", accNo, "Should return correct account number");
    }
    
    @Test
    @Order(4)
    @DisplayName("Test get balance by account number")
    void testGetBalance() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV004', 'Test User', 750.50, 'testcustomer')");
        }
        
        SavingAccount account = new SavingAccount("SAV004");
        float balance = account.getBalance();
        assertEquals(750.50f, balance, 0.01f, "Should return correct balance");
    }
    
    @Test
    @Order(5)
    @DisplayName("Test get balance with account number parameter")
    void testGetBalanceWithParameter() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV005', 'Test User', 1250.75, 'testcustomer')");
        }
        
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("SAV005");
        assertEquals(1250.75f, balance, 0.01f, "Should return correct balance");
    }
    
    @Test
    @Order(6)
    @DisplayName("Test successful deposit")
    void testDepositSuccess() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV006', 'Test User', 500.00, 'deposituser')");
        }
        
        SavingAccount account = new SavingAccount("SAV006", "Test User", "deposituser", "200.00");
        boolean result = account.deposit("deposituser");
        assertTrue(result, "Deposit should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV006");
        float newBalance = verifyAccount.getBalance();
        assertEquals(700.00f, newBalance, 0.01f, "Balance should be updated after deposit");
    }
    
    @Test
    @Order(7)
    @DisplayName("Test deposit with empty account number fails")
    void testDepositWithEmptyAccountFails() {
        SavingAccount account = new SavingAccount("", "Test User", "deposituser", "200.00");
        boolean result = account.deposit("deposituser");
        assertFalse(result, "Deposit should fail with empty account number");
    }
    
    @Test
    @Order(8)
    @DisplayName("Test successful withdrawal")
    void testWithdrawSuccess() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV007', 'Test User', 1000.00, 'withdrawuser')");
        }
        
        SavingAccount account = new SavingAccount("SAV007", "Test User", "withdrawuser", "300.00");
        boolean result = account.Withdraw("withdrawuser");
        assertTrue(result, "Withdrawal should succeed");
        
        SavingAccount verifyAccount = new SavingAccount("SAV007");
        float newBalance = verifyAccount.getBalance();
        assertEquals(700.00f, newBalance, 0.01f, "Balance should be updated after withdrawal");
    }
    
    @Test
    @Order(9)
    @DisplayName("Test withdrawal with insufficient funds")
    void testWithdrawInsufficientFunds() throws Exception {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) " +
                        "VALUES ('SAV008', 'Test User', 100.00, 'insufficientuser')");
        }
        
        SavingAccount account = new SavingAccount("SAV008", "Test User", "insufficientuser", "500.00");
        boolean result = account.Withdraw("insufficientuser");
        assertTrue(result, "Withdraw method returns true even with insufficient funds (balance check happens inside)");
        
        SavingAccount verifyAccount = new SavingAccount("SAV008");
        float balance = verifyAccount.getBalance();
        assertEquals(100.00f, balance, 0.01f, "Balance should remain unchanged when withdrawal exceeds balance");
    }
    
    @Test
    @Order(10)
    @DisplayName("Test withdrawal with empty account number fails")
    void testWithdrawWithEmptyAccountFails() {
        SavingAccount account = new SavingAccount("", "Test User", "withdrawuser", "200.00");
        boolean result = account.Withdraw("withdrawuser");
        assertFalse(result, "Withdrawal should fail with empty account number");
    }
    
    @Test
    @Order(11)
    @DisplayName("Test constructor with four parameters")
    void testFourParameterConstructor() {
        SavingAccount account = new SavingAccount("SAV100", "Customer", "custid", "500.00");
        assertNotNull(account, "Account should be created with four parameters");
    }
    
    @Test
    @Order(12)
    @DisplayName("Test constructor with one parameter")
    void testOneParameterConstructor() {
        SavingAccount account = new SavingAccount("SAV101");
        assertNotNull(account, "Account should be created with one parameter");
    }
    
    @Test
    @Order(13)
    @DisplayName("Test constructor with no parameters")
    void testNoParameterConstructor() {
        SavingAccount account = new SavingAccount();
        assertNotNull(account, "Account should be created with no parameters");
    }
    
    @Test
    @Order(14)
    @DisplayName("Test get balance returns -1 for non-existent account")
    void testGetBalanceNonExistentAccount() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, 0.01f, "Should return -1 for non-existent account");
    }
    
    @Test
    @Order(15)
    @DisplayName("Test get account number returns null for non-existent customer")
    void testGetAccountNumberNonExistentCustomer() {
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("nonexistentcustomer");
        assertNull(accNo, "Should return null for non-existent customer");
    }
}
