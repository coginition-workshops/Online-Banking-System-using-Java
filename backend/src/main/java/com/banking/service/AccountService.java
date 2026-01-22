package com.banking.service;

import com.banking.dto.AccountOverviewResponse;
import com.banking.dto.OpenAccountRequest;
import com.banking.entity.CheckingAccount;
import com.banking.entity.SavingsAccount;
import com.banking.entity.User;
import com.banking.repository.CheckingAccountRepository;
import com.banking.repository.SavingsAccountRepository;
import com.banking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AccountService {

    private final UserRepository userRepository;
    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionService transactionService;

    public AccountService(UserRepository userRepository,
                          CheckingAccountRepository checkingAccountRepository,
                          SavingsAccountRepository savingsAccountRepository,
                          TransactionService transactionService) {
        this.userRepository = userRepository;
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionService = transactionService;
    }

    public AccountOverviewResponse getAccountOverview(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        CheckingAccount checkingAccount = checkingAccountRepository.findByUser(user).orElse(null);
        SavingsAccount savingsAccount = savingsAccountRepository.findByUser(user).orElse(null);

        return AccountOverviewResponse.builder()
                .checkingAccountNumber(checkingAccount != null ? checkingAccount.getAccountNumber() : null)
                .checkingBalance(checkingAccount != null ? checkingAccount.getBalance() : null)
                .savingsAccountNumber(savingsAccount != null ? savingsAccount.getAccountNumber() : null)
                .savingsBalance(savingsAccount != null ? savingsAccount.getBalance() : null)
                .interestRate(savingsAccount != null ? savingsAccount.getInterestRate() : null)
                .customerName(user.getName())
                .build();
    }

    @Transactional
    public AccountOverviewResponse openAccount(String username, OpenAccountRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!request.isOpenChecking() && !request.isOpenSavings()) {
            throw new RuntimeException("Please select at least one account type to open");
        }

        if (request.isOpenChecking()) {
            if (checkingAccountRepository.findByUser(user).isPresent()) {
                throw new RuntimeException("Checking account already exists");
            }
            String accountNumber = generateAccountNumber("CHK");
            CheckingAccount checkingAccount = CheckingAccount.builder()
                    .accountNumber(accountNumber)
                    .customerName(user.getName())
                    .balance(request.getInitialDeposit())
                    .user(user)
                    .build();
            checkingAccountRepository.save(checkingAccount);
            transactionService.recordTransaction(user, "DEPOSIT", request.getInitialDeposit(),
                    null, accountNumber);
        }

        if (request.isOpenSavings()) {
            if (savingsAccountRepository.findByUser(user).isPresent()) {
                throw new RuntimeException("Savings account already exists");
            }
            String accountNumber = generateAccountNumber("SAV");
            SavingsAccount savingsAccount = SavingsAccount.builder()
                    .accountNumber(accountNumber)
                    .customerName(user.getName())
                    .balance(request.getInitialDeposit())
                    .interestRate(new BigDecimal("2.5"))
                    .user(user)
                    .build();
            savingsAccountRepository.save(savingsAccount);
            transactionService.recordTransaction(user, "DEPOSIT", request.getInitialDeposit(),
                    null, accountNumber);
        }

        return getAccountOverview(username);
    }

    @Transactional
    public AccountOverviewResponse deposit(String username, String accountType, BigDecimal amount) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Checking account not found"));
            account.setBalance(account.getBalance().add(amount));
            checkingAccountRepository.save(account);
            transactionService.recordTransaction(user, "DEPOSIT", amount, null, account.getAccountNumber());
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Savings account not found"));
            account.setBalance(account.getBalance().add(amount));
            savingsAccountRepository.save(account);
            transactionService.recordTransaction(user, "DEPOSIT", amount, null, account.getAccountNumber());
        } else {
            throw new RuntimeException("Invalid account type");
        }

        return getAccountOverview(username);
    }

    @Transactional
    public AccountOverviewResponse withdraw(String username, String accountType, BigDecimal amount) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Checking account not found"));
            if (account.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds in checking account");
            }
            account.setBalance(account.getBalance().subtract(amount));
            checkingAccountRepository.save(account);
            transactionService.recordTransaction(user, "WITHDRAW", amount, account.getAccountNumber(), null);
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Savings account not found"));
            if (account.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds in savings account");
            }
            account.setBalance(account.getBalance().subtract(amount));
            savingsAccountRepository.save(account);
            transactionService.recordTransaction(user, "WITHDRAW", amount, account.getAccountNumber(), null);
        } else {
            throw new RuntimeException("Invalid account type");
        }

        return getAccountOverview(username);
    }

    @Transactional
    public AccountOverviewResponse transfer(String username, String fromAccountType, String toAccountType, BigDecimal amount) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (fromAccountType.equalsIgnoreCase(toAccountType)) {
            throw new RuntimeException("Cannot transfer to the same account");
        }

        String fromAccountNumber;
        String toAccountNumber;

        if ("CHECKING".equalsIgnoreCase(fromAccountType)) {
            CheckingAccount fromAccount = checkingAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Checking account not found"));
            SavingsAccount toAccount = savingsAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Savings account not found"));

            if (fromAccount.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds in checking account");
            }

            fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
            toAccount.setBalance(toAccount.getBalance().add(amount));
            checkingAccountRepository.save(fromAccount);
            savingsAccountRepository.save(toAccount);
            fromAccountNumber = fromAccount.getAccountNumber();
            toAccountNumber = toAccount.getAccountNumber();
        } else {
            SavingsAccount fromAccount = savingsAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Savings account not found"));
            CheckingAccount toAccount = checkingAccountRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("Checking account not found"));

            if (fromAccount.getBalance().compareTo(amount) < 0) {
                throw new RuntimeException("Insufficient funds in savings account");
            }

            fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
            toAccount.setBalance(toAccount.getBalance().add(amount));
            savingsAccountRepository.save(fromAccount);
            checkingAccountRepository.save(toAccount);
            fromAccountNumber = fromAccount.getAccountNumber();
            toAccountNumber = toAccount.getAccountNumber();
        }

        transactionService.recordTransaction(user, "TRANSFER", amount, fromAccountNumber, toAccountNumber);

        return getAccountOverview(username);
    }

    private String generateAccountNumber(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
