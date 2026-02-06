package com.mishra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class TestDatabaseSetup {
    
    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer";
    private static final String H2_DRIVER = "org.h2.Driver";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";
    
    private static boolean initialized = false;
    
    public static synchronized void initializeDatabase() throws SQLException {
        if (initialized) {
            return;
        }
        
        DBConnection.configureForTesting(H2_URL, H2_DRIVER, H2_USER, H2_PASSWORD);
        
        try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS Account (" +
                "Username VARCHAR(255) PRIMARY KEY, " +
                "Password VARCHAR(255) NOT NULL, " +
                "Name VARCHAR(255) NOT NULL)");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS CheckingAccount (" +
                "CheckingAccountNumber VARCHAR(255) PRIMARY KEY, " +
                "CustomerName VARCHAR(255) NOT NULL, " +
                "Balance FLOAT NOT NULL, " +
                "CustomerID VARCHAR(255) NOT NULL)");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS SavingAccount (" +
                "SavingAccountNumber VARCHAR(255) PRIMARY KEY, " +
                "CustomerName VARCHAR(255) NOT NULL, " +
                "Balance FLOAT NOT NULL, " +
                "CustomerID VARCHAR(255) NOT NULL)");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS Transactions (" +
                "TransactionNumber VARCHAR(255) PRIMARY KEY, " +
                "TransactionType VARCHAR(255), " +
                "TransactionAmount FLOAT, " +
                "TransactionTime VARCHAR(255), " +
                "TransactionDate VARCHAR(255), " +
                "FromAccount VARCHAR(255), " +
                "ToAccount VARCHAR(255), " +
                "CustomerID VARCHAR(255))");
            
            initialized = true;
        }
    }
    
    public static void resetDatabase() throws SQLException {
        try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Account");
            stmt.execute("DELETE FROM CheckingAccount");
            stmt.execute("DELETE FROM SavingAccount");
            stmt.execute("DELETE FROM Transactions");
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
    }
    
    public static String getUrl() {
        return H2_URL;
    }
    
    public static String getUser() {
        return H2_USER;
    }
    
    public static String getPassword() {
        return H2_PASSWORD;
    }
}
