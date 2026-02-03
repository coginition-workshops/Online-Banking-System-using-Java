/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*	Updated: February, 2026 - Upgraded to Java 17                             *
*******************************************************************************/

package com.mishra;

import java.util.Vector;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;

public class DBConnection {

    private Connection connection;
    private final String URL;

    public DBConnection() {
        URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;encrypt=true;trustServerCertificate=true;";
        connection = null;
    }

    public Connection openConn() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(URL);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Can't close the database connection.");
        }
    }

    public Vector<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector<Object> currentRow = new Vector<>();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR, Types.LONGVARCHAR -> currentRow.addElement(rs.getString(i));
                case Types.INTEGER -> currentRow.addElement(rs.getLong(i));
                case Types.DOUBLE -> currentRow.addElement(rs.getDouble(i));
                case Types.FLOAT -> currentRow.addElement(rs.getFloat(i));
                default -> System.out.println("Type was: " + rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
