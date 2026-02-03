package com.mishra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DBConnection Tests")
class DBConnectionTest {

    private DBConnection dbConnection;

    @BeforeEach
    void setUp() {
        dbConnection = new DBConnection();
    }

    @Test
    @DisplayName("DBConnection constructor should create instance")
    void testDBConnectionConstructor() {
        assertNotNull(dbConnection);
    }

    @Test
    @DisplayName("closeConn should handle null connection gracefully")
    void testCloseConnWithNullConnection() {
        assertDoesNotThrow(() -> dbConnection.closeConn(), 
            "closeConn should not throw exception even when connection is null");
    }
}
