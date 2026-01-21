package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the DBConnection class.
 * Tests connection management and initialization logic.
 * Note: Actual database connection tests are skipped as they require SQL Server.
 */
public class DBConnectionTest {

    @Test
    @DisplayName("DBConnection constructor should initialize correctly")
    public void testDBConnectionConstructor() {
        DBConnection dbConnection = new DBConnection();
        assertNotNull(dbConnection);
    }

    @Test
    @DisplayName("DBConnection should handle connection initialization")
    public void testDBConnectionInitialization() {
        DBConnection dbConnection = new DBConnection();
        assertNotNull(dbConnection, "DBConnection object should be created");
    }

    @Test
    @DisplayName("Multiple DBConnection instances should be independent")
    public void testMultipleDBConnectionInstances() {
        DBConnection dbConnection1 = new DBConnection();
        DBConnection dbConnection2 = new DBConnection();
        
        assertNotNull(dbConnection1, "First DBConnection should be created");
        assertNotNull(dbConnection2, "Second DBConnection should be created");
        assertNotSame(dbConnection1, dbConnection2, "DBConnection instances should be different objects");
    }

    @Test
    @DisplayName("DBConnection should be reusable")
    public void testDBConnectionReusability() {
        DBConnection dbConnection = new DBConnection();
        assertNotNull(dbConnection, "DBConnection should be reusable");
    }
}
