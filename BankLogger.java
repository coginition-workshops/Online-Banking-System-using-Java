/******************************************************************************
*   Logging Utility for Online Banking System
*   Provides centralized logging with appropriate levels and security masking
*******************************************************************************/

package com.mishra;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.SQLException;

public class BankLogger {
    
    public enum LogLevel {
        DEBUG, INFO, WARN, ERROR
    }
    
    private static LogLevel currentLevel = LogLevel.INFO;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    
    private final String className;
    
    public BankLogger(Class<?> clazz) {
        this.className = clazz.getSimpleName();
    }
    
    public static void setLogLevel(LogLevel level) {
        currentLevel = level;
    }
    
    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }
    
    public void info(String message) {
        log(LogLevel.INFO, message);
    }
    
    public void warn(String message) {
        log(LogLevel.WARN, message);
    }
    
    public void error(String message) {
        log(LogLevel.ERROR, message);
    }
    
    public void error(String message, Throwable t) {
        log(LogLevel.ERROR, message);
        if (t != null) {
            t.printStackTrace();
        }
    }
    
    private void log(LogLevel level, String message) {
        if (level.ordinal() >= currentLevel.ordinal()) {
            String timestamp = LocalDateTime.now().format(formatter);
            String output = String.format("[%s] [%s] [%s] %s", timestamp, level, className, message);
            if (level == LogLevel.ERROR) {
                System.err.println(output);
            } else {
                System.out.println(output);
            }
        }
    }
    
    public void logSQLException(String operation, SQLException e) {
        error("SQLException during " + operation + ": " + e.getMessage());
        SQLException current = e;
        while (current != null) {
            error("  SQLState: " + current.getSQLState() + 
                  ", ErrorCode: " + current.getErrorCode() + 
                  ", Message: " + current.getMessage());
            current = current.getNextException();
        }
    }
    
    public void logException(String operation, Exception e) {
        error("Exception during " + operation + ": " + e.getMessage(), e);
    }
    
    public static String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() <= 4) {
            return "****";
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
    
    public static String maskAmount(float amount) {
        return String.format("$%.2f", amount);
    }
    
    public void logAudit(String userId, String action, String details) {
        String timestamp = LocalDateTime.now().format(formatter);
        String output = String.format("[%s] [AUDIT] [%s] User=%s, Action=%s, Details=%s", 
            timestamp, className, userId != null ? userId : "unknown", action, details);
        System.out.println(output);
    }
    
    public void logOperationStart(String operation, String userId) {
        debug("Starting " + operation + " for user: " + (userId != null ? userId : "unknown"));
    }
    
    public void logOperationSuccess(String operation, String userId) {
        info(operation + " completed successfully for user: " + (userId != null ? userId : "unknown"));
    }
    
    public void logOperationFailure(String operation, String userId, String reason) {
        warn(operation + " failed for user: " + (userId != null ? userId : "unknown") + ", reason: " + reason);
    }
}
