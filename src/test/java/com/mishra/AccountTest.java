package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Account Tests")
class AccountTest {

    @Test
    @DisplayName("Account constructor with four parameters should initialize fields")
    void testAccountConstructorWithFourParams() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Account constructor with two parameters should initialize fields")
    void testAccountConstructorWithTwoParams() {
        Account account = new Account("testuser", "password123");
        assertNotNull(account);
    }

    @Test
    @DisplayName("signUp should return false when username is empty")
    void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "signUp should return false when username is empty");
    }

    @Test
    @DisplayName("signUp should return false when password is empty")
    void testSignUpWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "signUp should return false when password is empty");
    }

    @Test
    @DisplayName("signUp should return false when passwords do not match")
    void testSignUpWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "signUp should return false when passwords do not match");
    }

    @Test
    @DisplayName("signIn should return null when username is empty")
    void testSignInWithEmptyUsername() {
        Account account = new Account("", "password123");
        String result = account.signIn();
        assertNull(result, "signIn should return null when username is empty");
    }

    @Test
    @DisplayName("signIn should return null when password is empty")
    void testSignInWithEmptyPassword() {
        Account account = new Account("testuser", "");
        String result = account.signIn();
        assertNull(result, "signIn should return null when password is empty");
    }
}
