package com.mishra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Account Entity Tests")
class AccountTest {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
        config.setDriverClassName("org.h2.Driver");
        config.setMaximumPoolSize(5);
        testDataSource = new HikariDataSource(config);

        DBConnection.initializeDataSourceForTesting(testDataSource);

        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS Account (" +
                    "Username VARCHAR(255) PRIMARY KEY, " +
                    "Password VARCHAR(255), " +
                    "Name VARCHAR(255))");
        }
    }

    @AfterAll
    static void tearDownDatabase() {
        if (testDataSource != null && !testDataSource.isClosed()) {
            testDataSource.close();
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Account");
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Account");
        }
    }

    @Test
    @DisplayName("Should successfully sign up a new user")
    void testSignUpSuccess() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed for new user");
    }

    @Test
    @DisplayName("Should fail sign up when username already exists")
    void testSignUpDuplicateUsername() {
        Account account1 = new Account("duplicateuser", "password123", "password123", "User One");
        assertTrue(account1.signUp(), "First sign up should succeed");

        Account account2 = new Account("duplicateuser", "password456", "password456", "User Two");
        assertFalse(account2.signUp(), "Sign up should fail for duplicate username");
    }

    @Test
    @DisplayName("Should fail sign up when passwords do not match")
    void testSignUpPasswordMismatch() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail when passwords don't match");
    }

    @Test
    @DisplayName("Should fail sign up when username is empty")
    void testSignUpEmptyUsername() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail for empty username");
    }

    @Test
    @DisplayName("Should fail sign up when password is empty")
    void testSignUpEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse(result, "Sign up should fail for empty password");
    }

    @Test
    @DisplayName("Should successfully sign in with valid credentials")
    void testSignInSuccess() {
        Account signUpAccount = new Account("loginuser", "password123", "password123", "Login User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");

        Account signInAccount = new Account("loginuser", "password123");
        String name = signInAccount.signIn();
        assertEquals("Login User", name, "Sign in should return correct name");
    }

    @Test
    @DisplayName("Should fail sign in with invalid password")
    void testSignInInvalidPassword() {
        Account signUpAccount = new Account("loginuser2", "password123", "password123", "Login User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");

        Account signInAccount = new Account("loginuser2", "wrongpassword");
        String name = signInAccount.signIn();
        assertEquals("", name, "Sign in should return empty string for invalid password");
    }

    @Test
    @DisplayName("Should fail sign in with non-existent username")
    void testSignInNonExistentUser() {
        Account signInAccount = new Account("nonexistent", "password123");
        String name = signInAccount.signIn();
        assertEquals("", name, "Sign in should return empty string for non-existent user");
    }

    @Test
    @DisplayName("Should fail sign in with empty username")
    void testSignInEmptyUsername() {
        Account signInAccount = new Account("", "password123");
        String name = signInAccount.signIn();
        assertEquals("", name, "Sign in should return empty string for empty username");
    }

    @Test
    @DisplayName("Should fail sign in with empty password")
    void testSignInEmptyPassword() {
        Account signInAccount = new Account("testuser", "");
        String name = signInAccount.signIn();
        assertEquals("", name, "Sign in should return empty string for empty password");
    }

    @Test
    @DisplayName("Should successfully change password with valid credentials")
    void testChangePasswordSuccess() {
        Account signUpAccount = new Account("changepassuser", "oldpassword", "oldpassword", "Change Pass User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");

        Account changePassAccount = new Account("changepassuser", "oldpassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertTrue(result, "Password change should succeed");

        Account verifyAccount = new Account("changepassuser", "newpassword");
        String name = verifyAccount.signIn();
        assertEquals("Change Pass User", name, "Should be able to sign in with new password");
    }

    @Test
    @DisplayName("Should fail change password with invalid current password")
    void testChangePasswordInvalidCurrentPassword() {
        Account signUpAccount = new Account("changepassuser2", "correctpassword", "correctpassword", "User");
        assertTrue(signUpAccount.signUp(), "Sign up should succeed");

        Account changePassAccount = new Account("changepassuser2", "wrongpassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertFalse(result, "Password change should fail with invalid current password");
    }

    @Test
    @DisplayName("Should fail change password for non-existent user")
    void testChangePasswordNonExistentUser() {
        Account changePassAccount = new Account("nonexistentuser", "anypassword");
        boolean result = changePassAccount.changePassword("newpassword");
        assertFalse(result, "Password change should fail for non-existent user");
    }

    @Test
    @DisplayName("Should handle SQL injection attempt in username")
    void testSqlInjectionInUsername() {
        Account account = new Account("'; DROP TABLE Account; --", "password", "password", "Hacker");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed even with special characters (properly escaped)");

        Account signInAccount = new Account("'; DROP TABLE Account; --", "password");
        String name = signInAccount.signIn();
        assertEquals("Hacker", name, "Should be able to sign in with special characters in username");
    }

    @Test
    @DisplayName("Should handle SQL injection attempt in password")
    void testSqlInjectionInPassword() {
        Account account = new Account("normaluser", "' OR '1'='1", "' OR '1'='1", "Normal User");
        boolean result = account.signUp();
        assertTrue(result, "Sign up should succeed with special characters in password");

        Account signInAccount = new Account("normaluser", "' OR '1'='1");
        String name = signInAccount.signIn();
        assertEquals("Normal User", name, "Should be able to sign in with special characters in password");
    }

    @Test
    @DisplayName("Should return correct username from getter")
    void testGetUsername() {
        Account account = new Account("testuser", "password");
        assertEquals("testuser", account.getUsername());
    }

    @Test
    @DisplayName("Should return correct name after sign in")
    void testGetNameAfterSignIn() {
        Account signUpAccount = new Account("nameuser", "password", "password", "Full Name");
        signUpAccount.signUp();

        Account signInAccount = new Account("nameuser", "password");
        signInAccount.signIn();
        assertEquals("Full Name", signInAccount.getName());
    }
}
