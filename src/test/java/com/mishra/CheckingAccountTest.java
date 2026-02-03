package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CheckingAccount Tests")
class CheckingAccountTest {

    @Test
    @DisplayName("CheckingAccount constructor with four parameters should initialize fields")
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
    @DisplayName("CheckingAccount default constructor should create instance")
    void testCheckingAccountDefaultConstructor() {
        CheckingAccount account = new CheckingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("getBalance should return -1 when no balance is set")
    void testGetBalanceReturnsDefaultValue() {
        CheckingAccount account = new CheckingAccount();
        float balance = account.getBalance();
        assertEquals(-1, balance, "Default balance should be -1");
    }

    @Test
    @DisplayName("deposit should return false when account number is empty")
    void testDepositWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.deposit("user123");
        assertFalse(result, "deposit should return false when account number is empty");
    }

    @Test
    @DisplayName("Withdraw should return false when account number is empty")
    void testWithdrawWithEmptyAccountNumber() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result, "Withdraw should return false when account number is empty");
    }
}
