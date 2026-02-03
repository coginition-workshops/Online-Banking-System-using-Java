package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.sql.*;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

public class DBConnectionTest {

    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private Connection testConnection;

    @BeforeEach
    public void setUp() throws Exception {
        DBConnection.setDriverClass("org.h2.Driver");
        DBConnection.setDefaultURL(H2_URL);
        testConnection = DriverManager.getConnection(H2_URL);
        
        Statement stmt = testConnection.createStatement();
        stmt.execute("CREATE TABLE IF NOT EXISTS TestTable (" +
                "id INTEGER PRIMARY KEY, " +
                "name VARCHAR(50), " +
                "price DOUBLE, " +
                "amount FLOAT)");
        stmt.execute("INSERT INTO TestTable (id, name, price, amount) VALUES (1, 'Test', 100.5, 50.25)");
        stmt.close();
    }

    @AfterEach
    public void tearDown() throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("DROP TABLE IF EXISTS TestTable");
        stmt.close();
        if (testConnection != null && !testConnection.isClosed()) {
            testConnection.close();
        }
        DBConnectionFactory.resetFactory();
    }

    @Test
    @DisplayName("Test default constructor")
    public void testDefaultConstructor() {
        DBConnection dbConn = new DBConnection();
        assertNotNull(dbConn);
    }

    @Test
    @DisplayName("Test constructor with custom URL")
    public void testConstructorWithCustomURL() {
        DBConnection dbConn = new DBConnection(H2_URL);
        Connection conn = dbConn.openConn();
        assertNotNull(conn);
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test constructor with existing connection")
    public void testConstructorWithConnection() throws Exception {
        Connection existingConn = DriverManager.getConnection(H2_URL);
        DBConnection dbConn = new DBConnection(existingConn);
        Connection conn = dbConn.openConn();
        assertSame(existingConn, conn);
        existingConn.close();
    }

    @Test
    @DisplayName("Test openConn returns valid connection")
    public void testOpenConn() {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        assertNotNull(conn);
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test openConn returns same connection when called twice")
    public void testOpenConnReturnsSameConnection() {
        DBConnection dbConn = new DBConnection();
        Connection conn1 = dbConn.openConn();
        Connection conn2 = dbConn.openConn();
        assertSame(conn1, conn2);
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test closeConn closes connection")
    public void testCloseConn() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        assertNotNull(conn);
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test closeConn handles null connection")
    public void testCloseConnNullConnection() {
        DBConnection dbConn = new DBConnection();
        assertDoesNotThrow(() -> dbConn.closeConn());
    }

    @Test
    @DisplayName("Test setDefaultURL and getDefaultURL")
    public void testSetAndGetDefaultURL() {
        String originalURL = DBConnection.getDefaultURL();
        String newURL = "jdbc:h2:mem:newdb";
        DBConnection.setDefaultURL(newURL);
        assertEquals(newURL, DBConnection.getDefaultURL());
        DBConnection.setDefaultURL(originalURL);
    }

    @Test
    @DisplayName("Test setDriverClass")
    public void testSetDriverClass() {
        assertDoesNotThrow(() -> DBConnection.setDriverClass("org.h2.Driver"));
    }

    @Test
    @DisplayName("Test getNextRow with VARCHAR column")
    public void testGetNextRowVarchar() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT name FROM TestTable WHERE id = 1");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next());
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row);
        assertEquals(1, row.size());
        assertEquals("Test", row.get(0));
        
        stmt.close();
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test getNextRow with INTEGER column")
    public void testGetNextRowInteger() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT id FROM TestTable WHERE id = 1");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next());
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row);
        assertEquals(1, row.size());
        assertEquals(1L, row.get(0));
        
        stmt.close();
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test getNextRow with DOUBLE column")
    public void testGetNextRowDouble() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT price FROM TestTable WHERE id = 1");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next());
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row);
        assertEquals(1, row.size());
        assertEquals(100.5, (Double) row.get(0), 0.01);
        
        stmt.close();
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test getNextRow with FLOAT column")
    public void testGetNextRowFloat() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT amount FROM TestTable WHERE id = 1");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next());
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row);
        assertEquals(1, row.size());
        
        stmt.close();
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test getNextRow with multiple columns")
    public void testGetNextRowMultipleColumns() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT id, name, price FROM TestTable WHERE id = 1");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next());
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row);
        assertEquals(3, row.size());
        
        stmt.close();
        dbConn.closeConn();
    }

    @Test
    @DisplayName("Test openConn with invalid driver")
    public void testOpenConnInvalidDriver() {
        DBConnection.setDriverClass("invalid.driver.Class");
        DBConnection dbConn = new DBConnection("jdbc:invalid:url");
        Connection conn = dbConn.openConn();
        assertNull(conn);
        DBConnection.setDriverClass("org.h2.Driver");
    }
}
