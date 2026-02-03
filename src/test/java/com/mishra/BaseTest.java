package com.mishra;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public abstract class BaseTest {
    
    protected Connection testConnection;
    protected static final String H2_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    
    @BeforeEach
    public void setUp() throws Exception {
        DBConnection.setDriverClass("org.h2.Driver");
        DBConnection.setDefaultURL(H2_URL);
        
        testConnection = DriverManager.getConnection(H2_URL);
        createTables();
    }
    
    @AfterEach
    public void tearDown() throws Exception {
        dropTables();
        if (testConnection != null && !testConnection.isClosed()) {
            testConnection.close();
        }
        DBConnectionFactory.resetFactory();
    }
    
    protected void createTables() throws Exception {
        Statement stmt = testConnection.createStatement();
        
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
    }
    
    protected void dropTables() throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("DROP TABLE IF EXISTS Account");
        stmt.execute("DROP TABLE IF EXISTS CheckingAccount");
        stmt.execute("DROP TABLE IF EXISTS SavingAccount");
        stmt.execute("DROP TABLE IF EXISTS Transactions");
        stmt.close();
    }
    
    protected void insertTestAccount(String username, String password, String name) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO Account (Username, Password, Name) VALUES ('" + 
                username + "', '" + password + "', '" + name + "')");
        stmt.close();
    }
    
    protected void insertTestCheckingAccount(String accountNumber, String customerName, float balance, String customerID) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO CheckingAccount (CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('" + 
                accountNumber + "', '" + customerName + "', " + balance + ", '" + customerID + "')");
        stmt.close();
    }
    
    protected void insertTestSavingAccount(String accountNumber, String customerName, float balance, String customerID) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO SavingAccount (SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES ('" + 
                accountNumber + "', '" + customerName + "', " + balance + ", '" + customerID + "')");
        stmt.close();
    }
    
    protected void insertTestTransaction(String transNumber, String transType, float amount, String time, String date, String fromAcc, String toAcc, String customerID) throws Exception {
        Statement stmt = testConnection.createStatement();
        stmt.execute("INSERT INTO Transactions (TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES ('" + 
                transNumber + "', '" + transType + "', " + amount + ", '" + time + "', '" + date + "', '" + fromAcc + "', '" + toAcc + "', '" + customerID + "')");
        stmt.close();
    }
}
