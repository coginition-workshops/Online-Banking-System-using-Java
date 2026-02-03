package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AccountAdditionalTest {
    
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
    @DisplayName("Test signup with hyphen in name")
    void testSignUpWithHyphenInName() {
        Account account = new Account("specialuser", "pass123", "pass123", "John Smith-Jones");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with hyphen in name");
    }
    
    @Test
    @DisplayName("Test signup with long username")
    void testSignUpWithLongUsername() {
        String longUsername = "a".repeat(45);
        Account account = new Account(longUsername, "password", "password", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with long username");
    }
    
    @Test
    @DisplayName("Test signin returns correct name after signup")
    void testSignInReturnsCorrectName() {
        Account signUpAccount = new Account("nametest", "pass123", "pass123", "Jane Smith");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("nametest", "pass123");
        String name = signInAccount.signIn();
        assertEquals("Jane Smith", name, "Sign in should return the correct customer name");
    }
    
    @Test
    @DisplayName("Test multiple signups with different users")
    void testMultipleSignups() {
        Account account1 = new Account("user1", "pass1", "pass1", "User One");
        Account account2 = new Account("user2", "pass2", "pass2", "User Two");
        Account account3 = new Account("user3", "pass3", "pass3", "User Three");
        
        assertTrue(account1.signUp(), "First signup should succeed");
        assertTrue(account2.signUp(), "Second signup should succeed");
        assertTrue(account3.signUp(), "Third signup should succeed");
    }
    
    @Test
    @DisplayName("Test signin after password change")
    void testSignInAfterPasswordChange() {
        Account signUpAccount = new Account("pwdchangeuser", "oldpass", "oldpass", "Test User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account changeAccount = new Account("pwdchangeuser", "oldpass");
        assertTrue(changeAccount.changePassword("newpass"), "Password change should succeed");
        
        Account oldPassAccount = new Account("pwdchangeuser", "oldpass");
        assertNull(oldPassAccount.signIn(), "Sign in with old password should fail");
        
        Account newPassAccount = new Account("pwdchangeuser", "newpass");
        assertEquals("Test User", newPassAccount.signIn(), "Sign in with new password should succeed");
    }
    
    @Test
    @DisplayName("Test signup with whitespace in fields")
    void testSignUpWithWhitespace() {
        Account account = new Account("whitespace user", "pass word", "pass word", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with whitespace");
    }
    
    @Test
    @DisplayName("Test signin with case sensitive username")
    void testSignInCaseSensitive() {
        Account signUpAccount = new Account("CaseSensitive", "password", "password", "Test User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");
        
        Account signInAccount = new Account("CaseSensitive", "password");
        assertNotNull(signInAccount.signIn(), "Sign in with exact case should succeed");
    }
}
