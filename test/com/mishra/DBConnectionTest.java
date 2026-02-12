package com.mishra;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.sql.*;
import java.util.Vector;
import org.junit.Test;

public class DBConnectionTest {

    @Test
    public void testConstructor() {
        DBConnection dbConn = new DBConnection();
        assertNotNull("DBConnection should be created successfully", dbConn);
    }

    @Test
    public void testGetNextRowWithVarchar() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);

        when(mockRsmd.getColumnCount()).thenReturn(2);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.VARCHAR);
        when(mockRsmd.getColumnType(2)).thenReturn(Types.VARCHAR);
        when(mockRs.getString(1)).thenReturn("value1");
        when(mockRs.getString(2)).thenReturn("value2");

        DBConnection dbConn = new DBConnection();
        Vector row = dbConn.getNextRow(mockRs, mockRsmd);

        assertNotNull("Row should not be null", row);
        assertEquals("Row should have 2 elements", 2, row.size());
        assertEquals("First element should be 'value1'", "value1", row.get(0));
        assertEquals("Second element should be 'value2'", "value2", row.get(1));
    }

    @Test
    public void testGetNextRowWithInteger() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);

        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.INTEGER);
        when(mockRs.getLong(1)).thenReturn(42L);

        DBConnection dbConn = new DBConnection();
        Vector row = dbConn.getNextRow(mockRs, mockRsmd);

        assertNotNull("Row should not be null", row);
        assertEquals("Row should have 1 element", 1, row.size());
        assertEquals("Element should be 42", 42L, row.get(0));
    }

    @Test
    public void testGetNextRowWithDouble() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);

        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.DOUBLE);
        when(mockRs.getDouble(1)).thenReturn(99.99);

        DBConnection dbConn = new DBConnection();
        Vector row = dbConn.getNextRow(mockRs, mockRsmd);

        assertNotNull("Row should not be null", row);
        assertEquals("Row should have 1 element", 1, row.size());
        assertEquals("Element should be 99.99", 99.99, row.get(0));
    }

    @Test
    public void testGetNextRowWithFloat() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);

        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.FLOAT);
        when(mockRs.getFloat(1)).thenReturn(3.14f);

        DBConnection dbConn = new DBConnection();
        Vector row = dbConn.getNextRow(mockRs, mockRsmd);

        assertNotNull("Row should not be null", row);
        assertEquals("Row should have 1 element", 1, row.size());
        assertEquals("Element should be 3.14", 3.14f, row.get(0));
    }

    @Test
    public void testGetNextRowWithLongVarchar() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);

        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.LONGVARCHAR);
        when(mockRs.getString(1)).thenReturn("long text value");

        DBConnection dbConn = new DBConnection();
        Vector row = dbConn.getNextRow(mockRs, mockRsmd);

        assertNotNull("Row should not be null", row);
        assertEquals("Row should have 1 element", 1, row.size());
        assertEquals("Element should be 'long text value'", "long text value", row.get(0));
    }

    @Test
    public void testGetNextRowWithMixedTypes() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);

        when(mockRsmd.getColumnCount()).thenReturn(3);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.VARCHAR);
        when(mockRsmd.getColumnType(2)).thenReturn(Types.INTEGER);
        when(mockRsmd.getColumnType(3)).thenReturn(Types.FLOAT);
        when(mockRs.getString(1)).thenReturn("test");
        when(mockRs.getLong(2)).thenReturn(100L);
        when(mockRs.getFloat(3)).thenReturn(9.99f);

        DBConnection dbConn = new DBConnection();
        Vector row = dbConn.getNextRow(mockRs, mockRsmd);

        assertNotNull("Row should not be null", row);
        assertEquals("Row should have 3 elements", 3, row.size());
        assertEquals("First element should be 'test'", "test", row.get(0));
        assertEquals("Second element should be 100", 100L, row.get(1));
        assertEquals("Third element should be 9.99", 9.99f, row.get(2));
    }
}
