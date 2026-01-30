package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PasswordUtils class.
 * Tests BCrypt password hashing and verification.
 */
class PasswordUtilsTest {

    @Test
    @DisplayName("Should hash password successfully")
    void testHashPassword() {
        String password = "testPassword123";
        String hash = PasswordUtils.hashPassword(password);
        
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2"));
        assertNotEquals(password, hash);
    }

    @Test
    @DisplayName("Should verify correct password")
    void testVerifyPasswordCorrect() {
        String password = "testPassword123";
        String hash = PasswordUtils.hashPassword(password);
        
        assertTrue(PasswordUtils.verifyPassword(password, hash));
    }

    @Test
    @DisplayName("Should reject incorrect password")
    void testVerifyPasswordIncorrect() {
        String password = "testPassword123";
        String wrongPassword = "wrongPassword";
        String hash = PasswordUtils.hashPassword(password);
        
        assertFalse(PasswordUtils.verifyPassword(wrongPassword, hash));
    }

    @Test
    @DisplayName("Should throw exception for null password")
    void testHashPasswordNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            PasswordUtils.hashPassword(null);
        });
    }

    @Test
    @DisplayName("Should throw exception for empty password")
    void testHashPasswordEmpty() {
        assertThrows(IllegalArgumentException.class, () -> {
            PasswordUtils.hashPassword("");
        });
    }

    @Test
    @DisplayName("Should return false for null password verification")
    void testVerifyPasswordNullPassword() {
        String hash = PasswordUtils.hashPassword("test");
        assertFalse(PasswordUtils.verifyPassword(null, hash));
    }

    @Test
    @DisplayName("Should return false for null hash verification")
    void testVerifyPasswordNullHash() {
        assertFalse(PasswordUtils.verifyPassword("test", null));
    }

    @Test
    @DisplayName("Should identify BCrypt hash correctly")
    void testIsBCryptHash() {
        String hash = PasswordUtils.hashPassword("test");
        assertTrue(PasswordUtils.isBCryptHash(hash));
    }

    @Test
    @DisplayName("Should identify non-BCrypt string")
    void testIsBCryptHashPlaintext() {
        assertFalse(PasswordUtils.isBCryptHash("plaintext"));
    }

    @Test
    @DisplayName("Should handle null in isBCryptHash")
    void testIsBCryptHashNull() {
        assertFalse(PasswordUtils.isBCryptHash(null));
    }

    @Test
    @DisplayName("Should handle short string in isBCryptHash")
    void testIsBCryptHashShort() {
        assertFalse(PasswordUtils.isBCryptHash("abc"));
    }
}
