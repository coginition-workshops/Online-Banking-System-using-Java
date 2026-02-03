/******************************************************************************
*   Updated: Performance improvements - PreparedStatement, try-with-resources,*
*            typed collections, removed object creation inside loop           *
*******************************************************************************/
package com.mishra;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class EnquireTransaction {

    public List<List<Object>> fetchTransaction(String username, String startDate, String endDate) {
        List<String> columnNames = new ArrayList<>();
        List<List<Object>> rows = new ArrayList<>();

        if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
            return rows;
        }

        columnNames.add("Trans_Number");
        columnNames.add("Trans_Amount");
        columnNames.add("Trans_Time");
        columnNames.add("Trans_Date");
        columnNames.add("From_Acc");
        columnNames.add("To_Acc");
        columnNames.add("Trans_Type");

        String sql = "SELECT * FROM Transactions WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, startDate);
            pstmt.setString(3, endDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData rsmd = rs.getMetaData();
                DBConnection dbHelper = new DBConnection();

                while (rs.next()) {
                    List<Object> row = dbHelper.getNextRow(rs, rsmd);
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            logSQLException(e);
        }

        return rows;
    }

    @Deprecated
    public Object[] FetchTransaction(String username, String startDate, String endDate) {
        List<List<Object>> rows = fetchTransaction(username, startDate, endDate);

        List<String> columnNames = new ArrayList<>();
        columnNames.add("Trans_Number");
        columnNames.add("Trans_Amount");
        columnNames.add("Trans_Time");
        columnNames.add("Trans_Date");
        columnNames.add("From_Acc");
        columnNames.add("To_Acc");
        columnNames.add("Trans_Type");

        return new Object[] { columnNames, rows };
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



