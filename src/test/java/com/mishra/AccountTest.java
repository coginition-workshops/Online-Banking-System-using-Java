package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AccountTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_account;DB_CLOSE_DELAY=-1";

    @BeforeAll
    void setupDatabase() {
        DBConnection.setTestMode(TEST_DB_URL);
    }

    @BeforeEach
    void cleanDatabase() {
        try {
            DBConnection db = new DBConnection();
            Connection conn = db.openConn();
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("DELETE FROM Account");
            stmt.close();
            db.closeConn();
        } catch (Exception e) {
            fail("Failed to clean database: " + e.getMessage());
        }
    }

    @AfterAll
    void tearDown() {
        DBConnection.resetTestMode();
    }

    @Test
    @DisplayName("Sign up with valid credentials should succeed")
    void testSignUpWithValidCredentials() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with valid credentials");
    }

    @Test
    @DisplayName("Sign up with empty username should fail")
    void testSignUpWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty username");
    }

    @Test
    @DisplayName("Sign up with empty password should fail")
    void testSignUpWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty password");
    }

    @Test
    @DisplayName("Sign up with mismatched passwords should fail")
    void testSignUpWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with mismatched passwords");
    }

    @Test
    @DisplayName("Sign up with duplicate username should fail")
    void testSignUpWithDuplicateUsername() {
        Account account1 = new Account("testuser", "password123", "password123", "Test User 1");
        Account account2 = new Account("testuser", "password456", "password456", "Test User 2");
        
        assertTrue(account1.signUp(), "First sign up should succeed");
        assertFalse(account2.signUp(), "Second sign up with same username should fail");
    }

    @Test
    @DisplayName("Sign in with valid credentials should return name")
    void testSignInWithValidCredentials() {
        Account signUpAccount = new Account("testuser", "password123", "password123", "Test User");
        signUpAccount.signUp();
        
        Account signInAccount = new Account("testuser", "password123");
        String name = signInAccount.signIn();
        assertEquals("Test User", name, "Sign in should return the user's name");
    }

    @Test
    @DisplayName("Sign in with invalid password should return null")
    void testSignInWithInvalidPassword() {
        Account signUpAccount = new Account("testuser", "password123", "password123", "Test User");
        signUpAccount.signUp();
        
        Account signInAccount = new Account("testuser", "wrongpassword");
        String name = signInAccount.signIn();
        assertNull(name, "Sign in with wrong password should return null");
    }

    @Test
    @DisplayName("Sign in with non-existent username should return null")
    void testSignInWithNonExistentUsername() {
        Account signInAccount = new Account("nonexistent", "password123");
        String name = signInAccount.signIn();
        assertNull(name, "Sign in with non-existent username should return null");
    }

    @Test
    @DisplayName("Sign in with empty username should return null")
    void testSignInWithEmptyUsername() {
        Account signInAccount = new Account("", "password123");
        String name = signInAccount.signIn();
        assertNull(name, "Sign in with empty username should return null");
    }

    @Test
    @DisplayName("Sign in with empty password should return null")
    void testSignInWithEmptyPassword() {
        Account signUpAccount = new Account("testuser", "password123", "password123", "Test User");
        signUpAccount.signUp();
        
        Account signInAccount = new Account("testuser", "");
        String name = signInAccount.signIn();
        assertNull(name, "Sign in with empty password should return null");
    }

    @Test
    @DisplayName("Change password with valid credentials should succeed")
    void testChangePasswordWithValidCredentials() {
        Account signUpAccount = new Account("testuser", "password123", "password123", "Test User");
        signUpAccount.signUp();
        
        Account changePassAccount = new Account("testuser", "password123");
        boolean result = changePassAccount.changePassword("newpassword456");
        assertTrue(result, "Change password should succeed with valid credentials");
        
        Account verifyAccount = new Account("testuser", "newpassword456");
        String name = verifyAccount.signIn();
        assertEquals("Test User", name, "Should be able to sign in with new password");
    }

    @Test
    @DisplayName("Change password with invalid current password should fail")
    void testChangePasswordWithInvalidCurrentPassword() {
        Account signUpAccount = new Account("testuser", "password123", "password123", "Test User");
        signUpAccount.signUp();
        
        Account changePassAccount = new Account("testuser", "wrongpassword");
        boolean result = changePassAccount.changePassword("newpassword456");
        assertFalse(result, "Change password should fail with invalid current password");
    }

    @Test
    @DisplayName("Change password for non-existent user should fail")
    void testChangePasswordForNonExistentUser() {
        Account changePassAccount = new Account("nonexistent", "password123");
        boolean result = changePassAccount.changePassword("newpassword456");
        assertFalse(result, "Change password should fail for non-existent user");
    }

    @Test
    @DisplayName("Sign up with only empty password1 should fail")
    void testSignUpWithEmptyPassword1Only() {
        Account account = new Account("testuser", "password123", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty password1");
    }

    @Test
    @DisplayName("Sign up with special characters in username should succeed")
    void testSignUpWithSpecialCharactersInUsername() {
        Account account = new Account("test_user123", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with special characters in username");
    }

    @Test
    @DisplayName("Sign in after password change should work with new password")
    void testSignInAfterPasswordChange() {
        Account signUpAccount = new Account("testuser", "oldpassword", "oldpassword", "Test User");
        signUpAccount.signUp();
        
        Account changePassAccount = new Account("testuser", "oldpassword");
        changePassAccount.changePassword("newpassword");
        
        Account signInOld = new Account("testuser", "oldpassword");
        String nameOld = signInOld.signIn();
        assertNull(nameOld, "Sign in with old password should fail");
        
        Account signInNew = new Account("testuser", "newpassword");
        String nameNew = signInNew.signIn();
        assertEquals("Test User", nameNew, "Sign in with new password should succeed");
    }

    @Test
    @DisplayName("Multiple sign up attempts with same username should all fail after first")
    void testMultipleSignUpAttemptsSameUsername() {
        Account account1 = new Account("testuser", "pass1", "pass1", "User 1");
        Account account2 = new Account("testuser", "pass2", "pass2", "User 2");
        Account account3 = new Account("testuser", "pass3", "pass3", "User 3");
        
        assertTrue(account1.signUp(), "First sign up should succeed");
        assertFalse(account2.signUp(), "Second sign up should fail");
        assertFalse(account3.signUp(), "Third sign up should fail");
    }

    @Test
    @DisplayName("Sign in with correct username but wrong password should return null")
    void testSignInCorrectUsernameWrongPassword() {
        Account signUpAccount = new Account("testuser", "correctpassword", "correctpassword", "Test User");
        signUpAccount.signUp();
        
        Account signInAccount = new Account("testuser", "wrongpassword");
        String name = signInAccount.signIn();
        assertNull(name, "Sign in with wrong password should return null");
    }

    @Test
    @DisplayName("Change password multiple times should work")
    void testChangePasswordMultipleTimes() {
        Account signUpAccount = new Account("testuser", "password1", "password1", "Test User");
        signUpAccount.signUp();
        
        Account change1 = new Account("testuser", "password1");
        assertTrue(change1.changePassword("password2"), "First password change should succeed");
        
        Account change2 = new Account("testuser", "password2");
        assertTrue(change2.changePassword("password3"), "Second password change should succeed");
        
        Account signIn = new Account("testuser", "password3");
        assertEquals("Test User", signIn.signIn(), "Sign in with final password should succeed");
    }

    @Test
    @DisplayName("Sign up with long username should succeed")
    void testSignUpWithLongUsername() {
        String longUsername = "verylongusernamethatismorethantwentycharacters";
        Account account = new Account(longUsername, "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up with long username should succeed");
    }

    @Test
    @DisplayName("Sign up with long password should succeed")
    void testSignUpWithLongPassword() {
        String longPassword = "verylongpasswordthatismorethantwentycharacters";
        Account account = new Account("testuser", longPassword, longPassword, "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up with long password should succeed");
    }

    @Test
    @DisplayName("Sign up with normal name should succeed")
    void testSignUpWithNormalName() {
        String name = "John Doe";
        Account account = new Account("testuser", "password123", "password123", name);
        boolean result = account.signUp();
        assertTrue(result, "Sign up with normal name should succeed");
        
        Account signIn = new Account("testuser", "password123");
        assertEquals(name, signIn.signIn(), "Sign in should return the name");
    }
}
