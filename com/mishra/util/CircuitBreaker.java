/******************************************************************************
*   Circuit Breaker Pattern Implementation for Reliability
*   Prevents cascading failures when database or external services are unavailable
*******************************************************************************/
package com.mishra.util;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class CircuitBreaker {
    
    public enum State {
        CLOSED,      // Normal operation, requests pass through
        OPEN,        // Circuit is open, requests fail fast
        HALF_OPEN    // Testing if service has recovered
    }
    
    private volatile State state = State.CLOSED;
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicLong lastFailureTime = new AtomicLong(0);
    
    private final int failureThreshold;
    private final long resetTimeoutMs;
    private final int successThreshold;
    
    private static CircuitBreaker instance;
    
    private CircuitBreaker(int failureThreshold, long resetTimeoutMs, int successThreshold) {
        this.failureThreshold = failureThreshold;
        this.resetTimeoutMs = resetTimeoutMs;
        this.successThreshold = successThreshold;
    }
    
    public static synchronized CircuitBreaker getInstance() {
        if (instance == null) {
            instance = new CircuitBreaker(5, 30000, 3);
        }
        return instance;
    }
    
    public static synchronized CircuitBreaker getInstance(int failureThreshold, long resetTimeoutMs, int successThreshold) {
        if (instance == null) {
            instance = new CircuitBreaker(failureThreshold, resetTimeoutMs, successThreshold);
        }
        return instance;
    }
    
    public boolean allowRequest() {
        switch (state) {
            case CLOSED:
                return true;
            case OPEN:
                if (System.currentTimeMillis() - lastFailureTime.get() > resetTimeoutMs) {
                    transitionTo(State.HALF_OPEN);
                    return true;
                }
                return false;
            case HALF_OPEN:
                return true;
            default:
                return false;
        }
    }
    
    public void recordSuccess() {
        switch (state) {
            case HALF_OPEN:
                if (successCount.incrementAndGet() >= successThreshold) {
                    transitionTo(State.CLOSED);
                }
                break;
            case CLOSED:
                failureCount.set(0);
                break;
            default:
                break;
        }
    }
    
    public void recordFailure() {
        lastFailureTime.set(System.currentTimeMillis());
        switch (state) {
            case CLOSED:
                if (failureCount.incrementAndGet() >= failureThreshold) {
                    transitionTo(State.OPEN);
                }
                break;
            case HALF_OPEN:
                transitionTo(State.OPEN);
                break;
            default:
                break;
        }
    }
    
    private synchronized void transitionTo(State newState) {
        if (state != newState) {
            state = newState;
            failureCount.set(0);
            successCount.set(0);
            BankingLogger.getInstance().info("CircuitBreaker", 
                "Circuit breaker state changed to: " + newState.name());
        }
    }
    
    public State getState() {
        return state;
    }
    
    public void reset() {
        transitionTo(State.CLOSED);
    }
}
