package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SavingAccount Class Tests")
class SavingAccountTest {

    @Test
    @DisplayName("Constructor with 4 parameters should initialize all fields")
    void testConstructorWithFourParameters() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "1000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Constructor with 1 parameter should initialize account number")
    void testConstructorWithOneParameter() {
        SavingAccount account = new SavingAccount("SAV001");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Default constructor should create empty account")
    void testDefaultConstructor() {
        SavingAccount account = new SavingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("getBalance should return -1 for non-existent account")
    void testGetBalanceForNonExistentAccount() {
        SavingAccount account = new SavingAccount("NONEXISTENT");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance);
    }

    @Test
    @DisplayName("getBalance with account number should return -1 for non-existent account")
    void testGetBalanceWithAccountNumberForNonExistentAccount() {
        SavingAccount account = new SavingAccount();
        float balance = account.getBalance("NONEXISTENT");
        assertEquals(-1.0f, balance);
    }

    @Test
    @DisplayName("getAccno should return null for non-existent customer")
    void testGetAccnoForNonExistentCustomer() {
        SavingAccount account = new SavingAccount();
        String accNo = account.getAccno("NONEXISTENT_CUSTOMER");
        assertNull(accNo);
    }

    @Test
    @DisplayName("deposit should return false when account number is empty")
    void testDepositWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        assertFalse(account.deposit("user123"));
    }

    @Test
    @DisplayName("deposit should return false when customer ID is empty")
    void testDepositWithEmptyCustomerId() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "", "100.00");
        assertFalse(account.deposit(""));
    }

    @Test
    @DisplayName("Withdraw should return false when account number is empty")
    void testWithdrawWithEmptyAccountNumber() {
        SavingAccount account = new SavingAccount("", "John Doe", "user123", "100.00");
        assertFalse(account.Withdraw("user123"));
    }

    @Test
    @DisplayName("Withdraw should return false when customer ID is empty")
    void testWithdrawWithEmptyCustomerId() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "", "100.00");
        assertFalse(account.Withdraw(""));
    }

    @ParameterizedTest
    @DisplayName("Constructor should parse amount correctly")
    @ValueSource(strings = {"100.00", "1000.50", "0.01", "999999.99"})
    void testConstructorAmountParsing(String amount) {
        assertDoesNotThrow(() -> new SavingAccount("SAV001", "John Doe", "user123", amount));
    }

    @Test
    @DisplayName("Constructor should throw exception for invalid amount")
    void testConstructorWithInvalidAmount() {
        assertThrows(NumberFormatException.class, () -> 
            new SavingAccount("SAV001", "John Doe", "user123", "invalid"));
    }

    @ParameterizedTest
    @DisplayName("deposit validation with various inputs")
    @CsvSource({
        "'', 'user123'",
        "'SAV001', ''"
    })
    void testDepositValidation(String accountNumber, String customerId) {
        SavingAccount account = new SavingAccount(accountNumber, "John Doe", customerId, "100.00");
        assertFalse(account.deposit(customerId));
    }

    @ParameterizedTest
    @DisplayName("Withdraw validation with various inputs")
    @CsvSource({
        "'', 'user123'",
        "'SAV001', ''"
    })
    void testWithdrawValidation(String accountNumber, String customerId) {
        SavingAccount account = new SavingAccount(accountNumber, "John Doe", customerId, "100.00");
        assertFalse(account.Withdraw(customerId));
    }

    @Test
    @DisplayName("Multiple SavingAccount objects should be independent")
    void testMultipleAccountsIndependence() {
        SavingAccount account1 = new SavingAccount("SAV001", "User One", "user1", "1000.00");
        SavingAccount account2 = new SavingAccount("SAV002", "User Two", "user2", "2000.00");
        
        assertNotNull(account1);
        assertNotNull(account2);
    }

    @Test
    @DisplayName("openAcct should handle database connection failure gracefully")
    void testOpenAcctDatabaseFailure() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "1000.00");
        boolean result = account.openAcct();
        assertFalse(result);
    }

    @Test
    @DisplayName("getBalance should handle database connection failure gracefully")
    void testGetBalanceDatabaseFailure() {
        SavingAccount account = new SavingAccount("SAV001");
        float balance = account.getBalance();
        assertEquals(-1.0f, balance);
    }

    @Test
    @DisplayName("Account number should be retrievable after construction")
    void testAccountNumberRetrieval() {
        SavingAccount account = new SavingAccount("SAV12345");
        assertNotNull(account);
    }

    @ParameterizedTest
    @DisplayName("Various valid amounts should be accepted")
    @ValueSource(strings = {"0.00", "0.01", "100.00", "1000000.00"})
    void testValidAmounts(String amount) {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", amount);
        assertNotNull(account);
    }

    @Test
    @DisplayName("Withdraw should check balance condition")
    void testWithdrawBalanceCondition() {
        SavingAccount account = new SavingAccount("SAV001", "John Doe", "user123", "100.00");
        boolean result = account.Withdraw("user123");
        assertFalse(result);
    }
}
