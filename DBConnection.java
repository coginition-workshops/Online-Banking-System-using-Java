/******************************************************************************
*   Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet
*   Date: September, 2012
*   Updated: Added reliability patterns - connection pooling, retry logic,
*            circuit breaker, and structured logging
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;
import com.mishra.util.*;

public class DBConnection {

    private Connection connection;
    private String URL;
    private String correlationId;
    private boolean usePooling = true;
    private static final BankingLogger logger = BankingLogger.getInstance();

    public DBConnection() {
        URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        connection = null;
        correlationId = logger.generateCorrelationId();
    }

    public DBConnection(String correlationId) {
        URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        connection = null;
        this.correlationId = correlationId != null ? correlationId : logger.generateCorrelationId();
    }

    public DBConnection(boolean usePooling) {
        this();
        this.usePooling = usePooling;
    }

    public Connection openConn() {
        long startTime = System.currentTimeMillis();
        
        try {
            RetryHandler retryHandler = RetryHandler.getInstance();
            
            connection = retryHandler.executeWithRetry(() -> {
                if (usePooling) {
                    return ConnectionPool.getInstance().getConnection(correlationId);
                } else {
                    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                    return DriverManager.getConnection(URL);
                }
            }, "openConnection", correlationId);
            
            long duration = System.currentTimeMillis() - startTime;
            logger.logDatabaseOperation("CONNECT", "N/A", duration, true, correlationId);
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.logDatabaseOperation("CONNECT", "N/A", duration, false, correlationId);
            logger.error("DBConnection", "Failed to open database connection", correlationId, e);
            connection = null;
        }
        
        return connection;
    }

    public Connection openConnWithTransaction() throws SQLException {
        Connection conn = openConn();
        if (conn != null) {
            conn.setAutoCommit(false);
            logger.debug("DBConnection", "Transaction started", correlationId);
        }
        return conn;
    }

    public void commitTransaction() {
        if (connection != null) {
            try {
                connection.commit();
                logger.debug("DBConnection", "Transaction committed", correlationId);
            } catch (SQLException e) {
                logger.error("DBConnection", "Failed to commit transaction", correlationId, e);
            }
        }
    }

    public void rollbackTransaction() {
        if (connection != null) {
            try {
                connection.rollback();
                logger.warn("DBConnection", "Transaction rolled back", correlationId);
            } catch (SQLException e) {
                logger.error("DBConnection", "Failed to rollback transaction", correlationId, e);
            }
        }
    }

    public void closeConn() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.debug("DBConnection", "Connection closed", correlationId);
            }
        } catch (Exception e) {
            logger.error("DBConnection", "Error closing database connection", correlationId, e);
        }
    }

    public PreparedStatement prepareStatement(String sql) throws SQLException {
        if (connection == null) {
            throw new SQLException("Connection is not open");
        }
        return connection.prepareStatement(sql);
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public Vector getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector currentRow = new Vector();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                    currentRow.addElement(rs.getString(i));
                    break;
                case Types.INTEGER:
                    currentRow.addElement(Long.valueOf(rs.getLong(i)));
                    break;
                case Types.DOUBLE:
                    currentRow.addElement(Double.valueOf(rs.getDouble(i)));
                    break;
                case Types.FLOAT:
                    currentRow.addElement(Float.valueOf(rs.getFloat(i)));
                    break;
                default:
                    logger.debug("DBConnection", "Unknown column type: " + rsmd.getColumnTypeName(i), correlationId);
            }
        }

        return currentRow;
    }

    public static void executeInTransaction(TransactionCallback callback) throws Exception {
        DBConnection dbConn = new DBConnection();
        Connection conn = null;
        boolean success = false;
        
        try {
            conn = dbConn.openConnWithTransaction();
            if (conn == null) {
                throw new SQLException("Failed to open database connection");
            }
            
            callback.execute(conn, dbConn.getCorrelationId());
            
            dbConn.commitTransaction();
            success = true;
            
        } catch (Exception e) {
            dbConn.rollbackTransaction();
            throw e;
        } finally {
            dbConn.closeConn();
            logger.debug("DBConnection", 
                "Transaction completed: " + (success ? "SUCCESS" : "ROLLED_BACK"), 
                dbConn.getCorrelationId());
        }
    }

    @FunctionalInterface
    public interface TransactionCallback {
        void execute(Connection conn, String correlationId) throws Exception;
    }
}
