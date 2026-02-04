package com.mishra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBConnection Tests")
class DBConnectionTest {

    private static HikariDataSource testDataSource;

    @BeforeAll
    static void setUpDatabase() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:testdb_dbconn;DB_CLOSE_DELAY=-1;MODE=MSSQLServer");
        config.setDriverClassName("org.h2.Driver");
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        testDataSource = new HikariDataSource(config);

        DBConnection.initializeDataSourceForTesting(testDataSource);

        try (Connection conn = testDataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS TestTable (" +
                    "id INT PRIMARY KEY, " +
                    "name VARCHAR(255), " +
                    "amount FLOAT, " +
                    "quantity INT)");
            stmt.execute("INSERT INTO TestTable VALUES (1, 'Test Item', 99.99, 10)");
        }
    }

    @AfterAll
    static void tearDownDatabase() {
        if (testDataSource != null && !testDataSource.isClosed()) {
            testDataSource.close();
        }
    }

    @Test
    @DisplayName("Should successfully open a connection from pool")
    void testOpenConnection() {
        DBConnection dbConnection = new DBConnection();
        Connection conn = dbConnection.openConn();
        
        assertNotNull(conn, "Connection should not be null");
        
        dbConnection.closeConn(conn);
    }

    @Test
    @DisplayName("Should successfully close a connection")
    void testCloseConnection() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        Connection conn = dbConnection.openConn();
        
        assertNotNull(conn, "Connection should not be null");
        assertFalse(conn.isClosed(), "Connection should be open");
        
        dbConnection.closeConn(conn);
        assertTrue(conn.isClosed(), "Connection should be closed");
    }

    @Test
    @DisplayName("Should handle null connection in closeConn")
    void testCloseNullConnection() {
        DBConnection dbConnection = new DBConnection();
        assertDoesNotThrow(() -> dbConnection.closeConn(null), 
                "Should not throw exception when closing null connection");
    }

    @Test
    @DisplayName("Should report pool as active")
    void testIsPoolActive() {
        assertTrue(DBConnection.isPoolActive(), "Pool should be active");
    }

    @Test
    @DisplayName("Should get next row with VARCHAR column")
    void testGetNextRowVarchar() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        
        try (Connection conn = dbConnection.openConn();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM TestTable WHERE id = 1")) {
            
            ResultSetMetaData rsmd = rs.getMetaData();
            assertTrue(rs.next(), "Should have a row");
            
            Vector<Object> row = dbConnection.getNextRow(rs, rsmd);
            assertEquals(1, row.size(), "Should have 1 column");
            assertEquals("Test Item", row.get(0), "Should return correct string value");
        }
    }

    @Test
    @DisplayName("Should get next row with FLOAT column")
    void testGetNextRowFloat() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        
        try (Connection conn = dbConnection.openConn();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT amount FROM TestTable WHERE id = 1")) {
            
            ResultSetMetaData rsmd = rs.getMetaData();
            assertTrue(rs.next(), "Should have a row");
            
            Vector<Object> row = dbConnection.getNextRow(rs, rsmd);
            assertEquals(1, row.size(), "Should have 1 column");
            assertEquals(99.99f, ((Number) row.get(0)).floatValue(), 0.01f, "Should return correct float value");
        }
    }

    @Test
    @DisplayName("Should get next row with INTEGER column")
    void testGetNextRowInteger() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        
        try (Connection conn = dbConnection.openConn();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT quantity FROM TestTable WHERE id = 1")) {
            
            ResultSetMetaData rsmd = rs.getMetaData();
            assertTrue(rs.next(), "Should have a row");
            
            Vector<Object> row = dbConnection.getNextRow(rs, rsmd);
            assertEquals(1, row.size(), "Should have 1 column");
            assertEquals(10L, ((Number) row.get(0)).longValue(), "Should return correct integer value");
        }
    }

    @Test
    @DisplayName("Should get next row with multiple columns")
    void testGetNextRowMultipleColumns() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        
        try (Connection conn = dbConnection.openConn();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, amount, quantity FROM TestTable WHERE id = 1")) {
            
            ResultSetMetaData rsmd = rs.getMetaData();
            assertTrue(rs.next(), "Should have a row");
            
            Vector<Object> row = dbConnection.getNextRow(rs, rsmd);
            assertEquals(4, row.size(), "Should have 4 columns");
        }
    }

    @Test
    @DisplayName("Should handle multiple connections from pool")
    void testMultipleConnections() {
        DBConnection dbConnection = new DBConnection();
        
        Connection conn1 = dbConnection.openConn();
        Connection conn2 = dbConnection.openConn();
        Connection conn3 = dbConnection.openConn();
        
        assertNotNull(conn1, "First connection should not be null");
        assertNotNull(conn2, "Second connection should not be null");
        assertNotNull(conn3, "Third connection should not be null");
        
        dbConnection.closeConn(conn1);
        dbConnection.closeConn(conn2);
        dbConnection.closeConn(conn3);
    }

    @Test
    @DisplayName("Should execute query successfully")
    void testExecuteQuery() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        
        try (Connection conn = dbConnection.openConn();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM TestTable")) {
            
            assertTrue(rs.next(), "Should have a result");
            assertEquals(1, rs.getInt(1), "Should have 1 row in table");
        }
    }

    @Test
    @DisplayName("Should get active connections count")
    void testGetActiveConnections() {
        int activeConnections = DBConnection.getActiveConnections();
        assertTrue(activeConnections >= 0, "Active connections should be non-negative");
    }

    @Test
    @DisplayName("Should get idle connections count")
    void testGetIdleConnections() {
        int idleConnections = DBConnection.getIdleConnections();
        assertTrue(idleConnections >= 0, "Idle connections should be non-negative");
    }
}
