/******************************************************************************
*   Idempotency Pattern Implementation for Financial Transactions
*   Prevents duplicate transaction processing from network retries
*******************************************************************************/
package com.mishra.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class IdempotencyManager {
    
    private static IdempotencyManager instance;
    
    private final ConcurrentHashMap<String, IdempotencyRecord> cache = new ConcurrentHashMap<>();
    private final long cacheExpirationMs;
    private final BankingLogger logger = BankingLogger.getInstance();
    
    private IdempotencyManager(long cacheExpirationMs) {
        this.cacheExpirationMs = cacheExpirationMs;
        startCleanupThread();
    }
    
    public static synchronized IdempotencyManager getInstance() {
        if (instance == null) {
            instance = new IdempotencyManager(TimeUnit.HOURS.toMillis(24));
        }
        return instance;
    }
    
    public static synchronized IdempotencyManager getInstance(long cacheExpirationMs) {
        if (instance == null) {
            instance = new IdempotencyManager(cacheExpirationMs);
        }
        return instance;
    }
    
    public String generateIdempotencyKey() {
        return UUID.randomUUID().toString();
    }
    
    public String generateIdempotencyKey(String customerId, String transactionType, String amount, String timestamp) {
        String combined = String.format("%s:%s:%s:%s", customerId, transactionType, amount, timestamp);
        return UUID.nameUUIDFromBytes(combined.getBytes()).toString();
    }
    
    public boolean isDuplicate(String idempotencyKey, String correlationId) {
        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            return false;
        }
        
        IdempotencyRecord record = cache.get(idempotencyKey);
        if (record != null && !record.isExpired(cacheExpirationMs)) {
            logger.warn("IdempotencyManager", 
                String.format("Duplicate transaction detected for key: %s", idempotencyKey), 
                correlationId);
            return true;
        }
        
        return false;
    }
    
    public boolean isDuplicateWithDb(String idempotencyKey, Connection conn, String correlationId) throws SQLException {
        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            return false;
        }
        
        if (isDuplicate(idempotencyKey, correlationId)) {
            return true;
        }
        
        String sql = "SELECT IdempotencyKey FROM TransactionIdempotency WHERE IdempotencyKey = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idempotencyKey);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    cache.put(idempotencyKey, new IdempotencyRecord(idempotencyKey, System.currentTimeMillis()));
                    logger.warn("IdempotencyManager", 
                        String.format("Duplicate transaction found in DB for key: %s", idempotencyKey), 
                        correlationId);
                    return true;
                }
            }
        }
        
        return false;
    }
    
    public void recordTransaction(String idempotencyKey, String transactionNumber, String correlationId) {
        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            return;
        }
        
        cache.put(idempotencyKey, new IdempotencyRecord(idempotencyKey, System.currentTimeMillis(), transactionNumber));
        logger.debug("IdempotencyManager", 
            String.format("Recorded idempotency key: %s for transaction: %s", idempotencyKey, transactionNumber), 
            correlationId);
    }
    
    public void recordTransactionWithDb(String idempotencyKey, String transactionNumber, 
                                        Connection conn, String correlationId) throws SQLException {
        if (idempotencyKey == null || idempotencyKey.isEmpty()) {
            return;
        }
        
        String sql = "INSERT INTO TransactionIdempotency (IdempotencyKey, TransactionNumber, CreatedAt) VALUES (?, ?, GETDATE())";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idempotencyKey);
            stmt.setString(2, transactionNumber);
            stmt.executeUpdate();
        }
        
        recordTransaction(idempotencyKey, transactionNumber, correlationId);
    }
    
    public String getExistingTransactionNumber(String idempotencyKey) {
        IdempotencyRecord record = cache.get(idempotencyKey);
        return record != null ? record.transactionNumber : null;
    }
    
    private void startCleanupThread() {
        Thread cleanupThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(TimeUnit.HOURS.toMillis(1));
                    cleanupExpiredEntries();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "IdempotencyCleanup");
        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }
    
    private void cleanupExpiredEntries() {
        long now = System.currentTimeMillis();
        int removed = 0;
        
        for (String key : cache.keySet()) {
            IdempotencyRecord record = cache.get(key);
            if (record != null && record.isExpired(cacheExpirationMs)) {
                cache.remove(key);
                removed++;
            }
        }
        
        if (removed > 0) {
            logger.debug("IdempotencyManager", 
                String.format("Cleaned up %d expired idempotency records", removed));
        }
    }
    
    public int getCacheSize() {
        return cache.size();
    }
    
    private static class IdempotencyRecord {
        final String key;
        final long timestamp;
        final String transactionNumber;
        
        IdempotencyRecord(String key, long timestamp) {
            this(key, timestamp, null);
        }
        
        IdempotencyRecord(String key, long timestamp, String transactionNumber) {
            this.key = key;
            this.timestamp = timestamp;
            this.transactionNumber = transactionNumber;
        }
        
        boolean isExpired(long expirationMs) {
            return System.currentTimeMillis() - timestamp > expirationMs;
        }
    }
}
