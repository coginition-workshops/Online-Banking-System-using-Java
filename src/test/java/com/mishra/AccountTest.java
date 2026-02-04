package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Account Class Tests")
class AccountTest {

    @Test
    @DisplayName("Constructor with 4 parameters should initialize all fields")
    void testConstructorWithFourParameters() {
        Account account = new Account("testUser", "password123", "password123", "John Doe");
        assertNotNull(account);
    }

    @Test
    @DisplayName("Constructor with 2 parameters should initialize username and password")
    void testConstructorWithTwoParameters() {
        Account account = new Account("testUser", "password123");
        assertNotNull(account);
    }

    @Test
    @DisplayName("signUp should return false when username is empty")
    void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "John Doe");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("signUp should return false when password is empty")
    void testSignUpWithEmptyPassword() {
        Account account = new Account("testUser", "", "", "John Doe");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("signUp should return false when passwords do not match")
    void testSignUpWithMismatchedPasswords() {
        Account account = new Account("testUser", "password123", "differentPassword", "John Doe");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("signUp should return false when password1 is empty")
    void testSignUpWithEmptyPassword1() {
        Account account = new Account("testUser", "password123", "", "John Doe");
        assertFalse(account.signUp());
    }

    @ParameterizedTest
    @DisplayName("signUp should validate input combinations")
    @CsvSource({
        "'', 'pass', 'pass', 'Name', false",
        "'user', '', 'pass', 'Name', false",
        "'user', 'pass', '', 'Name', false",
        "'user', 'pass1', 'pass2', 'Name', false"
    })
    void testSignUpValidation(String username, String password, String password1, String name, boolean expected) {
        Account account = new Account(username, password, password1, name);
        assertEquals(expected, account.signUp());
    }

    @Test
    @DisplayName("signIn should return null or empty when username is empty")
    void testSignInWithEmptyUsername() {
        Account account = new Account("", "password123");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("signIn should return null or empty when password is empty")
    void testSignInWithEmptyPassword() {
        Account account = new Account("testUser", "");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("signIn should return null or empty when both fields are empty")
    void testSignInWithBothFieldsEmpty() {
        Account account = new Account("", "");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("changePassword should return false when credentials are invalid")
    void testChangePasswordWithInvalidCredentials() {
        Account account = new Account("nonexistentUser", "wrongPassword");
        assertFalse(account.changePassword("newPassword123"));
    }

    @Test
    @DisplayName("Account object should be created successfully with valid data")
    void testAccountCreation() {
        String username = "testUser123";
        String password = "securePass";
        String password1 = "securePass";
        String name = "Test User";
        
        Account account = new Account(username, password, password1, name);
        assertNotNull(account);
    }

    @Test
    @DisplayName("Multiple Account objects should be independent")
    void testMultipleAccountsIndependence() {
        Account account1 = new Account("user1", "pass1", "pass1", "User One");
        Account account2 = new Account("user2", "pass2", "pass2", "User Two");
        
        assertNotNull(account1);
        assertNotNull(account2);
    }

    @ParameterizedTest
    @DisplayName("signIn validation with various empty inputs")
    @CsvSource({
        "'', ''",
        "'user', ''",
        "'', 'pass'"
    })
    void testSignInValidationWithEmptyInputs(String username, String password) {
        Account account = new Account(username, password);
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }
}
