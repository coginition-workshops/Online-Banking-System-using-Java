package com.mishra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class TestDatabaseSetup {
    
    private static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";
    
    private static boolean initialized = false;
    
    public static synchronized void initializeDatabase() throws SQLException {
        if (initialized) {
            return;
        }
        
        try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS Account (" +
                "Username VARCHAR(50) PRIMARY KEY, " +
                "Password VARCHAR(50), " +
                "Name VARCHAR(50))");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS CheckingAccount (" +
                "CheckingAccountNumber VARCHAR(50) PRIMARY KEY, " +
                "CustomerName VARCHAR(50), " +
                "Balance FLOAT, " +
                "CustomerID VARCHAR(50))");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS SavingAccount (" +
                "SavingAccountNumber VARCHAR(50) PRIMARY KEY, " +
                "CustomerName VARCHAR(50), " +
                "Balance FLOAT, " +
                "InterestRate FLOAT, " +
                "CustomerID VARCHAR(50))");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS Transactions (" +
                "TransactionNumber VARCHAR(50) PRIMARY KEY, " +
                "TransactionType VARCHAR(50), " +
                "TransactionAmount FLOAT, " +
                "TransactionTime VARCHAR(50), " +
                "TransactionDate VARCHAR(50), " +
                "FromAccount VARCHAR(50), " +
                "ToAccount VARCHAR(50), " +
                "CustomerID VARCHAR(50))");
            
            initialized = true;
        }
    }
    
    public static void clearAllTables() throws SQLException {
        try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM Transactions");
            stmt.execute("DELETE FROM CheckingAccount");
            stmt.execute("DELETE FROM SavingAccount");
            stmt.execute("DELETE FROM Account");
        }
    }
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
    }
    
    public static String getUrl() {
        return H2_URL;
    }
}
