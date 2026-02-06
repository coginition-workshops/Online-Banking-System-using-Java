package com.mishra;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Account Tests")
class AccountTest {
    
    @BeforeAll
    static void setupDatabase() throws SQLException {
        TestDatabaseSetup.initializeDatabase();
    }
    
    @BeforeEach
    void resetData() throws SQLException {
        TestDatabaseSetup.resetDatabase();
    }
    
    @Test
    @DisplayName("signUp should create account with valid data")
    void signUp_withValidData_shouldCreateAccount() {
        Account account = new Account("testuser", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("signUp should fail with empty username")
    void signUp_withEmptyUsername_shouldFail() {
        Account account = new Account("", "password123", "password123", "Test User");
        boolean result = account.signUp();
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("signUp should fail with empty password")
    void signUp_withEmptyPassword_shouldFail() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("signUp should fail with password mismatch")
    void signUp_withPasswordMismatch_shouldFail() {
        Account account = new Account("testuser", "password123", "differentpassword", "Test User");
        boolean result = account.signUp();
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("signUp should fail with duplicate username")
    void signUp_withDuplicateUsername_shouldFail() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)")) {
            pstmt.setString(1, "existinguser");
            pstmt.setString(2, "password");
            pstmt.setString(3, "Existing User");
            pstmt.executeUpdate();
        }
        
        Account account = new Account("existinguser", "newpassword", "newpassword", "New User");
        boolean result = account.signUp();
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("signIn should return name for valid credentials")
    void signIn_withValidCredentials_shouldReturnName() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)")) {
            pstmt.setString(1, "testuser");
            pstmt.setString(2, "password123");
            pstmt.setString(3, "Test User");
            pstmt.executeUpdate();
        }
        
        Account account = new Account("testuser", "password123");
        String name = account.signIn();
        assertThat(name).isEqualTo("Test User");
    }
    
    @Test
    @DisplayName("signIn should return null for invalid credentials")
    void signIn_withInvalidCredentials_shouldReturnNull() {
        Account account = new Account("nonexistent", "wrongpassword");
        String name = account.signIn();
        assertThat(name).isNull();
    }
    
    @Test
    @DisplayName("signIn should fail with empty username")
    void signIn_withEmptyUsername_shouldReturnNull() {
        Account account = new Account("", "password123");
        String name = account.signIn();
        assertThat(name).isNull();
    }
    
    @Test
    @DisplayName("signIn should fail with empty password")
    void signIn_withEmptyPassword_shouldReturnNull() {
        Account account = new Account("testuser", "");
        String name = account.signIn();
        assertThat(name).isNull();
    }
    
    @Test
    @DisplayName("changePassword should update password for valid user")
    void changePassword_withValidUser_shouldUpdatePassword() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 "INSERT INTO Account(Username, Password, Name) VALUES (?, ?, ?)")) {
            pstmt.setString(1, "testuser");
            pstmt.setString(2, "oldpassword");
            pstmt.setString(3, "Test User");
            pstmt.executeUpdate();
        }
        
        Account account = new Account("testuser", "oldpassword");
        boolean result = account.changePassword("newpassword");
        assertThat(result).isTrue();
        
        Account verifyAccount = new Account("testuser", "newpassword");
        String name = verifyAccount.signIn();
        assertThat(name).isEqualTo("Test User");
    }
    
    @Test
    @DisplayName("changePassword should fail for invalid credentials")
    void changePassword_withInvalidCredentials_shouldFail() {
        Account account = new Account("nonexistent", "wrongpassword");
        boolean result = account.changePassword("newpassword");
        assertThat(result).isFalse();
    }
}
