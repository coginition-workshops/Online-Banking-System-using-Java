/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Updated: Performance improvements - Connection pooling, PreparedStatement *
*******************************************************************************/

package com.mishra;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DBConnection {

    private static final HikariDataSource dataSource;
    private static final String URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";

    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(URL);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Deprecated
    public Connection openConn() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Deprecated
    public void closeConn() {
    }

    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    public List<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        List<Object> currentRow = new ArrayList<>();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                    currentRow.add(rs.getString(i));
                    break;
                case Types.INTEGER:
                    currentRow.add(Long.valueOf(rs.getLong(i)));
                    break;
                case Types.DOUBLE:
                    currentRow.add(Double.valueOf(rs.getDouble(i)));
                    break;
                case Types.FLOAT:
                    currentRow.add(Float.valueOf(rs.getFloat(i)));
                    break;
                default:
                    currentRow.add(rs.getObject(i));
            }
        }
        return currentRow;
    }
}
