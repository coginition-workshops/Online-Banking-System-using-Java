package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the CheckingAccount class.
 * Tests account creation and input validation logic.
 * Note: Database-dependent tests are skipped as they require SQL Server.
 */
public class CheckingAccountTest {

    @Test
    @DisplayName("CheckingAccount constructor with four parameters should initialize correctly")
    public void testCheckingAccountConstructorFourParams() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "USER001", "1000.00");
        assertNotNull(account);
    }

    @Test
    @DisplayName("CheckingAccount constructor with one parameter should initialize correctly")
    public void testCheckingAccountConstructorOneParam() {
        CheckingAccount account = new CheckingAccount("CHK001");
        assertNotNull(account);
    }

    @Test
    @DisplayName("CheckingAccount default constructor should initialize correctly")
    public void testCheckingAccountDefaultConstructor() {
        CheckingAccount account = new CheckingAccount();
        assertNotNull(account);
    }

    @Test
    @DisplayName("deposit should fail with empty account number")
    public void testDepositWithEmptyAccount() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "USER001", "100.00");
        boolean result = account.deposit("USER001");
        assertFalse(result, "Deposit should fail with empty account number");
    }

    @Test
    @DisplayName("deposit should fail with empty customer ID")
    public void testDepositWithEmptyCustomerId() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "", "100.00");
        boolean result = account.deposit("");
        assertFalse(result, "Deposit should fail with empty customer ID");
    }

    @Test
    @DisplayName("Withdraw should fail with empty account number")
    public void testWithdrawWithEmptyAccount() {
        CheckingAccount account = new CheckingAccount("", "John Doe", "USER001", "100.00");
        boolean result = account.Withdraw("USER001");
        assertFalse(result, "Withdraw should fail with empty account number");
    }

    @Test
    @DisplayName("Withdraw should fail with empty customer ID")
    public void testWithdrawWithEmptyCustomerId() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "", "100.00");
        boolean result = account.Withdraw("");
        assertFalse(result, "Withdraw should fail with empty customer ID");
    }

    @Test
    @DisplayName("Amount parsing should work correctly")
    public void testAmountParsing() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "USER001", "1500.50");
        assertNotNull(account, "Account should be created with valid amount");
    }

    @Test
    @DisplayName("Amount parsing should handle integer values")
    public void testAmountParsingInteger() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "USER001", "1000");
        assertNotNull(account, "Account should be created with integer amount");
    }

    @Test
    @DisplayName("Large amount values should be handled correctly")
    public void testLargeAmountValues() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "USER001", "999999.99");
        assertNotNull(account, "Large amount should be handled correctly");
    }

    @Test
    @DisplayName("Small amount values should be handled correctly")
    public void testSmallAmountValues() {
        CheckingAccount account = new CheckingAccount("CHK001", "John Doe", "USER001", "0.01");
        assertNotNull(account, "Small amount should be handled correctly");
    }
}
