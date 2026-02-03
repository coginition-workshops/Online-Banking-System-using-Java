/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*   Updated: Performance improvements - PreparedStatement, try-with-resources,*
*            atomic updates, connection pooling                               *
*******************************************************************************/
package com.mishra;

import java.sql.*;

public class SavingAccount {
    private String savingAccountNumber;
    private String customerName;
    private String customerID;
    private float balance = -1;
    private float amount = -1;

    public SavingAccount(String accountNumber, String customerName, String customerID, String amount) {
        this.savingAccountNumber = accountNumber;
        this.customerName = customerName;
        this.customerID = customerID;
        this.amount = Float.parseFloat(amount);
    }

    public SavingAccount(String accountNumber) {
        this.savingAccountNumber = accountNumber;
    }

    public SavingAccount() {
    }

    public boolean openAcct() {
        String checkSql = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?";
        String insertSql = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, savingAccountNumber);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }

            insertStmt.setString(1, savingAccountNumber);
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
        String sql = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    savingAccountNumber = rs.getString("SavingAccountNumber");
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }
        return savingAccountNumber;
    }

    public float getBalance() {
        String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, savingAccountNumber);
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
        String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";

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
        if (savingAccountNumber == null || savingAccountNumber.isEmpty()) {
            return false;
        }

        String sql = "UPDATE SavingAccount SET Balance = Balance + ? WHERE SavingAccountNumber = ? AND CustomerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setFloat(1, amount);
            pstmt.setString(2, savingAccountNumber);
            pstmt.setString(3, customerID);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            logSQLException(e);
            return false;
        }
    }

    public boolean Withdraw(String customerID) {
        if (savingAccountNumber == null || savingAccountNumber.isEmpty()) {
            return false;
        }

        String sql = "UPDATE SavingAccount SET Balance = Balance - ? WHERE SavingAccountNumber = ? AND CustomerID = ? AND Balance >= ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setFloat(1, amount);
            pstmt.setString(2, savingAccountNumber);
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
