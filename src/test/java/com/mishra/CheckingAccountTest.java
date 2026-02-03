package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class CheckingAccountTest extends BaseTest {

    @Test
    @DisplayName("Test CheckingAccount constructor with 4 parameters")
    public void testCheckingAccountConstructorFourParams() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "1000.0");
        assertEquals("CHK001", account.getCheckingAccountNumber());
        assertEquals("John Doe", account.getCustomerName());
        assertEquals("user1", account.getCustomerID());
        assertEquals(1000.0f, account.getAmount(), 0.01);
    }

    @Test
    @DisplayName("Test CheckingAccount constructor with 1 parameter")
    public void testCheckingAccountConstructorOneParam() {
        CheckingAccount account = new CheckingAccount("CHK001");
        assertEquals("CHK001", account.getCheckingAccountNumber());
    }

    @Test
    @DisplayName("Test CheckingAccount default constructor")
    public void testCheckingAccountDefaultConstructor() {
        CheckingAccount account = new CheckingAccount();
        assertNull(account.getCheckingAccountNumber());
    }

    @Test
    @DisplayName("Test successful account opening")
    public void testOpenAcctSuccess() throws Exception {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "1000.0");
        boolean result = account.openAcct();
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals("CHK001", rs.getString("CheckingAccountNumber"));
        assertEquals("John Doe", rs.getString("CustomerName"));
        assertEquals(1000.0f, rs.getFloat("Balance"), 0.01);
        assertEquals("user1", rs.getString("CustomerID"));
        stmt.close();
    }

    @Test
    @DisplayName("Test account opening fails with existing account number")
    public void testOpenAcctFailsExisting() throws Exception {
        insertTestCheckingAccount("CHK001", "Existing User", 500.0f, "existinguser");
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "1000.0");
        boolean result = account.openAcct();
        assertFalse(result);
    }

    @Test
    @DisplayName("Test get account number by customer ID")
    public void testGetAccno() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 1000.0f, "user1");
        
        CheckingAccount account = new CheckingAccount();
        String accNo = account.getAccno("user1");
        assertEquals("CHK001", accNo);
    }

    @Test
    @DisplayName("Test get balance")
    public void testGetBalance() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 1500.0f, "user1");
        
        CheckingAccount account = new CheckingAccount("CHK001");
        float balance = account.getBalance();
        assertEquals(1500.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test get balance with account number parameter")
    public void testGetBalanceWithParam() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 2000.0f, "user1");
        
        CheckingAccount account = new CheckingAccount();
        float balance = account.getBalance("CHK001");
        assertEquals(2000.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test successful deposit")
    public void testDepositSuccess() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 1000.0f, "user1");
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "500.0");
        boolean result = account.deposit("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals(1500.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test deposit fails with empty account number")
    public void testDepositFailsEmptyAccountNumber() throws Exception {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user1", "500.0");
        boolean result = account.deposit("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test deposit fails with empty customer ID")
    public void testDepositFailsEmptyCustomerID() throws Exception {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "", "500.0");
        boolean result = account.deposit("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test successful withdrawal")
    public void testWithdrawSuccess() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 1000.0f, "user1");
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "300.0");
        boolean result = account.Withdraw("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals(700.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test withdrawal fails with insufficient balance")
    public void testWithdrawFailsInsufficientBalance() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 100.0f, "user1");
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "500.0");
        boolean result = account.Withdraw("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals(100.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test withdrawal fails with empty account number")
    public void testWithdrawFailsEmptyAccountNumber() throws Exception {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user1", "300.0");
        boolean result = account.Withdraw("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test withdrawal fails with empty customer ID")
    public void testWithdrawFailsEmptyCustomerID() throws Exception {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "", "300.0");
        boolean result = account.Withdraw("user1");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test get balance with non-existent account")
    public void testGetBalanceNonExistentAccount() {
        CheckingAccount account = new CheckingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test get account number for non-existent customer")
    public void testGetAccnoNonExistentCustomer() {
        CheckingAccount account = new CheckingAccount();
        String accNo = account.getAccno("nonexistent");
        assertNull(accNo);
    }

    @Test
    @DisplayName("Test deposit with zero amount")
    public void testDepositZeroAmount() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 1000.0f, "user1");
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "0.0");
        boolean result = account.deposit("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals(1000.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test withdrawal with exact balance")
    public void testWithdrawExactBalance() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 500.0f, "user1");
        
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user1", "500.0");
        boolean result = account.Withdraw("user1");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals(0.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test multiple deposits")
    public void testMultipleDeposits() throws Exception {
        insertTestCheckingAccount("CHK001", "John Doe", 1000.0f, "user1");
        
        CheckingAccount account1 = new CheckingAccount("CHK001", "John Doe", "user1", "200.0");
        assertTrue(account1.deposit("user1"));
        
        CheckingAccount account2 = new CheckingAccount("CHK001", "John Doe", "user1", "300.0");
        assertTrue(account2.deposit("user1"));
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        assertTrue(rs.next());
        assertEquals(1500.0f, rs.getFloat("Balance"), 0.01);
        stmt.close();
    }

    @Test
    @DisplayName("Test get balance with parameter for non-existent account")
    public void testGetBalanceWithParamNonExistent() {
        CheckingAccount account = new CheckingAccount();
        float balance = account.getBalance("NONEXISTENT");
        assertEquals(-1.0f, balance, 0.01);
    }

    @Test
    @DisplayName("Test open account with empty account number")
    public void testOpenAcctEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user1", "100");
        boolean result = account.openAcct();
        assertTrue(result);
    }

    @Test
    @DisplayName("Test deposit to non-existent account")
    public void testDepositNonExistentAccount() {
        CheckingAccount account = new CheckingAccount("NONEXISTENT", "John Doe", "user1", "500.0");
        boolean result = account.deposit("user1");
        assertTrue(result);
    }
}
