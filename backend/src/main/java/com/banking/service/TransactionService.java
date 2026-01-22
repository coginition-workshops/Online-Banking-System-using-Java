package com.banking.service;

import com.banking.dto.TransactionResponse;
import com.banking.entity.Transaction;
import com.banking.entity.User;
import com.banking.repository.TransactionRepository;
import com.banking.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    public String recordTransaction(User user, String transactionType, BigDecimal amount,
                                    String fromAccount, String toAccount) {
        String transactionNumber = generateTransactionNumber();

        Transaction transaction = Transaction.builder()
                .transactionNumber(transactionNumber)
                .transactionType(transactionType)
                .transactionAmount(amount)
                .transactionDate(LocalDate.now())
                .transactionTime(LocalTime.now())
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .user(user)
                .build();

        transactionRepository.save(transaction);
        return transactionNumber;
    }

    public List<TransactionResponse> getTransactions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByUserOrderByTransactionDateDescTransactionTimeDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TransactionResponse> searchTransactions(String username, LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return transactionRepository.findByUserAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
                        user, startDate, endDate)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .transactionNumber(transaction.getTransactionNumber())
                .transactionType(transaction.getTransactionType())
                .transactionAmount(transaction.getTransactionAmount())
                .transactionTime(transaction.getTransactionTime())
                .transactionDate(transaction.getTransactionDate())
                .fromAccount(transaction.getFromAccount())
                .toAccount(transaction.getToAccount())
                .build();
    }

    private String generateTransactionNumber() {
        Random rand = new Random();
        String transactionNumber;
        do {
            int n = rand.nextInt(9000) + 1000;
            transactionNumber = "TXN" + n;
        } while (transactionRepository.existsByTransactionNumber(transactionNumber));
        return transactionNumber;
    }
}
