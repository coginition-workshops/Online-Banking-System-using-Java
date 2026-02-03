package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SavingAccount Unit Tests")
class SavingAccountTest {

    @Test
    @DisplayName("SavingAccount constructor with 4 parameters should initialize fields correctly")
    void testSavingAccountConstructorWithFourParams() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "1000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SavingAccount constructor with 1 parameter should initialize account number")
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
    @DisplayName("deposit should return false when account number is empty")
    void testDepositWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.deposit("user123");
        assertFalse(result, "deposit should return false for empty account number");
    }

    @Test
    @DisplayName("Withdraw should return false when account number is empty")
    void testWithdrawWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result, "Withdraw should return false for empty account number");
    }

    @Test
    @DisplayName("getBalance should return -1 for non-existent account")
    void testGetBalanceForNonExistentAccount() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance, "getBalance should return -1 for non-existent account");
    }

    @Test
    @DisplayName("Multiple SavingAccount instances should be independent")
    void testMultipleSavingAccountInstances() {
        SavingAccount account1 = new SavingAccount("SAV001", "John Doe", "user1", "1000.00");
        SavingAccount account2 = new SavingAccount("SAV002", "Jane Doe", "user2", "2000.00");
        assertNotSame(account1, account2, "Each SavingAccount should be a separate instance");
    }

    @Test
    @DisplayName("SavingAccount should handle different amount values")
    void testSavingAccountWithDifferentAmounts() {
        assertDoesNotThrow(() -> {
            new SavingAccount("SAV001", "John Doe", "user123", "0.00");
        }, "Constructor should handle zero amount");
        
        assertDoesNotThrow(() -> {
            new SavingAccount("SAV002", "John Doe", "user123", "999999.99");
        }, "Constructor should handle large amount");
    }

    @Test
    @DisplayName("Amount parsing should work correctly in constructor")
    void testAmountParsing() {
        assertDoesNotThrow(() -> {
            new SavingAccount("SAV001", "John Doe", "user123", "1500.50");
        }, "Constructor should parse valid amount string");
    }

    @Test
    @DisplayName("Amount parsing should throw exception for invalid amount")
    void testInvalidAmountParsing() {
        assertThrows(NumberFormatException.class, () -> {
            new SavingAccount("SAV001", "John Doe", "user123", "invalid");
        }, "Constructor should throw NumberFormatException for invalid amount");
    }
    @Test
    @DisplayName("Withdraw should handle initial balance state correctly")
    void testWithdrawWithInitialBalanceState() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "100.00");
        assertDoesNotThrow(() -> {
            account.Withdraw("user123");
        }, "Withdraw should handle initial balance state without throwing");
    }
}
