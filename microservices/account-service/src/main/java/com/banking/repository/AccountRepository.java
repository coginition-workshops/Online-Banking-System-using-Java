package com.banking.repository;

import com.banking.model.Account;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Repository
public class AccountRepository {

    private static final String ACCOUNT_KEY_PREFIX = "account:";
    private static final String CUSTOMER_ACCOUNTS_KEY_PREFIX = "customer_accounts:";
    private static final long ACCOUNT_TTL_DAYS = 365;

    private final RedisTemplate<String, Object> redisTemplate;

    public AccountRepository(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Account save(Account account) {
        String accountKey = ACCOUNT_KEY_PREFIX + account.getAccountNumber();
        redisTemplate.opsForValue().set(accountKey, account, ACCOUNT_TTL_DAYS, TimeUnit.DAYS);
        
        String customerAccountsKey = CUSTOMER_ACCOUNTS_KEY_PREFIX + account.getCustomerId();
        redisTemplate.opsForSet().add(customerAccountsKey, account.getAccountNumber());
        redisTemplate.expire(customerAccountsKey, ACCOUNT_TTL_DAYS, TimeUnit.DAYS);
        
        return account;
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        String key = ACCOUNT_KEY_PREFIX + accountNumber;
        Object account = redisTemplate.opsForValue().get(key);
        if (account instanceof Account) {
            return Optional.of((Account) account);
        }
        return Optional.empty();
    }

    public List<Account> findByCustomerId(String customerId) {
        String customerAccountsKey = CUSTOMER_ACCOUNTS_KEY_PREFIX + customerId;
        Set<Object> accountNumbers = redisTemplate.opsForSet().members(customerAccountsKey);
        
        List<Account> accounts = new ArrayList<>();
        if (accountNumbers != null) {
            for (Object accountNumber : accountNumbers) {
                findByAccountNumber(accountNumber.toString()).ifPresent(accounts::add);
            }
        }
        return accounts;
    }

    public Optional<Account> findByCustomerIdAndType(String customerId, Account.AccountType accountType) {
        List<Account> accounts = findByCustomerId(customerId);
        return accounts.stream()
                .filter(a -> a.getAccountType() == accountType)
                .findFirst();
    }

    public boolean existsByAccountNumber(String accountNumber) {
        String key = ACCOUNT_KEY_PREFIX + accountNumber;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public void delete(String accountNumber) {
        Optional<Account> accountOpt = findByAccountNumber(accountNumber);
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            String accountKey = ACCOUNT_KEY_PREFIX + accountNumber;
            String customerAccountsKey = CUSTOMER_ACCOUNTS_KEY_PREFIX + account.getCustomerId();
            
            redisTemplate.delete(accountKey);
            redisTemplate.opsForSet().remove(customerAccountsKey, accountNumber);
        }
    }
}
