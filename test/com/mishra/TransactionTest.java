package com.mishra;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.sql.*;
import java.util.Vector;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

public class TransactionTest {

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
    public void testRecordTransactionReturnsTransactionNumber() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Transaction txn = new Transaction("Checking", "Savings", "user1", "100.00", "Transfer");
            String txnNumber = txn.recordTransaction();
            assertNotNull("Transaction number should not be null", txnNumber);
            assertFalse("Transaction number should not be empty", txnNumber.isEmpty());
        }
    }

    @Test
    public void testRecordTransactionWithDepositType() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Transaction txn = new Transaction("Checking", "N/A", "user1", "500.00", "Deposit");
            String txnNumber = txn.recordTransaction();
            assertNotNull("Transaction number should be generated for deposit", txnNumber);
            verify(mockStmt).executeUpdate(anyString());
        }
    }

    @Test
    public void testSearchTransactionReturnsResults() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getString("TransactionNumber")).thenReturn("1234");
        when(mockRslt.getString("TransactionAmount")).thenReturn("100.00");
        when(mockRslt.getString("TransactionType")).thenReturn("Deposit");
        when(mockRslt.getString("TransactionTime")).thenReturn("10:30:00");
        when(mockRslt.getString("TransactionDate")).thenReturn("2024-01-15");
        when(mockRslt.getString("FromAccount")).thenReturn("CHK001");
        when(mockRslt.getString("ToAccount")).thenReturn("SAV001");

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Transaction txn = new Transaction("2024-01-01", "2024-01-31");
            Vector results = txn.searchTransaction("user1");
            assertNotNull("Search results should not be null", results);
            assertEquals("Should return 1 transaction", 1, results.size());
        }
    }

    @Test
    public void testSearchTransactionWithEmptyDateRange() throws Exception {
        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Transaction txn = new Transaction("", "");
            Vector results = txn.searchTransaction("user1");
            assertNotNull("Results should not be null even with empty dates", results);
            assertTrue("Should return empty results for empty date range", results.isEmpty());
        }
    }

    @Test
    public void testSearchTransactionReturnsEmptyForNoMatch() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            Transaction txn = new Transaction("2099-01-01", "2099-12-31");
            Vector results = txn.searchTransaction("user1");
            assertNotNull("Results should not be null", results);
            assertTrue("Should return empty results for no matching transactions", results.isEmpty());
        }
    }

    @Test
    public void testConstructorWithThreeParams() {
        Transaction txn = new Transaction("Checking", "user1", "250.00");
        assertNotNull("Transaction should be created with 3 params", txn);
    }

    @Test
    public void testConstructorWithFiveParams() {
        Transaction txn = new Transaction("Checking", "Savings", "user1", "100.00", "Transfer");
        assertNotNull("Transaction should be created with 5 params", txn);
    }
}
