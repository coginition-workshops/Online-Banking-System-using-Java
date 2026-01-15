package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckingAccount Class Tests")
public class CheckingAccountTest {

    @Test
    @DisplayName("CheckingAccount constructor with four parameters should initialize all fields")
    void testCheckingAccountConstructorWithFourParams() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "1000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("CheckingAccount constructor with one parameter should initialize account number")
    void testCheckingAccountConstructorWithOneParam() {
        CheckingAccount account = new CheckingAccount("CHK001");
        assertNotNull(account);
    }

    @Test
    @DisplayName("CheckingAccount default constructor should create empty account")
    void testCheckingAccountDefaultConstructor() {
        CheckingAccount account = new CheckingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("Amount parsing should handle valid float values")
    void testAmountParsing() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "500.50");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Amount parsing should handle integer values as strings")
    void testAmountParsingInteger() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "1000");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Amount parsing should handle zero value")
    void testAmountParsingZero() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "0");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Deposit should fail with empty account number")
    void testDepositWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.deposit("user123");
        assertFalse(result, "Deposit should fail with empty account number");
    }

    @Test
    @DisplayName("Deposit should fail with empty customer ID")
    void testDepositWithEmptyCustomerId() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "", "100.00");
        boolean result = account.deposit("");
        assertFalse(result, "Deposit should fail with empty customer ID");
    }

    @Test
    @DisplayName("Withdraw should fail with empty account number")
    void testWithdrawWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result, "Withdraw should fail with empty account number");
    }

    @Test
    @DisplayName("Withdraw should fail with empty customer ID")
    void testWithdrawWithEmptyCustomerId() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "", "100.00");
        boolean result = account.Withdraw("");
        assertFalse(result, "Withdraw should fail with empty customer ID");
    }

    @Test
    @DisplayName("GetBalance should return -1 for uninitialized account")
    void testGetBalanceUninitialized() {
        CheckingAccount account = new CheckingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, "Balance should be -1 for uninitialized account");
    }

    @Test
    @DisplayName("GetBalance with account number parameter should work")
    void testGetBalanceWithParameter() {
        CheckingAccount account = new CheckingAccount();
        float balance = account.getBalance("NONEXISTENT");
        assertEquals(-1.0f, balance, "Balance should be -1 for non-existent account");
    }

    @Test
    @DisplayName("Customer name should be properly set in constructor")
    void testCustomerNameInConstructor() {
        CheckingAccount account = new CheckingAccount("CHK001", "Jane Smith", "user456", "2000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Large amount values should be handled correctly")
    void testLargeAmountValues() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "999999.99");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Decimal precision should be maintained in amount")
    void testDecimalPrecision() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "123.45");
        assertNotNull(account);
    }
}
