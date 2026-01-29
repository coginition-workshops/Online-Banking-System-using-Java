package com.onlinebanking.service;

import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.entity.Transaction;
import com.onlinebanking.entity.User;
import com.onlinebanking.exception.ResourceNotFoundException;
import com.onlinebanking.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;

    public TransactionService(TransactionRepository transactionRepository, UserService userService) {
        this.transactionRepository = transactionRepository;
        this.userService = userService;
    }

    public List<TransactionResponse> getTransactions(String username) {
        User user = userService.findByUsername(username);

        return transactionRepository.findByUser(user).stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    public List<TransactionResponse> searchTransactions(String username, LocalDate startDate, LocalDate endDate) {
        User user = userService.findByUsername(username);

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);

        return transactionRepository.findByUserAndCreatedAtBetween(user, startDateTime, endDateTime).stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    public TransactionResponse getTransaction(String username, String transactionNumber) {
        User user = userService.findByUsername(username);

        Transaction transaction = transactionRepository.findByTransactionNumber(transactionNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction not found: " + transactionNumber));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Transaction not found: " + transactionNumber);
        }

        return TransactionResponse.fromEntity(transaction);
    }
}
