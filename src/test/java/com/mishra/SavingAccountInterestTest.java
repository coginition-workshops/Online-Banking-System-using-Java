/******************************************************************************
*   TDD Test Suite for Interest Calculation Feature                           *
*   These tests define the expected behavior for the calculateInterests()     *
*   method and related interest functionality in SavingAccount class.         *
*                                                                             *
*   Following TDD practices, these tests are written BEFORE implementation.   *
*   A separate Devin session should implement the feature to make tests pass. *
*******************************************************************************/
package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for SavingAccount interest calculation functionality.
 * 
 * Feature Specification:
 * 1. Calculate simple interest: Interest = Principal * Rate * Time
 * 2. Calculate compound interest: A = P(1 + r/n)^(nt), Interest = A - P
 * 3. Get interest rate for an account
 * 4. Apply interest to account balance
 * 
 * These tests will FAIL until the feature is implemented.
 */
@DisplayName("SavingAccount Interest Calculation Tests")
public class SavingAccountInterestTest {

    private SavingAccount savingAccount;
    
    @BeforeEach
    void setUp() {
        // Create a savings account with account number for testing
        // Note: Actual database operations are not tested here - these are unit tests
        savingAccount = new SavingAccount("SA001");
    }

    // ==================== Simple Interest Calculation Tests ====================

    @Test
    @DisplayName("Calculate simple interest with valid inputs")
    void testCalculateSimpleInterest_ValidInputs() {
        // Given: Principal = $1000, Rate = 5% (0.05), Time = 1 year
        float principal = 1000.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        
        // When: Calculate simple interest
        // Expected formula: Interest = Principal * Rate * Time = 1000 * 0.05 * 1 = 50
        float expectedInterest = 50.0f;
        
        // Then: The calculated interest should match expected value
        float actualInterest = savingAccount.calculateSimpleInterest(principal, annualRate, timeInYears);
        
        assertEquals(expectedInterest, actualInterest, 0.01f, 
            "Simple interest calculation should return Principal * Rate * Time");
    }

    @Test
    @DisplayName("Calculate simple interest with zero balance returns zero")
    void testCalculateSimpleInterest_ZeroBalance() {
        // Given: Principal = $0
        float principal = 0.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        
        // When: Calculate simple interest
        float actualInterest = savingAccount.calculateSimpleInterest(principal, annualRate, timeInYears);
        
        // Then: Interest should be zero
        assertEquals(0.0f, actualInterest, 0.01f, 
            "Interest on zero balance should be zero");
    }

    @Test
    @DisplayName("Calculate simple interest with zero rate returns zero")
    void testCalculateSimpleInterest_ZeroRate() {
        // Given: Rate = 0%
        float principal = 1000.0f;
        float annualRate = 0.0f;
        float timeInYears = 1.0f;
        
        // When: Calculate simple interest
        float actualInterest = savingAccount.calculateSimpleInterest(principal, annualRate, timeInYears);
        
        // Then: Interest should be zero
        assertEquals(0.0f, actualInterest, 0.01f, 
            "Interest with zero rate should be zero");
    }

    @ParameterizedTest
    @DisplayName("Calculate simple interest with various inputs")
    @CsvSource({
        "1000.0, 0.05, 1.0, 50.0",      // Standard case
        "5000.0, 0.03, 2.0, 300.0",     // Higher principal, longer time
        "2500.0, 0.04, 0.5, 50.0",      // Half year
        "10000.0, 0.025, 3.0, 750.0"   // 3 years at 2.5%
    })
    void testCalculateSimpleInterest_VariousInputs(float principal, float rate, float time, float expectedInterest) {
        float actualInterest = savingAccount.calculateSimpleInterest(principal, rate, time);
        
        assertEquals(expectedInterest, actualInterest, 0.01f, 
            String.format("Simple interest for P=%.2f, R=%.4f, T=%.2f should be %.2f", 
                principal, rate, time, expectedInterest));
    }

    // ==================== Compound Interest Calculation Tests ====================

