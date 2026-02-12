package com.mishra;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.sql.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

public class SavingAccountTest {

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
    public void testOpenAccountSuccess() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.00");
            boolean result = account.openAcct();
            assertTrue("Opening a new saving account should succeed", result);
        }
    }

    @Test
    public void testOpenAccountFailsWhenAccountExists() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "1000.00");
            boolean result = account.openAcct();
            assertFalse("Opening a duplicate saving account should fail", result);
        }
    }

    @Test
    public void testGetBalance() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getFloat(1)).thenReturn(1500.0f);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001");
            float balance = account.getBalance();
            assertEquals("Balance should be 1500.0", 1500.0f, balance, 0.01f);
        }
    }

    @Test
    public void testGetBalanceWithAccountNumber() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getFloat(1)).thenReturn(2000.0f);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001");
            float balance = account.getBalance("SAV002");
            assertEquals("Balance should be 2000.0", 2000.0f, balance, 0.01f);
        }
    }

    @Test
    public void testGetAccountNumber() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getString("SavingAccountNumber")).thenReturn("SAV001");

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount();
            String accNo = account.getAccno("user1");
            assertEquals("Account number should be SAV001", "SAV001", accNo);
        }
    }

    @Test
    public void testDepositSuccess() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getFloat(1)).thenReturn(1000.0f);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "500.00");
            boolean result = account.deposit("user1");
            assertTrue("Deposit should succeed", result);
            verify(mockStmt).executeUpdate(anyString());
        }
    }

    @Test
    public void testWithdrawSuccess() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getFloat(1)).thenReturn(1000.0f);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "300.00");
            boolean result = account.Withdraw("user1");
            assertTrue("Withdraw should succeed when balance >= amount", result);
            verify(mockStmt).executeUpdate(anyString());
        }
    }

    @Test
    public void testWithdrawFailsWithInsufficientBalance() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getFloat(1)).thenReturn(100.0f);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            SavingAccount account = new SavingAccount("SAV001", "John Doe", "user1", "500.00");
            boolean result = account.Withdraw("user1");
            assertTrue("Withdraw returns true (done flag) even if balance < amount", result);
            verify(mockStmt, never()).executeUpdate(anyString());
        }
    }
}
