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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Transaction {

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
    private final List<List<String>> transStore = new ArrayList<>();

    public Transaction(String accountType, String customerID, String amount) {
        this.toAccount = accountType;
        this.customerID = customerID;
        this.amount = Float.parseFloat(amount);
    }

    public Transaction(String toAccount, String fromAccount, String customerID, String amount, String transactionType) {
        this.toAccount = toAccount;
        this.fromAccount = fromAccount;
        this.customerID = customerID;
        this.transactionType = transactionType;
        this.amount = Float.parseFloat(amount);
    }

    public Transaction(String startDate, String endDate) {
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public String recordTransaction() {
        String checkSql = """
            SELECT TransactionNumber FROM Transactions WHERE TransactionNumber = ?
            """;

        String insertSql = """
            INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, 
                TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn()) {

            Random rand = new Random();
            boolean exists = true;

            while (exists) {
                int n = rand.nextInt(9999) + 1000;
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
            DateTimeFormatter formatterTime = DateTimeFormatter.ofPattern("HH:mm:ss");
            DateTimeFormatter formatterDate = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            transactionTime = nowTime.format(formatterTime);
            transactionDate = nowDate.format(formatterDate);

            try (PreparedStatement insertStmt = dbConn.prepareStatement(insertSql)) {
                insertStmt.setString(1, transactionNumber);
                insertStmt.setString(2, transactionType);
                insertStmt.setFloat(3, amount);
                insertStmt.setString(4, transactionTime);
                insertStmt.setString(5, transactionDate);
                insertStmt.setString(6, fromAccount);
                insertStmt.setString(7, toAccount);
                insertStmt.setString(8, customerID);
                insertStmt.executeUpdate();
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return transactionNumber;
    }

    public List<List<String>> searchTransaction(String userName) {
        if (startDate.isEmpty() || endDate.isEmpty()) {
            return transStore;
        }

        String sql = """
            SELECT * FROM Transactions WHERE TransactionDate BETWEEN ? AND ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement stmt = dbConn.prepareStatement(sql)) {

            stmt.setString(1, startDate);
            stmt.setString(2, endDate);

            try (ResultSet rslt = stmt.executeQuery()) {
                while (rslt.next()) {
                    List<String> columnValues = new ArrayList<>();
                    columnValues.add(rslt.getString("TransactionNumber"));
                    columnValues.add(rslt.getString("TransactionAmount"));
                    columnValues.add(rslt.getString("TransactionType"));
                    columnValues.add(rslt.getString("TransactionTime"));
                    columnValues.add(rslt.getString("TransactionDate"));
                    columnValues.add(rslt.getString("FromAccount"));
                    columnValues.add(rslt.getString("ToAccount"));
                    transStore.add(columnValues);
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return transStore;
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
