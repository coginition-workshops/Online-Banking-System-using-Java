/******************************************************************************
*   Datadog Metrics Utility for Online Banking System
*   Provides custom business metrics for monitoring and alerting
*******************************************************************************/

package com.mishra;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.Instant;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class DatadogMetrics {
    
    private static final String STATSD_HOST = System.getenv("DD_AGENT_HOST") != null 
        ? System.getenv("DD_AGENT_HOST") : "localhost";
    private static final int STATSD_PORT = System.getenv("DD_DOGSTATSD_PORT") != null 
        ? Integer.parseInt(System.getenv("DD_DOGSTATSD_PORT")) : 8125;
    
    private static DatagramSocket socket;
    private static InetAddress address;
    private static boolean initialized = false;
    
    private static final ConcurrentHashMap<String, AtomicLong> counters = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Double> gauges = new ConcurrentHashMap<>();
    
    static {
        try {
            socket = new DatagramSocket();
            address = InetAddress.getByName(STATSD_HOST);
            initialized = true;
        } catch (Exception e) {
            System.err.println("[DatadogMetrics] Failed to initialize StatsD client: " + e.getMessage());
            initialized = false;
        }
    }
    
    private static void send(String message) {
        if (!initialized) return;
        try {
            byte[] data = message.getBytes();
            DatagramPacket packet = new DatagramPacket(data, data.length, address, STATSD_PORT);
            socket.send(packet);
        } catch (IOException e) {
            System.err.println("[DatadogMetrics] Failed to send metric: " + e.getMessage());
        }
    }
    
    private static String formatTags(String... tags) {
        if (tags == null || tags.length == 0) return "";
        StringBuilder sb = new StringBuilder("|#");
        for (int i = 0; i < tags.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(tags[i]);
        }
        return sb.toString();
    }
    
    public static void increment(String metric, String... tags) {
        increment(metric, 1, tags);
    }
    
    public static void increment(String metric, long value, String... tags) {
        String message = String.format("%s:%d|c%s", metric, value, formatTags(tags));
        send(message);
    }
    
    public static void gauge(String metric, double value, String... tags) {
        String message = String.format("%s:%f|g%s", metric, value, formatTags(tags));
        send(message);
    }
    
    public static void histogram(String metric, double value, String... tags) {
        String message = String.format("%s:%f|h%s", metric, value, formatTags(tags));
        send(message);
    }
    
    public static void timing(String metric, long milliseconds, String... tags) {
        String message = String.format("%s:%d|ms%s", metric, milliseconds, formatTags(tags));
        send(message);
    }
    
    public static void distribution(String metric, double value, String... tags) {
        String message = String.format("%s:%f|d%s", metric, value, formatTags(tags));
        send(message);
    }
    
    public static void serviceCheck(String name, int status, String... tags) {
        String message = String.format("_sc|%s|%d%s", name, status, formatTags(tags));
        send(message);
    }
    
    public static void event(String title, String text, String... tags) {
        String message = String.format("_e{%d,%d}:%s|%s%s", 
            title.length(), text.length(), title, text, formatTags(tags));
        send(message);
    }
    
    public static void recordLoginAttempt(String username, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.auth.login.attempts", 
            "status:" + status, 
            "service:online-banking");
        
        if (!success) {
            increment("banking.auth.login.failures", 
                "service:online-banking");
        }
    }
    
    public static void recordSignupAttempt(String username, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.auth.signup.attempts", 
            "status:" + status, 
            "service:online-banking");
    }
    
    public static void recordPasswordChange(String username, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.auth.password_change.attempts", 
            "status:" + status, 
            "service:online-banking");
    }
    
    public static void recordAccountCreation(String accountType, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.account.creation", 
            "account_type:" + accountType.toLowerCase(), 
            "status:" + status,
            "service:online-banking");
    }
    
    public static void recordDeposit(String accountType, float amount, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.transaction.deposit.count", 
            "account_type:" + accountType.toLowerCase(), 
            "status:" + status,
            "service:online-banking");
        
        if (success) {
            histogram("banking.transaction.deposit.amount", amount,
                "account_type:" + accountType.toLowerCase(),
                "service:online-banking");
            
            distribution("banking.transaction.deposit.amount_distribution", amount,
                "account_type:" + accountType.toLowerCase(),
                "service:online-banking");
        }
    }
    
    public static void recordWithdrawal(String accountType, float amount, boolean success, String failureReason) {
        String status = success ? "success" : "failure";
        String[] tags;
        
        if (success) {
            tags = new String[] {
                "account_type:" + accountType.toLowerCase(),
                "status:" + status,
                "service:online-banking"
            };
        } else {
            tags = new String[] {
                "account_type:" + accountType.toLowerCase(),
                "status:" + status,
                "failure_reason:" + (failureReason != null ? failureReason : "unknown"),
                "service:online-banking"
            };
        }
        
        increment("banking.transaction.withdrawal.count", tags);
        
        if (success) {
            histogram("banking.transaction.withdrawal.amount", amount,
                "account_type:" + accountType.toLowerCase(),
                "service:online-banking");
        }
        
        if (!success && "insufficient_balance".equals(failureReason)) {
            increment("banking.transaction.withdrawal.insufficient_funds",
                "account_type:" + accountType.toLowerCase(),
                "service:online-banking");
        }
    }
    
    public static void recordTransfer(String fromAccountType, String toAccountType, float amount, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.transaction.transfer.count",
            "from_account:" + fromAccountType.toLowerCase(),
            "to_account:" + toAccountType.toLowerCase(),
            "status:" + status,
            "service:online-banking");
        
        if (success) {
            histogram("banking.transaction.transfer.amount", amount,
                "from_account:" + fromAccountType.toLowerCase(),
                "to_account:" + toAccountType.toLowerCase(),
                "service:online-banking");
        }
    }
    
    public static void recordTransaction(String transactionType, float amount, boolean success) {
        String status = success ? "success" : "failure";
        increment("banking.transaction.recorded",
            "transaction_type:" + transactionType.toLowerCase(),
            "status:" + status,
            "service:online-banking");
        
        if (success) {
            histogram("banking.transaction.amount", amount,
                "transaction_type:" + transactionType.toLowerCase(),
                "service:online-banking");
        }
    }
    
    public static void recordTransactionSearch(String username, int resultCount, long durationMs) {
        increment("banking.transaction.search.count",
            "service:online-banking");
        
        histogram("banking.transaction.search.result_count", resultCount,
            "service:online-banking");
        
        timing("banking.transaction.search.duration", durationMs,
            "service:online-banking");
    }
    
    public static void recordDatabaseConnection(boolean success, long durationMs) {
        String status = success ? "success" : "failure";
        increment("banking.database.connection.attempts",
            "status:" + status,
            "service:online-banking");
        
        if (success) {
            timing("banking.database.connection.duration", durationMs,
                "service:online-banking");
            
            histogram("banking.database.connection.time_ms", durationMs,
                "service:online-banking");
        } else {
            increment("banking.database.connection.failures",
                "service:online-banking");
        }
    }
    
    public static void recordDatabaseQuery(String operation, long durationMs, boolean success) {
        String status = success ? "success" : "failure";
        timing("banking.database.query.duration", durationMs,
            "operation:" + operation.toLowerCase(),
            "status:" + status,
            "service:online-banking");
        
        if (!success) {
            increment("banking.database.query.errors",
                "operation:" + operation.toLowerCase(),
                "service:online-banking");
        }
    }
    
    public static void recordBalanceCheck(String accountType, float balance) {
        gauge("banking.account.balance",
            balance,
            "account_type:" + accountType.toLowerCase(),
            "service:online-banking");
    }
    
    public static void recordActiveUsers(int count) {
        gauge("banking.users.active", count, "service:online-banking");
    }
    
    public static void recordError(String errorType, String operation) {
        increment("banking.errors",
            "error_type:" + errorType.toLowerCase(),
            "operation:" + operation.toLowerCase(),
            "service:online-banking");
        
        event("Banking Error", 
            "Error occurred during " + operation + ": " + errorType,
            "alert_type:error",
            "service:online-banking");
    }
    
    public static void recordSQLException(String operation, String sqlState) {
        increment("banking.database.sql_exceptions",
            "operation:" + operation.toLowerCase(),
            "sql_state:" + (sqlState != null ? sqlState : "unknown"),
            "service:online-banking");
    }
    
    public static void recordBusinessEvent(String eventName, String details) {
        event("Banking: " + eventName, details,
            "service:online-banking",
            "source:business_event");
    }
    
    public static void recordHighValueTransaction(String transactionType, float amount, String accountType) {
        if (amount >= 10000) {
            event("High Value Transaction",
                String.format("Transaction type: %s, Amount: $%.2f, Account: %s", 
                    transactionType, amount, accountType),
                "alert_type:warning",
                "service:online-banking",
                "transaction_type:" + transactionType.toLowerCase());
            
            increment("banking.transaction.high_value",
                "transaction_type:" + transactionType.toLowerCase(),
                "account_type:" + accountType.toLowerCase(),
                "service:online-banking");
        }
    }
    
    public static void recordSuspiciousActivity(String activityType, String username, String details) {
        event("Suspicious Activity Detected",
            String.format("Type: %s, User: %s, Details: %s", activityType, username, details),
            "alert_type:error",
            "service:online-banking",
            "activity_type:" + activityType.toLowerCase());
        
        increment("banking.security.suspicious_activity",
            "activity_type:" + activityType.toLowerCase(),
            "service:online-banking");
    }
    
    public static void recordMultipleFailedLogins(String username, int failureCount) {
        if (failureCount >= 3) {
            recordSuspiciousActivity("multiple_failed_logins", username, 
                "Failed login attempts: " + failureCount);
        }
    }
}
