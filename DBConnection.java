/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;

public class DBConnection {

    private Connection connection;
    private String URL;
    private long connectionStartTime;

    public DBConnection() {
        URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        connection = null;
    }

    public Connection openConn() {
        connectionStartTime = System.currentTimeMillis();
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(URL);
            
            long durationMs = System.currentTimeMillis() - connectionStartTime;
            DatadogMetrics.recordDatabaseOperation("connect", durationMs, true);
            
            if (durationMs > 1000) {
                DatadogMetrics.recordBusinessEvent("Slow DB Connection", "Connection took " + durationMs + "ms");
            }
        }
        catch (Exception e) {
            long durationMs = System.currentTimeMillis() - connectionStartTime;
            DatadogMetrics.recordDatabaseOperation("connect", durationMs, false);
            DatadogMetrics.recordError("ConnectionException", "openConn");
            System.err.println("Failed to open database connection: " + e.getMessage());
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        try {
            if (connection != null) {
                connection.close();
                DatadogMetrics.recordDatabaseOperation("disconnect", 0, true);
            }
        }
        catch (Exception e) {
            DatadogMetrics.recordDatabaseOperation("disconnect", 0, false);
            DatadogMetrics.recordError("DisconnectException", "closeConn");
            System.err.println("Can't close the database connection: " + e.getMessage());
        }
    }

    public Vector getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector currentRow = new Vector();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                    currentRow.addElement(rs.getString(i));
                    break;
                case Types.INTEGER:
                    currentRow.addElement(new Long(rs.getLong(i)));
                    break;
                case Types.DOUBLE:
                    currentRow.addElement(new Double(rs.getDouble(i)));
                    break;
                case Types.FLOAT:
                    currentRow.addElement(new Float(rs.getFloat(i)));
                    break;
                default:
                    break;
            }
        }

        return currentRow;
    }
}
