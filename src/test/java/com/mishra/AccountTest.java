package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Account Test Suite")
class AccountTest extends BaseTest {
    
    @BeforeEach
    void setUp() throws Exception {
        clearAllTables();
    }
    
    @Test
    @DisplayName("Constructor with 4 parameters should initialize all fields")
    void testConstructorWithFourParams() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("Constructor with 2 parameters should initialize username and password")
    void testConstructorWithTwoParams() {
        Account account = new Account("testuser", "password123");
        assertNotNull(account);
    }
    
    @Test
    @DisplayName("signUp should succeed with valid credentials")
    void testSignUpSuccess() {
        Account account = new Account("newuser", "password123", "password123", "New User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with valid credentials");
    }
    
    @Test
    @DisplayName("signUp should fail with empty username")
    void testSignUpFailsWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty username");
    }
    
    @Test
    @DisplayName("signUp should fail with empty password")
    void testSignUpFailsWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty password");
    }
    
    @Test
    @DisplayName("signUp should fail when passwords do not match")
    void testSignUpFailsWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail when passwords don't match");
    }
    
    @Test
    @DisplayName("signUp should fail for duplicate username")
    void testSignUpFailsForDuplicateUsername() {
        Account account1 = new Account("duplicateuser", "password123", "password123", "User One");
        assertTrue(account1.signUp(), "First sign up should succeed");
        
        Account account2 = new Account("duplicateuser", "password456", "password456", "User Two");
        assertFalse(account2.signUp(), "Second sign up with same username should fail");
    }
    
    @Test
    @DisplayName("signIn should succeed with valid credentials")
    void testSignInSuccess() {
        Account signUpAccount = new Account("loginuser", "password123", "password123", "Login User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("loginuser", "password123");
        String customerName = signInAccount.signIn();
        assertEquals("Login User", customerName, "Sign in should return customer name");
    }
    
    @Test
    @DisplayName("signIn should fail with wrong password")
    void testSignInFailsWithWrongPassword() {
        Account signUpAccount = new Account("testlogin", "correctpassword", "correctpassword", "Test Login");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("testlogin", "wrongpassword");
        String customerName = signInAccount.signIn();
        assertNull(customerName, "Sign in should return null for wrong password");
    }
    
    @Test
    @DisplayName("signIn should fail with non-existent username")
    void testSignInFailsWithNonExistentUser() {
        Account account = new Account("nonexistentuser", "password123");
        String customerName = account.signIn();
        assertNull(customerName, "Sign in should return null for non-existent user");
    }
    
    @Test
    @DisplayName("signIn should fail with empty username")
    void testSignInFailsWithEmptyUsername() {
        Account account = new Account("", "password123");
        String customerName = account.signIn();
        assertNull(customerName, "Sign in should return null for empty username");
    }
    
    @Test
    @DisplayName("signIn should fail with empty password")
    void testSignInFailsWithEmptyPassword() {
        Account account = new Account("testuser", "");
        String customerName = account.signIn();
        assertNull(customerName, "Sign in should return null for empty password");
    }
    
    @Test
    @DisplayName("changePassword should succeed with valid credentials")
    void testChangePasswordSuccess() {
        Account signUpAccount = new Account("changepassuser", "oldpassword", "oldpassword", "Change Pass User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account changePassAccount = new Account("changepassuser", "oldpassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertTrue(result, "Change password should succeed");
        
        Account verifyAccount = new Account("changepassuser", "newpassword");
        String customerName = verifyAccount.signIn();
        assertEquals("Change Pass User", customerName, "Should be able to sign in with new password");
    }
    
    @Test
    @DisplayName("changePassword should fail with wrong current password")
    void testChangePasswordFailsWithWrongCurrentPassword() {
        Account signUpAccount = new Account("changepassuser2", "correctpassword", "correctpassword", "User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account changePassAccount = new Account("changepassuser2", "wrongpassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertFalse(result, "Change password should fail with wrong current password");
    }
    
    @Test
    @DisplayName("changePassword should fail for non-existent user")
    void testChangePasswordFailsForNonExistentUser() {
        Account account = new Account("nonexistent", "password");
        boolean result = account.changePassword("newpassword");
        assertFalse(result, "Change password should fail for non-existent user");
    }
    
    @Test
    @DisplayName("Multiple successful signups with different users")
    void testMultipleSignups() {
        for (int i = 1; i <= 5; i++) {
            Account account = new Account("user" + i, "pass" + i, "pass" + i, "User " + i);
            assertTrue(account.signUp(), "User " + i + " signup should succeed");
        }
    }
    
    @Test
    @DisplayName("signIn after successful signup should work")
    void testSignInAfterSignup() {
        Account signUp = new Account("testuser1", "testpass1", "testpass1", "Test User 1");
        assertTrue(signUp.signUp(), "Signup should succeed");
        
        Account signIn = new Account("testuser1", "testpass1");
        String name = signIn.signIn();
        assertEquals("Test User 1", name, "Should return correct name");
    }
    
    @Test
    @DisplayName("changePassword then signIn with new password")
    void testChangePasswordThenSignIn() {
        Account signUp = new Account("changeuser", "oldpass", "oldpass", "Change User");
        assertTrue(signUp.signUp(), "Signup should succeed");
        
        Account change = new Account("changeuser", "oldpass");
        assertTrue(change.changePassword("newpass"), "Password change should succeed");
        
        Account signInOld = new Account("changeuser", "oldpass");
        assertNull(signInOld.signIn(), "Old password should not work");
        
        Account signInNew = new Account("changeuser", "newpass");
        assertEquals("Change User", signInNew.signIn(), "New password should work");
    }
    
    @Test
    @DisplayName("signUp with special characters in username")
    void testSignUpSpecialChars() {
        Account account = new Account("user_test", "pass123", "pass123", "Special User");
        assertTrue(account.signUp(), "Signup with underscore should succeed");
    }
    
    @Test
    @DisplayName("signUp with long username")
    void testSignUpLongUsername() {
        Account account = new Account("verylongusernametest", "password", "password", "Long User");
        assertTrue(account.signUp(), "Signup with long username should succeed");
    }
}
