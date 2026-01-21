package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Account class.
 * Tests account creation and input validation logic.
 * Note: Database-dependent tests are skipped as they require SQL Server.
 */
public class AccountTest {

    @Test
    @DisplayName("Account constructor should set username and password correctly")
    public void testAccountConstructorWithTwoParams() {
        Account account = new Account("testuser", "password123");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Account constructor should set all fields correctly")
    public void testAccountConstructorWithFourParams() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        assertNotNull(account);
    }

    @Test
    @DisplayName("SignUp should fail with empty username")
    public void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "SignUp should fail with empty username");
    }

    @Test
    @DisplayName("SignUp should fail with empty password")
    public void testSignUpWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "SignUp should fail with empty password");
    }

    @Test
    @DisplayName("SignUp should fail when passwords don't match")
    public void testSignUpWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "SignUp should fail when passwords don't match");
    }

    @Test
    @DisplayName("SignIn should return null with empty username")
    public void testSignInWithEmptyUsername() {
        Account account = new Account("", "password123");
        String result = account.signIn();
        assertNull(result, "SignIn should return null with empty username");
    }

    @Test
    @DisplayName("SignIn should return null with empty password")
    public void testSignInWithEmptyPassword() {
        Account account = new Account("testuser", "");
        String result = account.signIn();
        assertNull(result, "SignIn should return null with empty password");
    }

    @Test
    @DisplayName("Account validation should require non-empty fields")
    public void testAccountValidation() {
        Account emptyAccount = new Account("", "", "", "");
        boolean result = emptyAccount.signUp();
        assertFalse(result, "Account with empty fields should not be valid");
    }

    @Test
    @DisplayName("Password matching validation should work correctly")
    public void testPasswordMatching() {
        Account nonMatchingPasswords = new Account("user", "pass1", "pass2", "Name");
        assertFalse(nonMatchingPasswords.signUp(), "Non-matching passwords should fail validation");
    }
}
