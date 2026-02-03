/******************************************************************************
*	Program Author: Devin for CSCI 6810 Java and the Internet	              *
*	Date: February, 2026													  *
*   Unit Tests for CardPayment class                                          *
*******************************************************************************/
package com.mishra;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;

public class CardPaymentTest {

    // Test Case 1: Valid card details should pass validation
    @Test
    public void testValidateCard_ValidDetails_ReturnsTrue() {
        CardPayment payment = new CardPayment(
            "4111111111111111",  // Valid 16-digit card number
            "John Doe",          // Valid cardholder name
            "12/25",             // Valid expiry date
            "123",               // Valid 3-digit CVV
            "user123",           // Customer ID
            "100.00"             // Valid amount
        );
        assertTrue("Valid card details should pass validation", payment.validateCard());
    }

    // Test Case 2: Card number too short should fail validation
    @Test
    public void testValidateCard_CardNumberTooShort_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "411111111111",      // 12 digits - too short
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Card number with less than 13 digits should fail validation", payment.validateCard());
    }

    // Test Case 3: Card number too long should fail validation
    @Test
    public void testValidateCard_CardNumberTooLong_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "41111111111111111111",  // 20 digits - too long
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Card number with more than 19 digits should fail validation", payment.validateCard());
    }

    // Test Case 4: Null card number should fail validation
    @Test
    public void testValidateCard_NullCardNumber_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            null,
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Null card number should fail validation", payment.validateCard());
    }

    // Test Case 5: CVV too short should fail validation
    @Test
    public void testValidateCard_CVVTooShort_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "12",               // 2 digits - too short
            "user123",
            "100.00"
        );
        assertFalse("CVV with less than 3 digits should fail validation", payment.validateCard());
    }

    // Test Case 6: CVV too long should fail validation
    @Test
    public void testValidateCard_CVVTooLong_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "12345",            // 5 digits - too long
            "user123",
            "100.00"
        );
        assertFalse("CVV with more than 4 digits should fail validation", payment.validateCard());
    }

    // Test Case 7: 4-digit CVV (AMEX style) should pass validation
    @Test
    public void testValidateCard_FourDigitCVV_ReturnsTrue() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "1234",             // 4 digits - valid for AMEX
            "user123",
            "100.00"
        );
        assertTrue("4-digit CVV should pass validation", payment.validateCard());
    }

    // Test Case 8: Invalid expiry date format should fail validation
    @Test
    public void testValidateCard_InvalidExpiryDateFormat_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/2025",          // Wrong format - should be MM/YY
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Expiry date not in MM/YY format should fail validation", payment.validateCard());
    }

    // Test Case 9: Empty cardholder name should fail validation
    @Test
    public void testValidateCard_EmptyCardholderName_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "",                 // Empty name
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Empty cardholder name should fail validation", payment.validateCard());
    }

    // Test Case 10: Whitespace-only cardholder name should fail validation
    @Test
    public void testValidateCard_WhitespaceCardholderName_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "   ",              // Whitespace only
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Whitespace-only cardholder name should fail validation", payment.validateCard());
    }

    // Test Case 11: Zero amount should fail validation
    @Test
    public void testValidateCard_ZeroAmount_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "123",
            "user123",
            "0"                 // Zero amount
        );
        assertFalse("Zero amount should fail validation", payment.validateCard());
    }

    // Test Case 12: Negative amount should fail validation
    @Test
    public void testValidateCard_NegativeAmount_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "123",
            "user123",
            "-50.00"            // Negative amount
        );
        assertFalse("Negative amount should fail validation", payment.validateCard());
    }

    // Test Case 13: getMaskedCardNumber should return last 4 digits
    @Test
    public void testGetMaskedCardNumber_ValidCard_ReturnsLastFourDigits() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertEquals("Masked card number should show last 4 digits", 
            "**** **** **** 1111", payment.getMaskedCardNumber());
    }

    // Test Case 14: getMaskedCardNumber with short card number
    @Test
    public void testGetMaskedCardNumber_ShortCard_ReturnsAsterisks() {
        CardPayment payment = new CardPayment(
            "123",              // Too short
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertEquals("Short card number should return asterisks", 
            "****", payment.getMaskedCardNumber());
    }

    // Test Case 15: getMaskedCardNumber with null card number
    @Test
    public void testGetMaskedCardNumber_NullCard_ReturnsAsterisks() {
        CardPayment payment = new CardPayment(
            null,
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertEquals("Null card number should return asterisks", 
            "****", payment.getMaskedCardNumber());
    }

    // Test Case 16: getAmount should return correct amount
    @Test
    public void testGetAmount_ReturnsCorrectAmount() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            "123",
            "user123",
            "250.50"
        );
        assertEquals("getAmount should return the correct amount", 
            250.50f, payment.getAmount(), 0.01f);
    }

    // Test Case 17: 13-digit card number (minimum valid length) should pass
    @Test
    public void testValidateCard_MinimumLengthCardNumber_ReturnsTrue() {
        CardPayment payment = new CardPayment(
            "4111111111111",    // 13 digits - minimum valid
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertTrue("13-digit card number should pass validation", payment.validateCard());
    }

    // Test Case 18: 19-digit card number (maximum valid length) should pass
    @Test
    public void testValidateCard_MaximumLengthCardNumber_ReturnsTrue() {
        CardPayment payment = new CardPayment(
            "4111111111111111111",  // 19 digits - maximum valid
            "John Doe",
            "12/25",
            "123",
            "user123",
            "100.00"
        );
        assertTrue("19-digit card number should pass validation", payment.validateCard());
    }

    // Test Case 19: Null CVV should fail validation
    @Test
    public void testValidateCard_NullCVV_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            "12/25",
            null,               // Null CVV
            "user123",
            "100.00"
        );
        assertFalse("Null CVV should fail validation", payment.validateCard());
    }

    // Test Case 20: Null expiry date should fail validation
    @Test
    public void testValidateCard_NullExpiryDate_ReturnsFalse() {
        CardPayment payment = new CardPayment(
            "4111111111111111",
            "John Doe",
            null,               // Null expiry date
            "123",
            "user123",
            "100.00"
        );
        assertFalse("Null expiry date should fail validation", payment.validateCard());
    }
}
