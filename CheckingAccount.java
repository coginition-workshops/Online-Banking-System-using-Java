/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: October, 2013													      *
*   Updated: Performance improvements - PreparedStatement, try-with-resources,*
*            atomic updates, connection pooling                               *
*******************************************************************************/
package com.mishra;

import java.sql.*;

public class CheckingAccount {
    private String checkingAccountNumber;
    private String customerName;
    private String customerID;
    private float balance = -1;
    private float amount = -1;

    public CheckingAccount(String accountNumber, String customerName, String customerID, String amount) {
        this.checkingAccountNumber = accountNumber;
        this.customerName = customerName;
        this.customerID = customerID;
        this.amount = Float.parseFloat(amount);
    }

    public CheckingAccount(String accountNumber) {
        this.checkingAccountNumber = accountNumber;
    }

    public CheckingAccount() {
    }

    public boolean openAcct() {
        String checkSql = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?";
        String insertSql = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, checkingAccountNumber);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }

            insertStmt.setString(1, checkingAccountNumber);
            insertStmt.setString(2, customerName);
            insertStmt.setFloat(3, amount);
            insertStmt.setString(4, customerID);
            insertStmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            logSQLException(e);
            return false;
        }
    }

    public String getAccno(String customerID) {
        String sql = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    checkingAccountNumber = rs.getString("CheckingAccountNumber");
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }
        return checkingAccountNumber;
    }

    public float getBalance() {
        String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, checkingAccountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    balance = rs.getFloat("Balance");
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }
        return balance;
    }

    public float getBalance(String accountNumber) {
        String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    balance = rs.getFloat("Balance");
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }
        return balance;
    }

    public boolean deposit(String customerID) {
        if (checkingAccountNumber == null || checkingAccountNumber.isEmpty()) {
            return false;
        }

        String sql = "UPDATE CheckingAccount SET Balance = Balance + ? WHERE CheckingAccountNumber = ? AND CustomerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setFloat(1, amount);
            pstmt.setString(2, checkingAccountNumber);
            pstmt.setString(3, customerID);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            logSQLException(e);
            return false;
        }
    }

    public boolean Withdraw(String customerID) {
        if (checkingAccountNumber == null || checkingAccountNumber.isEmpty()) {
            return false;
        }

        String sql = "UPDATE CheckingAccount SET Balance = Balance - ? WHERE CheckingAccountNumber = ? AND CustomerID = ? AND Balance >= ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setFloat(1, amount);
            pstmt.setString(2, checkingAccountNumber);
            pstmt.setString(3, customerID);
            pstmt.setFloat(4, amount);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            logSQLException(e);
            return false;
        }
    }

    private void logSQLException(SQLException e) {
        System.err.println("SQLException: " + e.getMessage());
        while (e != null) {
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e = e.getNextException();
        }
    }
}
