package com.onlinebanking.service;

import com.onlinebanking.dto.BalanceResponse;
import com.onlinebanking.dto.InterestResponse;
import com.onlinebanking.dto.SavingsAccountResponse;
import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.SavingsAccount;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.InsufficientFundsException;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.SavingsAccountRepository;
import com.onlinebanking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class SavingsAccountService {

    private static final BigDecimal DEFAULT_INTEREST_RATE = new BigDecimal("0.0250");

    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public SavingsAccountService(SavingsAccountRepository savingsAccountRepository,
                                 TransactionRepository transactionRepository,
                                 UserService userService) {
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    @Transactional
    public SavingsAccountResponse openAccount(String username, BigDecimal initialDeposit, BigDecimal interestRate) {
        User user = userService.findByUsername(username);

        String accountNumber = generateAccountNumber();

        while (savingsAccountRepository.existsByAccountNumber(accountNumber)) {
            accountNumber = generateAccountNumber();
        }

        BigDecimal rate = interestRate != null ? interestRate : DEFAULT_INTEREST_RATE;

        SavingsAccount account = new SavingsAccount(
                accountNumber,
                user.getName(),
                initialDeposit,
                rate,
                user
        );

        savingsAccountRepository.save(account);

        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction("DEPOSIT", initialDeposit, null, accountNumber, user);
        }

        return SavingsAccountResponse.fromEntity(account);
    }

    @Transactional
    public TransactionResponse deposit(String username, String accountNumber, BigDecimal amount) {
        User user = userService.findByUsername(username);

        SavingsAccount account = savingsAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Savings account not found: " + accountNumber));

        account.setBalance(account.getBalance().add(amount));
        savingsAccountRepository.save(account);

        Transaction transaction = recordTransaction("DEPOSIT", amount, null, accountNumber, user);

        return TransactionResponse.fromEntity(transaction);
    }

    @Transactional
    public TransactionResponse withdraw(String username, String accountNumber, BigDecimal amount) {
        User user = userService.findByUsername(username);

        SavingsAccount account = savingsAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Savings account not found: " + accountNumber));

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient funds. Available balance: " + account.getBalance());
        }

        account.setBalance(account.getBalance().subtract(amount));
        savingsAccountRepository.save(account);

        Transaction transaction = recordTransaction("WITHDRAW", amount, accountNumber, null, user);

        return TransactionResponse.fromEntity(transaction);
    }

    public BalanceResponse getBalance(String username, String accountNumber) {
        User user = userService.findByUsername(username);

        SavingsAccount account = savingsAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Savings account not found: " + accountNumber));

        return new BalanceResponse(account.getAccountNumber(), account.getBalance());
    }

    public List<SavingsAccountResponse> getAccounts(String username) {
        User user = userService.findByUsername(username);

        return savingsAccountRepository.findByUser(user).stream()
                .map(SavingsAccountResponse::fromEntity)
                .toList();
    }

    public SavingsAccountResponse getAccount(String username, String accountNumber) {
        User user = userService.findByUsername(username);

        SavingsAccount account = savingsAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Savings account not found: " + accountNumber));

        return SavingsAccountResponse.fromEntity(account);
    }

    @Transactional
    public InterestResponse calculateAndApplyInterest(String username, String accountNumber) {
        User user = userService.findByUsername(username);

        SavingsAccount account = savingsAccountRepository.findByUserAndAccountNumber(user, accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Savings account not found: " + accountNumber));

        BigDecimal previousBalance = account.getBalance();
        BigDecimal interestEarned = previousBalance.multiply(account.getInterestRate())
                .setScale(4, RoundingMode.HALF_UP);
        BigDecimal newBalance = previousBalance.add(interestEarned);

        account.setBalance(newBalance);
        savingsAccountRepository.save(account);

        if (interestEarned.compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction("INTEREST", interestEarned, null, accountNumber, user);
        }

        return new InterestResponse(
                accountNumber,
                previousBalance,
                interestEarned,
                newBalance,
                account.getInterestRate()
        );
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
        return "SAV" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }

    private String generateTransactionNumber() {
        return "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
