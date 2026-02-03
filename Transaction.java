/******************************************************************************
*	Program Author: Kavita Mishra for CSCI 6810 Java and the Internet	  *
*	Date: September, 2018													      *
*   Updated: Performance improvements - UUID generation, PreparedStatement,   *
*            try-with-resources, typed collections                            *
*******************************************************************************/
package com.mishra;

import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
    private List<List<String>> transactionStore = new ArrayList<>();

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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
        transactionNumber = UUID.randomUUID().toString().substring(0, 8);
        transactionTime = LocalTime.now().format(TIME_FORMATTER);
        transactionDate = LocalDate.now().format(DATE_FORMATTER);

        String sql = "INSERT INTO Transactions(TransactionNumber, TransactionType, TransactionAmount, " +
                     "TransactionTime, TransactionDate, FromAccount, ToAccount, CustomerID) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, transactionNumber);
            pstmt.setString(2, transactionType);
            pstmt.setFloat(3, amount);
            pstmt.setString(4, transactionTime);
            pstmt.setString(5, transactionDate);
            pstmt.setString(6, fromAccount);
            pstmt.setString(7, toAccount);
            pstmt.setString(8, customerID);

            pstmt.executeUpdate();

        } catch (SQLException e) {
            logSQLException(e);
            return null;
        }
        return transactionNumber;
    }

    public List<List<String>> searchTransaction(String username) {
        if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
            return transactionStore;
        }

        String sql = "SELECT TransactionNumber, TransactionAmount, TransactionType, " +
                     "TransactionTime, TransactionDate, FromAccount, ToAccount " +
                     "FROM Transactions WHERE TransactionDate BETWEEN ? AND ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    List<String> row = new ArrayList<>();
                    row.add(rs.getString("TransactionNumber"));
                    row.add(rs.getString("TransactionAmount"));
                    row.add(rs.getString("TransactionType"));
                    row.add(rs.getString("TransactionTime"));
                    row.add(rs.getString("TransactionDate"));
                    row.add(rs.getString("FromAccount"));
                    row.add(rs.getString("ToAccount"));
                    transactionStore.add(row);
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }
        return transactionStore;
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
