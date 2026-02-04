package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Types;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("DBConnection Class Tests")
class DBConnectionTest {

    private DBConnection dbConnection;

    @BeforeEach
    void setUp() {
        dbConnection = new DBConnection();
    }

    @Test
    @DisplayName("Constructor should initialize DBConnection object")
    void testConstructor() {
        DBConnection connection = new DBConnection();
        assertNotNull(connection);
    }

    @Test
    @DisplayName("openConn should return null when database is unavailable")
    void testOpenConnWhenDatabaseUnavailable() {
        Connection conn = dbConnection.openConn();
        assertNull(conn);
    }

    @Test
    @DisplayName("closeConn should handle null connection gracefully")
    void testCloseConnWithNullConnection() {
        assertDoesNotThrow(() -> dbConnection.closeConn());
    }

    @Test
    @DisplayName("Multiple DBConnection instances should be independent")
    void testMultipleInstancesIndependence() {
        DBConnection conn1 = new DBConnection();
        DBConnection conn2 = new DBConnection();
        
        assertNotNull(conn1);
        assertNotNull(conn2);
        assertNotSame(conn1, conn2);
    }

    @Test
    @DisplayName("getNextRow should handle VARCHAR type correctly")
    void testGetNextRowWithVarchar() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.VARCHAR);
        when(mockRs.getString(1)).thenReturn("testValue");
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("testValue", result.get(0));
    }

    @Test
    @DisplayName("getNextRow should handle LONGVARCHAR type correctly")
    void testGetNextRowWithLongVarchar() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.LONGVARCHAR);
        when(mockRs.getString(1)).thenReturn("longTextValue");
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("longTextValue", result.get(0));
    }

    @Test
    @DisplayName("getNextRow should handle INTEGER type correctly")
    void testGetNextRowWithInteger() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.INTEGER);
        when(mockRs.getLong(1)).thenReturn(12345L);
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(12345L, result.get(0));
    }

    @Test
    @DisplayName("getNextRow should handle DOUBLE type correctly")
    void testGetNextRowWithDouble() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.DOUBLE);
        when(mockRs.getDouble(1)).thenReturn(123.45);
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(123.45, result.get(0));
    }

    @Test
    @DisplayName("getNextRow should handle FLOAT type correctly")
    void testGetNextRowWithFloat() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.FLOAT);
        when(mockRs.getFloat(1)).thenReturn(123.45f);
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(123.45f, result.get(0));
    }

    @Test
    @DisplayName("getNextRow should handle multiple columns")
    void testGetNextRowWithMultipleColumns() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(3);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.VARCHAR);
        when(mockRsmd.getColumnType(2)).thenReturn(Types.INTEGER);
        when(mockRsmd.getColumnType(3)).thenReturn(Types.DOUBLE);
        when(mockRs.getString(1)).thenReturn("name");
        when(mockRs.getLong(2)).thenReturn(100L);
        when(mockRs.getDouble(3)).thenReturn(99.99);
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("name", result.get(0));
        assertEquals(100L, result.get(1));
        assertEquals(99.99, result.get(2));
    }

    @Test
    @DisplayName("getNextRow should return empty vector for zero columns")
    void testGetNextRowWithZeroColumns() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(0);
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getNextRow should handle unknown type by not adding to vector")
    void testGetNextRowWithUnknownType() throws Exception {
        ResultSet mockRs = mock(ResultSet.class);
        ResultSetMetaData mockRsmd = mock(ResultSetMetaData.class);
        
        when(mockRsmd.getColumnCount()).thenReturn(1);
        when(mockRsmd.getColumnType(1)).thenReturn(Types.BLOB);
        when(mockRsmd.getColumnTypeName(1)).thenReturn("BLOB");
        
        Vector result = dbConnection.getNextRow(mockRs, mockRsmd);
        
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("openConn and closeConn sequence should not throw exception")
    void testOpenAndCloseSequence() {
        DBConnection conn = new DBConnection();
        conn.openConn();
        assertDoesNotThrow(() -> conn.closeConn());
    }
}
