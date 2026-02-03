package com.banking.service;

import com.banking.model.*;
import com.banking.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final Random random = new Random();

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public TransactionResponse recordTransaction(TransactionRequest request) {
        String transactionNumber = generateTransactionNumber();
        
        LocalTime nowTime = LocalTime.now();
        LocalDate nowDate = LocalDate.now();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        Transaction transaction = new Transaction(
                transactionNumber,
                request.getTransactionType(),
                request.getAmount(),
                nowTime.format(timeFormatter),
                nowDate.format(dateFormatter),
                request.getFromAccount(),
                request.getToAccount(),
                request.getCustomerId()
        );

        transactionRepository.save(transaction);
        return TransactionResponse.success(transaction, "Transaction recorded successfully");
    }

    public List<Transaction> searchTransactions(String customerId, String startDate, String endDate) {
        return transactionRepository.findByCustomerIdAndDateRange(customerId, startDate, endDate);
    }

    public List<Transaction> getTransactionsByCustomer(String customerId) {
        return transactionRepository.findByCustomerId(customerId);
    }

    public TransactionResponse getTransaction(String transactionNumber) {
        return transactionRepository.findByTransactionNumber(transactionNumber)
                .map(TransactionResponse::success)
                .orElse(TransactionResponse.failure("Transaction not found"));
    }

    private String generateTransactionNumber() {
        String transactionNumber;
        do {
            int n = random.nextInt(9000) + 1000;
            transactionNumber = String.valueOf(n);
        } while (transactionRepository.existsByTransactionNumber(transactionNumber));
        return transactionNumber;
    }
}
