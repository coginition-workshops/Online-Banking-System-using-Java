package com.mishra;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public abstract class BaseTest {
    
    protected static final String TEST_DB_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;MODE=MSSQLServer";
    
    @BeforeAll
    static void setUpDatabase() throws Exception {
        DBConnection.setTestURL(TEST_DB_URL);
        
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        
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
        
        stmt.close();
        conn.close();
    }
    
    @AfterAll
    static void tearDownDatabase() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        stmt.execute("DROP ALL OBJECTS");
        stmt.close();
        conn.close();
        DBConnection.clearTestURL();
    }
    
    protected void clearAllTables() throws Exception {
        Connection conn = DriverManager.getConnection(TEST_DB_URL);
        Statement stmt = conn.createStatement();
        stmt.execute("DELETE FROM Transactions");
        stmt.execute("DELETE FROM CheckingAccount");
        stmt.execute("DELETE FROM SavingAccount");
        stmt.execute("DELETE FROM Account");
        stmt.close();
        conn.close();
    }
}
