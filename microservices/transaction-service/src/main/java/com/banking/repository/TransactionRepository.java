package com.banking.repository;

import com.banking.model.Transaction;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Repository
public class TransactionRepository {

    private static final String TRANSACTION_KEY_PREFIX = "transaction:";
    private static final String CUSTOMER_TRANSACTIONS_KEY_PREFIX = "customer_transactions:";
    private static final long TRANSACTION_TTL_DAYS = 365;

    private final RedisTemplate<String, Object> redisTemplate;

    public TransactionRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Transaction save(Transaction transaction) {
        String transactionKey = TRANSACTION_KEY_PREFIX + transaction.getTransactionNumber();
        redisTemplate.opsForValue().set(transactionKey, transaction, TRANSACTION_TTL_DAYS, TimeUnit.DAYS);
        
        String customerTransactionsKey = CUSTOMER_TRANSACTIONS_KEY_PREFIX + transaction.getCustomerId();
        redisTemplate.opsForSet().add(customerTransactionsKey, transaction.getTransactionNumber());
        redisTemplate.expire(customerTransactionsKey, TRANSACTION_TTL_DAYS, TimeUnit.DAYS);
        
        return transaction;
    }

    public Optional<Transaction> findByTransactionNumber(String transactionNumber) {
        String key = TRANSACTION_KEY_PREFIX + transactionNumber;
        Object transaction = redisTemplate.opsForValue().get(key);
        if (transaction instanceof Transaction) {
            return Optional.of((Transaction) transaction);
        }
        return Optional.empty();
    }

    public List<Transaction> findByCustomerId(String customerId) {
        String customerTransactionsKey = CUSTOMER_TRANSACTIONS_KEY_PREFIX + customerId;
        Set<Object> transactionNumbers = redisTemplate.opsForSet().members(customerTransactionsKey);
        
        List<Transaction> transactions = new ArrayList<>();
        if (transactionNumbers != null) {
            for (Object transactionNumber : transactionNumbers) {
                findByTransactionNumber(transactionNumber.toString()).ifPresent(transactions::add);
            }
        }
        return transactions;
    }

    public List<Transaction> findByCustomerIdAndDateRange(String customerId, String startDate, String endDate) {
        List<Transaction> allTransactions = findByCustomerId(customerId);
        return allTransactions.stream()
                .filter(t -> {
                    String date = t.getTransactionDate();
                    return date != null && date.compareTo(startDate) >= 0 && date.compareTo(endDate) <= 0;
                })
                .collect(Collectors.toList());
    }

    public boolean existsByTransactionNumber(String transactionNumber) {
        String key = TRANSACTION_KEY_PREFIX + transactionNumber;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
