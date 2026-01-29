package com.onlinebanking.banking.service;

import com.onlinebanking.banking.client.TransactionServiceClient;
import com.onlinebanking.banking.dto.DepositRequest;
import com.onlinebanking.banking.dto.OpenAccountRequest;
import com.onlinebanking.banking.dto.WithdrawRequest;
import com.onlinebanking.banking.entity.SavingsAccount;
import com.onlinebanking.banking.repository.SavingsAccountRepository;
import com.onlinebanking.common.dto.AccountDto;
import com.onlinebanking.common.exception.AccountNotFoundException;
import com.onlinebanking.common.exception.BusinessException;
import com.onlinebanking.common.exception.DuplicateResourceException;
import com.onlinebanking.common.exception.InsufficientFundsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SavingsAccountService {

    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionServiceClient transactionServiceClient;

    public SavingsAccountService(SavingsAccountRepository savingsAccountRepository,
                                  TransactionServiceClient transactionServiceClient) {
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionServiceClient = transactionServiceClient;
    }

    @Transactional
    public AccountDto openAccount(OpenAccountRequest request) {
        if (savingsAccountRepository.existsByUserId(request.userId())) {
            throw new DuplicateResourceException("Savings Account", "User ID: " + request.userId());
        }

        String accountNumber = generateAccountNumber();
        
        SavingsAccount account = new SavingsAccount(
            accountNumber,
            request.customerName(),
            request.initialDeposit(),
            request.userId()
        );

        SavingsAccount savedAccount = savingsAccountRepository.save(account);

        if (request.initialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            try {
                transactionServiceClient.recordTransaction(
                    new TransactionServiceClient.RecordTransactionRequest(
                        "DEPOSIT",
                        request.initialDeposit(),
                        null,
                        accountNumber,
                        request.userId()
                    )
                );
            } catch (Exception e) {
                // Log but don't fail account creation
            }
        }

        return toAccountDto(savedAccount);
    }

    @Transactional
    public AccountDto deposit(DepositRequest request) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(request.accountNumber())
            .orElseThrow(() -> new AccountNotFoundException(request.accountNumber()));

        if (!account.getUserId().equals(request.userId())) {
            throw new BusinessException("UNAUTHORIZED", "You are not authorized to access this account");
        }

        BigDecimal newBalance = account.getBalance().add(request.amount());
        account.setBalance(newBalance);
        SavingsAccount updatedAccount = savingsAccountRepository.save(account);

        try {
            transactionServiceClient.recordTransaction(
                new TransactionServiceClient.RecordTransactionRequest(
                    "DEPOSIT",
                    request.amount(),
                    null,
                    request.accountNumber(),
                    request.userId()
                )
            );
        } catch (Exception e) {
            // Log but don't fail deposit
        }

        return toAccountDto(updatedAccount);
    }

    @Transactional
    public AccountDto withdraw(WithdrawRequest request) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(request.accountNumber())
            .orElseThrow(() -> new AccountNotFoundException(request.accountNumber()));

        if (!account.getUserId().equals(request.userId())) {
            throw new BusinessException("UNAUTHORIZED", "You are not authorized to access this account");
        }

        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(request.accountNumber());
        }

        BigDecimal newBalance = account.getBalance().subtract(request.amount());
        account.setBalance(newBalance);
        SavingsAccount updatedAccount = savingsAccountRepository.save(account);

        try {
            transactionServiceClient.recordTransaction(
                new TransactionServiceClient.RecordTransactionRequest(
                    "WITHDRAW",
                    request.amount(),
                    request.accountNumber(),
                    null,
                    request.userId()
                )
            );
        } catch (Exception e) {
            // Log but don't fail withdrawal
        }

        return toAccountDto(updatedAccount);
    }

    public AccountDto getBalance(String accountNumber) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return toAccountDto(account);
    }

    public AccountDto getAccountByUserId(Long userId) {
        SavingsAccount account = savingsAccountRepository.findByUserId(userId)
            .orElseThrow(() -> new AccountNotFoundException(userId));
        return toAccountDto(account);
    }

    public List<AccountDto> getAllAccountsByUserId(Long userId) {
        return savingsAccountRepository.findAllByUserId(userId)
            .stream()
            .map(this::toAccountDto)
            .collect(Collectors.toList());
    }

    public BigDecimal calculateInterest(String accountNumber) {
        SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        return account.calculateInterest();
    }

    private String generateAccountNumber() {
        return "SAV" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private AccountDto toAccountDto(SavingsAccount account) {
        return new AccountDto(
            account.getId(),
            account.getAccountNumber(),
            "SAVINGS",
            account.getCustomerName(),
            account.getBalance(),
            account.getInterestRate(),
            account.getUserId(),
            account.getCreatedAt()
        );
    }
}
