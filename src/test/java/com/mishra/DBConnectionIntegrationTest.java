package com.mishra;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("DBConnection Integration Tests")
class DBConnectionIntegrationTest {
    
    @BeforeAll
    static void setupDatabase() throws SQLException {
        TestDatabaseSetup.initializeDatabase();
    }
    
    @Test
    @DisplayName("openConn should return valid connection")
    void openConn_shouldReturnValidConnection() {
        DBConnection dbConnection = new DBConnection();
        Connection conn = dbConnection.openConn();
        assertThat(conn).isNotNull();
        dbConnection.closeConn();
    }
    
    @Test
    @DisplayName("closeConn should close connection without error")
    void closeConn_shouldCloseConnectionWithoutError() {
        DBConnection dbConnection = new DBConnection();
        dbConnection.openConn();
        assertThatCode(() -> dbConnection.closeConn()).doesNotThrowAnyException();
    }
    
    @Test
    @DisplayName("getNextRow should return row data correctly")
    void getNextRow_shouldReturnRowDataCorrectly() throws SQLException {
        try (Connection conn = TestDatabaseSetup.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Account(Username, Password, Name) VALUES ('testuser', 'testpass', 'Test User')");
            
            ResultSet rs = stmt.executeQuery("SELECT Username, Password, Name FROM Account WHERE Username = 'testuser'");
            ResultSetMetaData rsmd = rs.getMetaData();
            
            assertThat(rs.next()).isTrue();
            
            DBConnection dbConnection = new DBConnection();
            List<Object> row = dbConnection.getNextRow(rs, rsmd);
            
            assertThat(row).isNotNull();
            assertThat(row).hasSize(3);
            assertThat(row.get(0)).isEqualTo("testuser");
            assertThat(row.get(1)).isEqualTo("testpass");
            assertThat(row.get(2)).isEqualTo("Test User");
        }
    }
    
    @Test
    @DisplayName("Connection pool should handle multiple connections")
    void connectionPool_shouldHandleMultipleConnections() {
        DBConnection db1 = new DBConnection();
        DBConnection db2 = new DBConnection();
        DBConnection db3 = new DBConnection();
        
        Connection conn1 = db1.openConn();
        Connection conn2 = db2.openConn();
        Connection conn3 = db3.openConn();
        
        assertThat(conn1).isNotNull();
        assertThat(conn2).isNotNull();
        assertThat(conn3).isNotNull();
        
        db1.closeConn();
        db2.closeConn();
        db3.closeConn();
    }
    
    @Test
    @DisplayName("Connection should execute queries successfully")
    void connection_shouldExecuteQueriesSuccessfully() throws SQLException {
        DBConnection dbConnection = new DBConnection();
        Connection conn = dbConnection.openConn();
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("INSERT INTO Account(Username, Password, Name) VALUES ('querytest', 'pass', 'Query Test')");
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Account WHERE Username = 'querytest'");
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt(1)).isEqualTo(1);
        }
        
        dbConnection.closeConn();
    }
}
