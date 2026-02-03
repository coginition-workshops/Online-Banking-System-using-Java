package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest extends BaseTest {

    @Test
    @DisplayName("Test Account constructor with 4 parameters")
    public void testAccountConstructorFourParams() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        assertEquals("testuser", account.getUsername());
        assertEquals("password123", account.getPassword());
        assertEquals("Test User", account.getName());
    }

    @Test
    @DisplayName("Test Account constructor with 2 parameters")
    public void testAccountConstructorTwoParams() {
        Account account = new Account("testuser", "password123");
        assertEquals("testuser", account.getUsername());
        assertEquals("password123", account.getPassword());
    }

    @Test
    @DisplayName("Test successful sign up with valid credentials")
    public void testSignUpSuccess() throws Exception {
        Account account = new Account("newuser", "pass123", "pass123", "New User");
        boolean result = account.signUp();
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM Account WHERE Username = 'newuser'");
        assertTrue(rs.next());
        assertEquals("newuser", rs.getString("Username"));
        assertEquals("pass123", rs.getString("Password"));
        assertEquals("New User", rs.getString("Name"));
        stmt.close();
    }

    @Test
    @DisplayName("Test sign up fails with empty username")
    public void testSignUpFailsEmptyUsername() {
        Account account = new Account("", "pass123", "pass123", "Test User");
        boolean result = account.signUp();
        assertFalse(result);
    }

    @Test
    @DisplayName("Test sign up fails with empty password")
    public void testSignUpFailsEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result);
    }

    @Test
    @DisplayName("Test sign up fails with mismatched passwords")
    public void testSignUpFailsMismatchedPasswords() {
        Account account = new Account("testuser", "pass123", "pass456", "Test User");
        boolean result = account.signUp();
        assertFalse(result);
    }

    @Test
    @DisplayName("Test sign up fails with existing username")
    public void testSignUpFailsExistingUsername() throws Exception {
        insertTestAccount("existinguser", "pass123", "Existing User");
        
        Account account = new Account("existinguser", "newpass", "newpass", "New User");
        boolean result = account.signUp();
        assertFalse(result);
    }

    @Test
    @DisplayName("Test successful sign in with valid credentials")
    public void testSignInSuccess() throws Exception {
        insertTestAccount("testuser", "pass123", "Test User");
        
        Account account = new Account("testuser", "pass123");
        String name = account.signIn();
        assertEquals("Test User", name);
    }

    @Test
    @DisplayName("Test sign in fails with invalid credentials")
    public void testSignInFailsInvalidCredentials() throws Exception {
        insertTestAccount("testuser", "pass123", "Test User");
        
        Account account = new Account("testuser", "wrongpass");
        String name = account.signIn();
        assertNull(name);
    }

    @Test
    @DisplayName("Test sign in fails with empty username")
    public void testSignInFailsEmptyUsername() {
        Account account = new Account("", "pass123");
        String name = account.signIn();
        assertNull(name);
    }

    @Test
    @DisplayName("Test sign in fails with empty password")
    public void testSignInFailsEmptyPassword() {
        Account account = new Account("testuser", "");
        String name = account.signIn();
        assertNull(name);
    }

    @Test
    @DisplayName("Test sign in fails with non-existent user")
    public void testSignInFailsNonExistentUser() {
        Account account = new Account("nonexistent", "pass123");
        String name = account.signIn();
        assertNull(name);
    }

    @Test
    @DisplayName("Test successful password change")
    public void testChangePasswordSuccess() throws Exception {
        insertTestAccount("testuser", "oldpass", "Test User");
        
        Account account = new Account("testuser", "oldpass");
        boolean result = account.changePassword("newpass");
        assertTrue(result);
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT Password FROM Account WHERE Username = 'testuser'");
        assertTrue(rs.next());
        assertEquals("newpass", rs.getString("Password"));
        stmt.close();
    }

    @Test
    @DisplayName("Test password change fails with wrong current password")
    public void testChangePasswordFailsWrongPassword() throws Exception {
        insertTestAccount("testuser", "correctpass", "Test User");
        
        Account account = new Account("testuser", "wrongpass");
        boolean result = account.changePassword("newpass");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test password change fails with non-existent user")
    public void testChangePasswordFailsNonExistentUser() {
        Account account = new Account("nonexistent", "pass123");
        boolean result = account.changePassword("newpass");
        assertFalse(result);
    }

    @Test
    @DisplayName("Test multiple sign ups with different users")
    public void testMultipleSignUps() throws Exception {
        Account account1 = new Account("user1", "pass1", "pass1", "User One");
        Account account2 = new Account("user2", "pass2", "pass2", "User Two");
        
        assertTrue(account1.signUp());
        assertTrue(account2.signUp());
        
        Statement stmt = testConnection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Account");
        assertTrue(rs.next());
        assertEquals(2, rs.getInt(1));
        stmt.close();
    }

    @Test
    @DisplayName("Test sign in after sign up")
    public void testSignInAfterSignUp() {
        Account signUpAccount = new Account("newuser", "pass123", "pass123", "New User");
        assertTrue(signUpAccount.signUp());
        
        Account signInAccount = new Account("newuser", "pass123");
        String name = signInAccount.signIn();
        assertEquals("New User", name);
    }

    @Test
    @DisplayName("Test password change with empty new password")
    public void testChangePasswordEmptyNewPassword() throws Exception {
        insertTestAccount("testuser", "oldpass", "Test User");
        
        Account account = new Account("testuser", "oldpass");
        boolean result = account.changePassword("");
        assertTrue(result);
    }

    @Test
    @DisplayName("Test sign up with special characters in username")
    public void testSignUpSpecialCharacters() {
        Account account = new Account("user_123", "pass123", "pass123", "Test User");
        boolean result = account.signUp();
        assertTrue(result);
    }
}
