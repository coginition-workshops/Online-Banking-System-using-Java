package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AccountTest {
    
    @BeforeAll
    static void setUpDatabase() throws Exception {
        TestDatabaseSetup.initializeDatabase();
        DBConnection.setTestConnection(
            "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer",
            "sa",
            ""
        );
    }
    
    @BeforeEach
    void clearData() throws Exception {
        TestDatabaseSetup.clearAllTables();
    }
    
    @AfterAll
    static void tearDown() {
        DBConnection.clearTestConnection();
    }
    
    @Test
    @Order(1)
    @DisplayName("Test successful user signup with valid credentials")
    void testSignUpSuccess() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with valid credentials");
    }
    
    @Test
    @Order(2)
    @DisplayName("Test signup fails with empty username")
    void testSignUpFailsWithEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty username");
    }
    
    @Test
    @Order(3)
    @DisplayName("Test signup fails with empty password")
    void testSignUpFailsWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with empty password");
    }
    
    @Test
    @Order(4)
    @DisplayName("Test signup fails with mismatched passwords")
    void testSignUpFailsWithMismatchedPasswords() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail with mismatched passwords");
    }
    
    @Test
    @Order(5)
    @DisplayName("Test signup fails with duplicate username")
    void testSignUpFailsWithDuplicateUsername() {
        Account account1 = new Account("duplicateuser", "password123", "password123", "Test User 1");
        assertTrue(account1.signUp(), "First signup should succeed");
        
        Account account2 = new Account("duplicateuser", "password456", "password456", "Test User 2");
        boolean result = account2.signUp();
        assertFalse(result, "Sign up should fail with duplicate username");
    }
    
    @Test
    @Order(6)
    @DisplayName("Test successful sign in with valid credentials")
    void testSignInSuccess() {
        Account signUpAccount = new Account("loginuser", "password123", "password123", "Login User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("loginuser", "password123");
        String customerName = signInAccount.signIn();
        assertEquals("Login User", customerName, "Sign in should return customer name");
    }
    
    @Test
    @Order(7)
    @DisplayName("Test sign in fails with wrong password")
    void testSignInFailsWithWrongPassword() {
        Account signUpAccount = new Account("wrongpassuser", "correctpassword", "correctpassword", "Test User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("wrongpassuser", "wrongpassword");
        String customerName = signInAccount.signIn();
        assertNull(customerName, "Sign in should return null for wrong password");
    }
    
    @Test
    @Order(8)
    @DisplayName("Test sign in fails with non-existent user")
    void testSignInFailsWithNonExistentUser() {
        Account signInAccount = new Account("nonexistentuser", "password123");
        String customerName = signInAccount.signIn();
        assertNull(customerName, "Sign in should return null for non-existent user");
    }
    
    @Test
    @Order(9)
    @DisplayName("Test sign in fails with empty username")
    void testSignInFailsWithEmptyUsername() {
        Account signInAccount = new Account("", "password123");
        String customerName = signInAccount.signIn();
        assertNull(customerName, "Sign in should return null for empty username");
    }
    
    @Test
    @Order(10)
    @DisplayName("Test sign in fails with empty password")
    void testSignInFailsWithEmptyPassword() {
        Account signUpAccount = new Account("emptypassuser", "password123", "password123", "Test User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("emptypassuser", "");
        String customerName = signInAccount.signIn();
        assertNull(customerName, "Sign in should return null for empty password");
    }
    
    @Test
    @Order(11)
    @DisplayName("Test successful password change")
    void testChangePasswordSuccess() {
        Account signUpAccount = new Account("changepassuser", "oldpassword", "oldpassword", "Test User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account changePassAccount = new Account("changepassuser", "oldpassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertTrue(result, "Password change should succeed");
        
        Account verifyAccount = new Account("changepassuser", "newpassword");
        String customerName = verifyAccount.signIn();
        assertEquals("Test User", customerName, "Sign in with new password should succeed");
    }
    
    @Test
    @Order(12)
    @DisplayName("Test password change fails with wrong current password")
    void testChangePasswordFailsWithWrongPassword() {
        Account signUpAccount = new Account("wrongcurrentpass", "correctpassword", "correctpassword", "Test User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account changePassAccount = new Account("wrongcurrentpass", "wrongpassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertFalse(result, "Password change should fail with wrong current password");
    }
    
    @Test
    @Order(13)
    @DisplayName("Test password change fails for non-existent user")
    void testChangePasswordFailsForNonExistentUser() {
        Account changePassAccount = new Account("nonexistentuser", "anypassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertFalse(result, "Password change should fail for non-existent user");
    }
    
    @Test
    @Order(14)
    @DisplayName("Test constructor with four parameters")
    void testFourParameterConstructor() {
        Account account = new Account("user", "pass", "pass", "Name");
        assertNotNull(account, "Account should be created with four parameters");
    }
    
    @Test
    @Order(15)
    @DisplayName("Test constructor with two parameters")
    void testTwoParameterConstructor() {
        Account account = new Account("user", "pass");
        assertNotNull(account, "Account should be created with two parameters");
    }
}
