/******************************************************************************
*   Connection Pool Implementation for Database Reliability
*   Manages database connections efficiently with validation and recovery
*******************************************************************************/
package com.mishra.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConnectionPool {
    
    private static ConnectionPool instance;
    
    private final String url;
    private final int maxPoolSize;
    private final int minPoolSize;
    private final long connectionTimeoutMs;
    private final long validationTimeoutMs;
    private final long maxConnectionAgeMs;
    
    private final BlockingQueue<PooledConnection> availableConnections;
    private final AtomicInteger totalConnections = new AtomicInteger(0);
    private volatile boolean isShutdown = false;
    
    private final BankingLogger logger = BankingLogger.getInstance();
    
    private ConnectionPool(String url, int minPoolSize, int maxPoolSize, 
                          long connectionTimeoutMs, long validationTimeoutMs, long maxConnectionAgeMs) {
        this.url = url;
        this.minPoolSize = minPoolSize;
        this.maxPoolSize = maxPoolSize;
        this.connectionTimeoutMs = connectionTimeoutMs;
        this.validationTimeoutMs = validationTimeoutMs;
        this.maxConnectionAgeMs = maxConnectionAgeMs;
        this.availableConnections = new ArrayBlockingQueue<>(maxPoolSize);
        
        initializePool();
    }
    
    public static synchronized ConnectionPool getInstance() {
        if (instance == null) {
            String url = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
            instance = new ConnectionPool(url, 2, 10, 5000, 3000, 1800000);
        }
        return instance;
    }
    
    public static synchronized ConnectionPool getInstance(String url, int minPoolSize, int maxPoolSize,
                                                          long connectionTimeoutMs, long validationTimeoutMs,
                                                          long maxConnectionAgeMs) {
        if (instance == null) {
            instance = new ConnectionPool(url, minPoolSize, maxPoolSize, 
                                         connectionTimeoutMs, validationTimeoutMs, maxConnectionAgeMs);
        }
        return instance;
    }
    
    private void initializePool() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            
            for (int i = 0; i < minPoolSize; i++) {
                PooledConnection conn = createConnection();
                if (conn != null) {
                    availableConnections.offer(conn);
                }
            }
            
            logger.info("ConnectionPool", 
                String.format("Connection pool initialized with %d connections", totalConnections.get()));
                
        } catch (ClassNotFoundException e) {
            logger.error("ConnectionPool", "Failed to load SQL Server driver", e);
        }
    }
    
    private PooledConnection createConnection() {
        if (totalConnections.get() >= maxPoolSize) {
            return null;
        }
        
        try {
            Connection conn = DriverManager.getConnection(url);
            conn.setAutoCommit(true);
            totalConnections.incrementAndGet();
            
            logger.debug("ConnectionPool", 
                String.format("Created new connection. Total: %d", totalConnections.get()));
            
            return new PooledConnection(conn, System.currentTimeMillis());
            
        } catch (SQLException e) {
            logger.error("ConnectionPool", "Failed to create database connection", e);
            return null;
        }
    }
    
    public Connection getConnection() throws SQLException {
        return getConnection(null);
    }
    
    public Connection getConnection(String correlationId) throws SQLException {
        if (isShutdown) {
            throw new SQLException("Connection pool is shut down");
        }
        
        long startTime = System.currentTimeMillis();
        
        while (System.currentTimeMillis() - startTime < connectionTimeoutMs) {
            PooledConnection pooledConn = availableConnections.poll();
            
            if (pooledConn != null) {
                if (isConnectionValid(pooledConn)) {
                    logger.debug("ConnectionPool", "Connection acquired from pool", correlationId);
                    return new ConnectionWrapper(pooledConn.connection, this);
                } else {
                    closeConnection(pooledConn);
                }
            }
            
            PooledConnection newConn = createConnection();
            if (newConn != null) {
                logger.debug("ConnectionPool", "New connection created for request", correlationId);
                return new ConnectionWrapper(newConn.connection, this);
            }
            
            try {
                pooledConn = availableConnections.poll(100, TimeUnit.MILLISECONDS);
                if (pooledConn != null && isConnectionValid(pooledConn)) {
                    logger.debug("ConnectionPool", "Connection acquired after wait", correlationId);
                    return new ConnectionWrapper(pooledConn.connection, this);
                } else if (pooledConn != null) {
                    closeConnection(pooledConn);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SQLException("Interrupted while waiting for connection");
            }
        }
        
        logger.error("ConnectionPool", 
            String.format("Connection timeout after %dms", connectionTimeoutMs), correlationId, null);
        throw new SQLException("Connection pool timeout - no available connections");
    }
    
    private boolean isConnectionValid(PooledConnection pooledConn) {
        if (System.currentTimeMillis() - pooledConn.createdAt > maxConnectionAgeMs) {
            logger.debug("ConnectionPool", "Connection expired due to age");
            return false;
        }
        
        try {
            if (pooledConn.connection.isClosed()) {
                return false;
            }
            
            try (Statement stmt = pooledConn.connection.createStatement()) {
                stmt.setQueryTimeout((int)(validationTimeoutMs / 1000));
                stmt.execute("SELECT 1");
            }
            
            return true;
            
        } catch (SQLException e) {
            logger.debug("ConnectionPool", "Connection validation failed: " + e.getMessage());
            return false;
        }
    }
    
    void returnConnection(Connection conn) {
        if (isShutdown || conn == null) {
            closeConnectionQuietly(conn);
            return;
        }
        
        try {
            if (!conn.isClosed() && !conn.getAutoCommit()) {
                conn.rollback();
                conn.setAutoCommit(true);
            }
            
            if (!conn.isClosed()) {
                PooledConnection pooledConn = new PooledConnection(conn, System.currentTimeMillis());
                if (!availableConnections.offer(pooledConn)) {
                    closeConnectionQuietly(conn);
                    totalConnections.decrementAndGet();
                } else {
                    logger.debug("ConnectionPool", "Connection returned to pool");
                }
            } else {
                totalConnections.decrementAndGet();
            }
            
        } catch (SQLException e) {
            logger.error("ConnectionPool", "Error returning connection to pool", e);
            closeConnectionQuietly(conn);
            totalConnections.decrementAndGet();
        }
    }
    
    private void closeConnection(PooledConnection pooledConn) {
        closeConnectionQuietly(pooledConn.connection);
        totalConnections.decrementAndGet();
    }
    
    private void closeConnectionQuietly(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            logger.debug("ConnectionPool", "Error closing connection: " + e.getMessage());
        }
    }
    
    public void shutdown() {
        isShutdown = true;
        logger.info("ConnectionPool", "Shutting down connection pool...");
        
        PooledConnection pooledConn;
        while ((pooledConn = availableConnections.poll()) != null) {
            closeConnection(pooledConn);
        }
        
        logger.info("ConnectionPool", "Connection pool shut down complete");
    }
    
    public int getAvailableConnections() {
        return availableConnections.size();
    }
    
    public int getTotalConnections() {
        return totalConnections.get();
    }
    
    public boolean isHealthy() {
        return !isShutdown && totalConnections.get() > 0;
    }
    
    private static class PooledConnection {
        final Connection connection;
        final long createdAt;
        
        PooledConnection(Connection connection, long createdAt) {
            this.connection = connection;
            this.createdAt = createdAt;
        }
    }
}
