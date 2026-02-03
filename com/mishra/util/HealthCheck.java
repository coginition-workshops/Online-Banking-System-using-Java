/******************************************************************************
*   Health Check Pattern Implementation
*   Monitors system health for load balancer integration and operational visibility
*******************************************************************************/
package com.mishra.util;

import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class HealthCheck {
    
    private static HealthCheck instance;
    private final BankingLogger logger = BankingLogger.getInstance();
    
    private HealthCheck() {}
    
    public static synchronized HealthCheck getInstance() {
        if (instance == null) {
            instance = new HealthCheck();
        }
        return instance;
    }
    
    public HealthStatus checkHealth() {
        Map<String, ComponentHealth> components = new HashMap<>();
        
        components.put("database", checkDatabaseHealth());
        components.put("connectionPool", checkConnectionPoolHealth());
        components.put("circuitBreaker", checkCircuitBreakerHealth());
        
        boolean allHealthy = components.values().stream()
            .allMatch(c -> c.status == Status.UP);
        
        return new HealthStatus(
            allHealthy ? Status.UP : Status.DOWN,
            components
        );
    }
    
    private ComponentHealth checkDatabaseHealth() {
        long startTime = System.currentTimeMillis();
        
        try {
            ConnectionPool pool = ConnectionPool.getInstance();
            try (Connection conn = pool.getConnection()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.setQueryTimeout(5);
                    stmt.execute("SELECT 1");
                }
            }
            
            long duration = System.currentTimeMillis() - startTime;
            return new ComponentHealth(Status.UP, 
                String.format("Database responding in %dms", duration));
                
        } catch (Exception e) {
            logger.error("HealthCheck", "Database health check failed", e);
            return new ComponentHealth(Status.DOWN, 
                "Database connection failed: " + e.getMessage());
        }
    }
    
    private ComponentHealth checkConnectionPoolHealth() {
        try {
            ConnectionPool pool = ConnectionPool.getInstance();
            
            if (!pool.isHealthy()) {
                return new ComponentHealth(Status.DOWN, "Connection pool is not healthy");
            }
            
            int available = pool.getAvailableConnections();
            int total = pool.getTotalConnections();
            
            String details = String.format("Available: %d, Total: %d", available, total);
            
            if (available == 0 && total > 0) {
                return new ComponentHealth(Status.DEGRADED, 
                    "No available connections - " + details);
            }
            
            return new ComponentHealth(Status.UP, details);
            
        } catch (Exception e) {
            logger.error("HealthCheck", "Connection pool health check failed", e);
            return new ComponentHealth(Status.DOWN, 
                "Connection pool check failed: " + e.getMessage());
        }
    }
    
    private ComponentHealth checkCircuitBreakerHealth() {
        try {
            CircuitBreaker cb = CircuitBreaker.getInstance();
            CircuitBreaker.State state = cb.getState();
            
            switch (state) {
                case CLOSED:
                    return new ComponentHealth(Status.UP, "Circuit breaker is closed (normal)");
                case HALF_OPEN:
                    return new ComponentHealth(Status.DEGRADED, "Circuit breaker is half-open (recovering)");
                case OPEN:
                    return new ComponentHealth(Status.DOWN, "Circuit breaker is open (failing fast)");
                default:
                    return new ComponentHealth(Status.UNKNOWN, "Unknown circuit breaker state");
            }
            
        } catch (Exception e) {
            logger.error("HealthCheck", "Circuit breaker health check failed", e);
            return new ComponentHealth(Status.UNKNOWN, 
                "Circuit breaker check failed: " + e.getMessage());
        }
    }
    
    public String toJson(HealthStatus status) {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"status\": \"").append(status.overallStatus.name()).append("\",\n");
        json.append("  \"components\": {\n");
        
        int i = 0;
        for (Map.Entry<String, ComponentHealth> entry : status.components.entrySet()) {
            if (i > 0) json.append(",\n");
            json.append("    \"").append(entry.getKey()).append("\": {\n");
            json.append("      \"status\": \"").append(entry.getValue().status.name()).append("\",\n");
            json.append("      \"details\": \"").append(escapeJson(entry.getValue().details)).append("\"\n");
            json.append("    }");
            i++;
        }
        
        json.append("\n  }\n");
        json.append("}");
        
        return json.toString();
    }
    
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    
    public enum Status {
        UP, DOWN, DEGRADED, UNKNOWN
    }
    
    public static class HealthStatus {
        public final Status overallStatus;
        public final Map<String, ComponentHealth> components;
        
        public HealthStatus(Status overallStatus, Map<String, ComponentHealth> components) {
            this.overallStatus = overallStatus;
            this.components = components;
        }
    }
    
    public static class ComponentHealth {
        public final Status status;
        public final String details;
        
        public ComponentHealth(Status status, String details) {
            this.status = status;
            this.details = details;
        }
    }
}
