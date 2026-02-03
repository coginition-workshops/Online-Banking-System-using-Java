/******************************************************************************
*   Updated: February 2026 - Migrated to Java 21                              *
*******************************************************************************/
package com.mishra;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnquireTransaction {

    public record TransactionResult(List<String> columnNames, List<List<Object>> rows) {}

    public TransactionResult fetchTransaction(String userName, String startDate, String endDate) {
        List<String> columnNames = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();

        if (startDate.isEmpty() || endDate.isEmpty()) {
            return new TransactionResult(columnNames, rows);
        }

        columnNames.add("Trans_Number");
        columnNames.add("Trans_Amount");
        columnNames.add("Trans_Time");
        columnNames.add("Trans_Date");
        columnNames.add("From_Acc");
        columnNames.add("To_Acc");
        columnNames.add("Trans_Type");

        String sql = """
            SELECT * FROM Transactions 
            WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?
            """;

        DBConnection toDB = new DBConnection();
        try (Connection dbConn = toDB.openConn();
             PreparedStatement stmt = dbConn.prepareStatement(sql)) {

            stmt.setString(1, userName);
            stmt.setString(2, startDate);
            stmt.setString(3, endDate);

            try (ResultSet rslt = stmt.executeQuery()) {
                ResultSetMetaData rsmd = rslt.getMetaData();

                while (rslt.next()) {
                    List<Object> row = toDB.getNextRow(rslt, rsmd);
                    rows.add(row);
                }
            }

        } catch (SQLException e) {
            logSQLException(e);
        } catch (Exception e) {
            System.out.println("Exception: " + e);
            e.printStackTrace();
        }

        return new TransactionResult(columnNames, rows);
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



