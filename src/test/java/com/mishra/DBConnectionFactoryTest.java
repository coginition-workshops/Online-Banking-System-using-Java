package com.mishra;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.*;

public class DBConnectionFactoryTest {

    @AfterEach
    public void tearDown() {
        DBConnectionFactory.resetFactory();
    }

    @Test
    @DisplayName("Test createConnection returns DBConnection instance")
    public void testCreateConnection() {
        DBConnection conn = DBConnectionFactory.createConnection();
        assertNotNull(conn);
    }

    @Test
    @DisplayName("Test setFactory changes the factory")
    public void testSetFactory() {
        DBConnection mockConnection = new DBConnection();
        DBConnectionFactory.setFactory(() -> mockConnection);
        
        DBConnection result = DBConnectionFactory.createConnection();
        assertSame(mockConnection, result);
    }

    @Test
    @DisplayName("Test resetFactory restores default factory")
    public void testResetFactory() {
        DBConnection mockConnection = new DBConnection();
        DBConnectionFactory.setFactory(() -> mockConnection);
        
        DBConnectionFactory.resetFactory();
        
        DBConnection result = DBConnectionFactory.createConnection();
        assertNotSame(mockConnection, result);
    }
}
