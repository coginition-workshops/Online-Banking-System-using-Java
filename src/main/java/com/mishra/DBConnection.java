package com.mishra;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Vector;

public class DBConnection {

    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);
    private static HikariDataSource dataSource;
    private static final Object lock = new Object();
    private static boolean initialized = false;

    private static final String DEFAULT_URL = "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;encrypt=true;trustServerCertificate=true";
    private static final int MAX_POOL_SIZE = 10;
    private static final int MIN_IDLE = 2;
    private static final long CONNECTION_TIMEOUT = 30000;
    private static final long IDLE_TIMEOUT = 600000;
    private static final long MAX_LIFETIME = 1800000;

    public DBConnection() {
    }

    private static void ensureInitialized() {
        if (!initialized) {
            synchronized (lock) {
                if (!initialized) {
                    try {
                        initializeDataSource(DEFAULT_URL, null, null);
                    } catch (Exception e) {
                        logger.warn("Failed to initialize default DataSource. Tests should inject their own DataSource.", e);
                    }
                }
            }
        }
    }

    public static void initializeDataSource(String jdbcUrl, String username, String password) {
        synchronized (lock) {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            if (username != null && !username.isEmpty()) {
                config.setUsername(username);
                config.setPassword(password);
            }
            config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            config.setMaximumPoolSize(MAX_POOL_SIZE);
            config.setMinimumIdle(MIN_IDLE);
            config.setConnectionTimeout(CONNECTION_TIMEOUT);
            config.setIdleTimeout(IDLE_TIMEOUT);
            config.setMaxLifetime(MAX_LIFETIME);
            config.setPoolName("OnlineBankingPool");

            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

            try {
                dataSource = new HikariDataSource(config);
                initialized = true;
                logger.info("HikariCP DataSource initialized successfully with pool: {}", config.getPoolName());
            } catch (Exception e) {
                logger.error("Failed to initialize HikariCP DataSource", e);
                throw new RuntimeException("Failed to initialize database connection pool", e);
            }
        }
    }

    public static void initializeDataSourceForTesting(HikariDataSource testDataSource) {
        synchronized (lock) {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
            }
            dataSource = testDataSource;
            initialized = true;
            logger.info("Test DataSource injected successfully");
        }
    }

    public Connection openConn() {
        ensureInitialized();
        try {
            if (dataSource == null) {
                logger.error("DataSource is not initialized");
                return null;
            }
            Connection connection = dataSource.getConnection();
            logger.debug("Connection obtained from pool");
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to obtain connection from pool", e);
            return null;
        }
    }

    public void closeConn(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                logger.debug("Connection returned to pool");
            } catch (SQLException e) {
                logger.error("Error returning connection to pool", e);
            }
        }
    }

    @Deprecated
    public void closeConn() {
        logger.warn("closeConn() without connection parameter is deprecated. Use closeConn(Connection) instead.");
    }

    public Vector<Object> getNextRow(ResultSet rs, ResultSetMetaData rsmd) throws SQLException {
        Vector<Object> currentRow = new Vector<>();

        for (int i = 1; i <= rsmd.getColumnCount(); i++) {
            switch (rsmd.getColumnType(i)) {
                case Types.VARCHAR:
                case Types.LONGVARCHAR:
                case Types.NVARCHAR:
                    currentRow.addElement(rs.getString(i));
                    break;
                case Types.INTEGER:
                case Types.BIGINT:
                    currentRow.addElement(rs.getLong(i));
                    break;
                case Types.DOUBLE:
                    currentRow.addElement(rs.getDouble(i));
                    break;
                case Types.FLOAT:
                case Types.REAL:
                    currentRow.addElement(rs.getFloat(i));
                    break;
                case Types.DECIMAL:
                case Types.NUMERIC:
                    currentRow.addElement(rs.getBigDecimal(i));
                    break;
                case Types.DATE:
                    currentRow.addElement(rs.getDate(i));
                    break;
                case Types.TIME:
                    currentRow.addElement(rs.getTime(i));
                    break;
                case Types.TIMESTAMP:
                    currentRow.addElement(rs.getTimestamp(i));
                    break;
                default:
                    currentRow.addElement(rs.getObject(i));
                    logger.debug("Unknown column type: {} for column: {}", rsmd.getColumnTypeName(i), rsmd.getColumnName(i));
            }
        }

        return currentRow;
    }

    public static void shutdown() {
        synchronized (lock) {
            if (dataSource != null && !dataSource.isClosed()) {
                dataSource.close();
                logger.info("HikariCP DataSource shut down successfully");
            }
        }
    }

    public static boolean isPoolActive() {
        return dataSource != null && !dataSource.isClosed();
    }

    public static int getActiveConnections() {
        if (dataSource != null) {
            return dataSource.getHikariPoolMXBean().getActiveConnections();
        }
        return 0;
    }

    public static int getIdleConnections() {
        if (dataSource != null) {
            return dataSource.getHikariPoolMXBean().getIdleConnections();
        }
        return 0;
    }
}
