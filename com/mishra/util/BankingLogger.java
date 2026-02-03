/******************************************************************************
*   Structured Logging Implementation for Banking Application
*   Provides correlation IDs and structured log format for debugging and audit
*******************************************************************************/
package com.mishra.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class BankingLogger {
    
    public enum LogLevel {
        DEBUG, INFO, WARN, ERROR
    }
    
    private static BankingLogger instance;
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private LogLevel minimumLevel = LogLevel.INFO;
    
    private BankingLogger() {}
    
    public static synchronized BankingLogger getInstance() {
        if (instance == null) {
            instance = new BankingLogger();
        }
        return instance;
    }
    
    public void setMinimumLevel(LogLevel level) {
        this.minimumLevel = level;
    }
    
    public String generateCorrelationId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
    
    public void debug(String component, String message) {
        log(LogLevel.DEBUG, component, message, null, null);
    }
    
    public void debug(String component, String message, String correlationId) {
        log(LogLevel.DEBUG, component, message, correlationId, null);
    }
    
    public void info(String component, String message) {
        log(LogLevel.INFO, component, message, null, null);
    }
    
    public void info(String component, String message, String correlationId) {
        log(LogLevel.INFO, component, message, correlationId, null);
    }
    
    public void warn(String component, String message) {
        log(LogLevel.WARN, component, message, null, null);
    }
    
    public void warn(String component, String message, String correlationId) {
        log(LogLevel.WARN, component, message, correlationId, null);
    }
    
    public void error(String component, String message) {
        log(LogLevel.ERROR, component, message, null, null);
    }
    
    public void error(String component, String message, Throwable throwable) {
        log(LogLevel.ERROR, component, message, null, throwable);
    }
    
    public void error(String component, String message, String correlationId, Throwable throwable) {
        log(LogLevel.ERROR, component, message, correlationId, throwable);
    }
    
    public void logTransaction(String transactionType, String customerId, String accountNumber, 
                               float amount, boolean success, String correlationId) {
        String message = String.format("TRANSACTION [type=%s, customerId=%s, account=%s, amount=%.2f, success=%s]",
            transactionType, customerId, maskAccountNumber(accountNumber), amount, success);
        log(success ? LogLevel.INFO : LogLevel.ERROR, "Transaction", message, correlationId, null);
    }
    
    public void logDatabaseOperation(String operation, String table, long durationMs, 
                                     boolean success, String correlationId) {
        String message = String.format("DB_OPERATION [op=%s, table=%s, duration=%dms, success=%s]",
            operation, table, durationMs, success);
        log(success ? LogLevel.DEBUG : LogLevel.ERROR, "Database", message, correlationId, null);
    }
    
    public void logSecurityEvent(String eventType, String username, String ipAddress, 
                                 boolean success, String correlationId) {
        String message = String.format("SECURITY [event=%s, user=%s, ip=%s, success=%s]",
            eventType, username, ipAddress != null ? ipAddress : "unknown", success);
        log(success ? LogLevel.INFO : LogLevel.WARN, "Security", message, correlationId, null);
    }
    
    private void log(LogLevel level, String component, String message, String correlationId, Throwable throwable) {
        if (level.ordinal() < minimumLevel.ordinal()) {
            return;
        }
        
        String timestamp = LocalDateTime.now().format(formatter);
        String corrId = correlationId != null ? correlationId : "-";
        String threadName = Thread.currentThread().getName();
        
        String logLine = String.format("[%s] [%s] [%s] [%s] [%s] %s",
            timestamp, level.name(), corrId, threadName, component, message);
        
        if (level == LogLevel.ERROR) {
            System.err.println(logLine);
            if (throwable != null) {
                throwable.printStackTrace(System.err);
            }
        } else {
            System.out.println(logLine);
        }
    }
    
    private String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 4) {
            return "****";
        }
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
}
