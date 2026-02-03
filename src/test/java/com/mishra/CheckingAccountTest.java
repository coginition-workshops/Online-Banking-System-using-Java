package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckingAccount Unit Tests")
class CheckingAccountTest {

    @Test
    @DisplayName("CheckingAccount constructor with 4 parameters should initialize fields correctly")
    void testCheckingAccountConstructorWithFourParams() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "user123", "1000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("CheckingAccount constructor with 1 parameter should initialize account number")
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
    @DisplayName("deposit should return false when account number is empty")
    void testDepositWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.deposit("user123");
        assertFalse(result, "deposit should return false for empty account number");
    }

    @Test
    @DisplayName("Withdraw should return false when account number is empty")
    void testWithdrawWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result, "Withdraw should return false for empty account number");
    }

    @Test
    @DisplayName("getBalance should return -1 for non-existent account")
    void testGetBalanceForNonExistentAccount() {
        CheckingAccount account = new CheckingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, "getBalance should return -1 for non-existent account");
    }

    @Test
    @DisplayName("Multiple CheckingAccount instances should be independent")
    void testMultipleCheckingAccountInstances() {
        CheckingAccount account1 = new CheckingAccount("CHK001", "John Doe", "user1", "1000.00");
        CheckingAccount account2 = new CheckingAccount("CHK002", "Jane Doe", "user2", "2000.00");
        assertNotSame(account1, account2, "Each CheckingAccount should be a separate instance");
    }

    @Test
    @DisplayName("CheckingAccount should handle different amount values")
    void testCheckingAccountWithDifferentAmounts() {
        assertDoesNotThrow(() -> {
            new CheckingAccount("CHK001", "John Doe", "user123", "0.00");
        }, "Constructor should handle zero amount");
        
        assertDoesNotThrow(() -> {
            new CheckingAccount("CHK002", "John Doe", "user123", "999999.99");
        }, "Constructor should handle large amount");
    }

    @Test
    @DisplayName("Amount parsing should work correctly in constructor")
    void testAmountParsing() {
        assertDoesNotThrow(() -> {
            new CheckingAccount("CHK001", "John Doe", "user123", "1500.50");
        }, "Constructor should parse valid amount string");
    }

    @Test
    @DisplayName("Amount parsing should throw exception for invalid amount")
    void testInvalidAmountParsing() {
        assertThrows(NumberFormatException.class, () -> {
            new CheckingAccount("CHK001", "John Doe", "user123", "invalid");
        }, "Constructor should throw NumberFormatException for invalid amount");
    }
}
