package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.Vector;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DBConnectionTest {

    private static final String TEST_DB_URL = "jdbc:h2:mem:testdb_dbconn;DB_CLOSE_DELAY=-1";

    @BeforeAll
    void setupDatabase() {
        DBConnection.setTestMode(TEST_DB_URL);
    }

    @AfterAll
    void tearDown() {
        DBConnection.resetTestMode();
    }

    @Test
    @DisplayName("Open connection should return valid connection")
    void testOpenConnection() {
        DBConnection db = new DBConnection();
        Connection conn = db.openConn();
        
        assertNotNull(conn, "Connection should not be null");
        db.closeConn();
    }

    @Test
    @DisplayName("Close connection should not throw exception")
    void testCloseConnection() {
        DBConnection db = new DBConnection();
        db.openConn();
        
        assertDoesNotThrow(() -> db.closeConn(), "Close connection should not throw exception");
    }

    @Test
    @DisplayName("Database tables should be initialized")
    void testDatabaseTablesInitialized() throws Exception {
        DBConnection db = new DBConnection();
        Connection conn = db.openConn();
        
        Statement stmt = conn.createStatement();
        
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'ACCOUNT'");
        rs.next();
        assertEquals(1, rs.getInt(1), "Account table should exist");
        
        rs = stmt.executeQuery("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'CHECKINGACCOUNT'");
        rs.next();
        assertEquals(1, rs.getInt(1), "CheckingAccount table should exist");
        
        rs = stmt.executeQuery("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'SAVINGACCOUNT'");
        rs.next();
        assertEquals(1, rs.getInt(1), "SavingAccount table should exist");
        
        rs = stmt.executeQuery("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'TRANSACTIONS'");
        rs.next();
        assertEquals(1, rs.getInt(1), "Transactions table should exist");
        
        stmt.close();
        db.closeConn();
    }

    @Test
    @DisplayName("getNextRow should return correct data for VARCHAR columns")
    void testGetNextRowVarchar() throws Exception {
        DBConnection db = new DBConnection();
        Connection conn = db.openConn();
        
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("INSERT INTO Account (Username, Password, Name) VALUES ('testuser', 'pass123', 'Test User')");
        
        ResultSet rs = stmt.executeQuery("SELECT Username, Password, Name FROM Account WHERE Username = 'testuser'");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a result");
        Vector<Object> row = db.getNextRow(rs, rsmd);
        
        assertEquals(3, row.size(), "Row should have 3 columns");
        assertEquals("testuser", row.get(0), "First column should be username");
        assertEquals("pass123", row.get(1), "Second column should be password");
        assertEquals("Test User", row.get(2), "Third column should be name");
        
        stmt.executeUpdate("DELETE FROM Account WHERE Username = 'testuser'");
        stmt.close();
        db.closeConn();
    }

    @Test
    @DisplayName("getNextRow should return correct data for FLOAT columns")
    void testGetNextRowFloat() throws Exception {
        DBConnection db = new DBConnection();
        Connection conn = db.openConn();
        
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('CHK001', 'Test User', 1000.50, 'testuser')");
        
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a result");
        Vector<Object> row = db.getNextRow(rs, rsmd);
        
        assertEquals(1, row.size(), "Row should have 1 column");
        
        stmt.executeUpdate("DELETE FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        stmt.close();
        db.closeConn();
    }

    @Test
    @DisplayName("Multiple connections should work independently")
    void testMultipleConnections() {
        DBConnection db1 = new DBConnection();
        DBConnection db2 = new DBConnection();
        
        Connection conn1 = db1.openConn();
        Connection conn2 = db2.openConn();
        
        assertNotNull(conn1, "First connection should not be null");
        assertNotNull(conn2, "Second connection should not be null");
        
        db1.closeConn();
        db2.closeConn();
    }

    @Test
    @DisplayName("Test mode should use custom URL")
    void testTestModeUsesCustomUrl() {
        String customUrl = "jdbc:h2:mem:customtestdb;DB_CLOSE_DELAY=-1";
        DBConnection.setTestMode(customUrl);
        
        DBConnection db = new DBConnection();
        Connection conn = db.openConn();
        
        assertNotNull(conn, "Connection with custom URL should work");
        
        db.closeConn();
        DBConnection.setTestMode(TEST_DB_URL);
    }

    @Test
    @DisplayName("Reset test mode should work")
    void testResetTestMode() {
        DBConnection.resetTestMode();
        DBConnection.setTestMode(TEST_DB_URL);
        
        DBConnection db = new DBConnection();
        Connection conn = db.openConn();
        
        assertNotNull(conn, "Connection after reset should work");
        db.closeConn();
    }
}
