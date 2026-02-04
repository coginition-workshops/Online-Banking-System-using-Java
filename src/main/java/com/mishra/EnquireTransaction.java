package com.mishra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Vector;

public class EnquireTransaction {

    private static final Logger logger = LoggerFactory.getLogger(EnquireTransaction.class);

    private String userName;
    private String startDate;
    private String endDate;
    private Vector<String> columnNames;
    private Vector<Vector<Object>> rows;

    public Vector<?>[] FetchTransaction(String userName, String startDate, String endDate) {
        boolean done = !startDate.equals("") && !endDate.equals("");

        Vector<String> cNames = new Vector<>();
        Vector<Vector<Object>> rowData = new Vector<>();

        if (!done) {
            logger.warn("FetchTransaction validation failed: empty start or end date");
            return new Vector<?>[]{cNames, rowData};
        }

        cNames.addElement("Trans_Number");
        cNames.addElement("Trans_Amount");
        cNames.addElement("Trans_Time");
        cNames.addElement("Trans_Date");
        cNames.addElement("From_Acc");
        cNames.addElement("To_Acc");
        cNames.addElement("Trans_Type");

        DBConnection dbConnection = new DBConnection();
        String sql = "SELECT * FROM Transactions WHERE CustomerID = ? AND TransactionDate BETWEEN ? AND ?";

        try (Connection conn = dbConnection.openConn()) {
            if (conn == null) {
                logger.error("Failed to obtain database connection");
                return new Vector<?>[]{cNames, rowData};
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, userName);
                stmt.setString(2, startDate);
                stmt.setString(3, endDate);

                try (ResultSet rs = stmt.executeQuery()) {
                    ResultSetMetaData rsmd = rs.getMetaData();

                    while (rs.next()) {
                        DBConnection dc = new DBConnection();
                        rowData.addElement(dc.getNextRow(rs, rsmd));
                    }
                }
            }

            logger.info("FetchTransaction completed for user: {}, found {} records", userName, rowData.size());

        } catch (SQLException e) {
            logger.error("SQL error during FetchTransaction for user: {}", userName, e);
        } catch (Exception e) {
            logger.error("Unexpected error during FetchTransaction for user: {}", userName, e);
        }

        Vector<?>[] transInfo = new Vector<?>[2];
        transInfo[0] = cNames;
        transInfo[1] = rowData;
        return transInfo;
    }

    public String getUserName() {
        return userName;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }
}
