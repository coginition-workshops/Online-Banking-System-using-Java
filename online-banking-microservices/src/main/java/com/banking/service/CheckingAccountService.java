package com.banking.service;

import com.banking.dto.AccountRequest;
import com.banking.dto.AccountResponse;
import com.banking.dto.BalanceResponse;
import com.banking.entity.CheckingAccount;
import com.banking.entity.User;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientFundsException;
import com.banking.repository.CheckingAccountRepository;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Slf4j
public class CheckingAccountService {

    private final CheckingAccountRepository checkingAccountRepository;
    private final Counter depositCounter;
    private final Counter withdrawCounter;

    public CheckingAccountService(CheckingAccountRepository checkingAccountRepository, MeterRegistry meterRegistry) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.depositCounter = Counter.builder("banking.checking.deposits")
                .description("Number of deposits to checking accounts")
                .register(meterRegistry);
        this.withdrawCounter = Counter.builder("banking.checking.withdrawals")
                .description("Number of withdrawals from checking accounts")
                .register(meterRegistry);
    }

    @Transactional
    @Timed(value = "banking.checking.open", description = "Time to open checking account")
    public AccountResponse openAccount(User customer, AccountRequest request) {
        log.info("Opening checking account for user: {}", customer.getUsername());
        
        String accountNumber = generateAccountNumber();
        
        CheckingAccount account = CheckingAccount.builder()
                .accountNumber(accountNumber)
                .customerName(customer.getName())
                .balance(request.initialDeposit())
                .customer(customer)
                .build();

        account = checkingAccountRepository.save(account);
        
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getBalance(),
                "CHECKING",
                account.getCreatedAt()
        );
    }

    @Transactional
    @CacheEvict(value = "balances", key = "'checking-' + #accountNumber")
    @Timed(value = "banking.checking.deposit", description = "Time to deposit to checking account")
    public BigDecimal deposit(String accountNumber, BigDecimal amount, Long customerId) {
        log.info("Depositing {} to checking account: {}", amount, accountNumber);
        
        CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Checking account not found: " + accountNumber));

        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccountNotFoundException("Account does not belong to this customer");
        }

        account.setBalance(account.getBalance().add(amount));
        checkingAccountRepository.save(account);
        depositCounter.increment();
        
        return account.getBalance();
    }

    @Transactional
    @CacheEvict(value = "balances", key = "'checking-' + #accountNumber")
    @Timed(value = "banking.checking.withdraw", description = "Time to withdraw from checking account")
    public BigDecimal withdraw(String accountNumber, BigDecimal amount, Long customerId) {
        log.info("Withdrawing {} from checking account: {}", amount, accountNumber);
        
        CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Checking account not found: " + accountNumber));

        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccountNotFoundException("Account does not belong to this customer");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in checking account");
        }

        account.setBalance(account.getBalance().subtract(amount));
        checkingAccountRepository.save(account);
        withdrawCounter.increment();
        
        return account.getBalance();
    }

    @Cacheable(value = "balances", key = "'checking-' + #accountNumber")
    @Timed(value = "banking.checking.getBalance", description = "Time to get checking balance")
    public BalanceResponse getBalance(String accountNumber) {
        log.debug("Getting balance for checking account: {}", accountNumber);
        
        CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Checking account not found: " + accountNumber));

        return new BalanceResponse(
                account.getAccountNumber(),
                "CHECKING",
                account.getBalance(),
                account.getCustomerName()
        );
    }

    @Cacheable(value = "accounts", key = "'checking-customer-' + #customerId")
    public AccountResponse getAccountByCustomerId(Long customerId) {
        CheckingAccount account = checkingAccountRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("No checking account found for customer"));

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getBalance(),
                "CHECKING",
                account.getCreatedAt()
        );
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "CHK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (checkingAccountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
