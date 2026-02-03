/******************************************************************************
*   Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet     *
*   Date: September, 2012                                                     *
*   Updated: February 2026 - Migrated to Java 21                              *
*******************************************************************************/

package com.mishra;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;

public class DBConnection {

    private Connection connection;
    private final String url;

    public DBConnection() {
        this.url = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        this.connection = null;
    }

    public Connection openConn() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(url);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Can't close the database connection: " + e.getMessage());
            }
        }
    }

    public List<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        List<Object> currentRow = new ArrayList<>();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR, Types.LONGVARCHAR -> currentRow.add(rs.getString(i));
                case Types.INTEGER -> currentRow.add(rs.getLong(i));
                case Types.DOUBLE -> currentRow.add(rs.getDouble(i));
                case Types.FLOAT -> currentRow.add(rs.getFloat(i));
                default -> System.out.println("Type was: " + rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
