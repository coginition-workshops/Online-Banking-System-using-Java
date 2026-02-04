package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SavingAccount {

    private static final Logger logger = LoggerFactory.getLogger(SavingAccount.class);

    private String savingAccountNumber;
    private String customerName;
    private String customerID;
    private float balance = -1;
    private float amount = -1;

    public SavingAccount(String saNum, String custName, String custID, String amt) {
        this.savingAccountNumber = saNum;
        this.customerName = custName;
        this.customerID = custID;
        this.amount = Float.parseFloat(amt);
    }

    public SavingAccount(String saNum) {
        this.savingAccountNumber = saNum;
    }

    public SavingAccount() {
    }

    public boolean openAcct() {
        boolean done = false;
        DBConnection dbConnection = new DBConnection();

        String checkSql = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?";
        String insertSql = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, savingAccountNumber);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        logger.info("Saving account already exists: {}", savingAccountNumber);
                        return false;
                    }
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, savingAccountNumber);
                insertStmt.setString(2, customerName);
                insertStmt.setFloat(3, amount);
                insertStmt.setString(4, customerID);
                insertStmt.executeUpdate();
                logger.info("Saving account created successfully: {}", savingAccountNumber);
                done = true;
            }

        } catch (SQLException e) {
            logger.error("SQL error during account creation for: {}", savingAccountNumber, e);
        } catch (Exception e) {
            logger.error("Unexpected error during account creation for: {}", savingAccountNumber, e);
        }

        return done;
    }

    public String getAccno(String custID) {
        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return savingAccountNumber;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, custID);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        savingAccountNumber = rs.getString("SavingAccountNumber");
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during getAccno for customerID: {}", custID, e);
        }

        return savingAccountNumber;
    }

    public float getBalance() {
        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return balance;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, savingAccountNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during getBalance for account: {}", savingAccountNumber, e);
        } catch (Exception e) {
            logger.error("Unexpected error during getBalance for account: {}", savingAccountNumber, e);
        }

        return balance;
    }

    public float getBalance(String saveAcctNumber) {
        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return balance;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, saveAcctNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during getBalance for account: {}", saveAcctNumber, e);
        } catch (Exception e) {
            logger.error("Unexpected error during getBalance for account: {}", saveAcctNumber, e);
        }

        return balance;
    }

    public boolean deposit(String custID) {
        boolean done = !savingAccountNumber.equals("") && !customerID.equals("");

        if (!done) {
            logger.warn("Deposit validation failed: empty account number or customer ID");
            return false;
        }

        DBConnection dbConnection = new DBConnection();
        String selectSql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
        String updateSql = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, savingAccountNumber);
                selectStmt.setString(2, custID);
                logger.debug("Executing deposit query for account: {}", savingAccountNumber);

                try (ResultSet rs = selectStmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

            balance = balance + amount;

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setFloat(1, balance);
                updateStmt.setString(2, savingAccountNumber);
                updateStmt.executeUpdate();
                logger.info("Deposit successful for account: {}, amount: {}, new balance: {}", savingAccountNumber, amount, balance);
            }

        } catch (SQLException e) {
            logger.error("SQL error during deposit for account: {}", savingAccountNumber, e);
            done = false;
        } catch (Exception e) {
            logger.error("Unexpected error during deposit for account: {}", savingAccountNumber, e);
            done = false;
        }

        return done;
    }

    public boolean Withdraw(String custID) {
        boolean done = !savingAccountNumber.equals("") && !customerID.equals("") && !(balance == 0);

        if (!done) {
            logger.warn("Withdraw validation failed: empty account number, customer ID, or zero balance");
            return false;
        }

        DBConnection dbConnection = new DBConnection();
        String selectSql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
        String updateSql = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, savingAccountNumber);
                selectStmt.setString(2, custID);
                logger.debug("Executing withdraw query for account: {}", savingAccountNumber);

                try (ResultSet rs = selectStmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

            if (balance >= amount) {
                balance = balance - amount;

                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setFloat(1, balance);
                    updateStmt.setString(2, savingAccountNumber);
                    updateStmt.executeUpdate();
                    logger.info("Withdraw successful for account: {}, amount: {}, new balance: {}", savingAccountNumber, amount, balance);
                }
            } else {
                logger.warn("Insufficient funds for withdrawal from account: {}, balance: {}, requested: {}", savingAccountNumber, balance, amount);
                done = false;
            }

        } catch (SQLException e) {
            logger.error("SQL error during withdraw for account: {}", savingAccountNumber, e);
            done = false;
        } catch (Exception e) {
            logger.error("Unexpected error during withdraw for account: {}", savingAccountNumber, e);
            done = false;
        }

        return done;
    }

    public String getSavingAccountNumber() {
        return savingAccountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerID() {
        return customerID;
    }

    public float getAmount() {
        return amount;
    }
}
