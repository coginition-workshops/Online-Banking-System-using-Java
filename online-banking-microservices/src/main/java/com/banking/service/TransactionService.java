package com.banking.service;

import com.banking.dto.TransactionResponse;
import com.banking.dto.TransferRequest;
import com.banking.entity.Transaction;
import com.banking.entity.User;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientFundsException;
import com.banking.repository.CheckingAccountRepository;
import com.banking.repository.SavingsAccountRepository;
import com.banking.repository.TransactionRepository;
import io.micrometer.core.annotation.Timed;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CheckingAccountService checkingAccountService;
    private final SavingsAccountService savingsAccountService;
    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final Counter transferCounter;
    private final Timer transferTimer;

    public TransactionService(
            TransactionRepository transactionRepository,
            CheckingAccountService checkingAccountService,
            SavingsAccountService savingsAccountService,
            CheckingAccountRepository checkingAccountRepository,
            SavingsAccountRepository savingsAccountRepository,
            MeterRegistry meterRegistry) {
        this.transactionRepository = transactionRepository;
        this.checkingAccountService = checkingAccountService;
        this.savingsAccountService = savingsAccountService;
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transferCounter = Counter.builder("banking.transfers")
                .description("Number of transfers")
                .register(meterRegistry);
        this.transferTimer = Timer.builder("banking.transfer.time")
                .description("Time taken to process transfers")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);
    }

    @Transactional
    @Timed(value = "banking.transaction.deposit", description = "Time to record deposit transaction")
    public TransactionResponse recordDeposit(User customer, String accountNumber, BigDecimal amount, String accountType) {
        log.info("Recording deposit transaction for account: {}", accountNumber);
        
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            checkingAccountService.deposit(accountNumber, amount, customer.getId());
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            savingsAccountService.deposit(accountNumber, amount, customer.getId());
        } else {
            throw new IllegalArgumentException("Invalid account type: " + accountType);
        }

        Transaction transaction = createTransaction(customer, "DEPOSIT", amount, null, accountNumber);
        transaction = transactionRepository.save(transaction);
        
        return mapToResponse(transaction);
    }

    @Transactional
    @Timed(value = "banking.transaction.withdraw", description = "Time to record withdrawal transaction")
    public TransactionResponse recordWithdrawal(User customer, String accountNumber, BigDecimal amount, String accountType) {
        log.info("Recording withdrawal transaction for account: {}", accountNumber);
        
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            checkingAccountService.withdraw(accountNumber, amount, customer.getId());
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            savingsAccountService.withdraw(accountNumber, amount, customer.getId());
        } else {
            throw new IllegalArgumentException("Invalid account type: " + accountType);
        }

        Transaction transaction = createTransaction(customer, "WITHDRAWAL", amount, accountNumber, null);
        transaction = transactionRepository.save(transaction);
        
        return mapToResponse(transaction);
    }

    @Transactional
    public TransactionResponse transfer(User customer, TransferRequest request) {
        return transferTimer.record(() -> {
            log.info("Processing transfer from {} to {}", request.fromAccount(), request.toAccount());
            
            String fromAccountType = determineAccountType(request.fromAccount());
            String toAccountType = determineAccountType(request.toAccount());
            
            if ("CHECKING".equals(fromAccountType)) {
                checkingAccountService.withdraw(request.fromAccount(), request.amount(), customer.getId());
            } else {
                savingsAccountService.withdraw(request.fromAccount(), request.amount(), customer.getId());
            }
            
            if ("CHECKING".equals(toAccountType)) {
                checkingAccountService.deposit(request.toAccount(), request.amount(), customer.getId());
            } else {
                savingsAccountService.deposit(request.toAccount(), request.amount(), customer.getId());
            }

            Transaction transaction = createTransaction(customer, "TRANSFER", request.amount(), 
                    request.fromAccount(), request.toAccount());
            transaction = transactionRepository.save(transaction);
            
            transferCounter.increment();
            return mapToResponse(transaction);
        });
    }

    @Timed(value = "banking.transaction.search", description = "Time to search transactions")
    public List<TransactionResponse> searchTransactions(Long customerId, LocalDate startDate, LocalDate endDate) {
        log.info("Searching transactions for customer {} from {} to {}", customerId, startDate, endDate);
        
        List<Transaction> transactions = transactionRepository.findByCustomerIdAndDateRange(
                customerId, startDate, endDate);
        
        return transactions.stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TransactionResponse getTransaction(String transactionNumber) {
        Transaction transaction = transactionRepository.findByTransactionNumber(transactionNumber)
                .orElseThrow(() -> new AccountNotFoundException("Transaction not found: " + transactionNumber));
        return mapToResponse(transaction);
    }

    private Transaction createTransaction(User customer, String type, BigDecimal amount, 
            String fromAccount, String toAccount) {
        return Transaction.builder()
                .transactionNumber(generateTransactionNumber())
                .transactionType(type)
                .amount(amount)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .customer(customer)
                .transactionDate(LocalDate.now())
                .transactionTime(LocalTime.now())
                .build();
    }

    private String generateTransactionNumber() {
        String transactionNumber;
        do {
            transactionNumber = "TXN" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        } while (transactionRepository.existsByTransactionNumber(transactionNumber));
        return transactionNumber;
    }

    private String determineAccountType(String accountNumber) {
        if (accountNumber.startsWith("CHK")) {
            return "CHECKING";
        } else if (accountNumber.startsWith("SAV")) {
            return "SAVINGS";
        }
        
        if (checkingAccountRepository.existsByAccountNumber(accountNumber)) {
            return "CHECKING";
        } else if (savingsAccountRepository.existsByAccountNumber(accountNumber)) {
            return "SAVINGS";
        }
        throw new AccountNotFoundException("Account not found: " + accountNumber);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionNumber(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getFromAccount(),
                transaction.getToAccount(),
                transaction.getTransactionDate(),
                transaction.getTransactionTime()
        );
    }
}
