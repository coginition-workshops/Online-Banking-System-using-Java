package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.Vector;

public class Transaction {

    private static final Logger logger = LoggerFactory.getLogger(Transaction.class);

    private String transactionNumber;
    private String transactionType;
    private String transactionTime;
    private String transactionDate;
    private String fromAccount;
    private String toAccount;
    private String customerID;
    private float amount = -1;
    private String startDate;
    private String endDate;
    private Vector<Vector<String>> transStore = new Vector<>();

    public Transaction(String accountType, String custID, String amt) {
        this.toAccount = accountType;
        this.customerID = custID;
        this.amount = Float.parseFloat(amt);
    }

    public Transaction(String toAcc, String fromAcc, String custID, String amt, String transType) {
        this.toAccount = toAcc;
        this.fromAccount = fromAcc;
        this.customerID = custID;
        this.transactionType = transType;
        this.amount = Float.parseFloat(amt);
    }

    public Transaction(String startDate, String endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String recordTransaction() {
        boolean done = true;
        DBConnection dbConnection = new DBConnection();

        String checkSql = "SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?";
        String insertSql = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return transactionNumber;
            }

            while (done) {
                Random rand = new Random();
                int n = rand.nextInt(9999) + 1000;
                transactionNumber = Integer.toString(n);

                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setString(1, transactionNumber);
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        done = rs.next();
                    }
                }
            }

            LocalTime nowTime = LocalTime.now();
            LocalDate nowDate = LocalDate.now();
            DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
            DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            transactionTime = nowTime.format(formatterTime);
            transactionDate = nowDate.format(formatterDate);

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, transactionNumber);
                insertStmt.setString(2, transactionType);
                insertStmt.setFloat(3, amount);
                insertStmt.setString(4, transactionTime);
                insertStmt.setString(5, transactionDate);
                insertStmt.setString(6, fromAccount);
                insertStmt.setString(7, toAccount);
                insertStmt.setString(8, customerID);
                insertStmt.executeUpdate();
                logger.info("Transaction recorded successfully: {}", transactionNumber);
            }

        } catch (SQLException e) {
            logger.error("SQL error during transaction recording", e);
        } catch (Exception e) {
            logger.error("Unexpected error during transaction recording", e);
        }

        return transactionNumber;
    }

    public Vector<Vector<String>> searchTransaction(String userName) {
        boolean done = !startDate.equals("") && !endDate.equals("");

        if (!done) {
            logger.warn("Search transaction validation failed: empty start or end date");
            return transStore;
        }

        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT * FROM Transactions WHERE TransactionDate BETWEEN ? AND ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return transStore;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, startDate);
                stmt.setString(2, endDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        Vector<String> columnNames = new Vector<>();

                        String transNumber = rs.getString("TransactionNumber");
                        String transAmount = rs.getString("TransactionAmount");
                        String transType = rs.getString("TransactionType");
                        String transTime = rs.getString("TransactionTime");
                        String transDate = rs.getString("TransactionDate");
                        String fromAcc = rs.getString("FromAccount");
                        String toAcc = rs.getString("ToAccount");

                        columnNames.add(0, transNumber);
                        columnNames.add(1, transAmount);
                        columnNames.add(2, transType);
                        columnNames.add(3, transTime);
                        columnNames.add(4, transDate);
                        columnNames.add(5, fromAcc);
                        columnNames.add(6, toAcc);

                        transStore.add(columnNames);
                    }
                }
            }

            logger.info("Search transaction completed, found {} records", transStore.size());

        } catch (SQLException e) {
            logger.error("SQL error during transaction search", e);
        } catch (Exception e) {
            logger.error("Unexpected error during transaction search", e);
        }

        return transStore;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getTransactionTime() {
        return transactionTime;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public String getFromAccount() {
        return fromAccount;
    }

    public String getToAccount() {
        return toAccount;
    }

    public String getCustomerID() {
        return customerID;
    }

    public float getAmount() {
        return amount;
    }
}
