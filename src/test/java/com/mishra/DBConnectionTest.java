package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.sql.*;
import java.util.Vector;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBConnection Test Suite")
class DBConnectionTest extends BaseTest {
    
    private DBConnection dbConnection;
    
    @BeforeEach
    void setUp() throws Exception {
        dbConnection = new DBConnection();
    }
    
    @AfterEach
    void tearDown() {
        try {
            dbConnection.closeConn();
        } catch (Exception e) {
        }
    }
    
    @Test
    @DisplayName("Constructor should initialize DBConnection")
    void testConstructor() {
        DBConnection conn = new DBConnection();
        assertNotNull(conn);
    }
    
    @Test
    @DisplayName("openConn should return a valid connection")
    void testOpenConn() {
        Connection conn = dbConnection.openConn();
        assertNotNull(conn, "Connection should not be null");
    }
    
    @Test
    @DisplayName("closeConn should close the connection without error")
    void testCloseConn() {
        Connection conn = dbConnection.openConn();
        assertNotNull(conn, "Connection should be opened first");
        assertDoesNotThrow(() -> dbConnection.closeConn(), "closeConn should not throw exception");
    }
    
    @Test
    @DisplayName("getNextRow should extract VARCHAR data correctly")
    void testGetNextRowVarchar() throws Exception {
        Connection conn = dbConnection.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("INSERT INTO Account (Username, Password, Name) VALUES ('testuser', 'testpass', 'Test User')");
        
        ResultSet rs = stmt.executeQuery("SELECT Username, Password, Name FROM Account WHERE Username = 'testuser'");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a result");
        Vector row = dbConnection.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(3, row.size(), "Row should have 3 columns");
        assertEquals("testuser", row.get(0), "First column should be username");
        assertEquals("testpass", row.get(1), "Second column should be password");
        assertEquals("Test User", row.get(2), "Third column should be name");
        
        rs.close();
        stmt.close();
    }
    
    @Test
    @DisplayName("getNextRow should extract FLOAT data correctly")
    void testGetNextRowFloat() throws Exception {
        Connection conn = dbConnection.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('CHK001', 'Test User', 1500.50, 'user1')");
        
        ResultSet rs = stmt.executeQuery("SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK001'");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a result");
        Vector row = dbConnection.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(1, row.size(), "Row should have 1 column");
        
        rs.close();
        stmt.close();
    }
    
    @Test
    @DisplayName("getNextRow should handle multiple column types")
    void testGetNextRowMultipleTypes() throws Exception {
        Connection conn = dbConnection.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('CHK002', 'Multi Type User', 2500.75, 'user2')");
        
        ResultSet rs = stmt.executeQuery("SELECT CheckingAccountNumber, CustomerName, Balance, CustomerID FROM CheckingAccount WHERE CheckingAccountNumber = 'CHK002'");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a result");
        Vector row = dbConnection.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(4, row.size(), "Row should have 4 columns");
        
        rs.close();
        stmt.close();
    }
    
    @Test
    @DisplayName("setTestURL should change the database URL")
    void testSetTestURL() {
        String customURL = "jdbc:h2:mem:customdb;DB_CLOSE_DELAY=-1";
        DBConnection.setTestURL(customURL);
        
        DBConnection newConn = new DBConnection();
        Connection conn = newConn.openConn();
        assertNotNull(conn, "Connection with custom URL should work");
        
        newConn.closeConn();
        DBConnection.setTestURL(TEST_DB_URL);
    }
    
    @Test
    @DisplayName("clearTestURL should reset to default URL")
    void testClearTestURL() {
        DBConnection.clearTestURL();
        DBConnection.setTestURL(TEST_DB_URL);
        
        DBConnection newConn = new DBConnection();
        Connection conn = newConn.openConn();
        assertNotNull(conn, "Connection should work after clearing and resetting URL");
        newConn.closeConn();
    }
    
    @Test
    @DisplayName("Multiple connections can be opened and closed")
    void testMultipleConnections() {
        DBConnection conn1 = new DBConnection();
        DBConnection conn2 = new DBConnection();
        
        Connection c1 = conn1.openConn();
        Connection c2 = conn2.openConn();
        
        assertNotNull(c1, "First connection should be valid");
        assertNotNull(c2, "Second connection should be valid");
        
        conn1.closeConn();
        conn2.closeConn();
    }
    
    @Test
    @DisplayName("Connection can execute queries")
    void testConnectionCanExecuteQueries() throws Exception {
        Connection conn = dbConnection.openConn();
        Statement stmt = conn.createStatement();
        
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Account");
        assertTrue(rs.next(), "Query should return a result");
        
        rs.close();
        stmt.close();
    }
}
