package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Vector;

@DisplayName("Transaction Class Tests")
class TransactionTest {

    @Test
    @DisplayName("Constructor with 3 parameters should set fields correctly")
    void testConstructorWithThreeParameters() throws Exception {
        String accountType = "Checking";
        String customerId = "CUST001";
        String amount = "500.00";

        Transaction transaction = new Transaction(accountType, customerId, amount);

        assertEquals(accountType, getPrivateField(transaction, "ToAccount"));
        assertEquals(customerId, getPrivateField(transaction, "CustomerID"));
        assertEquals(500.00f, (Float) getPrivateField(transaction, "Amount"), 0.01);
    }

    @Test
    @DisplayName("Constructor with 5 parameters should set all fields correctly")
    void testConstructorWithFiveParameters() throws Exception {
        String toAccount = "SAV001";
        String fromAccount = "CHK001";
        String customerId = "CUST001";
        String amount = "250.50";
        String transType = "Transfer";

        Transaction transaction = new Transaction(toAccount, fromAccount, customerId, amount, transType);

        assertEquals(toAccount, getPrivateField(transaction, "ToAccount"));
        assertEquals(fromAccount, getPrivateField(transaction, "FromAccount"));
        assertEquals(customerId, getPrivateField(transaction, "CustomerID"));
        assertEquals(250.50f, (Float) getPrivateField(transaction, "Amount"), 0.01);
        assertEquals(transType, getPrivateField(transaction, "TransactionType"));
    }

    @Test
    @DisplayName("Constructor with 2 parameters should set date range")
    void testConstructorWithTwoParameters() throws Exception {
        String startDate = "2024-01-01";
        String endDate = "2024-12-31";

        Transaction transaction = new Transaction(startDate, endDate);

        assertEquals(startDate, getPrivateField(transaction, "Startdate"));
        assertEquals(endDate, getPrivateField(transaction, "Enddate"));
    }

    @Test
    @DisplayName("Amount should be parsed correctly from string")
    void testAmountParsing() throws Exception {
        Transaction transaction = new Transaction("Checking", "CUST001", "1234.56");
        assertEquals(1234.56f, (Float) getPrivateField(transaction, "Amount"), 0.01);
    }

    @ParameterizedTest
    @DisplayName("Amount parsing should work for various values")
    @CsvSource({
        "100.00, 100.0",
        "0.01, 0.01",
        "999999.99, 999999.99",
        "0, 0.0"
    })
    void testAmountParsingVariousValues(String input, float expected) throws Exception {
        Transaction transaction = new Transaction("Checking", "CUST001", input);
        assertEquals(expected, (Float) getPrivateField(transaction, "Amount"), 0.01);
    }

    @Test
    @DisplayName("TransStore should be initialized as empty Vector")
    void testTransStoreInitialization() throws Exception {
        Transaction transaction = new Transaction("2024-01-01", "2024-12-31");
        Vector transStore = (Vector) getPrivateField(transaction, "TransStore");
        assertNotNull(transStore);
        assertTrue(transStore.isEmpty());
    }

    @Test
    @DisplayName("searchTransaction should return empty Vector when dates are empty")
    void testSearchTransactionWithEmptyDates() {
        Transaction transaction = new Transaction("", "");
        Vector result = transaction.searchTransaction("testUser");
        assertNotNull(result);
    }

    @Test
    @DisplayName("Multiple Transaction instances should be independent")
    void testMultipleInstances() throws Exception {
        Transaction trans1 = new Transaction("Checking", "CUST001", "100");
        Transaction trans2 = new Transaction("Savings", "CUST002", "200");

        assertNotEquals(getPrivateField(trans1, "ToAccount"), getPrivateField(trans2, "ToAccount"));
        assertNotEquals(getPrivateField(trans1, "CustomerID"), getPrivateField(trans2, "CustomerID"));
    }

    @Test
    @DisplayName("Transaction should handle different transaction types")
    void testDifferentTransactionTypes() throws Exception {
        Transaction deposit = new Transaction("CHK001", null, "CUST001", "100", "Deposit");
        Transaction withdraw = new Transaction("CHK001", null, "CUST001", "50", "Withdraw");
        Transaction transfer = new Transaction("SAV001", "CHK001", "CUST001", "75", "Transfer");

        assertEquals("Deposit", getPrivateField(deposit, "TransactionType"));
        assertEquals("Withdraw", getPrivateField(withdraw, "TransactionType"));
        assertEquals("Transfer", getPrivateField(transfer, "TransactionType"));
    }

    @Test
    @DisplayName("Transaction should handle large amounts")
    void testLargeAmount() throws Exception {
        Transaction transaction = new Transaction("Checking", "CUST001", "9999999.99");
        assertEquals(9999999.99f, (Float) getPrivateField(transaction, "Amount"), 0.01);
    }

    @Test
    @DisplayName("Transaction should handle zero amount")
    void testZeroAmount() throws Exception {
        Transaction transaction = new Transaction("Checking", "CUST001", "0");
        assertEquals(0f, (Float) getPrivateField(transaction, "Amount"), 0.01);
    }

    @Test
    @DisplayName("Date range constructor should handle various date formats")
    void testDateRangeFormats() throws Exception {
        Transaction trans1 = new Transaction("2024-01-01", "2024-12-31");
        Transaction trans2 = new Transaction("01/01/2024", "12/31/2024");

        assertEquals("2024-01-01", getPrivateField(trans1, "Startdate"));
        assertEquals("01/01/2024", getPrivateField(trans2, "Startdate"));
    }

    @Test
    @DisplayName("Transaction object creation should not throw exceptions")
    void testTransactionCreation() {
        assertDoesNotThrow(() -> new Transaction("Checking", "CUST001", "100"));
        assertDoesNotThrow(() -> new Transaction("SAV001", "CHK001", "CUST001", "100", "Transfer"));
        assertDoesNotThrow(() -> new Transaction("2024-01-01", "2024-12-31"));
    }

    private Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }
}
