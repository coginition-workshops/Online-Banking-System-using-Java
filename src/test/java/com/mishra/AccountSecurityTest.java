package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Security tests for Account class.
 * Tests SQL injection prevention and password security.
 */
class AccountSecurityTest {

    @Test
    @DisplayName("Should reject SQL injection in username during sign-up")
    void testSignUpWithSQLInjectionUsername() {
        Account account = new Account("' OR '1'='1", "password123", "password123", "Test User");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("Should reject SQL injection in username during sign-in")
    void testSignInWithSQLInjectionUsername() {
        Account account = new Account("' OR '1'='1", "password");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("Should reject empty username during sign-up")
    void testSignUpEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("Should reject empty password during sign-up")
    void testSignUpEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("Should reject mismatched passwords during sign-up")
    void testSignUpMismatchedPasswords() {
        Account account = new Account("testuser", "password1", "password2", "Test User");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("Should reject empty credentials during sign-in")
    void testSignInEmptyCredentials() {
        Account account = new Account("", "");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("Should reject null password during sign-in")
    void testSignInNullPassword() {
        Account account = new Account("testuser", null);
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("Should reject SQL injection with DROP TABLE")
    void testSignInSQLInjectionDropTable() {
        Account account = new Account("admin'; DROP TABLE Account;--", "password");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("Should reject SQL injection with UNION SELECT")
    void testSignInSQLInjectionUnionSelect() {
        Account account = new Account("' UNION SELECT * FROM Account--", "password");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("Should reject empty new password during password change")
    void testChangePasswordEmpty() {
        Account account = new Account("testuser", "oldpassword");
        assertFalse(account.changePassword(""));
    }

    @Test
    @DisplayName("Should reject null new password during password change")
    void testChangePasswordNull() {
        Account account = new Account("testuser", "oldpassword");
        assertFalse(account.changePassword(null));
    }
}
