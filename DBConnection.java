/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.util.*;
import java.sql.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class DBConnection {

    private Connection connection;
    private String URL;
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final int RETRY_DELAY_MS = 1000;

    private static final int POOL_SIZE = 10;
    private static final int MAX_POOL_SIZE = 20;
    private static final long CONNECTION_TIMEOUT_MS = 5000;
    private static final long IDLE_TIMEOUT_MS = 300000;

    private static BlockingQueue<PooledConnection> connectionPool;
    private static final Object poolLock = new Object();
    private static boolean poolInitialized = false;
    private static int activeConnections = 0;
    private static String poolURL;

    private PooledConnection pooledConnection;

    private static final int FAILURE_THRESHOLD = 5;
    private static final long OPEN_STATE_TIMEOUT_MS = 30000;
    private static final long HALF_OPEN_MAX_REQUESTS = 3;

    private static final AtomicInteger failureCount = new AtomicInteger(0);
    private static final AtomicInteger successCount = new AtomicInteger(0);
    private static final AtomicLong lastFailureTime = new AtomicLong(0);
    private static final AtomicLong circuitOpenedTime = new AtomicLong(0);
    private static final AtomicInteger halfOpenRequests = new AtomicInteger(0);

    public enum CircuitState {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private static volatile CircuitState circuitState = CircuitState.CLOSED;

    private static class PooledConnection {
        Connection connection;
        long lastUsedTime;
        boolean inUse;

        PooledConnection(Connection conn) {
            this.connection = conn;
            this.lastUsedTime = System.currentTimeMillis();
            this.inUse = false;
        }

        boolean isValid() {
            try {
                return connection != null && !connection.isClosed() && connection.isValid(2);
            } catch (SQLException e) {
                return false;
            }
        }

        void markUsed() {
            this.lastUsedTime = System.currentTimeMillis();
            this.inUse = true;
        }

        void release() {
            this.lastUsedTime = System.currentTimeMillis();
            this.inUse = false;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - lastUsedTime > IDLE_TIMEOUT_MS;
        }
    }

    public DBConnection() {
        URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
        connection = null;
        pooledConnection = null;
        initializePool();
    }

    private void initializePool() {
        synchronized (poolLock) {
            if (!poolInitialized) {
                poolURL = URL;
                connectionPool = new ArrayBlockingQueue<>(MAX_POOL_SIZE);
                poolInitialized = true;

                try {
                    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                } catch (ClassNotFoundException e) {
                    System.err.println("Database driver not found: " + e.getMessage());
                }

                for (int i = 0; i < POOL_SIZE; i++) {
                    try {
                        Connection conn = createNewConnection();
                        if (conn != null) {
                            connectionPool.offer(new PooledConnection(conn));
                        }
                    } catch (SQLException e) {
                        System.err.println("Error creating initial pool connection: " + e.getMessage());
                    }
                }
                System.out.println("Connection pool initialized with " + connectionPool.size() + " connections");

                startMaintenanceThread();
            }
        }
    }

    private Connection createNewConnection() throws SQLException {
        return DriverManager.getConnection(poolURL);
    }

    private void startMaintenanceThread() {
        Thread maintenanceThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(60000);
                    cleanupIdleConnections();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        maintenanceThread.setDaemon(true);
        maintenanceThread.setName("DBConnection-Pool-Maintenance");
        maintenanceThread.start();
    }

    private void cleanupIdleConnections() {
        synchronized (poolLock) {
            List<PooledConnection> toRemove = new ArrayList<>();
            for (PooledConnection pc : connectionPool) {
                if (pc.isExpired() && connectionPool.size() > POOL_SIZE / 2) {
                    toRemove.add(pc);
                }
            }
            for (PooledConnection pc : toRemove) {
                if (connectionPool.remove(pc)) {
                    try {
                        if (pc.connection != null && !pc.connection.isClosed()) {
                            pc.connection.close();
                        }
                    } catch (SQLException e) {
                        System.err.println("Error closing idle connection: " + e.getMessage());
                    }
                }
            }
            if (!toRemove.isEmpty()) {
                System.out.println("Cleaned up " + toRemove.size() + " idle connections. Pool size: " + connectionPool.size());
            }
        }
    }

    public Connection openConn() {
        if (!canExecute()) {
            System.err.println("Circuit breaker is OPEN - database requests are blocked");
            return null;
        }
        
        Connection conn = getConnectionFromPool();
        if (conn != null) {
            recordSuccess();
        } else {
            recordFailure();
        }
        return conn;
    }

    private boolean canExecute() {
        CircuitState currentState = getCircuitState();
        
        switch (currentState) {
            case CLOSED:
                return true;
                
            case OPEN:
                long timeSinceOpened = System.currentTimeMillis() - circuitOpenedTime.get();
                if (timeSinceOpened >= OPEN_STATE_TIMEOUT_MS) {
                    transitionToHalfOpen();
                    return true;
                }
                return false;
                
            case HALF_OPEN:
                int currentRequests = halfOpenRequests.incrementAndGet();
                if (currentRequests <= HALF_OPEN_MAX_REQUESTS) {
                    return true;
                }
                halfOpenRequests.decrementAndGet();
                return false;
                
            default:
                return false;
        }
    }

    private void recordSuccess() {
        CircuitState currentState = getCircuitState();
        
        if (currentState == CircuitState.HALF_OPEN) {
            int successes = successCount.incrementAndGet();
            if (successes >= HALF_OPEN_MAX_REQUESTS) {
                transitionToClosed();
            }
        } else if (currentState == CircuitState.CLOSED) {
            failureCount.set(0);
        }
    }

    private void recordFailure() {
        lastFailureTime.set(System.currentTimeMillis());
        CircuitState currentState = getCircuitState();
        
        if (currentState == CircuitState.HALF_OPEN) {
            transitionToOpen();
        } else if (currentState == CircuitState.CLOSED) {
            int failures = failureCount.incrementAndGet();
            if (failures >= FAILURE_THRESHOLD) {
                transitionToOpen();
            }
        }
    }

    private void transitionToOpen() {
        synchronized (poolLock) {
            if (circuitState != CircuitState.OPEN) {
                circuitState = CircuitState.OPEN;
                circuitOpenedTime.set(System.currentTimeMillis());
                halfOpenRequests.set(0);
                successCount.set(0);
                System.err.println("Circuit breaker OPENED - database requests will be blocked for " + 
                    (OPEN_STATE_TIMEOUT_MS / 1000) + " seconds");
            }
        }
    }

    private void transitionToHalfOpen() {
        synchronized (poolLock) {
            if (circuitState == CircuitState.OPEN) {
                circuitState = CircuitState.HALF_OPEN;
                halfOpenRequests.set(0);
                successCount.set(0);
                System.out.println("Circuit breaker HALF-OPEN - allowing limited test requests");
            }
        }
    }

    private void transitionToClosed() {
        synchronized (poolLock) {
            circuitState = CircuitState.CLOSED;
            failureCount.set(0);
            successCount.set(0);
            halfOpenRequests.set(0);
            System.out.println("Circuit breaker CLOSED - normal operation resumed");
        }
    }

    public static CircuitState getCircuitState() {
        return circuitState;
    }

    public static void resetCircuitBreaker() {
        synchronized (poolLock) {
            circuitState = CircuitState.CLOSED;
            failureCount.set(0);
            successCount.set(0);
            halfOpenRequests.set(0);
            circuitOpenedTime.set(0);
            lastFailureTime.set(0);
            System.out.println("Circuit breaker manually reset to CLOSED state");
        }
    }

    public static int getFailureCount() {
        return failureCount.get();
    }

    public static long getLastFailureTime() {
        return lastFailureTime.get();
    }

    public static long getCircuitOpenedTime() {
        return circuitOpenedTime.get();
    }

    private Connection getConnectionFromPool() {
        int attempts = 0;
        while (attempts < MAX_RETRY_ATTEMPTS) {
            try {
                PooledConnection pc = connectionPool.poll(CONNECTION_TIMEOUT_MS, TimeUnit.MILLISECONDS);

                if (pc != null) {
                    if (pc.isValid()) {
                        pc.markUsed();
                        pooledConnection = pc;
                        connection = pc.connection;
                        return connection;
                    } else {
                        try {
                            if (pc.connection != null) {
                                pc.connection.close();
                            }
                        } catch (SQLException e) {
                            // Ignore close errors for invalid connections
                        }
                    }
                }

                synchronized (poolLock) {
                    if (activeConnections < MAX_POOL_SIZE) {
                        try {
                            Connection newConn = createNewConnection();
                            if (newConn != null) {
                                activeConnections++;
                                PooledConnection newPc = new PooledConnection(newConn);
                                newPc.markUsed();
                                pooledConnection = newPc;
                                connection = newConn;
                                return connection;
                            }
                        } catch (SQLException e) {
                            System.err.println("Error creating new connection (attempt " + (attempts + 1) + "): " + e.getMessage());
                        }
                    }
                }

                attempts++;
                if (attempts < MAX_RETRY_ATTEMPTS) {
                    Thread.sleep(RETRY_DELAY_MS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Connection acquisition interrupted");
                break;
            }
        }

        System.err.println("Failed to obtain connection from pool after " + MAX_RETRY_ATTEMPTS + " attempts");
        return null;
    }

    public void closeConn() {
        returnConnectionToPool();
    }

    private void returnConnectionToPool() {
        if (pooledConnection != null) {
            if (pooledConnection.isValid()) {
                pooledConnection.release();
                if (!connectionPool.offer(pooledConnection)) {
                    try {
                        pooledConnection.connection.close();
                        synchronized (poolLock) {
                            activeConnections--;
                        }
                    } catch (SQLException e) {
                        System.err.println("Error closing excess connection: " + e.getMessage());
                    }
                }
            } else {
                try {
                    if (pooledConnection.connection != null) {
                        pooledConnection.connection.close();
                    }
                } catch (SQLException e) {
                    System.err.println("Error closing invalid connection: " + e.getMessage());
                }
                synchronized (poolLock) {
                    activeConnections--;
                }
            }
            pooledConnection = null;
            connection = null;
        } else if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing non-pooled connection: " + e.getMessage());
            }
            connection = null;
        }
    }

    public static void closeQuietly(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }

    public static void closeQuietly(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing result set: " + e.getMessage());
            }
        }
    }

    public boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }

    public static int getPoolSize() {
        return connectionPool != null ? connectionPool.size() : 0;
    }

    public static int getActiveConnections() {
        synchronized (poolLock) {
            return activeConnections;
        }
    }

    public static void shutdownPool() {
        synchronized (poolLock) {
            if (connectionPool != null) {
                for (PooledConnection pc : connectionPool) {
                    try {
                        if (pc.connection != null && !pc.connection.isClosed()) {
                            pc.connection.close();
                        }
                    } catch (SQLException e) {
                        System.err.println("Error closing pool connection during shutdown: " + e.getMessage());
                    }
                }
                connectionPool.clear();
                activeConnections = 0;
                poolInitialized = false;
                System.out.println("Connection pool shut down");
            }
        }
    }

     public Vector getNextRow(ResultSet rs,ResultSetMetaData rsmd) throws SQLException
	 {
	     Vector currentRow = new Vector();

	     for(int i=1;i<=rsmd.getColumnCount();i++)
	         switch(rsmd.getColumnType(i))
	         {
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
	                   System.out.println("Type was: "+ rsmd.getColumnTypeName(i));
	          }

	          return currentRow;
    }
}
