/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;

public class DBConnection {

    private Connection connection;
    private String URL;
    private static boolean initialized = false;
    private static String testUrl = null;

    public DBConnection() {
        if (testUrl != null) {
            URL = testUrl;
        } else {
            URL = "jdbc:h2:mem:bankdb;DB_CLOSE_DELAY=-1";
        }
        connection = null;
    }

    public static void setTestMode(String url) {
        testUrl = url;
        initialized = false;
    }

    public static void resetTestMode() {
        testUrl = null;
        initialized = false;
    }

    public Connection openConn() {
        try {
            Class.forName("org.h2.Driver");
            connection = DriverManager.getConnection(URL, "sa", "");
            if (!initialized) {
                initializeDatabase(connection);
                initialized = true;
            }
        }
        catch ( Exception e ) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    private void initializeDatabase(Connection conn) {
        try {
            Statement stmt = conn.createStatement();
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Account (" +
                "Username VARCHAR(50) PRIMARY KEY, " +
                "Password VARCHAR(50), " +
                "Name VARCHAR(50))");
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS CheckingAccount (" +
                "CheckingAccountNumber VARCHAR(50) PRIMARY KEY, " +
                "CustomerName VARCHAR(50), " +
                "Balance FLOAT, " +
                "CustomerID VARCHAR(50))");
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS SavingAccount (" +
                "SavingAccountNumber VARCHAR(50) PRIMARY KEY, " +
                "CustomerName VARCHAR(50), " +
                "Balance FLOAT, " +
                "InterestRate FLOAT, " +
                "CustomerID VARCHAR(50))");
            
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Transactions (" +
                "TransactionNumber VARCHAR(50) PRIMARY KEY, " +
                "TransactionAmount FLOAT, " +
                "TransactionType VARCHAR(50), " +
                "TransactionTime VARCHAR(50), " +
                "TransactionDate VARCHAR(50), " +
                "FromAccount VARCHAR(50), " +
                "ToAccount VARCHAR(50), " +
                "CustomerID VARCHAR(50))");
            
            stmt.close();
        } catch (SQLException e) {
            System.out.println("Database initialization: " + e.getMessage());
        }
    }

    public void closeConn() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        }
        catch( Exception e ) {
           System.err.println ("Can't close the database connection.");
        }
    }

    public Vector<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector<Object> currentRow = new Vector<>();

        for(int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch(rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                    currentRow.addElement(rs.getString(i));
                    break;
                case Types.INTEGER:
                    currentRow.addElement(Long.valueOf(rs.getLong(i)));
                    break;
                case Types.DOUBLE:
                    currentRow.addElement(Double.valueOf(rs.getDouble(i)));
                    break;
                case Types.FLOAT:
                    currentRow.addElement(Float.valueOf(rs.getFloat(i)));
                    break;
                default:
                    System.out.println("Type was: " + rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
