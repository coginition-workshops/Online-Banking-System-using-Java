package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

@DisplayName("SavingAccount Class Tests")
class SavingAccountTest {

    @Test
    @DisplayName("Constructor with 4 parameters should set all fields correctly")
    void testConstructorWithFourParameters() throws Exception {
        String accountNumber = "SAV001";
        String customerName = "John Doe";
        String customerId = "CUST001";
        String amount = "1000.50";

        SavingAccount account = new SavingAccount(accountNumber, customerName, customerId, amount);

        assertEquals(accountNumber, getPrivateField(account, "SavingAccountNumber"));
        assertEquals(customerName, getPrivateField(account, "CustomerName"));
        assertEquals(customerId, getPrivateField(account, "CustomerID"));
        assertEquals(1000.50f, (Float) getPrivateField(account, "Amount"), 0.01);
    }

    @Test
    @DisplayName("Constructor with 1 parameter should set account number")
    void testConstructorWithOneParameter() throws Exception {
        String accountNumber = "SAV001";

        SavingAccount account = new SavingAccount(accountNumber);

        assertEquals(accountNumber, getPrivateField(account, "SavingAccountNumber"));
    }

    @Test
    @DisplayName("Default constructor should create empty account")
    void testDefaultConstructor() {
        assertDoesNotThrow(() -> new SavingAccount());
    }

    @Test
    @DisplayName("Amount should be parsed correctly from string")
    void testAmountParsing() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "CUST001", "500.75");
        assertEquals(500.75f, (Float) getPrivateField(account, "Amount"), 0.01);
    }

    @ParameterizedTest
    @DisplayName("Amount parsing should work for various values")
    @CsvSource({
        "100.00, 100.0",
        "0.01, 0.01",
        "999999.99, 999999.99",
        "0, 0.0"
    })
    void testAmountParsingVariousValues(String input, float expected) throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "CUST001", input);
        assertEquals(expected, (Float) getPrivateField(account, "Amount"), 0.01);
    }

    @Test
    @DisplayName("Initial balance should be -1 (uninitialized)")
    void testInitialBalance() throws Exception {
        SavingAccount account = new SavingAccount("SAV001");
        assertEquals(-1f, (Float) getPrivateField(account, "Balance"), 0.01);
    }

    @Test
    @DisplayName("Multiple SavingAccount instances should be independent")
    void testMultipleInstances() throws Exception {
        SavingAccount account1 = new SavingAccount("SAV001", "John", "CUST001", "100");
        SavingAccount account2 = new SavingAccount("SAV002", "Jane", "CUST002", "200");

        assertNotEquals(getPrivateField(account1, "SavingAccountNumber"), 
                       getPrivateField(account2, "SavingAccountNumber"));
        assertNotEquals(getPrivateField(account1, "CustomerName"), 
                       getPrivateField(account2, "CustomerName"));
    }

    @Test
    @DisplayName("getBalance should return -1 when account not found")
    void testGetBalanceReturnsNegativeOneWhenNotFound() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1f, balance, 0.01);
    }

    @Test
    @DisplayName("getBalance with parameter should return -1 when account not found")
    void testGetBalanceWithParameterReturnsNegativeOneWhenNotFound() {
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("NONEXISTENT");
        assertEquals(-1f, balance, 0.01);
    }

    @Test
    @DisplayName("deposit should return false when account number is empty")
    void testDepositWithEmptyAccountNumber() throws Exception {
        SavingAccount account = new SavingAccount("", "John", "CUST001", "100");
        assertFalse(account.deposit("CUST001"));
    }

    @Test
    @DisplayName("deposit should return false when customer ID is empty")
    void testDepositWithEmptyCustomerId() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "", "100");
        assertFalse(account.deposit("CUST001"));
    }

    @Test
    @DisplayName("Withdraw should return false when account number is empty")
    void testWithdrawWithEmptyAccountNumber() throws Exception {
        SavingAccount account = new SavingAccount("", "John", "CUST001", "100");
        assertFalse(account.Withdraw("CUST001"));
    }

    @Test
    @DisplayName("Withdraw should return false when customer ID is empty")
    void testWithdrawWithEmptyCustomerId() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "", "100");
        assertFalse(account.Withdraw("CUST001"));
    }

    @Test
    @DisplayName("SavingAccount should handle special characters in names")
    void testSpecialCharactersInName() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John O'Brien", "CUST001", "100");
        assertEquals("John O'Brien", getPrivateField(account, "CustomerName"));
    }

    @Test
    @DisplayName("SavingAccount should handle large amounts")
    void testLargeAmount() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "CUST001", "9999999.99");
        assertEquals(9999999.99f, (Float) getPrivateField(account, "Amount"), 0.01);
    }

    @Test
    @DisplayName("SavingAccount should handle zero amount")
    void testZeroAmount() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "CUST001", "0");
        assertEquals(0f, (Float) getPrivateField(account, "Amount"), 0.01);
    }

    @Test
    @DisplayName("Withdraw should check balance condition")
    void testWithdrawBalanceCondition() throws Exception {
        SavingAccount account = new SavingAccount("SAV001", "John", "CUST001", "100");
        setPrivateField(account, "Balance", 0f);
        assertFalse(account.Withdraw("CUST001"));
    }

    private Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    private void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }
}
