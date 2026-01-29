package com.onlinebanking.service;

import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.CheckingAccount;
import com.onlinebanking.entity.SavingsAccount;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.InsufficientFundsException;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.CheckingAccountRepository;
import com.onlinebanking.repository.SavingsAccountRepository;
import com.onlinebanking.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferService {

    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public TransferService(CheckingAccountRepository checkingAccountRepository,
                           SavingsAccountRepository savingsAccountRepository,
                           TransactionRepository transactionRepository,
                           UserService userService) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    @Transactional
    public TransactionResponse transfer(String username, String fromAccountNumber, 
                                        String toAccountNumber, BigDecimal amount) {
        User user = userService.findByUsername(username);

        AccountWrapper fromAccount = findAccount(user, fromAccountNumber);
        AccountWrapper toAccount = findAccount(user, toAccountNumber);

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds in account " + fromAccountNumber + 
                    ". Available balance: " + fromAccount.getBalance());
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        saveAccount(fromAccount);
        saveAccount(toAccount);

        Transaction transaction = recordTransaction(
                "TRANSFER", amount, fromAccountNumber, toAccountNumber, user);

        return TransactionResponse.fromEntity(transaction);
    }

    private AccountWrapper findAccount(User user, String accountNumber) {
        if (accountNumber.startsWith("CHK")) {
            CheckingAccount account = checkingAccountRepository
                    .findByUserAndAccountNumber(user, accountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Checking account not found: " + accountNumber));
            return new AccountWrapper(account);
        } else if (accountNumber.startsWith("SAV")) {
            SavingsAccount account = savingsAccountRepository
                    .findByUserAndAccountNumber(user, accountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Savings account not found: " + accountNumber));
            return new AccountWrapper(account);
        } else {
            CheckingAccount checkingAccount = checkingAccountRepository
                    .findByUserAndAccountNumber(user, accountNumber)
                    .orElse(null);
            if (checkingAccount != null) {
                return new AccountWrapper(checkingAccount);
            }
            
            SavingsAccount savingsAccount = savingsAccountRepository
                    .findByUserAndAccountNumber(user, accountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Account not found: " + accountNumber));
            return new AccountWrapper(savingsAccount);
        }
    }

    private void saveAccount(AccountWrapper wrapper) {
        if (wrapper.isCheckingAccount()) {
            checkingAccountRepository.save(wrapper.getCheckingAccount());
        } else {
            savingsAccountRepository.save(wrapper.getSavingsAccount());
        }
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

    private String generateTransactionNumber() {
        return "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private static class AccountWrapper {
        private CheckingAccount checkingAccount;
        private SavingsAccount savingsAccount;

        AccountWrapper(CheckingAccount account) {
            this.checkingAccount = account;
        }

        AccountWrapper(SavingsAccount account) {
            this.savingsAccount = account;
        }

        boolean isCheckingAccount() {
            return checkingAccount != null;
        }

        BigDecimal getBalance() {
            return isCheckingAccount() ? checkingAccount.getBalance() : savingsAccount.getBalance();
        }

        void setBalance(BigDecimal balance) {
            if (isCheckingAccount()) {
                checkingAccount.setBalance(balance);
            } else {
                savingsAccount.setBalance(balance);
            }
        }

        CheckingAccount getCheckingAccount() {
            return checkingAccount;
        }

        SavingsAccount getSavingsAccount() {
            return savingsAccount;
        }
    }
}
