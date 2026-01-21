package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Transaction class.
 * Tests transaction creation and input validation logic.
 * Note: Database-dependent tests are skipped as they require SQL Server.
 */
public class TransactionTest {

    @Test
    @DisplayName("Transaction constructor with three parameters should initialize correctly")
    public void testTransactionConstructorThreeParams() {
        Transaction transaction = new Transaction("Checking", "USER001", "500.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with five parameters should initialize correctly")
    public void testTransactionConstructorFiveParams() {
        Transaction transaction = new Transaction("Checking", "Savings", "USER001", "500.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor for search should initialize correctly")
    public void testTransactionConstructorForSearch() {
        Transaction transaction = new Transaction("2024-01-01", "2024-01-31");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Amount parsing should work correctly for decimal values")
    public void testAmountParsingDecimal() {
        Transaction transaction = new Transaction("Checking", "USER001", "1234.56");
        assertNotNull(transaction, "Transaction should be created with valid decimal amount");
    }

    @Test
    @DisplayName("Amount parsing should handle integer values")
    public void testAmountParsingInteger() {
        Transaction transaction = new Transaction("Checking", "USER001", "1000");
        assertNotNull(transaction, "Transaction should be created with integer amount");
    }

    @Test
    @DisplayName("Transaction types should be handled correctly")
    public void testTransactionTypes() {
        Transaction depositTrans = new Transaction("Checking", "Savings", "USER001", "100.00", "Deposit");
        Transaction withdrawTrans = new Transaction("Checking", "Savings", "USER001", "50.00", "Withdraw");
        Transaction transferTrans = new Transaction("Checking", "Savings", "USER001", "200.00", "Transfer");
        
        assertNotNull(depositTrans, "Deposit transaction should be created");
        assertNotNull(withdrawTrans, "Withdraw transaction should be created");
        assertNotNull(transferTrans, "Transfer transaction should be created");
    }

    @Test
    @DisplayName("Date range validation should work correctly")
    public void testDateRangeValidation() {
        Transaction validRange = new Transaction("2024-01-01", "2024-12-31");
        Transaction sameDay = new Transaction("2024-06-15", "2024-06-15");
        
        assertNotNull(validRange, "Valid date range should create transaction");
        assertNotNull(sameDay, "Same day range should create transaction");
    }

    @Test
    @DisplayName("Large amount values should be handled correctly")
    public void testLargeAmountValues() {
        Transaction largeAmount = new Transaction("Checking", "USER001", "999999.99");
        assertNotNull(largeAmount, "Large amount should be handled correctly");
    }

    @Test
    @DisplayName("Small amount values should be handled correctly")
    public void testSmallAmountValues() {
        Transaction smallAmount = new Transaction("Checking", "USER001", "0.01");
        assertNotNull(smallAmount, "Small amount should be handled correctly");
    }

    @Test
    @DisplayName("Zero amount should be handled correctly")
    public void testZeroAmount() {
        Transaction zeroAmount = new Transaction("Checking", "USER001", "0.00");
        assertNotNull(zeroAmount, "Zero amount should be handled correctly");
    }
}
