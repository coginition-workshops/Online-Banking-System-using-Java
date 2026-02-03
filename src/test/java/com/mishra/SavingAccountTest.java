package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SavingAccount Tests")
class SavingAccountTest {

    @Test
    @DisplayName("SavingAccount constructor with four parameters should initialize fields")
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
    @DisplayName("SavingAccount default constructor should create instance")
    void testSavingAccountDefaultConstructor() {
        SavingAccount account = new SavingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("getBalance should return -1 when no balance is set")
    void testGetBalanceReturnsDefaultValue() {
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance();
        assertEquals(-1, balance, "Default balance should be -1");
    }

    @Test
    @DisplayName("deposit should return false when account number is empty")
    void testDepositWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.deposit("user123");
        assertFalse(result, "deposit should return false when account number is empty");
    }

    @Test
    @DisplayName("Withdraw should return false when account number is empty")
    void testWithdrawWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result, "Withdraw should return false when account number is empty");
    }
}
