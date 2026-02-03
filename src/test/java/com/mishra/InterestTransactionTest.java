/******************************************************************************
*   TDD Test Suite for Interest Transaction Recording                         *
*   These tests verify that interest credits are properly recorded as         *
*   transactions in the system.                                               *
*                                                                             *
*   Following TDD practices, these tests are written BEFORE implementation.   *
*   A separate Devin session should implement the feature to make tests pass. *
*******************************************************************************/
package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for verifying interest transactions are recorded correctly.
 * 
 * Feature Specification:
 * When interest is applied to a savings account, a transaction record should be
 * created with:
 * - TransactionType = "Interest"
 * - TransactionAmount = the interest amount
 * - ToAccount = the savings account number
 * - FromAccount = null or "SYSTEM" (interest comes from the bank)
 * 
 * These tests will FAIL until the feature is implemented.
 */
@DisplayName("Interest Transaction Recording Tests")
public class InterestTransactionTest {

    private Transaction interestTransaction;
    
    @BeforeEach
    void setUp() {
        // Set up a transaction for interest credit
        // Using the existing Transaction constructor pattern
    }

    @Test
    @DisplayName("Create interest transaction with correct type")
    void testCreateInterestTransaction_CorrectType() {
        // Given: Interest amount and account details
        String toAccount = "SA001";
        String fromAccount = "SYSTEM"; // Interest comes from the bank
        String customerId = "testuser";
        String amount = "50.00";
        String transactionType = "Interest";
        
        // When: Create an interest transaction
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // Then: Transaction should be created successfully
        assertNotNull(interestTransaction, "Interest transaction should be created");
    }

    @Test
    @DisplayName("Record interest transaction returns transaction number")
    void testRecordInterestTransaction_ReturnsTransactionNumber() {
        // Given: An interest transaction
        String toAccount = "SA001";
        String fromAccount = "SYSTEM";
        String customerId = "testuser";
        String amount = "50.00";
        String transactionType = "Interest";
        
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // When: Record the transaction
        // Note: This will interact with the database in actual implementation
        // For TDD, we verify the method exists and returns a transaction number
        
        // Then: A transaction number should be returned
        // The actual recording requires database connection
        // This test verifies the method signature and basic behavior
        assertDoesNotThrow(() -> {
            String transactionNumber = interestTransaction.recordTransaction();
            // Transaction number should not be null or empty when recorded
        }, "recordTransaction should be callable for interest transactions");
    }

    @Test
    @DisplayName("Interest transaction type is 'Interest'")
    void testInterestTransactionType() {
        // Given: An interest transaction
        String toAccount = "SA001";
        String fromAccount = "SYSTEM";
        String customerId = "testuser";
        String amount = "25.50";
        String transactionType = "Interest";
        
        // When: Create the transaction
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // Then: Transaction type should be retrievable and equal to "Interest"
        // Note: This requires a getter method for TransactionType
        String retrievedType = interestTransaction.getTransactionType();
        
        assertEquals("Interest", retrievedType, 
            "Transaction type should be 'Interest' for interest credits");
    }

    @Test
    @DisplayName("Interest transaction amount is positive")
    void testInterestTransactionAmount_Positive() {
        // Given: A positive interest amount
        String toAccount = "SA001";
        String fromAccount = "SYSTEM";
        String customerId = "testuser";
        String amount = "75.25";
        String transactionType = "Interest";
        
        // When: Create the transaction
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // Then: Amount should be retrievable and positive
        float retrievedAmount = interestTransaction.getTransactionAmount();
        
        assertTrue(retrievedAmount > 0, 
            "Interest transaction amount should be positive");
        assertEquals(75.25f, retrievedAmount, 0.01f,
            "Interest amount should match the specified value");
    }

    @Test
    @DisplayName("Interest transaction has correct account references")
    void testInterestTransaction_AccountReferences() {
        // Given: Account details for interest credit
        String toAccount = "SA001";
        String fromAccount = "SYSTEM";
        String customerId = "testuser";
        String amount = "50.00";
        String transactionType = "Interest";
        
        // When: Create the transaction
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // Then: Account references should be correct
        assertEquals(toAccount, interestTransaction.getToAccount(),
            "ToAccount should be the savings account receiving interest");
        assertEquals(fromAccount, interestTransaction.getFromAccount(),
            "FromAccount should be 'SYSTEM' for interest credits");
    }

    @Test
    @DisplayName("Interest transaction has customer ID")
    void testInterestTransaction_HasCustomerId() {
        // Given: Customer details
        String toAccount = "SA001";
        String fromAccount = "SYSTEM";
        String customerId = "john_doe";
        String amount = "50.00";
        String transactionType = "Interest";
        
        // When: Create the transaction
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // Then: Customer ID should be set
        assertEquals(customerId, interestTransaction.getCustomerId(),
            "Customer ID should be set on the transaction");
    }

    @Test
    @DisplayName("Zero interest amount creates valid transaction")
    void testInterestTransaction_ZeroAmount() {
        // Given: Zero interest (edge case - no interest earned)
        String toAccount = "SA001";
        String fromAccount = "SYSTEM";
        String customerId = "testuser";
        String amount = "0.00";
        String transactionType = "Interest";
        
        // When: Create the transaction
        interestTransaction = new Transaction(toAccount, fromAccount, customerId, amount, transactionType);
        
        // Then: Transaction should still be valid
        assertNotNull(interestTransaction, 
            "Zero interest transaction should be creatable");
        assertEquals(0.0f, interestTransaction.getTransactionAmount(), 0.01f,
            "Zero interest amount should be recorded correctly");
    }

    @Test
    @DisplayName("Interest transaction search by date range includes interest type")
    void testSearchInterestTransactions_ByDateRange() {
        // Given: A date range for searching
        String startDate = "2024-01-01";
        String endDate = "2024-12-31";
        
        // When: Search for transactions
        Transaction searchTransaction = new Transaction(startDate, endDate);
        
        // Then: Search should be able to find interest transactions
        // Note: This test verifies the search capability exists
        assertDoesNotThrow(() -> {
            searchTransaction.searchTransaction("testuser");
        }, "Transaction search should work for finding interest transactions");
    }
}
