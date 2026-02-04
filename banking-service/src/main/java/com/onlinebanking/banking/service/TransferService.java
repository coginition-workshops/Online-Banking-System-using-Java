package com.onlinebanking.banking.service;

import com.onlinebanking.banking.client.TransactionServiceClient;
import com.onlinebanking.banking.dto.TransferRequest;
import com.onlinebanking.banking.entity.CheckingAccount;
import com.onlinebanking.banking.entity.SavingsAccount;
import com.onlinebanking.banking.repository.CheckingAccountRepository;
import com.onlinebanking.banking.repository.SavingsAccountRepository;
import com.onlinebanking.common.dto.TransactionDto;
import com.onlinebanking.common.exception.AccountNotFoundException;
import com.onlinebanking.common.exception.BusinessException;
import com.onlinebanking.common.exception.InsufficientFundsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final CheckingAccountRepository checkingAccountRepository;
    private final SavingsAccountRepository savingsAccountRepository;
    private final TransactionServiceClient transactionServiceClient;

    public TransferService(CheckingAccountRepository checkingAccountRepository,
                           SavingsAccountRepository savingsAccountRepository,
                           TransactionServiceClient transactionServiceClient) {
        this.checkingAccountRepository = checkingAccountRepository;
        this.savingsAccountRepository = savingsAccountRepository;
        this.transactionServiceClient = transactionServiceClient;
    }

    @Transactional
    public TransactionDto transfer(TransferRequest request) {
        BigDecimal sourceBalance = getSourceBalance(request.fromAccountNumber(), request.fromAccountType());
        
        if (sourceBalance.compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(request.fromAccountNumber());
        }

        withdrawFromSource(request.fromAccountNumber(), request.fromAccountType(), request.amount(), request.userId());
        depositToDestination(request.toAccountNumber(), request.toAccountType(), request.amount(), request.userId());

        try {
            var response = transactionServiceClient.recordTransaction(
                new TransactionServiceClient.RecordTransactionRequest(
                    "TRANSFER",
                    request.amount(),
                    request.fromAccountNumber(),
                    request.toAccountNumber(),
                    request.userId()
                )
            );
            return response.data();
        } catch (Exception e) {
            return new TransactionDto(
                null,
                "TRANSFER-" + System.currentTimeMillis(),
                "TRANSFER",
                request.amount(),
                request.fromAccountNumber(),
                request.toAccountNumber(),
                request.userId(),
                java.time.LocalDateTime.now(),
                java.time.LocalDateTime.now()
            );
        }
    }

    private BigDecimal getSourceBalance(String accountNumber, String accountType) {
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
            return account.getBalance();
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
            return account.getBalance();
        } else {
            throw new BusinessException("INVALID_ACCOUNT_TYPE", "Invalid account type: " + accountType);
        }
    }

    private void withdrawFromSource(String accountNumber, String accountType, BigDecimal amount, Long userId) {
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
            
            if (!account.getUserId().equals(userId)) {
                throw new BusinessException("UNAUTHORIZED", "You are not authorized to access this account");
            }
            
            account.setBalance(account.getBalance().subtract(amount));
            checkingAccountRepository.save(account);
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
            
            if (!account.getUserId().equals(userId)) {
                throw new BusinessException("UNAUTHORIZED", "You are not authorized to access this account");
            }
            
            account.setBalance(account.getBalance().subtract(amount));
            savingsAccountRepository.save(account);
        }
    }

    private void depositToDestination(String accountNumber, String accountType, BigDecimal amount, Long userId) {
        if ("CHECKING".equalsIgnoreCase(accountType)) {
            CheckingAccount account = checkingAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
            account.setBalance(account.getBalance().add(amount));
            checkingAccountRepository.save(account);
        } else if ("SAVINGS".equalsIgnoreCase(accountType)) {
            SavingsAccount account = savingsAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
            account.setBalance(account.getBalance().add(amount));
            savingsAccountRepository.save(account);
        }
    }
}
