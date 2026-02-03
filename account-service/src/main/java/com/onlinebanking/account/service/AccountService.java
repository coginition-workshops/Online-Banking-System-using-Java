package com.onlinebanking.account.service;

import com.onlinebanking.account.dto.AccountOverviewResponse;
import com.onlinebanking.account.dto.BalanceResponse;
import com.onlinebanking.account.dto.CheckingAccountResponse;
import com.onlinebanking.account.dto.DepositRequest;
import com.onlinebanking.account.dto.OpenCheckingAccountRequest;
import com.onlinebanking.account.dto.OpenSavingsAccountRequest;
import com.onlinebanking.account.dto.SavingsAccountResponse;
import com.onlinebanking.account.dto.TransactionResponse;
import com.onlinebanking.account.dto.TransferRequest;
import com.onlinebanking.account.dto.WithdrawRequest;
import com.onlinebanking.account.entity.CheckingAccount;
import com.onlinebanking.account.entity.SavingsAccount;
import com.onlinebanking.account.entity.Transaction;
import com.onlinebanking.account.exception.AccountAlreadyExistsException;
import com.onlinebanking.account.exception.AccountNotFoundException;
import com.onlinebanking.account.exception.InsufficientFundsException;
import com.onlinebanking.account.exception.InvalidTransactionException;
import com.onlinebanking.account.repository.CheckingAccountRepository;
import com.onlinebanking.account.repository.SavingsAccountRepository;
import com.onlinebanking.account.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(CheckingAccountRepository checkingAccountRepository,
                          SavingsAccountRepository savingsAccountRepository,
                          TransactionRepository transactionRepository) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    public CheckingAccountResponse openCheckingAccount(OpenCheckingAccountRequest request) {
        String accountNumber = generateAccountNumber("CHK");
        
        if (checkingAccountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountAlreadyExistsException(accountNumber, "Checking");
        }

        CheckingAccount account = CheckingAccount.builder()
                .accountNumber(accountNumber)
                .customerName(request.customerName())
                .customerId(request.customerId())
                .balance(request.initialDeposit())
                .build();

        CheckingAccount savedAccount = checkingAccountRepository.save(account);
        log.info("Created checking account {} for customer {}", accountNumber, request.customerId());

        if (request.initialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction(
                    Transaction.TransactionType.DEPOSIT,
                    request.initialDeposit(),
                    null,
                    accountNumber,
                    request.customerId()
            );
        }

        return CheckingAccountResponse.fromEntity(savedAccount);
    }

    public SavingsAccountResponse openSavingsAccount(OpenSavingsAccountRequest request) {
        String accountNumber = generateAccountNumber("SAV");
        
        if (savingsAccountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountAlreadyExistsException(accountNumber, "Savings");
        }

        SavingsAccount.SavingsAccountBuilder builder = SavingsAccount.builder()
                .accountNumber(accountNumber)
                .customerName(request.customerName())
                .customerId(request.customerId())
                .balance(request.initialDeposit());

        if (request.interestRate() != null) {
            builder.interestRate(request.interestRate());
        }

        SavingsAccount account = builder.build();
        SavingsAccount savedAccount = savingsAccountRepository.save(account);
        log.info("Created savings account {} for customer {}", accountNumber, request.customerId());

        if (request.initialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction(
                    Transaction.TransactionType.DEPOSIT,
                    request.initialDeposit(),
                    null,
                    accountNumber,
                    request.customerId()
            );
        }

        return SavingsAccountResponse.fromEntity(savedAccount);
    }

    @Transactional(readOnly = true)
    public AccountOverviewResponse getAccountOverview(String customerId) {
        List<CheckingAccount> checkingAccounts = checkingAccountRepository.findByCustomerId(customerId);
        List<SavingsAccount> savingsAccounts = savingsAccountRepository.findByCustomerId(customerId);

        List<CheckingAccountResponse> checkingResponses = checkingAccounts.stream()
                .map(CheckingAccountResponse::fromEntity)
                .toList();

        List<SavingsAccountResponse> savingsResponses = savingsAccounts.stream()
                .map(SavingsAccountResponse::fromEntity)
                .toList();

        return new AccountOverviewResponse(customerId, checkingResponses, savingsResponses);
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(String accountNumber) {
        var checkingAccount = checkingAccountRepository.findByAccountNumber(accountNumber);
        if (checkingAccount.isPresent()) {
            return new BalanceResponse(
                    accountNumber,
                    "CHECKING",
                    checkingAccount.get().getBalance()
            );
        }

        var savingsAccount = savingsAccountRepository.findByAccountNumber(accountNumber);
        if (savingsAccount.isPresent()) {
            return new BalanceResponse(
                    accountNumber,
                    "SAVINGS",
                    savingsAccount.get().getBalance()
            );
        }

        throw new AccountNotFoundException("Account not found with account number: " + accountNumber);
    }

    public TransactionResponse deposit(String accountNumber, DepositRequest request) {
        BigDecimal amount = request.amount();
        String customerId = request.customerId();

        var checkingAccount = checkingAccountRepository.findByAccountNumber(accountNumber);
        if (checkingAccount.isPresent()) {
            CheckingAccount account = checkingAccount.get();
            validateAccountOwnership(account.getCustomerId(), customerId);
            
            account.setBalance(account.getBalance().add(amount));
            checkingAccountRepository.save(account);
            log.info("Deposited {} to checking account {}", amount, accountNumber);
            
            return TransactionResponse.fromEntity(
                    recordTransaction(Transaction.TransactionType.DEPOSIT, amount, null, accountNumber, customerId)
            );
        }

        var savingsAccount = savingsAccountRepository.findByAccountNumber(accountNumber);
        if (savingsAccount.isPresent()) {
            SavingsAccount account = savingsAccount.get();
            validateAccountOwnership(account.getCustomerId(), customerId);
            
            account.setBalance(account.getBalance().add(amount));
            savingsAccountRepository.save(account);
            log.info("Deposited {} to savings account {}", amount, accountNumber);
            
            return TransactionResponse.fromEntity(
                    recordTransaction(Transaction.TransactionType.DEPOSIT, amount, null, accountNumber, customerId)
            );
        }

        throw new AccountNotFoundException("Account not found with account number: " + accountNumber);
    }

    public TransactionResponse withdraw(String accountNumber, WithdrawRequest request) {
        BigDecimal amount = request.amount();
        String customerId = request.customerId();

        var checkingAccount = checkingAccountRepository.findByAccountNumber(accountNumber);
        if (checkingAccount.isPresent()) {
            CheckingAccount account = checkingAccount.get();
            validateAccountOwnership(account.getCustomerId(), customerId);
            validateSufficientFunds(account.getBalance(), amount, accountNumber);
            
            account.setBalance(account.getBalance().subtract(amount));
            checkingAccountRepository.save(account);
            log.info("Withdrew {} from checking account {}", amount, accountNumber);
            
            return TransactionResponse.fromEntity(
                    recordTransaction(Transaction.TransactionType.WITHDRAWAL, amount, accountNumber, null, customerId)
            );
        }

        var savingsAccount = savingsAccountRepository.findByAccountNumber(accountNumber);
        if (savingsAccount.isPresent()) {
            SavingsAccount account = savingsAccount.get();
            validateAccountOwnership(account.getCustomerId(), customerId);
            validateSufficientFunds(account.getBalance(), amount, accountNumber);
            
            account.setBalance(account.getBalance().subtract(amount));
            savingsAccountRepository.save(account);
            log.info("Withdrew {} from savings account {}", amount, accountNumber);
            
            return TransactionResponse.fromEntity(
                    recordTransaction(Transaction.TransactionType.WITHDRAWAL, amount, accountNumber, null, customerId)
            );
        }

        throw new AccountNotFoundException("Account not found with account number: " + accountNumber);
    }

    public TransactionResponse transfer(TransferRequest request) {
        String fromAccountNumber = request.fromAccountNumber();
        String toAccountNumber = request.toAccountNumber();
        BigDecimal amount = request.amount();
        String customerId = request.customerId();

        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new InvalidTransactionException("Cannot transfer to the same account");
        }

        BigDecimal fromBalance = getSourceAccountBalance(fromAccountNumber, request.fromAccountType(), customerId);
        validateSufficientFunds(fromBalance, amount, fromAccountNumber);

        debitSourceAccount(fromAccountNumber, request.fromAccountType(), amount);
        creditDestinationAccount(toAccountNumber, request.toAccountType(), amount);

        log.info("Transferred {} from {} to {}", amount, fromAccountNumber, toAccountNumber);

        return TransactionResponse.fromEntity(
                recordTransaction(Transaction.TransactionType.TRANSFER, amount, fromAccountNumber, toAccountNumber, customerId)
        );
    }

    private BigDecimal getSourceAccountBalance(String accountNumber, String accountType, String customerId) {
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber, "Checking"));
            validateAccountOwnership(account.getCustomerId(), customerId);
            return account.getBalance();
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber, "Savings"));
            validateAccountOwnership(account.getCustomerId(), customerId);
            return account.getBalance();
        }
        throw new InvalidTransactionException("Invalid account type: " + accountType);
    }

    private void debitSourceAccount(String accountNumber, String accountType, BigDecimal amount) {
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber, "Checking"));
            account.setBalance(account.getBalance().subtract(amount));
            checkingAccountRepository.save(account);
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber, "Savings"));
            account.setBalance(account.getBalance().subtract(amount));
            savingsAccountRepository.save(account);
        }
    }

    private void creditDestinationAccount(String accountNumber, String accountType, BigDecimal amount) {
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber, "Checking"));
            account.setBalance(account.getBalance().add(amount));
            checkingAccountRepository.save(account);
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber, "Savings"));
            account.setBalance(account.getBalance().add(amount));
            savingsAccountRepository.save(account);
        } else {
            throw new InvalidTransactionException("Invalid destination account type: " + accountType);
        }
    }

    private void validateAccountOwnership(String accountCustomerId, String requestCustomerId) {
        if (!accountCustomerId.equals(requestCustomerId)) {
            throw new InvalidTransactionException("Account does not belong to the specified customer");
        }
    }

    private void validateSufficientFunds(BigDecimal balance, BigDecimal amount, String accountNumber) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(accountNumber, amount, balance);
        }
    }

    private Transaction recordTransaction(Transaction.TransactionType type, BigDecimal amount,
                                          String fromAccount, String toAccount, String customerId) {
        Transaction transaction = Transaction.builder()
                .transactionNumber(generateTransactionNumber())
                .transactionType(type)
                .amount(amount)
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .customerId(customerId)
                .transactionDate(LocalDate.now())
                .transactionTime(LocalTime.now())
                .build();

        return transactionRepository.save(transaction);
    }

    private String generateAccountNumber(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }

    private String generateTransactionNumber() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
}
