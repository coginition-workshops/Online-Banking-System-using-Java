package com.banking.service;

import com.banking.dto.AccountRequest;
import com.banking.dto.AccountResponse;
import com.banking.dto.BalanceResponse;
import com.banking.entity.SavingsAccount;
import com.banking.entity.User;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientFundsException;
import com.banking.repository.SavingsAccountRepository;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@Slf4j
public class SavingsAccountService {

    private final SavingsAccountRepository savingsAccountRepository;
    private final Counter depositCounter;
    private final Counter withdrawCounter;

    public SavingsAccountService(SavingsAccountRepository savingsAccountRepository, MeterRegistry meterRegistry) {
        this.savingsAccountRepository = savingsAccountRepository;
        this.depositCounter = Counter.builder("banking.savings.deposits")
                .description("Number of deposits to savings accounts")
                .register(meterRegistry);
        this.withdrawCounter = Counter.builder("banking.savings.withdrawals")
                .description("Number of withdrawals from savings accounts")
                .register(meterRegistry);
    }

    @Transactional
    @Timed(value = "banking.savings.open", description = "Time to open savings account")
    public AccountResponse openAccount(User customer, AccountRequest request) {
        log.info("Opening savings account for user: {}", customer.getUsername());
        
        String accountNumber = generateAccountNumber();
        
        SavingsAccount account = SavingsAccount.builder()
                .accountNumber(accountNumber)
                .customerName(customer.getName())
                .balance(request.initialDeposit())
                .interestRate(new BigDecimal("0.0200"))
                .customer(customer)
                .build();

        account = savingsAccountRepository.save(account);
        
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getBalance(),
                "SAVINGS",
                account.getCreatedAt()
        );
    }

    @Transactional
    @CacheEvict(value = "balances", key = "'savings-' + #accountNumber")
    @Timed(value = "banking.savings.deposit", description = "Time to deposit to savings account")
    public BigDecimal deposit(String accountNumber, BigDecimal amount, Long customerId) {
        log.info("Depositing {} to savings account: {}", amount, accountNumber);
        
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Savings account not found: " + accountNumber));

        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccountNotFoundException("Account does not belong to this customer");
        }

        account.setBalance(account.getBalance().add(amount));
        savingsAccountRepository.save(account);
        depositCounter.increment();
        
        return account.getBalance();
    }

    @Transactional
    @CacheEvict(value = "balances", key = "'savings-' + #accountNumber")
    @Timed(value = "banking.savings.withdraw", description = "Time to withdraw from savings account")
    public BigDecimal withdraw(String accountNumber, BigDecimal amount, Long customerId) {
        log.info("Withdrawing {} from savings account: {}", amount, accountNumber);
        
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Savings account not found: " + accountNumber));

        if (!account.getCustomer().getId().equals(customerId)) {
            throw new AccountNotFoundException("Account does not belong to this customer");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds in savings account");
        }

        account.setBalance(account.getBalance().subtract(amount));
        savingsAccountRepository.save(account);
        withdrawCounter.increment();
        
        return account.getBalance();
    }

    @Cacheable(value = "balances", key = "'savings-' + #accountNumber")
    @Timed(value = "banking.savings.getBalance", description = "Time to get savings balance")
    public BalanceResponse getBalance(String accountNumber) {
        log.debug("Getting balance for savings account: {}", accountNumber);
        
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Savings account not found: " + accountNumber));

        return new BalanceResponse(
                account.getAccountNumber(),
                "SAVINGS",
                account.getBalance(),
                account.getCustomerName()
        );
    }

    @Cacheable(value = "accounts", key = "'savings-customer-' + #customerId")
    public AccountResponse getAccountByCustomerId(Long customerId) {
        SavingsAccount account = savingsAccountRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new AccountNotFoundException("No savings account found for customer"));

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getBalance(),
                "SAVINGS",
                account.getCreatedAt()
        );
    }

    @Transactional
    @Timed(value = "banking.savings.calculateInterest", description = "Time to calculate interest")
    public BigDecimal calculateInterest(String accountNumber) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Savings account not found: " + accountNumber));

        BigDecimal interest = account.getBalance()
                .multiply(account.getInterestRate())
                .setScale(4, RoundingMode.HALF_UP);
        
        account.setBalance(account.getBalance().add(interest));
        savingsAccountRepository.save(account);
        
        return interest;
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "SAV" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (savingsAccountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}
