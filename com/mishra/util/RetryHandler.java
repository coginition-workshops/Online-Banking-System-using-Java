/******************************************************************************
*   Retry Pattern Implementation with Exponential Backoff
*   Handles transient failures with configurable retry logic
*******************************************************************************/
package com.mishra.util;

import java.util.concurrent.Callable;

public class RetryHandler {
    
    private final int maxRetries;
    private final long initialDelayMs;
    private final double backoffMultiplier;
    private final long maxDelayMs;
    
    private static RetryHandler instance;
    
    private RetryHandler(int maxRetries, long initialDelayMs, double backoffMultiplier, long maxDelayMs) {
        this.maxRetries = maxRetries;
        this.initialDelayMs = initialDelayMs;
        this.backoffMultiplier = backoffMultiplier;
        this.maxDelayMs = maxDelayMs;
    }
    
    public static synchronized RetryHandler getInstance() {
        if (instance == null) {
            instance = new RetryHandler(3, 100, 2.0, 5000);
        }
        return instance;
    }
    
    public static synchronized RetryHandler getInstance(int maxRetries, long initialDelayMs, 
                                                        double backoffMultiplier, long maxDelayMs) {
        if (instance == null) {
            instance = new RetryHandler(maxRetries, initialDelayMs, backoffMultiplier, maxDelayMs);
        }
        return instance;
    }
    
    public <T> T executeWithRetry(Callable<T> operation, String operationName) throws Exception {
        return executeWithRetry(operation, operationName, null);
    }
    
    public <T> T executeWithRetry(Callable<T> operation, String operationName, String correlationId) throws Exception {
        BankingLogger logger = BankingLogger.getInstance();
        CircuitBreaker circuitBreaker = CircuitBreaker.getInstance();
        
        if (!circuitBreaker.allowRequest()) {
            logger.warn("RetryHandler", "Circuit breaker is OPEN, failing fast for: " + operationName, correlationId);
            throw new CircuitBreakerOpenException("Circuit breaker is open for operation: " + operationName);
        }
        
        Exception lastException = null;
        long delay = initialDelayMs;
        
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                logger.debug("RetryHandler", 
                    String.format("Attempt %d/%d for operation: %s", attempt, maxRetries, operationName), 
                    correlationId);
                
                T result = operation.call();
                circuitBreaker.recordSuccess();
                
                if (attempt > 1) {
                    logger.info("RetryHandler", 
                        String.format("Operation succeeded after %d attempts: %s", attempt, operationName), 
                        correlationId);
                }
                
                return result;
                
            } catch (Exception e) {
                lastException = e;
                
                if (isRetryable(e)) {
                    logger.warn("RetryHandler", 
                        String.format("Retryable error on attempt %d/%d for %s: %s", 
                            attempt, maxRetries, operationName, e.getMessage()), 
                        correlationId);
                    
                    if (attempt < maxRetries) {
                        try {
                            Thread.sleep(delay);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Retry interrupted", ie);
                        }
                        delay = Math.min((long)(delay * backoffMultiplier), maxDelayMs);
                    }
                } else {
                    logger.error("RetryHandler", 
                        String.format("Non-retryable error for %s: %s", operationName, e.getMessage()), 
                        correlationId, e);
                    circuitBreaker.recordFailure();
                    throw e;
                }
            }
        }
        
        circuitBreaker.recordFailure();
        logger.error("RetryHandler", 
            String.format("All %d retry attempts exhausted for: %s", maxRetries, operationName), 
            correlationId, lastException);
        throw lastException;
    }
    
    public void executeWithRetry(Runnable operation, String operationName) throws Exception {
        executeWithRetry(operation, operationName, null);
    }
    
    public void executeWithRetry(Runnable operation, String operationName, String correlationId) throws Exception {
        executeWithRetry(() -> {
            operation.run();
            return null;
        }, operationName, correlationId);
    }
    
    private boolean isRetryable(Exception e) {
        String message = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        String className = e.getClass().getName().toLowerCase();
        
        return message.contains("timeout") ||
               message.contains("connection") ||
               message.contains("deadlock") ||
               message.contains("lock wait") ||
               message.contains("too many connections") ||
               message.contains("communication link failure") ||
               className.contains("sqlrecoverableexception") ||
               className.contains("sqltransientexception");
    }
    
    public static class CircuitBreakerOpenException extends RuntimeException {
        public CircuitBreakerOpenException(String message) {
            super(message);
        }
    }
}