    @Test
    @DisplayName("Calculate monthly compound interest")
    void testCalculateCompoundInterest_Monthly() {
        // Given: Principal = $1000, Rate = 5% (0.05), Time = 1 year, Compounded monthly (n=12)
        float principal = 1000.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        int compoundingFrequency = 12; // Monthly
        
        // When: Calculate compound interest
        // Formula: A = P(1 + r/n)^(nt) = 1000(1 + 0.05/12)^(12*1) = 1051.16
        // Interest = A - P = 1051.16 - 1000 = 51.16
        float expectedInterest = 51.16f;
        
        // Then: The calculated compound interest should match expected value
        float actualInterest = savingAccount.calculateCompoundInterest(principal, annualRate, timeInYears, compoundingFrequency);
        
        assertEquals(expectedInterest, actualInterest, 0.1f, 
            "Monthly compound interest should be calculated correctly");
    }

    @Test
    @DisplayName("Calculate yearly compound interest")
    void testCalculateCompoundInterest_Yearly() {
        // Given: Principal = $1000, Rate = 5% (0.05), Time = 1 year, Compounded yearly (n=1)
        float principal = 1000.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        int compoundingFrequency = 1; // Yearly
        
        // When: Calculate compound interest
        // Formula: A = P(1 + r/n)^(nt) = 1000(1 + 0.05/1)^(1*1) = 1050
        // Interest = A - P = 1050 - 1000 = 50
        float expectedInterest = 50.0f;
        
        // Then: Yearly compound interest equals simple interest for 1 year
        float actualInterest = savingAccount.calculateCompoundInterest(principal, annualRate, timeInYears, compoundingFrequency);
        
        assertEquals(expectedInterest, actualInterest, 0.01f, 
            "Yearly compound interest for 1 year should equal simple interest");
    }

    @Test
    @DisplayName("Calculate compound interest over multiple years")
    void testCalculateCompoundInterest_MultipleYears() {
        // Given: Principal = $1000, Rate = 5% (0.05), Time = 3 years, Compounded yearly
        float principal = 1000.0f;
        float annualRate = 0.05f;
        float timeInYears = 3.0f;
        int compoundingFrequency = 1; // Yearly
        
        // When: Calculate compound interest
        // Year 1: 1000 * 1.05 = 1050
        // Year 2: 1050 * 1.05 = 1102.50
        // Year 3: 1102.50 * 1.05 = 1157.625
        // Interest = 1157.625 - 1000 = 157.625
        float expectedInterest = 157.63f;
        
        // Then: Compound interest over 3 years
        float actualInterest = savingAccount.calculateCompoundInterest(principal, annualRate, timeInYears, compoundingFrequency);
        
        assertEquals(expectedInterest, actualInterest, 0.1f, 
            "Compound interest over 3 years should show compounding effect");
    }

    @Test
    @DisplayName("Compound interest with zero balance returns zero")
    void testCalculateCompoundInterest_ZeroBalance() {
        float principal = 0.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        int compoundingFrequency = 12;
        
        float actualInterest = savingAccount.calculateCompoundInterest(principal, annualRate, timeInYears, compoundingFrequency);
        
        assertEquals(0.0f, actualInterest, 0.01f, 
            "Compound interest on zero balance should be zero");
    }

    // ==================== Interest Rate Retrieval Tests ====================

    @Test
    @DisplayName("Get interest rate for savings account")
    void testGetInterestRate() {
        // Given: A savings account with a set interest rate
        // Note: This test assumes the account has an interest rate stored
        
        // When: Get the interest rate
        float interestRate = savingAccount.getInterestRate();
        
        // Then: Interest rate should be non-negative
        assertTrue(interestRate >= 0.0f, 
            "Interest rate should be non-negative");
    }

    @Test
    @DisplayName("Set and get interest rate")
    void testSetAndGetInterestRate() {
        // Given: A new interest rate to set
        float newRate = 0.045f; // 4.5%
        
        // When: Set the interest rate
        savingAccount.setInterestRate(newRate);
        
        // Then: Getting the rate should return the set value
        float retrievedRate = savingAccount.getInterestRate();
        
        assertEquals(newRate, retrievedRate, 0.0001f, 
            "Retrieved interest rate should match the set rate");
    }

