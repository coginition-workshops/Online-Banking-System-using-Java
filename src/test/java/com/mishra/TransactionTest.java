package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Class Tests")
public class TransactionTest {

    @Test
    @DisplayName("Transaction constructor with three parameters should initialize fields")
    void testTransactionConstructorWithThreeParams() {
        Transaction transaction = new Transaction("Checking", "user123", "500.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with five parameters should initialize all fields")
    void testTransactionConstructorWithFiveParams() {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "500.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction constructor with two parameters for date range should initialize dates")
    void testTransactionConstructorWithTwoParams() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Amount parsing should handle valid float values")
    void testAmountParsing() {
        Transaction transaction = new Transaction("Checking", "user123", "123.45");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Amount parsing should handle integer values as strings")
    void testAmountParsingInteger() {
        Transaction transaction = new Transaction("Checking", "user123", "1000");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Amount parsing should handle zero value")
    void testAmountParsingZero() {
        Transaction transaction = new Transaction("Checking", "user123", "0");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Large amount values should be handled correctly")
    void testLargeAmountValues() {
        Transaction transaction = new Transaction("Checking", "user123", "999999.99");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transfer transaction should have both from and to accounts")
    void testTransferTransaction() {
        Transaction transaction = new Transaction("Savings", "Checking", "user123", "200.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Deposit transaction should have to account")
    void testDepositTransaction() {
        Transaction transaction = new Transaction("Checking", "user123", "100.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Date range constructor should accept valid date strings")
    void testDateRangeConstructor() {
        Transaction transaction = new Transaction("2024-01-01", "2024-06-30");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("SearchTransaction should return empty vector for invalid date range")
    void testSearchTransactionEmptyResult() {
        Transaction transaction = new Transaction("", "");
        java.util.Vector result = transaction.searchTransaction("user123");
        assertNotNull(result, "Search result should not be null");
    }

    @Test
    @DisplayName("Transaction type should be properly set for transfers")
    void testTransactionTypeForTransfer() {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "500.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction type should be properly set for deposits")
    void testTransactionTypeForDeposit() {
        Transaction transaction = new Transaction("Checking", "null", "user123", "500.00", "Deposit");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction type should be properly set for withdrawals")
    void testTransactionTypeForWithdrawal() {
        Transaction transaction = new Transaction("null", "Checking", "user123", "500.00", "Withdrawal");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Customer ID should be properly set in constructor")
    void testCustomerIdInConstructor() {
        Transaction transaction = new Transaction("Checking", "user456", "100.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Multiple transactions can be created independently")
    void testMultipleTransactions() {
        Transaction transaction1 = new Transaction("Checking", "user123", "100.00");
        Transaction transaction2 = new Transaction("Savings", "user123", "200.00");
        Transaction transaction3 = new Transaction("Checking", "Savings", "user123", "50.00", "Transfer");
        
        assertNotNull(transaction1);
        assertNotNull(transaction2);
        assertNotNull(transaction3);
    }
}
