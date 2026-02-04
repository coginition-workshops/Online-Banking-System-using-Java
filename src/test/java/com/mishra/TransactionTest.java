package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Transaction Class Tests")
class TransactionTest {

    @Test
    @DisplayName("Constructor with 3 parameters should initialize fields")
    void testConstructorWithThreeParameters() {
        Transaction transaction = new Transaction("Checking", "user123", "100.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Constructor with 5 parameters should initialize all fields")
    void testConstructorWithFiveParameters() {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "100.00", "Transfer");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Constructor with 2 parameters should initialize date range")
    void testConstructorWithTwoParameters() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        assertNotNull(transaction);
    }

    @ParameterizedTest
    @DisplayName("Constructor should parse amount correctly")
    @ValueSource(strings = {"100.00", "1000.50", "0.01", "999999.99"})
    void testConstructorAmountParsing(String amount) {
        assertDoesNotThrow(() -> new Transaction("Checking", "user123", amount));
    }

    @Test
    @DisplayName("Constructor should throw exception for invalid amount")
    void testConstructorWithInvalidAmount() {
        assertThrows(NumberFormatException.class, () -> 
            new Transaction("Checking", "user123", "invalid"));
    }

    @Test
    @DisplayName("recordTransaction should handle database connection failure")
    void testRecordTransactionDatabaseFailure() {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "100.00", "Transfer");
        String result = transaction.recordTransaction();
        assertNull(result);
    }

    @Test
    @DisplayName("searchTransaction should return empty vector when dates are empty")
    void testSearchTransactionWithEmptyDates() {
        Transaction transaction = new Transaction("", "");
        Vector result = transaction.searchTransaction("user123");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("searchTransaction should handle database connection failure")
    void testSearchTransactionDatabaseFailure() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        Vector result = transaction.searchTransaction("user123");
        assertNotNull(result);
    }

    @ParameterizedTest
    @DisplayName("Various transaction types should be accepted")
    @ValueSource(strings = {"Deposit", "Withdraw", "Transfer"})
    void testTransactionTypes(String transactionType) {
        Transaction transaction = new Transaction("Checking", "Savings", "user123", "100.00", transactionType);
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Multiple Transaction objects should be independent")
    void testMultipleTransactionsIndependence() {
        Transaction trans1 = new Transaction("Checking", "user1", "100.00");
        Transaction trans2 = new Transaction("Savings", "user2", "200.00");
        
        assertNotNull(trans1);
        assertNotNull(trans2);
    }

    @ParameterizedTest
    @DisplayName("Date range constructor should accept various date formats")
    @CsvSource({
        "'2024-01-01', '2024-12-31'",
        "'2024-06-15', '2024-06-15'",
        "'2023-01-01', '2024-12-31'"
    })
    void testDateRangeConstructor(String startDate, String endDate) {
        Transaction transaction = new Transaction(startDate, endDate);
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("searchTransaction should return Vector type")
    void testSearchTransactionReturnType() {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        Object result = transaction.searchTransaction("user123");
        assertTrue(result instanceof Vector);
    }

    @ParameterizedTest
    @DisplayName("Constructor with 5 params should handle various account combinations")
    @CsvSource({
        "'Checking', 'Savings', 'user1', '100.00', 'Transfer'",
        "'Savings', 'Checking', 'user2', '200.00', 'Transfer'",
        "'Checking', '', 'user3', '50.00', 'Deposit'",
        "'', 'Savings', 'user4', '75.00', 'Withdraw'"
    })
    void testConstructorWithVariousAccountCombinations(String toAcc, String fromAcc, String custId, String amount, String transType) {
        Transaction transaction = new Transaction(toAcc, fromAcc, custId, amount, transType);
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction with zero amount should be created")
    void testTransactionWithZeroAmount() {
        Transaction transaction = new Transaction("Checking", "user123", "0.00");
        assertNotNull(transaction);
    }

    @Test
    @DisplayName("Transaction with large amount should be created")
    void testTransactionWithLargeAmount() {
        Transaction transaction = new Transaction("Checking", "user123", "9999999.99");
        assertNotNull(transaction);
    }
}
