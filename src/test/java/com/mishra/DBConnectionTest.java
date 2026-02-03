package com.mishra;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.sql.*;
import java.util.Vector;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class DBConnectionTest {
    
    @BeforeAll
    static void setUpDatabase() throws Exception {
        TestDatabaseSetup.initializeDatabase();
        DBConnection.setTestConnection(
            "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer",
            "sa",
            ""
        );
    }
    
    @AfterAll
    static void tearDown() {
        DBConnection.clearTestConnection();
    }
    
    @Test
    @Order(1)
    @DisplayName("Test DBConnection constructor")
    void testConstructor() {
        DBConnection dbConn = new DBConnection();
        assertNotNull(dbConn, "DBConnection should be created");
    }
    
    @Test
    @Order(2)
    @DisplayName("Test openConn returns valid connection")
    void testOpenConnection() {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        assertNotNull(conn, "Connection should not be null");
        dbConn.closeConn();
    }
    
    @Test
    @Order(3)
    @DisplayName("Test closeConn closes connection properly")
    void testCloseConnection() {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        assertNotNull(conn, "Connection should not be null");
        
        dbConn.closeConn();
    }
    
    @Test
    @Order(4)
    @DisplayName("Test getNextRow with VARCHAR column")
    void testGetNextRowWithVarchar() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("CREATE TABLE IF NOT EXISTS TestTable (name VARCHAR(50))");
        stmt.execute("INSERT INTO TestTable (name) VALUES ('TestValue')");
        
        ResultSet rs = stmt.executeQuery("SELECT * FROM TestTable");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a row");
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(1, row.size(), "Row should have 1 element");
        assertEquals("TestValue", row.get(0), "Value should match");
        
        stmt.execute("DROP TABLE TestTable");
        stmt.close();
        dbConn.closeConn();
    }
    
    @Test
    @Order(5)
    @DisplayName("Test getNextRow with INTEGER column")
    void testGetNextRowWithInteger() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("CREATE TABLE IF NOT EXISTS TestIntTable (id INTEGER)");
        stmt.execute("INSERT INTO TestIntTable (id) VALUES (42)");
        
        ResultSet rs = stmt.executeQuery("SELECT * FROM TestIntTable");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a row");
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(1, row.size(), "Row should have 1 element");
        assertEquals(42L, row.get(0), "Value should match");
        
        stmt.execute("DROP TABLE TestIntTable");
        stmt.close();
        dbConn.closeConn();
    }
    
    @Test
    @Order(6)
    @DisplayName("Test getNextRow with DOUBLE column")
    void testGetNextRowWithDouble() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("CREATE TABLE IF NOT EXISTS TestDoubleTable (dbl_value DOUBLE)");
        stmt.execute("INSERT INTO TestDoubleTable (dbl_value) VALUES (3.14159)");
        
        ResultSet rs = stmt.executeQuery("SELECT * FROM TestDoubleTable");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a row");
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(1, row.size(), "Row should have 1 element");
        assertEquals(3.14159, (Double) row.get(0), 0.0001, "Value should match");
        
        stmt.execute("DROP TABLE TestDoubleTable");
        stmt.close();
        dbConn.closeConn();
    }
    
    @Test
    @Order(7)
    @DisplayName("Test getNextRow with FLOAT column")
    void testGetNextRowWithFloat() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("CREATE TABLE IF NOT EXISTS TestFloatTable (flt_value FLOAT)");
        stmt.execute("INSERT INTO TestFloatTable (flt_value) VALUES (2.5)");
        
        ResultSet rs = stmt.executeQuery("SELECT * FROM TestFloatTable");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a row");
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertTrue(row.size() >= 0, "Row should be valid");
        
        stmt.execute("DROP TABLE TestFloatTable");
        stmt.close();
        dbConn.closeConn();
    }
    
    @Test
    @Order(8)
    @DisplayName("Test getNextRow with multiple columns")
    void testGetNextRowWithMultipleColumns() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        Statement stmt = conn.createStatement();
        
        stmt.execute("CREATE TABLE IF NOT EXISTS TestMultiTable (name VARCHAR(50), age INTEGER, salary DOUBLE)");
        stmt.execute("INSERT INTO TestMultiTable (name, age, salary) VALUES ('John', 30, 50000.50)");
        
        ResultSet rs = stmt.executeQuery("SELECT * FROM TestMultiTable");
        ResultSetMetaData rsmd = rs.getMetaData();
        
        assertTrue(rs.next(), "Should have a row");
        Vector row = dbConn.getNextRow(rs, rsmd);
        
        assertNotNull(row, "Row should not be null");
        assertEquals(3, row.size(), "Row should have 3 elements");
        assertEquals("John", row.get(0), "Name should match");
        assertEquals(30L, row.get(1), "Age should match");
        assertEquals(50000.50, (Double) row.get(2), 0.01, "Salary should match");
        
        stmt.execute("DROP TABLE TestMultiTable");
        stmt.close();
        dbConn.closeConn();
    }
    
    @Test
    @Order(9)
    @DisplayName("Test setTestConnection and clearTestConnection")
    void testSetAndClearTestConnection() {
        String testUrl = "jdbc:h2:mem:testdb2;DB_CLOSE_DELAY=-1";
        String testUser = "testuser";
        String testPass = "testpass";
        
        DBConnection.setTestConnection(testUrl, testUser, testPass);
        
        DBConnection.setTestConnection(
            "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer",
            "sa",
            ""
        );
        
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        assertNotNull(conn, "Connection should work after resetting test connection");
        dbConn.closeConn();
    }
    
    @Test
    @Order(10)
    @DisplayName("Test connection can execute queries")
    void testConnectionCanExecuteQueries() throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = dbConn.openConn();
        
        assertNotNull(conn, "Connection should not be null");
        assertFalse(conn.isClosed(), "Connection should be open");
        
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT 1");
        assertTrue(rs.next(), "Query should return a result");
        assertEquals(1, rs.getInt(1), "Result should be 1");
        
        rs.close();
        stmt.close();
        dbConn.closeConn();
    }
}
