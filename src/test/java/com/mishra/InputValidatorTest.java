package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for InputValidator class.
 * Tests input validation for security.
 */
class InputValidatorTest {

    @Test
    @DisplayName("Should validate correct username")
    void testValidUsername() {
        assertTrue(InputValidator.isValidUsername("john_doe123"));
        assertTrue(InputValidator.isValidUsername("user"));
        assertTrue(InputValidator.isValidUsername("test_user_name"));
    }

    @Test
    @DisplayName("Should reject invalid username")
    void testInvalidUsername() {
        assertFalse(InputValidator.isValidUsername(null));
        assertFalse(InputValidator.isValidUsername(""));
        assertFalse(InputValidator.isValidUsername("ab"));
        assertFalse(InputValidator.isValidUsername("user@domain"));
        assertFalse(InputValidator.isValidUsername("user name"));
    }

    @Test
    @DisplayName("Should validate correct password")
    void testValidPassword() {
        assertTrue(InputValidator.isValidPassword("password123"));
        assertTrue(InputValidator.isValidPassword("12345678"));
    }

    @Test
    @DisplayName("Should reject invalid password")
    void testInvalidPassword() {
        assertFalse(InputValidator.isValidPassword(null));
        assertFalse(InputValidator.isValidPassword("short"));
        assertFalse(InputValidator.isValidPassword("1234567"));
    }

    @Test
    @DisplayName("Should validate correct account number")
    void testValidAccountNumber() {
        assertTrue(InputValidator.isValidAccountNumber("12345"));
        assertTrue(InputValidator.isValidAccountNumber("ACC001"));
        assertTrue(InputValidator.isValidAccountNumber("a1b2c3"));
    }

    @Test
    @DisplayName("Should reject invalid account number")
    void testInvalidAccountNumber() {
        assertFalse(InputValidator.isValidAccountNumber(null));
        assertFalse(InputValidator.isValidAccountNumber(""));
        assertFalse(InputValidator.isValidAccountNumber("acc-001"));
        assertFalse(InputValidator.isValidAccountNumber("acc 001"));
    }

    @Test
    @DisplayName("Should validate correct name")
    void testValidName() {
        assertTrue(InputValidator.isValidName("John Doe"));
        assertTrue(InputValidator.isValidName("Mary O'Brien"));
        assertTrue(InputValidator.isValidName("Jean-Pierre"));
    }

    @Test
    @DisplayName("Should reject invalid name")
    void testInvalidName() {
        assertFalse(InputValidator.isValidName(null));
        assertFalse(InputValidator.isValidName(""));
        assertFalse(InputValidator.isValidName("John123"));
        assertFalse(InputValidator.isValidName("John@Doe"));
    }

    @Test
    @DisplayName("Should validate correct amount")
    void testValidAmount() {
        assertTrue(InputValidator.isValidAmount(100.0f));
        assertTrue(InputValidator.isValidAmount(0.01f));
        assertTrue(InputValidator.isValidAmount(999999999.0f));
    }

    @Test
    @DisplayName("Should reject invalid amount")
    void testInvalidAmount() {
        assertFalse(InputValidator.isValidAmount(0));
        assertFalse(InputValidator.isValidAmount(-100.0f));
        assertFalse(InputValidator.isValidAmount(2000000000.0f));
    }

    @Test
    @DisplayName("Should parse valid amount string")
    void testParseAmountValid() {
        assertEquals(100.0f, InputValidator.parseAmount("100.0"), 0.01);
        assertEquals(50.5f, InputValidator.parseAmount("50.5"), 0.01);
    }

    @Test
    @DisplayName("Should return -1 for invalid amount string")
    void testParseAmountInvalid() {
        assertEquals(-1, InputValidator.parseAmount(null));
        assertEquals(-1, InputValidator.parseAmount(""));
        assertEquals(-1, InputValidator.parseAmount("abc"));
        assertEquals(-1, InputValidator.parseAmount("-100"));
    }

    @Test
    @DisplayName("Should sanitize input correctly")
    void testSanitize() {
        assertEquals("test", InputValidator.sanitize("  test  "));
        assertEquals("", InputValidator.sanitize(null));
        assertEquals("hello", InputValidator.sanitize("hello"));
    }

    @Test
    @DisplayName("Should reject SQL injection attempts in username")
    void testSQLInjectionUsername() {
        assertFalse(InputValidator.isValidUsername("' OR '1'='1"));
        assertFalse(InputValidator.isValidUsername("admin'--"));
        assertFalse(InputValidator.isValidUsername("1; DROP TABLE users;--"));
    }

    @Test
    @DisplayName("Should reject SQL injection attempts in account number")
    void testSQLInjectionAccountNumber() {
        assertFalse(InputValidator.isValidAccountNumber("1; DROP TABLE accounts;--"));
        assertFalse(InputValidator.isValidAccountNumber("' UNION SELECT * FROM users--"));
    }
}
