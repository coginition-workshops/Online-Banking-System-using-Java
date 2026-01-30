package com.mishra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database connection manager with environment-based configuration.
 * Credentials are read from environment variables for security.
 * Implements AutoCloseable for try-with-resources support.
 */
public class DBConnection implements AutoCloseable {

    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);
    
    private Connection connection;
    private final String url;
    private final String username;
    private final String password;

    /**
     * Creates a new database connection using environment variables.
     * Required environment variables:
     * - DB_URL: JDBC connection URL
     * - DB_USERNAME: Database username
     * - DB_PASSWORD: Database password
     */
    public DBConnection() {
        this.url = getEnvOrDefault("DB_URL", 
            "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;encrypt=true;trustServerCertificate=true");
        this.username = getEnvOrDefault("DB_USERNAME", "");
        this.password = getEnvOrDefault("DB_PASSWORD", "");
        this.connection = null;
    }

    /**
     * Gets environment variable value or returns default.
     */
    private String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }

    /**
     * Opens a database connection.
     * @return Connection object or null if connection fails
     */
    public Connection openConn() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            if (username.isEmpty()) {
                connection = DriverManager.getConnection(url);
            } else {
                connection = DriverManager.getConnection(url, username, password);
            }
            logger.debug("Database connection opened successfully");
        } catch (ClassNotFoundException e) {
            logger.error("SQL Server JDBC driver not found", e);
            connection = null;
        } catch (SQLException e) {
            logger.error("Failed to open database connection", e);
            connection = null;
        }
        return connection;
    }

    /**
     * Closes the database connection.
     */
    public void closeConn() {
        if (connection != null) {
            try {
                connection.close();
                logger.debug("Database connection closed successfully");
            } catch (SQLException e) {
                logger.error("Failed to close database connection", e);
            }
        }
    }

    /**
     * AutoCloseable implementation for try-with-resources.
     */
    @Override
    public void close() {
        closeConn();
    }

    /**
     * Extracts a row from ResultSet as a List of Objects.
     * Uses modern Java features: generics, valueOf() instead of deprecated constructors.
     * 
     * @param rs ResultSet positioned at current row
     * @param rsmd ResultSetMetaData for column information
     * @return List containing column values
     * @throws SQLException if database access error occurs
     */
    public List<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        List<Object> currentRow = new ArrayList<>();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR, Types.LONGVARCHAR -> currentRow.add(rs.getString(i));
                case Types.INTEGER -> currentRow.add(Long.valueOf(rs.getLong(i)));
                case Types.DOUBLE -> currentRow.add(Double.valueOf(rs.getDouble(i)));
                case Types.FLOAT -> currentRow.add(Float.valueOf(rs.getFloat(i)));
                default -> logger.warn("Unhandled column type: {}", rsmd.getColumnTypeName(i));
            }
        }

        return currentRow;
    }
}
