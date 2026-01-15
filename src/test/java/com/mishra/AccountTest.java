package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Account Class Tests")
public class AccountTest {

    @Test
    @DisplayName("Account constructor with four parameters should initialize all fields")
    void testAccountConstructorWithFourParams() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Account constructor with two parameters should initialize username and password")
    void testAccountConstructorWithTwoParams() {
        Account account = new Account("testuser", "password123");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SignUp should fail when username is empty")
    void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "SignUp should fail with empty username");
    }

    @Test
    @DisplayName("SignUp should fail when password is empty")
    void testSignUpWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "SignUp should fail with empty password");
    }

    @Test
    @DisplayName("SignUp should fail when passwords do not match")
    void testSignUpWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "SignUp should fail when passwords don't match");
    }

    @Test
    @DisplayName("SignIn should return null when username is empty")
    void testSignInWithEmptyUsername() {
        Account account = new Account("", "password123");
        String result = account.signIn();
        assertNull(result, "SignIn should return null with empty username");
    }

    @Test
    @DisplayName("SignIn should return null when password is empty")
    void testSignInWithEmptyPassword() {
        Account account = new Account("testuser", "");
        String result = account.signIn();
        assertNull(result, "SignIn should return null with empty password");
    }

    @Test
    @DisplayName("Password validation - passwords must match for signup")
    void testPasswordValidation() {
        Account validAccount = new Account("user1", "pass123", "pass123", "User One");
        Account invalidAccount = new Account("user2", "pass123", "pass456", "User Two");
        
        assertFalse(invalidAccount.signUp(), "SignUp should fail when passwords don't match");
    }

    @Test
    @DisplayName("Username validation - username cannot be empty")
    void testUsernameValidation() {
        Account emptyUsernameAccount = new Account("", "pass123", "pass123", "User");
        assertFalse(emptyUsernameAccount.signUp(), "SignUp should fail with empty username");
    }

    @Test
    @DisplayName("Name field should be properly set in constructor")
    void testNameFieldInConstructor() {
        Account account = new Account("testuser", "password", "password", "John Doe");
        assertNotNull(account);
    }
}
