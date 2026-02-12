package com.mishra;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.sql.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

public class AccountTest {

    private Connection mockConn;
    private Statement mockStmt;
    private ResultSet mockRslt;

    @Before
    public void setUp() throws Exception {
        mockConn = mock(Connection.class);
        mockStmt = mock(Statement.class);
        mockRslt = mock(ResultSet.class);
        when(mockConn.createStatement()).thenReturn(mockStmt);
    }

    @Test
    public void testSignUpSuccess() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Account account = new Account("testuser", "pass123", "pass123", "Test User");
            boolean result = account.signUp();
            assertTrue("Sign up should succeed with valid inputs", result);
        }
    }

    @Test
    public void testSignUpFailsWhenUsernameExists() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Account account = new Account("existinguser", "pass123", "pass123", "Test User");
            boolean result = account.signUp();
            assertFalse("Sign up should fail when username already exists", result);
        }
    }

    @Test
    public void testSignUpFailsWithEmptyUsername() {
        Account account = new Account("", "pass123", "pass123", "Test User");
        boolean result = account.signUp();
        assertFalse("Sign up should fail with empty username", result);
    }

    @Test
    public void testSignUpFailsWithEmptyPassword() {
        Account account = new Account("testuser", "", "", "Test User");
        boolean result = account.signUp();
        assertFalse("Sign up should fail with empty password", result);
    }

    @Test
    public void testSignUpFailsWithMismatchedPasswords() {
        Account account = new Account("testuser", "pass123", "pass456", "Test User");
        boolean result = account.signUp();
        assertFalse("Sign up should fail when passwords don't match", result);
    }

    @Test
    public void testSignInSuccess() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true);
        when(mockRslt.getString(1)).thenReturn("Test User");

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Account account = new Account("testuser", "pass123");
            String name = account.signIn();
            assertEquals("Sign in should return customer name", "Test User", name);
        }
    }

    @Test
    public void testSignInFailsWithWrongCredentials() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Account account = new Account("testuser", "wrongpass");
            String name = account.signIn();
            assertNull("Sign in should return null for invalid credentials", name);
        }
    }

    @Test
    public void testSignInFailsWithEmptyUsername() {
        Account account = new Account("", "pass123");
        String name = account.signIn();
        assertNull("Sign in should return null for empty username", name);
    }

    @Test
    public void testSignInFailsWithEmptyPassword() {
        Account account = new Account("testuser", "");
        String name = account.signIn();
        assertNull("Sign in should return null for empty password", name);
    }

    @Test
    public void testChangePasswordSuccess() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Account account = new Account("testuser", "oldpass");
            boolean result = account.changePassword("newpass");
            assertTrue("Change password should succeed with valid credentials", result);
        }
    }

    @Test
    public void testChangePasswordFailsWithWrongCurrentPassword() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Account account = new Account("testuser", "wrongpass");
            boolean result = account.changePassword("newpass");
            assertFalse("Change password should fail with wrong current password", result);
        }
    }
}
