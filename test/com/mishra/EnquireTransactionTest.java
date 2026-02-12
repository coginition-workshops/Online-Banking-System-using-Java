package com.mishra;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.sql.*;
import java.util.Vector;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;

public class EnquireTransactionTest {

    private Connection mockConn;
    private Statement mockStmt;
    private ResultSet mockRslt;
    private ResultSetMetaData mockRsmd;

    @Before
    public void setUp() throws Exception {
        mockConn = mock(Connection.class);
        mockStmt = mock(Statement.class);
        mockRslt = mock(ResultSet.class);
        mockRsmd = mock(ResultSetMetaData.class);
        when(mockConn.createStatement()).thenReturn(mockStmt);
    }

    @Test
    public void testFetchTransactionReturnsData() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(true).thenReturn(false);
        when(mockRslt.getMetaData()).thenReturn(mockRsmd);
        when(mockRsmd.getColumnCount()).thenReturn(8);
        when(mockRsmd.getColumnName(anyInt())).thenReturn("Column");
        when(mockRsmd.getColumnType(anyInt())).thenReturn(Types.VARCHAR);
        when(mockRslt.getString(anyInt())).thenReturn("testValue");

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                    when(mock.getNextRow(any(ResultSet.class), any(ResultSetMetaData.class)))
                        .thenReturn(new Vector() {{ add("1234"); add("100.00"); add("10:30:00"); add("2024-01-15"); add("CHK001"); add("SAV001"); add("Transfer"); add("user1"); }});
                })) {
            EnquireTransaction enquiry = new EnquireTransaction();
            Vector[] result = enquiry.FetchTransaction("user1", "2024-01-01", "2024-01-31");
            assertNotNull("Result should not be null", result);
            assertEquals("Result should have 2 vectors", 2, result.length);
            assertNotNull("Column names vector should not be null", result[0]);
            assertNotNull("Rows vector should not be null", result[1]);
        }
    }

    @Test
    public void testFetchTransactionWithEmptyStartDate() throws Exception {
        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            EnquireTransaction enquiry = new EnquireTransaction();
            Vector[] result = enquiry.FetchTransaction("user1", "", "2024-01-31");
            assertNotNull("Result should not be null", result);
            assertEquals("Result should have 2 vectors", 2, result.length);
        }
    }

    @Test
    public void testFetchTransactionWithEmptyEndDate() throws Exception {
        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            EnquireTransaction enquiry = new EnquireTransaction();
            Vector[] result = enquiry.FetchTransaction("user1", "2024-01-01", "");
            assertNotNull("Result should not be null", result);
            assertEquals("Result should have 2 vectors", 2, result.length);
        }
    }

    @Test
    public void testFetchTransactionColumnNamesPopulated() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);
        when(mockRslt.getMetaData()).thenReturn(mockRsmd);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            EnquireTransaction enquiry = new EnquireTransaction();
            Vector[] result = enquiry.FetchTransaction("user1", "2024-01-01", "2024-01-31");
            assertNotNull("Column names should not be null", result[0]);
            assertTrue("Column names should contain standard headers",
                result[0].contains("Trans_Number"));
        }
    }

    @Test
    public void testFetchTransactionReturnsEmptyForNoMatch() throws Exception {
        when(mockStmt.executeQuery(anyString())).thenReturn(mockRslt);
        when(mockRslt.next()).thenReturn(false);
        when(mockRslt.getMetaData()).thenReturn(mockRsmd);

        try (MockedConstruction<DBConnection> mocked =
                mockConstruction(DBConnection.class, (mock, context) -> {
                    when(mock.openConn()).thenReturn(mockConn);
                })) {
            EnquireTransaction enquiry = new EnquireTransaction();
            Vector[] result = enquiry.FetchTransaction("user1", "2099-01-01", "2099-12-31");
            assertNotNull("Result should not be null", result);
            assertNotNull("Rows should not be null", result[1]);
            assertTrue("Rows should be empty for no matching transactions",
                result[1].isEmpty());
        }
    }
}
