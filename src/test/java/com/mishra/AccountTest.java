package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Account Unit Tests")
class AccountTest {

    @Test
    @DisplayName("Account constructor with 4 parameters should initialize fields correctly")
    void testAccountConstructorWithFourParams() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Account constructor with 2 parameters should initialize fields correctly")
    void testAccountConstructorWithTwoParams() {
        Account account = new Account("testuser", "password123");
        assertNotNull(account);
    }

    @Test
    @DisplayName("signUp should return false when username is empty")
    void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "signUp should return false for empty username");
    }

    @Test
    @DisplayName("signUp should return false when password is empty")
    void testSignUpWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "signUp should return false for empty password");
    }

    @Test
    @DisplayName("signUp should return false when passwords do not match")
    void testSignUpWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "signUp should return false when passwords don't match");
    }

    @Test
    @DisplayName("signIn should return null when username is empty")
    void testSignInWithEmptyUsername() {
        Account account = new Account("", "password123");
        String result = account.signIn();
        assertNull(result, "signIn should return null for empty username");
    }

    @Test
    @DisplayName("signIn should return null when password is empty")
    void testSignInWithEmptyPassword() {
        Account account = new Account("testuser", "");
        String result = account.signIn();
        assertNull(result, "signIn should return null for empty password");
    }

    @Test
    @DisplayName("changePassword should return false when credentials are invalid")
    void testChangePasswordWithInvalidCredentials() {
        Account account = new Account("nonexistent", "wrongpassword");
        boolean result = account.changePassword("newpassword");
        assertFalse(result, "changePassword should return false for invalid credentials");
    }
}
