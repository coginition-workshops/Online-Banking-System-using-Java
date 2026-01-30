package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Transaction class for recording and searching transactions.
 * Security improvements:
 * - PreparedStatement for SQL injection prevention
 * - Input validation
 * - Modern Java features (generics, java.time API)
 */
public class Transaction {

    private static final Logger logger = LoggerFactory.getLogger(Transaction.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String transactionNumber;
    private String transactionType;
    private String transactionTime;
    private String transactionDate;
    private String fromAccount;
    private String toAccount;
    private String customerId;
    private float amount = -1;
    private String startDate;
    private String endDate;
    private final List<List<String>> transStore = new ArrayList<>();

    /**
     * Constructor for deposit/withdrawal transactions.
     */
    public Transaction(String accountType, String custId, String amt) {
        this.toAccount = InputValidator.sanitize(accountType);
        this.customerId = InputValidator.sanitize(custId);
        this.amount = InputValidator.parseAmount(amt);
        this.transactionType = "Deposit";
    }

    /**
     * Constructor for transfer transactions.
     */
    public Transaction(String toAcc, String fromAcc, String custId, String amt, String transType) {
        this.toAccount = InputValidator.sanitize(toAcc);
        this.fromAccount = InputValidator.sanitize(fromAcc);
        this.customerId = InputValidator.sanitize(custId);
        this.transactionType = InputValidator.sanitize(transType);
        this.amount = InputValidator.parseAmount(amt);
    }

    /**
     * Constructor for transaction search.
     */
    public Transaction(String startDate, String endDate) {
        this.startDate = InputValidator.sanitize(startDate);
        this.endDate = InputValidator.sanitize(endDate);
    }

    /**
     * Records a new transaction.
     * 
     * @return transaction number if successful, null otherwise
     */
    public String recordTransaction() {
        String checkSql = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?";
        String insertSql = """
            INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, 
                TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) 
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return null;
            }

            Random rand = new Random();
            boolean exists = true;
            
            while (exists) {
                int n = rand.nextInt(9000) + 1000;
                transactionNumber = Integer.toString(n);
                
                try (PreparedStatement checkStmt = dbConn.prepareStatement(checkSql)) {
                    checkStmt.setString(1, transactionNumber);
                    try (ResultSet rslt = checkStmt.executeQuery()) {
                        exists = rslt.next();
                    }
                }
            }

            LocalTime nowTime = LocalTime.now();
            LocalDate nowDate = LocalDate.now();
            transactionTime = nowTime.format(TIME_FORMATTER);
            transactionDate = nowDate.format(DATE_FORMATTER);

            try (PreparedStatement insertStmt = dbConn.prepareStatement(insertSql)) {
                insertStmt.setString(1, transactionNumber);
                insertStmt.setString(2, transactionType);
                insertStmt.setFloat(3, amount);
                insertStmt.setString(4, transactionTime);
                insertStmt.setString(5, transactionDate);
                insertStmt.setString(6, fromAccount);
                insertStmt.setString(7, toAccount);
                insertStmt.setString(8, customerId);
                insertStmt.executeUpdate();
                logger.info("Transaction recorded: {} type={} amount={}", 
                    transactionNumber, transactionType, amount);
                return transactionNumber;
            }

        } catch (SQLException e) {
            logger.error("Database error recording transaction", e);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error recording transaction", e);
            return null;
        }
    }

    /**
     * Searches transactions within date range.
     * 
     * @param username the customer username
     * @return list of transactions
     */
    public List<List<String>> searchTransaction(String username) {
        if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
            logger.warn("Search failed: date range not specified");
            return transStore;
        }

        String sql = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN ? AND ?";

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return transStore;
            }

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, startDate);
                stmt.setString(2, endDate);
                
                try (ResultSet rslt = stmt.executeQuery()) {
                    while (rslt.next()) {
                        List<String> row = new ArrayList<>();
                        row.add(rslt.getString("TransactionNumber"));
                        row.add(rslt.getString("TransactionAmount"));
                        row.add(rslt.getString("TransactionType"));
                        row.add(rslt.getString("TransactionTime"));
                        row.add(rslt.getString("TransactionDate"));
                        row.add(rslt.getString("FromAccount"));
                        row.add(rslt.getString("ToAccount"));
                        transStore.add(row);
                    }
                }
            }

            logger.info("Transaction search completed: {} results", transStore.size());

        } catch (SQLException e) {
            logger.error("Database error searching transactions", e);
        } catch (Exception e) {
            logger.error("Unexpected error searching transactions", e);
        }

        return transStore;
    }
}
