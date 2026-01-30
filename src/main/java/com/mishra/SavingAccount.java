package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * SavingAccount class for savings account operations.
 * Security improvements:
 * - PreparedStatement for SQL injection prevention
 * - Input validation
 * - Proper resource management with try-with-resources
 */
public class SavingAccount {

    private static final Logger logger = LoggerFactory.getLogger(SavingAccount.class);

    private String savingAccountNumber;
    private final String customerName;
    private final String customerId;
    private float balance = -1;
    private float amount = -1;

    /**
     * Constructor with account details for opening new account.
     */
    public SavingAccount(String accountNum, String custName, String custId, String amt) {
        this.savingAccountNumber = InputValidator.sanitize(accountNum);
        this.customerName = InputValidator.sanitize(custName);
        this.customerId = InputValidator.sanitize(custId);
        this.amount = InputValidator.parseAmount(amt);
    }

    /**
     * Constructor with account number only.
     */
    public SavingAccount(String accountNum) {
        this.savingAccountNumber = InputValidator.sanitize(accountNum);
        this.customerName = null;
        this.customerId = null;
    }

    /**
     * Default constructor.
     */
    public SavingAccount() {
        this.savingAccountNumber = null;
        this.customerName = null;
        this.customerId = null;
    }

    /**
     * Opens a new savings account.
     * 
     * @return true if account opened successfully
     */
    public boolean openAcct() {
        if (savingAccountNumber == null || savingAccountNumber.isEmpty()) {
            logger.warn("Cannot open account: account number is empty");
            return false;
        }

        String checkSql = "SELECT SavingAccountNumber FROM SavingAccount WHERE SavingAccountNumber = ?";
        String insertSql = "INSERT INTO SavingAccount(SavingAccountNumber, CustomerName, Balance, CustomerID) VALUES (?, ?, ?, ?)";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return false;
            }

            try (PreparedStatement checkStmt = dbConn.prepareStatement(checkSql)) {
                checkStmt.setString(1, savingAccountNumber);
                try (ResultSet rslt = checkStmt.executeQuery()) {
                    if (rslt.next()) {
                        logger.warn("Account already exists: {}", savingAccountNumber);
                        return false;
                    }
                }
            }

            try (PreparedStatement insertStmt = dbConn.prepareStatement(insertSql)) {
                insertStmt.setString(1, savingAccountNumber);
                insertStmt.setString(2, customerName);
                insertStmt.setFloat(3, amount > 0 ? amount : 0);
                insertStmt.setString(4, customerId);
                insertStmt.executeUpdate();
                logger.info("Savings account opened: {}", savingAccountNumber);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Database error opening account", e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error opening account", e);
            return false;
        }
    }

    /**
     * Gets savings account number for a customer.
     * 
     * @param customerId the customer ID
     * @return account number or null if not found
     */
    public String getAccno(String customerId) {
        String sql = "SELECT SavingAccountNumber FROM SavingAccount WHERE CustomerID = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return null;
            }

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, InputValidator.sanitize(customerId));
                try (ResultSet rslt = stmt.executeQuery()) {
                    if (rslt.next()) {
                        savingAccountNumber = rslt.getString("SavingAccountNumber");
                        return savingAccountNumber;
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Database error getting account number", e);
        }
        return null;
    }

    /**
     * Gets balance for current account.
     * 
     * @return account balance or -1 if error
     */
    public float getBalance() {
        if (savingAccountNumber == null || savingAccountNumber.isEmpty()) {
            return -1;
        }

        String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return -1;
            }

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, savingAccountNumber);
                try (ResultSet rslt = stmt.executeQuery()) {
                    if (rslt.next()) {
                        balance = rslt.getFloat("Balance");
                        return balance;
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Database error getting balance", e);
        } catch (Exception e) {
            logger.error("Unexpected error getting balance", e);
        }
        return -1;
    }

    /**
     * Gets balance for specified account number.
     * 
     * @param saveAcctNumber the account number
     * @return account balance or -1 if error
     */
    public float getBalance(String saveAcctNumber) {
        String sql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return -1;
            }

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, InputValidator.sanitize(saveAcctNumber));
                try (ResultSet rslt = stmt.executeQuery()) {
                    if (rslt.next()) {
                        balance = rslt.getFloat("Balance");
                        return balance;
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Database error getting balance", e);
        } catch (Exception e) {
            logger.error("Unexpected error getting balance", e);
        }
        return -1;
    }

    /**
     * Deposits amount into savings account.
     * 
     * @param custId the customer ID for verification
     * @return true if deposit successful
     */
    public boolean deposit(String custId) {
        if (savingAccountNumber == null || savingAccountNumber.isEmpty()) {
            logger.warn("Deposit failed: account number is empty");
            return false;
        }
        if (amount <= 0) {
            logger.warn("Deposit failed: invalid amount");
            return false;
        }

        String selectSql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
        String updateSql = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return false;
            }

            try (PreparedStatement selectStmt = dbConn.prepareStatement(selectSql)) {
                selectStmt.setString(1, savingAccountNumber);
                selectStmt.setString(2, InputValidator.sanitize(custId));
                try (ResultSet rslt = selectStmt.executeQuery()) {
                    if (rslt.next()) {
                        balance = rslt.getFloat("Balance");
                    } else {
                        logger.warn("Deposit failed: account not found or customer mismatch");
                        return false;
                    }
                }
            }

            float newBalance = balance + amount;

            try (PreparedStatement updateStmt = dbConn.prepareStatement(updateSql)) {
                updateStmt.setFloat(1, newBalance);
                updateStmt.setString(2, savingAccountNumber);
                updateStmt.executeUpdate();
                logger.info("Deposit successful: {} to account {}", amount, savingAccountNumber);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Database error during deposit", e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during deposit", e);
            return false;
        }
    }

    /**
     * Withdraws amount from savings account.
     * 
     * @param custId the customer ID for verification
     * @return true if withdrawal successful
     */
    public boolean withdraw(String custId) {
        if (savingAccountNumber == null || savingAccountNumber.isEmpty()) {
            logger.warn("Withdrawal failed: account number is empty");
            return false;
        }
        if (amount <= 0) {
            logger.warn("Withdrawal failed: invalid amount");
            return false;
        }

        String selectSql = "SELECT Balance FROM SavingAccount WHERE SavingAccountNumber = ? AND CustomerID = ?";
        String updateSql = "UPDATE SavingAccount SET Balance = ? WHERE SavingAccountNumber = ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return false;
            }

            try (PreparedStatement selectStmt = dbConn.prepareStatement(selectSql)) {
                selectStmt.setString(1, savingAccountNumber);
                selectStmt.setString(2, InputValidator.sanitize(custId));
                try (ResultSet rslt = selectStmt.executeQuery()) {
                    if (rslt.next()) {
                        balance = rslt.getFloat("Balance");
                    } else {
                        logger.warn("Withdrawal failed: account not found or customer mismatch");
                        return false;
                    }
                }
            }

            if (balance < amount) {
                logger.warn("Withdrawal failed: insufficient funds");
                return false;
            }

            float newBalance = balance - amount;

            try (PreparedStatement updateStmt = dbConn.prepareStatement(updateSql)) {
                updateStmt.setFloat(1, newBalance);
                updateStmt.setString(2, savingAccountNumber);
                updateStmt.executeUpdate();
                logger.info("Withdrawal successful: {} from account {}", amount, savingAccountNumber);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Database error during withdrawal", e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during withdrawal", e);
            return false;
        }
    }
}
