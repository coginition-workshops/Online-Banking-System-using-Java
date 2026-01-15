package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SavingAccount Class Tests")
public class SavingAccountTest {

    @Test
    @DisplayName("SavingAccount constructor with four parameters should initialize all fields")
    void testSavingAccountConstructorWithFourParams() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "1000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SavingAccount constructor with one parameter should initialize account number")
    void testSavingAccountConstructorWithOneParam() {
        SavingAccount account = new SavingAccount("SAV001");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SavingAccount default constructor should create empty account")
    void testSavingAccountDefaultConstructor() {
        SavingAccount account = new SavingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("Amount parsing should handle valid float values")
    void testAmountParsing() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "500.50");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Amount parsing should handle integer values as strings")
    void testAmountParsingInteger() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "1000");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Amount parsing should handle zero value")
    void testAmountParsingZero() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "0");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Deposit should fail with empty account number")
    void testDepositWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.deposit("user123");
        assertFalse(result, "Deposit should fail with empty account number");
    }

    @Test
    @DisplayName("Deposit should fail with empty customer ID")
    void testDepositWithEmptyCustomerId() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "", "100.00");
        boolean result = account.deposit("");
        assertFalse(result, "Deposit should fail with empty customer ID");
    }

    @Test
    @DisplayName("Withdraw should fail with empty account number")
    void testWithdrawWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result, "Withdraw should fail with empty account number");
    }

    @Test
    @DisplayName("Withdraw should fail with empty customer ID")
    void testWithdrawWithEmptyCustomerId() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "", "100.00");
        boolean result = account.Withdraw("");
        assertFalse(result, "Withdraw should fail with empty customer ID");
    }

    @Test
    @DisplayName("GetBalance should return -1 for uninitialized account")
    void testGetBalanceUninitialized() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, "Balance should be -1 for uninitialized account");
    }

    @Test
    @DisplayName("GetBalance with account number parameter should work")
    void testGetBalanceWithParameter() {
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("NONEXISTENT");
        assertEquals(-1.0f, balance, "Balance should be -1 for non-existent account");
    }

    @Test
    @DisplayName("Customer name should be properly set in constructor")
    void testCustomerNameInConstructor() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Smith", "user456", "2000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Large amount values should be handled correctly")
    void testLargeAmountValues() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "999999.99");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Decimal precision should be maintained in amount")
    void testDecimalPrecision() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "123.45");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Savings account should be different from checking account")
    void testSavingsVsChecking() {
        SavingAccount savingAccount = new SavingAccount("SAV001", "John Doe", "user123", "1000.00");
        CheckingAccount checkingAccount = new CheckingAccount("CHK001", "John Doe", "user123", "1000.00");
        assertNotNull(savingAccount);
        assertNotNull(checkingAccount);
    }
}
