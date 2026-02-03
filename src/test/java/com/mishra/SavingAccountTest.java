package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class SavingAccountTest extends BaseTest {

    @Test
    @DisplayName("Test SavingAccount constructor with 4 parameters")
    public void testSavingAccountConstructorFourParams() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.0");
        assertEquals("SAV001", account.getSavingAccountNumber());
        assertEquals("John Doe", account.getCustomerName());
        assertEquals("user1", account.getCustomerID());
        assertEquals(1000.0f, account.getAmount(), 0.01);
    }

    @Test
    @DisplayName("Test SavingAccount constructor with 1 parameter")
    public void testSavingAccountConstructorOneParam() {
        SavingAccount account = new SavingAccount("SAV001");
        assertEquals("SAV001", account.getSavingAccountNumber());
    }

    @Test
    @DisplayName("Test SavingAccount default constructor")
    public void testSavingAccountDefaultConstructor() {
        SavingAccount account = new SavingAccount();
        assertNull(account.getSavingAccountNumber());
    }

    @Test
    @DisplayName("Test successful account opening")
    public void testOpenAcctSuccess() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.0");
        boolean result = account.openAcct();
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals("SAV001", rs.getString("SavingAccountNumber"));
        assertEquals("John Doe", rs.getString("CustomerName"));
        assertEquals("user1", rs.getString("CustomerID"));
        stmt.close();
    }

    @Test
    @DisplayName("Test account opening fails with existing account number")
    public void testOpenAcctFailsExisting() throws Exception {
        insertTestSavingAccount("SAV001", "Existing User", 500.0f, "existinguser");
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.0");
        boolean result = account.openAcct();
        assertFalse(result);
    }

    @Test
    @DisplayName("Test get account number by customer ID")
    public void testGetAccno() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 1000.0f, "user1");
        
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("user1");
        assertEquals("SAV001", accNo);
    }

    @Test
    @DisplayName("Test get balance")
    public void testGetBalance() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 1500.0f, "user1");
        
        SavingAccount account = new SavingAccount("SAV001");
        float balance = account.getBalance();
        assertEquals(1500.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test get balance with account number parameter")
    public void testGetBalanceWithParam() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 2000.0f, "user1");
        
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("SAV001");
        assertEquals(2000.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test successful deposit")
    public void testDepositSuccess() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 1000.0f, "user1");
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "500.0");
        boolean result = account.deposit("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals(1500.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test deposit fails with empty account number")
    public void testDepositFailsEmptyAccountNumber() throws Exception {
        SavingAccount account = new SavingAccount("", "John Doe", "user1", "500.0");
        boolean result = account.deposit("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test deposit fails with empty customer ID")
    public void testDepositFailsEmptyCustomerID() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "", "500.0");
        boolean result = account.deposit("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test successful withdrawal")
    public void testWithdrawSuccess() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 1000.0f, "user1");
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "300.0");
        account.getBalance();
        boolean result = account.Withdraw("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals(700.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test withdrawal with no account in database")
    public void testWithdrawNoAccount() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "300.0");
        boolean result = account.Withdraw("user1");
        assertTrue(result);
    }

    @Test
    @DisplayName("Test withdrawal fails with empty account number")
    public void testWithdrawFailsEmptyAccountNumber() throws Exception {
        SavingAccount account = new SavingAccount("", "John Doe", "user1", "300.0");
        boolean result = account.Withdraw("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test withdrawal fails with empty customer ID")
    public void testWithdrawFailsEmptyCustomerID() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "", "300.0");
        boolean result = account.Withdraw("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test withdrawal fails with insufficient balance")
    public void testWithdrawFailsInsufficientBalance() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 100.0f, "user1");
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "500.0");
        account.getBalance();
        boolean result = account.Withdraw("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals(100.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test get balance with non-existent account")
    public void testGetBalanceNonExistentAccount() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test get account number for non-existent customer")
    public void testGetAccnoNonExistentCustomer() {
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("nonexistent");
        assertNull(accNo);
    }

    @Test
    @DisplayName("Test deposit with zero amount")
    public void testDepositZeroAmount() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 1000.0f, "user1");
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "0.0");
        boolean result = account.deposit("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals(1000.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test withdrawal with exact balance")
    public void testWithdrawExactBalance() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 500.0f, "user1");
        
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "500.0");
        account.getBalance();
        boolean result = account.Withdraw("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals(0.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test multiple deposits")
    public void testMultipleDeposits() throws Exception {
        insertTestSavingAccount("SAV001", "John Doe", 1000.0f, "user1");
        
        SavingAccount account1 = new SavingAccount("SAV001", "John Doe", "user1", "200.0");
        assertTrue(account1.deposit("user1"));
        
        SavingAccount account2 = new SavingAccount("SAV001", "John Doe", "user1", "300.0");
        assertTrue(account2.deposit("user1"));
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = 'SAV001'");
        assertTrue(rs.next());
        assertEquals(1500.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test get balance with parameter for non-existent account")
    public void testGetBalanceWithParamNonExistent() {
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("NONEXISTENT");
        assertEquals(-1.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test open account with empty account number")
    public void testOpenAcctEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user1", "100");
        boolean result = account.openAcct();
        assertTrue(result);
    }

    @Test
    @DisplayName("Test deposit to non-existent account")
    public void testDepositNonExistentAccount() {
        SavingAccount account = new SavingAccount("NONEXISTENT", "John Doe", "user1", "500.0");
        boolean result = account.deposit("user1");
        assertTrue(result);
    }
}
