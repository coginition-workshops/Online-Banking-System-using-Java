package com.onlinebanking.service;

import com.onlinebanking.dto.AccountResponse;
import com.onlinebanking.dto.BalanceResponse;
import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.CheckingAccount;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.DuplicateResourceException;
import com.onlinebanking.exception.InsufficientFundsException;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.CheckingAccountRepository;
import com.onlinebanking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class CheckingAccountService {

    private final CheckingAccountRepository checkingAccountRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public CheckingAccountService(CheckingAccountRepository checkingAccountRepository,
                                  TransactionRepository transactionRepository,
                                  UserService userService) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    @Transactional
    public AccountResponse openAccount(String username, BigDecimal initialDeposit) {
        User user = userService.findByUsername(username);

        String accountNumber = generateAccountNumber();

        while (checkingAccountRepository.existsByAccountNumber(accountNumber)) {
            accountNumber = generateAccountNumber();
        }

        CheckingAccount account = new CheckingAccount(
                accountNumber,
                user.getName(),
                initialDeposit,
                user
        );

        checkingAccountRepository.save(account);

        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction("DEPOSIT", initialDeposit, null, accountNumber, user);
        }

        return AccountResponse.fromEntity(account);
    }

    @Transactional
    public TransactionResponse deposit(String username, String accountNumber, BigDecimal amount) {
        User user = userService.findByUsername(username);

        CheckingAccount account = checkingAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        account.setBalance(account.getBalance().add(amount));
        checkingAccountRepository.save(account);

        Transaction transaction = recordTransaction("DEPOSIT", amount, null, accountNumber, user);

        return TransactionResponse.fromEntity(transaction);
    }

    @Transactional
    public TransactionResponse withdraw(String username, String accountNumber, BigDecimal amount) {
        User user = userService.findByUsername(username);

        CheckingAccount account = checkingAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Available balance: " + account.getBalance());
        }

        account.setBalance(account.getBalance().subtract(amount));
        checkingAccountRepository.save(account);

        Transaction transaction = recordTransaction("WITHDRAW", amount, accountNumber, null, user);

        return TransactionResponse.fromEntity(transaction);
    }

    public BalanceResponse getBalance(String username, String accountNumber) {
        User user = userService.findByUsername(username);

        CheckingAccount account = checkingAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        return new BalanceResponse(account.getAccountNumber(), account.getBalance());
    }

    public List<AccountResponse> getAccounts(String username) {
        User user = userService.findByUsername(username);

        return checkingAccountRepository.findByUser(user).stream()
                .map(AccountResponse::fromEntity)
                .toList();
    }

    public AccountResponse getAccount(String username, String accountNumber) {
        User user = userService.findByUsername(username);

        CheckingAccount account = checkingAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));

        return AccountResponse.fromEntity(account);
    }

    private Transaction recordTransaction(String type, BigDecimal amount, String fromAccount, 
                                          String toAccount, User user) {
        String transactionNumber = generateTransactionNumber();

        while (transactionRepository.existsByTransactionNumber(transactionNumber)) {
            transactionNumber = generateTransactionNumber();
        }

        Transaction transaction = new Transaction(
                transactionNumber,
                type,
                amount,
                fromAccount,
                toAccount,
                user
        );

        return transactionRepository.save(transaction);
    }

    private String generateAccountNumber() {
        return "CHK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
                + String.format("%04d", (int) (Math.random() * 10000));
    }

    private String generateTransactionNumber() {
        return "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
