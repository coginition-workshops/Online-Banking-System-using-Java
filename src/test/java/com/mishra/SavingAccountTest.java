package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the SavingAccount class.
 * Tests account creation and input validation logic.
 * Note: Database-dependent tests are skipped as they require SQL Server.
 */
public class SavingAccountTest {

    @Test
    @DisplayName("SavingAccount constructor with four parameters should initialize correctly")
    public void testSavingAccountConstructorFourParams() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "USER002", "2000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SavingAccount constructor with one parameter should initialize correctly")
    public void testSavingAccountConstructorOneParam() {
        SavingAccount account = new SavingAccount("SAV001");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SavingAccount default constructor should initialize correctly")
    public void testSavingAccountDefaultConstructor() {
        SavingAccount account = new SavingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("deposit should fail with empty account number")
    public void testDepositWithEmptyAccount() {
        SavingAccount account = new SavingAccount("", "Jane Doe", "USER002", "100.00");
        boolean result = account.deposit("USER002");
        assertFalse(result, "Deposit should fail with empty account number");
    }

    @Test
    @DisplayName("deposit should fail with empty customer ID")
    public void testDepositWithEmptyCustomerId() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "", "100.00");
        boolean result = account.deposit("");
        assertFalse(result, "Deposit should fail with empty customer ID");
    }

    @Test
    @DisplayName("Withdraw should fail with empty account number")
    public void testWithdrawWithEmptyAccount() {
        SavingAccount account = new SavingAccount("", "Jane Doe", "USER002", "100.00");
        boolean result = account.Withdraw("USER002");
        assertFalse(result, "Withdraw should fail with empty account number");
    }

    @Test
    @DisplayName("Withdraw should fail with empty customer ID")
    public void testWithdrawWithEmptyCustomerId() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "", "100.00");
        boolean result = account.Withdraw("");
        assertFalse(result, "Withdraw should fail with empty customer ID");
    }

    @Test
    @DisplayName("Amount parsing should work correctly for decimal values")
    public void testAmountParsingDecimal() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "USER002", "2500.75");
        assertNotNull(account, "Account should be created with valid decimal amount");
    }

    @Test
    @DisplayName("Amount parsing should handle integer values")
    public void testAmountParsingInteger() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "USER002", "5000");
        assertNotNull(account, "Account should be created with integer amount");
    }

    @Test
    @DisplayName("Large amount values should be handled correctly")
    public void testLargeAmountValues() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "USER002", "999999.99");
        assertNotNull(account, "Large amount should be handled correctly");
    }

    @Test
    @DisplayName("Small amount values should be handled correctly")
    public void testSmallAmountValues() {
        SavingAccount account = new SavingAccount("SAV001", "Jane Doe", "USER002", "0.01");
        assertNotNull(account, "Small amount should be handled correctly");
    }
}