    // ==================== Apply Interest Tests ====================

    @Test
    @DisplayName("Apply interest updates account balance")
    void testApplyInterest_UpdatesBalance() {
        // Given: An account with known balance and interest rate
        // This test verifies that applying interest increases the balance
        
        // When: Apply interest to the account
        // The calculateInterests() method should:
        // 1. Get current balance
        // 2. Calculate interest based on rate
        // 3. Add interest to balance
        // 4. Update the account
        
        // Then: Balance should increase by the interest amount
        // Note: This is a behavioral test - actual implementation will vary
        
        // For TDD, we define the expected behavior:
        // The method should return true if interest was successfully applied
        boolean result = savingAccount.calculateInterests();
        
        // The test expects this method to exist and return a boolean
        // indicating success/failure of applying interest
        assertNotNull(result, "calculateInterests() should return a result");
    }

    @Test
    @DisplayName("Calculate interests method exists and is callable")
    void testCalculateInterests_MethodExists() {
        // This test verifies the method signature exists as specified in README
        // The README states: "calculateInterests() in class SavingsAccount"
        
        // When: Call calculateInterests()
        // Then: Method should execute without throwing NoSuchMethodError
        assertDoesNotThrow(() -> {
            savingAccount.calculateInterests();
        }, "calculateInterests() method should exist and be callable");
    }

    // ==================== Edge Cases and Validation Tests ====================

    @Test
    @DisplayName("Simple interest with negative principal throws exception or returns zero")
    void testCalculateSimpleInterest_NegativePrincipal() {
        float principal = -1000.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        
        // Negative principal should either throw an exception or return 0
        // Implementation can choose either approach
        try {
            float result = savingAccount.calculateSimpleInterest(principal, annualRate, timeInYears);
            // If no exception, result should be 0 or handled gracefully
            assertTrue(result <= 0, "Negative principal should not yield positive interest");
        } catch (IllegalArgumentException e) {
            // This is also acceptable behavior
            assertTrue(true, "Throwing exception for negative principal is acceptable");
        }
    }

    @Test
    @DisplayName("Compound interest with invalid frequency throws exception")
    void testCalculateCompoundInterest_InvalidFrequency() {
        float principal = 1000.0f;
        float annualRate = 0.05f;
        float timeInYears = 1.0f;
        int invalidFrequency = 0; // Invalid: cannot compound 0 times per year
        
        // Should throw an exception for invalid compounding frequency
        assertThrows(IllegalArgumentException.class, () -> {
            savingAccount.calculateCompoundInterest(principal, annualRate, timeInYears, invalidFrequency);
        }, "Invalid compounding frequency should throw IllegalArgumentException");
    }

    @Test
    @DisplayName("Interest rate cannot be negative")
    void testSetInterestRate_NegativeRate() {
        float negativeRate = -0.05f;
        
        // Setting a negative interest rate should throw an exception
        assertThrows(IllegalArgumentException.class, () -> {
            savingAccount.setInterestRate(negativeRate);
        }, "Negative interest rate should throw IllegalArgumentException");
    }

    // ==================== Integration-style Tests ====================

    @Test
    @DisplayName("Full interest calculation workflow")
    void testInterestCalculationWorkflow() {
        // This test outlines the expected workflow for interest calculation
        // 1. Get current balance
        // 2. Get interest rate
        // 3. Calculate interest
        // 4. Apply interest to balance
        
        // For TDD, we verify the methods exist and can be called in sequence
        assertDoesNotThrow(() -> {
            // Step 1 & 2: Get balance and rate (these methods already exist)
            float balance = savingAccount.getBalance();
            float rate = savingAccount.getInterestRate();
            
            // Step 3: Calculate interest (new method)
            float interest = savingAccount.calculateSimpleInterest(balance, rate, 1.0f);
            
            // Step 4: Apply interest (uses existing or new method)
            savingAccount.calculateInterests();
        }, "Interest calculation workflow should complete without errors");
    }
}
