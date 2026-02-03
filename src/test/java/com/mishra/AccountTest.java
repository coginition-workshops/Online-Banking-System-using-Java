package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

@DisplayName("Account Class Tests")
class AccountTest {

    @Test
    @DisplayName("Constructor with 4 parameters should set all fields correctly")
    void testConstructorWithFourParameters() throws Exception {
        String username = "testUser";
        String password = "testPass";
        String password1 = "testPass";
        String name = "Test Name";

        Account account = new Account(username, password, password1, name);

        assertEquals(username, getPrivateField(account, "Username"));
        assertEquals(password, getPrivateField(account, "Password"));
        assertEquals(password1, getPrivateField(account, "Password1"));
        assertEquals(name, getPrivateField(account, "Name"));
    }

    @Test
    @DisplayName("Constructor with 2 parameters should set username and password")
    void testConstructorWithTwoParameters() throws Exception {
        String username = "testUser";
        String password = "testPass";

        Account account = new Account(username, password);

        assertEquals(username, getPrivateField(account, "Username"));
        assertEquals(password, getPrivateField(account, "Password"));
    }

    @Test
    @DisplayName("signUp should return false when username is empty")
    void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password", "password", "Test Name");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("signUp should return false when password is empty")
    void testSignUpWithEmptyPassword() {
        Account account = new Account("username", "", "", "Test Name");
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("signUp should return false when passwords do not match")
    void testSignUpWithMismatchedPasswords() {
        Account account = new Account("username", "password1", "password2", "Test Name");
        assertFalse(account.signUp());
    }

    @ParameterizedTest
    @DisplayName("signUp validation should fail for invalid inputs")
    @CsvSource({
        "'', password, password, Name",
        "username, '', '', Name",
        "username, pass1, pass2, Name"
    })
    void testSignUpValidation(String username, String password, String password1, String name) {
        Account account = new Account(username, password, password1, name);
        assertFalse(account.signUp());
    }

    @Test
    @DisplayName("signIn should return null or empty when username is empty")
    void testSignInWithEmptyUsername() {
        Account account = new Account("", "password");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("signIn should return null or empty when password is empty")
    void testSignInWithEmptyPassword() {
        Account account = new Account("username", "");
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @ParameterizedTest
    @DisplayName("signIn validation should fail for empty credentials")
    @CsvSource({
        "'', password",
        "username, ''"
    })
    void testSignInValidation(String username, String password) {
        Account account = new Account(username, password);
        String result = account.signIn();
        assertTrue(result == null || result.isEmpty());
    }

    @Test
    @DisplayName("Account object should be created successfully")
    void testAccountCreation() {
        assertDoesNotThrow(() -> new Account("user", "pass", "pass", "Name"));
        assertDoesNotThrow(() -> new Account("user", "pass"));
    }

    @Test
    @DisplayName("Multiple Account instances should be independent")
    void testMultipleAccountInstances() throws Exception {
        Account account1 = new Account("user1", "pass1", "pass1", "Name1");
        Account account2 = new Account("user2", "pass2", "pass2", "Name2");

        assertNotEquals(getPrivateField(account1, "Username"), getPrivateField(account2, "Username"));
        assertNotEquals(getPrivateField(account1, "Password"), getPrivateField(account2, "Password"));
        assertNotEquals(getPrivateField(account1, "Name"), getPrivateField(account2, "Name"));
    }

    private Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field field = obj.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }
}
