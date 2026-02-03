/******************************************************************************
*   Program Author: Kavita Mishra for CSCI 6810 Java and the Internet         *
*   Date: September, 2018                                                     *
*   Updated: February 2026 - Migrated to Java 21                              *
*******************************************************************************/
package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
        boolean done = false;

        String checkSql = """
            SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?
            """;

        String insertSql = """
            INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID)
            VALUES (?, ?, ?, ?)
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement checkStmt = dbConn.prepareStatement(checkSql)) {

            checkStmt.setString(1, savingAccountNumber);
            try (ResultSet rslt = checkStmt.executeQuery()) {
                done = !rslt.next();
            }

            if (done) {
                try (PreparedStatement insertStmt = dbConn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, savingAccountNumber);
                    insertStmt.setString(2, customerName);
                    insertStmt.setFloat(3, amount);
                    insertStmt.setString(4, customerID);
                    insertStmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            done = false;
            logSQLException(e);
        } catch (Exception e) {
            done = false;
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return done;
    }

    public String getAccno(String customerId) {
        String sql = """
            SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement stmt = dbConn.prepareStatement(sql)) {

            stmt.setString(1, customerId);
            try (ResultSet rslt = stmt.executeQuery()) {
                if (rslt.next()) {
                    savingAccountNumber = rslt.getString("SavingAccountNumber");
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        }

        return savingAccountNumber;
    }

    public float getBalance() {
        String sql = """
            SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement stmt = dbConn.prepareStatement(sql)) {

            stmt.setString(1, savingAccountNumber);
            try (ResultSet rslt = stmt.executeQuery()) {
                if (rslt.next()) {
                    balance = rslt.getFloat(1);
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return balance;
    }

    public float getBalance(String accountNumber) {
        String sql = """
            SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement stmt = dbConn.prepareStatement(sql)) {

            stmt.setString(1, accountNumber);
            try (ResultSet rslt = stmt.executeQuery()) {
                if (rslt.next()) {
                    balance = rslt.getFloat(1);
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return balance;
    }

    public boolean deposit(String customerId) {
        boolean done = !savingAccountNumber.isEmpty() && !customerID.isEmpty();

        if (!done) {
            return false;
        }

        String selectSql = """
            SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?
            """;

        String updateSql = """
            UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement selectStmt = dbConn.prepareStatement(selectSql)) {

            selectStmt.setString(1, savingAccountNumber);
            selectStmt.setString(2, customerId);

            try (ResultSet rslt = selectStmt.executeQuery()) {
                if (rslt.next()) {
                    balance = rslt.getFloat(1);
                }
            }

            balance = balance + amount;

            try (PreparedStatement updateStmt = dbConn.prepareStatement(updateSql)) {
                updateStmt.setFloat(1, balance);
                updateStmt.setString(2, savingAccountNumber);
                updateStmt.executeUpdate();
            }

        } catch (SQLException e) {
            done = false;
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return done;
    }

    public boolean withdraw(String customerId) {
        boolean done = !savingAccountNumber.isEmpty() && !customerID.isEmpty() && balance != 0;

        if (!done) {
            return false;
        }

        String selectSql = """
            SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?
            """;

        String updateSql = """
            UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement selectStmt = dbConn.prepareStatement(selectSql)) {

            selectStmt.setString(1, savingAccountNumber);
            selectStmt.setString(2, customerId);

            try (ResultSet rslt = selectStmt.executeQuery()) {
                if (rslt.next()) {
                    balance = rslt.getFloat(1);
                }
            }

            if (balance >= amount) {
                balance = balance - amount;

                try (PreparedStatement updateStmt = dbConn.prepareStatement(updateSql)) {
                    updateStmt.setFloat(1, balance);
                    updateStmt.setString(2, savingAccountNumber);
                    updateStmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return done;
    }

    private void logSQLException(SQLException e) {
        System.out.println("SQLException: " + e);
        while (e != null) {
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("Message: " + e.getMessage());
            System.out.println("Vendor: " + e.getErrorCode());
            e = e.getNextException();
            System.out.println();
        }
    }
}
