package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CheckingAccount {

    private static final Logger logger = LoggerFactory.getLogger(CheckingAccount.class);

    private String checkingAccountNumber;
    private String customerName;
    private String customerID;
    private float balance = -1;
    private float amount = -1;

    public CheckingAccount(String caNum, String custName, String custID, String amt) {
        this.checkingAccountNumber = caNum;
        this.customerName = custName;
        this.customerID = custID;
        this.amount = Float.parseFloat(amt);
    }

    public CheckingAccount(String caNum) {
        this.checkingAccountNumber = caNum;
    }

    public CheckingAccount() {
    }

    public boolean openAcct() {
        boolean done = false;
        DBConnection dbConnection = new DBConnection();

        String checkSql = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CheckingAccountNumber = ?";
        String insertSql = "INSERT INTO CheckingAccount(CheckingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, checkingAccountNumber);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        logger.info("Checking account already exists: {}", checkingAccountNumber);
                        return false;
                    }
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, checkingAccountNumber);
                insertStmt.setString(2, customerName);
                insertStmt.setFloat(3, amount);
                insertStmt.setString(4, customerID);
                insertStmt.executeUpdate();
                logger.info("Checking account created successfully: {}", checkingAccountNumber);
                done = true;
            }

        } catch (SQLException e) {
            logger.error("SQL error during account creation for: {}", checkingAccountNumber, e);
        } catch (Exception e) {
            logger.error("Unexpected error during account creation for: {}", checkingAccountNumber, e);
        }

        return done;
    }

    public String getAccno(String custID) {
        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT CheckingAccountNumber FROM CheckingAccount WHERE CustomerID = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return checkingAccountNumber;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, custID);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        checkingAccountNumber = rs.getString("CheckingAccountNumber");
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during getAccno for customerID: {}", custID, e);
        }

        return checkingAccountNumber;
    }

    public float getBalance() {
        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return balance;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, checkingAccountNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during getBalance for account: {}", checkingAccountNumber, e);
        } catch (Exception e) {
            logger.error("Unexpected error during getBalance for account: {}", checkingAccountNumber, e);
        }

        return balance;
    }

    public float getBalance(String chkAcctNumber) {
        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return balance;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, chkAcctNumber);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("SQL error during getBalance for account: {}", chkAcctNumber, e);
        } catch (Exception e) {
            logger.error("Unexpected error during getBalance for account: {}", chkAcctNumber, e);
        }

        return balance;
    }

    public boolean deposit(String custID) {
        boolean done = !checkingAccountNumber.equals("") && !customerID.equals("");

        if (!done) {
            logger.warn("Deposit validation failed: empty account number or customer ID");
            return false;
        }

        DBConnection dbConnection = new DBConnection();
        String selectSql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
        String updateSql = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, checkingAccountNumber);
                selectStmt.setString(2, custID);
                logger.debug("Executing deposit query for account: {}", checkingAccountNumber);

                try (ResultSet rs = selectStmt.executeQuery()) {
                    while (rs.next()) {
                        balance = rs.getFloat(1);
                    }
                }
            }

            balance = balance + amount;

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setFloat(1, balance);
                updateStmt.setString(2, checkingAccountNumber);
                updateStmt.executeUpdate();
                logger.info("Deposit successful for account: {}, amount: {}, new balance: {}", checkingAccountNumber, amount, balance);
            }

        } catch (SQLException e) {
            logger.error("SQL error during deposit for account: {}", checkingAccountNumber, e);
            done = false;
        } catch (Exception e) {
            logger.error("Unexpected error during deposit for account: {}", checkingAccountNumber, e);
            done = false;
        }

        return done;
    }

    public boolean Withdraw(String custID) {
        boolean done = !checkingAccountNumber.equals("") && !customerID.equals("");

        if (!done) {
            logger.warn("Withdraw validation failed: empty account number or customer ID");
            return false;
        }

        DBConnection dbConnection = new DBConnection();
        String selectSql = "SELECT Balance FROM CheckingAccount WHERE CheckingAccountNumber = ? AND CustomerID = ?";
        String updateSql = "UPDATE CheckingAccount SET Balance = ? WHERE CheckingAccountNumber = ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return false;
            }

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setString(1, checkingAccountNumber);
                selectStmt.setString(2, custID);
                logger.debug("Executing withdraw query for account: {}", checkingAccountNumber);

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
                    updateStmt.setString(2, checkingAccountNumber);
                    updateStmt.executeUpdate();
                    logger.info("Withdraw successful for account: {}, amount: {}, new balance: {}", checkingAccountNumber, amount, balance);
                }
            } else {
                logger.warn("Insufficient funds for withdrawal from account: {}, balance: {}, requested: {}", checkingAccountNumber, balance, amount);
                done = false;
            }

        } catch (SQLException e) {
            logger.error("SQL error during withdraw for account: {}", checkingAccountNumber, e);
            done = false;
        } catch (Exception e) {
            logger.error("Unexpected error during withdraw for account: {}", checkingAccountNumber, e);
            done = false;
        }

        return done;
    }

    public String getCheckingAccountNumber() {
        return checkingAccountNumber;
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
