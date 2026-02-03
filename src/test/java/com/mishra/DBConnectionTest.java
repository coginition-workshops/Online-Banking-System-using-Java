package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBConnection Unit Tests")
class DBConnectionTest {

    private DBConnection dbConnection;

    @BeforeEach
    void setUp() {
        dbConnection = new DBConnection();
    }

    @Test
    @DisplayName("DBConnection constructor should create instance")
    void testDBConnectionConstructor() {
        assertNotNull(dbConnection, "DBConnection should be created successfully");
    }

    @Test
    @DisplayName("openConn should return null when database is not available")
    void testOpenConnWithoutDatabase() {
        Connection conn = dbConnection.openConn();
        assertNull(conn, "openConn should return null when database is not available");
    }

    @Test
    @DisplayName("closeConn should not throw exception when connection is null")
    void testCloseConnWithNullConnection() {
        assertDoesNotThrow(() -> {
            dbConnection.closeConn();
        }, "closeConn should handle null connection gracefully");
    }

    @Test
    @DisplayName("Multiple DBConnection instances should be independent")
    void testMultipleDBConnectionInstances() {
        DBConnection dbConnection1 = new DBConnection();
        DBConnection dbConnection2 = new DBConnection();
        
        assertNotSame(dbConnection1, dbConnection2, "Each DBConnection should be a separate instance");
    }
}
