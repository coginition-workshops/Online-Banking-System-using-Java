/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*   Modernized for Java 17 with HikariCP connection pooling                   *
*******************************************************************************/

package com.mishra;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DBConnection implements AutoCloseable {

    private static volatile HikariDataSource dataSource;
    private static final Object LOCK = new Object();
    
    private static String jdbcUrl = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;encrypt=false;trustServerCertificate=true";
    private static String driverClassName = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private static String username = null;
    private static String password = null;
    
    private Connection connection;

    public DBConnection() {
        initializeDataSource();
    }
    
    private static void initializeDataSource() {
        if (dataSource == null) {
            synchronized (LOCK) {
                if (dataSource == null) {
                    HikariConfig config = new HikariConfig();
                    config.setJdbcUrl(jdbcUrl);
                    config.setDriverClassName(driverClassName);
                    if (username != null) {
                        config.setUsername(username);
                    }
                    if (password != null) {
                        config.setPassword(password);
                    }
                    config.setMaximumPoolSize(10);
                    config.setMinimumIdle(2);
                    config.setIdleTimeout(30000);
                    config.setConnectionTimeout(30000);
                    config.setMaxLifetime(1800000);
                    config.setPoolName("BankingPool");
                    
                    dataSource = new HikariDataSource(config);
                }
            }
        }
    }
    
    public static void configureForTesting(String url, String driver, String user, String pass) {
        synchronized (LOCK) {
            if (dataSource != null) {
                dataSource.close();
                dataSource = null;
            }
            jdbcUrl = url;
            driverClassName = driver;
            username = user;
            password = pass;
        }
    }

    public Connection openConn() {
        try {
            connection = dataSource.getConnection();
        } catch (SQLException e) {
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
    
    @Override
    public void close() {
        closeConn();
    }
    
    public static void shutdownPool() {
        synchronized (LOCK) {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
                dataSource = null;
            }
        }
    }

    public List<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        List<Object> currentRow = new ArrayList<>();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                case Types.NVARCHAR:
                    currentRow.add(rs.getString(i));
                    break;
                case Types.INTEGER:
                case Types.BIGINT:
                    currentRow.add(rs.getLong(i));
                    break;
                case Types.DOUBLE:
                    currentRow.add(rs.getDouble(i));
                    break;
                case Types.FLOAT:
                case Types.REAL:
                    currentRow.add(rs.getFloat(i));
                    break;
                default:
                    System.out.println("Type was: " + rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
