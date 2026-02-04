package com.onlinebanking.transaction.service;

import com.onlinebanking.common.dto.TransactionDto;
import com.onlinebanking.common.exception.BusinessException;
import com.onlinebanking.transaction.dto.RecordTransactionRequest;
import com.onlinebanking.transaction.dto.TransactionPageResponse;
import com.onlinebanking.transaction.dto.TransactionSearchRequest;
import com.onlinebanking.transaction.entity.Transaction;
import com.onlinebanking.transaction.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionDto recordTransaction(RecordTransactionRequest request) {
        String transactionNumber = generateTransactionNumber();

        Transaction transaction = new Transaction(
            transactionNumber,
            request.transactionType(),
            request.amount(),
            request.fromAccount(),
            request.toAccount(),
            request.userId()
        );

        Transaction savedTransaction = transactionRepository.save(transaction);
        return toTransactionDto(savedTransaction);
    }

    public List<TransactionDto> searchTransactions(TransactionSearchRequest request) {
        LocalDateTime startDateTime = request.startDate().atStartOfDay();
        LocalDateTime endDateTime = request.endDate().atTime(LocalTime.MAX);

        List<Transaction> transactions;
        if (request.userId() != null) {
            transactions = transactionRepository.findByUserIdAndDateRange(
                request.userId(), startDateTime, endDateTime
            );
        } else {
            transactions = transactionRepository.findByDateRange(startDateTime, endDateTime);
        }

        return transactions.stream()
            .map(this::toTransactionDto)
            .collect(Collectors.toList());
    }

    public TransactionPageResponse searchTransactionsPaginated(TransactionSearchRequest request) {
        LocalDateTime startDateTime = request.startDate().atStartOfDay();
        LocalDateTime endDateTime = request.endDate().atTime(LocalTime.MAX);

        Pageable pageable = PageRequest.of(
            request.page(),
            request.size(),
            Sort.by(Sort.Direction.DESC, "transactionTime")
        );

        Page<Transaction> transactionPage;
        if (request.userId() != null) {
            transactionPage = transactionRepository.findByUserIdAndDateRange(
                request.userId(), startDateTime, endDateTime, pageable
            );
        } else {
            throw new BusinessException("USER_REQUIRED", "User ID is required for paginated search");
        }

        List<TransactionDto> transactions = transactionPage.getContent().stream()
            .map(this::toTransactionDto)
            .collect(Collectors.toList());

        return new TransactionPageResponse(
            transactions,
            transactionPage.getNumber(),
            transactionPage.getTotalPages(),
            transactionPage.getTotalElements(),
            transactionPage.getSize()
        );
    }

    public TransactionDto getTransactionByNumber(String transactionNumber) {
        Transaction transaction = transactionRepository.findByTransactionNumber(transactionNumber)
            .orElseThrow(() -> new BusinessException("TRANSACTION_NOT_FOUND", 
                "Transaction not found: " + transactionNumber));
        return toTransactionDto(transaction);
    }

    public TransactionDto getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new BusinessException("TRANSACTION_NOT_FOUND", 
                "Transaction not found with ID: " + id));
        return toTransactionDto(transaction);
    }

    public List<TransactionDto> getTransactionsByUserId(Long userId) {
        return transactionRepository.findByUserId(userId).stream()
            .map(this::toTransactionDto)
            .collect(Collectors.toList());
    }

    public TransactionPageResponse getTransactionsByUserIdPaginated(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "transactionTime"));
        Page<Transaction> transactionPage = transactionRepository.findByUserId(userId, pageable);

        List<TransactionDto> transactions = transactionPage.getContent().stream()
            .map(this::toTransactionDto)
            .collect(Collectors.toList());

        return new TransactionPageResponse(
            transactions,
            transactionPage.getNumber(),
            transactionPage.getTotalPages(),
            transactionPage.getTotalElements(),
            transactionPage.getSize()
        );
    }

    private String generateTransactionNumber() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private TransactionDto toTransactionDto(Transaction transaction) {
        return new TransactionDto(
            transaction.getId(),
            transaction.getTransactionNumber(),
            transaction.getTransactionType(),
            transaction.getAmount(),
            transaction.getFromAccount(),
            transaction.getToAccount(),
            transaction.getUserId(),
            transaction.getTransactionTime(),
            transaction.getCreatedAt()
        );
    }
}
