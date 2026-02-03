package com.banking.service;

import com.banking.model.*;
import com.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse openAccount(OpenAccountRequest request) {
        Optional<Account> existingAccount = accountRepository.findByCustomerIdAndType(
                request.getCustomerId(), request.getAccountType());
        
        if (existingAccount.isPresent()) {
            return AccountResponse.failure("Customer already has a " + request.getAccountType() + " account");
        }

        String accountNumber = generateAccountNumber();
        Account account = new Account(
                accountNumber,
                request.getCustomerName(),
                request.getCustomerId(),
                request.getInitialDeposit(),
                request.getAccountType()
        );

        accountRepository.save(account);
        return AccountResponse.success(account, "Account opened successfully");
    }

    public AccountOverview getAccountOverview(String customerId) {
        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        if (accounts.isEmpty()) {
            return new AccountOverview(customerId, "", List.of());
        }
        String customerName = accounts.get(0).getCustomerName();
        return new AccountOverview(customerId, customerName, accounts);
    }

    public AccountResponse getBalance(String accountNumber) {
        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber);
        if (accountOpt.isEmpty()) {
            return AccountResponse.failure("Account not found");
        }
        return AccountResponse.success(accountOpt.get());
    }

    public AccountResponse getBalanceByCustomerAndType(String customerId, Account.AccountType accountType) {
        Optional<Account> accountOpt = accountRepository.findByCustomerIdAndType(customerId, accountType);
        if (accountOpt.isEmpty()) {
            return AccountResponse.failure("Account not found");
        }
        return AccountResponse.success(accountOpt.get());
    }

    public AccountResponse deposit(String accountNumber, double amount) {
        if (amount <= 0) {
            return AccountResponse.failure("Deposit amount must be positive");
        }

        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber);
        if (accountOpt.isEmpty()) {
            return AccountResponse.failure("Account not found");
        }

        Account account = accountOpt.get();
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);

        return AccountResponse.success(account, "Deposit successful");
    }

    public AccountResponse withdraw(String accountNumber, double amount) {
        if (amount <= 0) {
            return AccountResponse.failure("Withdrawal amount must be positive");
        }

        Optional<Account> accountOpt = accountRepository.findByAccountNumber(accountNumber);
        if (accountOpt.isEmpty()) {
            return AccountResponse.failure("Account not found");
        }

        Account account = accountOpt.get();
        if (account.getBalance() < amount) {
            return AccountResponse.failure("Insufficient funds");
        }

        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);

        return AccountResponse.success(account, "Withdrawal successful");
    }

    public AccountResponse transfer(String fromAccountNumber, String toAccountNumber, double amount) {
        if (amount <= 0) {
            return AccountResponse.failure("Transfer amount must be positive");
        }

        Optional<Account> fromAccountOpt = accountRepository.findByAccountNumber(fromAccountNumber);
        Optional<Account> toAccountOpt = accountRepository.findByAccountNumber(toAccountNumber);

        if (fromAccountOpt.isEmpty()) {
            return AccountResponse.failure("Source account not found");
        }
        if (toAccountOpt.isEmpty()) {
            return AccountResponse.failure("Destination account not found");
        }

        Account fromAccount = fromAccountOpt.get();
        Account toAccount = toAccountOpt.get();

        if (fromAccount.getBalance() < amount) {
            return AccountResponse.failure("Insufficient funds");
        }

        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        return AccountResponse.success(fromAccount, "Transfer successful");
    }

    private String generateAccountNumber() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
