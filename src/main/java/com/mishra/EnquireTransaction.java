package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * EnquireTransaction class for fetching transaction history.
 * Security improvements:
 * - PreparedStatement for SQL injection prevention
 * - Modern Java generics instead of raw Vector
 */
public class EnquireTransaction {

    private static final Logger logger = LoggerFactory.getLogger(EnquireTransaction.class);

    /**
     * Fetches transactions for a customer within date range.
     * 
     * @param username the customer username
     * @param startDate start date for search
     * @param endDate end date for search
     * @return array containing column names and row data
     */
    @SuppressWarnings("unchecked")
    public List<Object>[] fetchTransaction(String username, String startDate, String endDate) {
        List<String> columnNames = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();

        String sanitizedUsername = InputValidator.sanitize(username);
        String sanitizedStartDate = InputValidator.sanitize(startDate);
        String sanitizedEndDate = InputValidator.sanitize(endDate);

        if (sanitizedStartDate.isEmpty() || sanitizedEndDate.isEmpty()) {
            logger.warn("Transaction fetch failed: date range not specified");
            return createEmptyResult();
        }

        String sql = """
            SELECT * FROM Transactions 
            WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?
            """;

        try (DBConnection toDB = new DBConnection();
             Connection dbConn = toDB.openConn()) {
            
            if (dbConn == null) {
                logger.error("Failed to open database connection");
                return createEmptyResult();
            }

            columnNames.add("Trans_Number");
            columnNames.add("Trans_Amount");
            columnNames.add("Trans_Time");
            columnNames.add("Trans_Date");
            columnNames.add("From_Acc");
            columnNames.add("To_Acc");
            columnNames.add("Trans_Type");

            try (PreparedStatement stmt = dbConn.prepareStatement(sql)) {
                stmt.setString(1, sanitizedUsername);
                stmt.setString(2, sanitizedStartDate);
                stmt.setString(3, sanitizedEndDate);

                try (ResultSet rslt = stmt.executeQuery()) {
                    ResultSetMetaData rsmd = rslt.getMetaData();
                    DBConnection dc = new DBConnection();
                    
                    while (rslt.next()) {
                        rows.add(dc.getNextRow(rslt, rsmd));
                    }
                }
            }

            logger.info("Transaction fetch completed: {} results for user {}", 
                rows.size(), sanitizedUsername);

        } catch (SQLException e) {
            logger.error("Database error fetching transactions", e);
        } catch (Exception e) {
            logger.error("Unexpected error fetching transactions", e);
        }

        List<Object>[] transInfo = new List[2];
        transInfo[0] = new ArrayList<>(columnNames);
        transInfo[1] = new ArrayList<>(rows);
        return transInfo;
    }

    @SuppressWarnings("unchecked")
    private List<Object>[] createEmptyResult() {
        List<Object>[] result = new List[2];
        result[0] = new ArrayList<>();
        result[1] = new ArrayList<>();
        return result;
    }
}
