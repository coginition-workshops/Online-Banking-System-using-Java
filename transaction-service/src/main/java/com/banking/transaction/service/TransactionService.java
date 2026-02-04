package com.banking.transaction.service;

import com.banking.transaction.dto.CreateTransactionRequest;
import com.banking.transaction.dto.PagedResponse;
import com.banking.transaction.dto.TransactionResponse;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.exception.InvalidTransactionException;
import com.banking.transaction.exception.TransactionNotFoundException;
import com.banking.transaction.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        log.debug("Creating transaction for customer: {}", request.customerId());

        validateTransactionRequest(request);

        String transactionNumber = generateTransactionNumber();

        Transaction transaction = new Transaction(
                transactionNumber,
                request.transactionType(),
                request.amount(),
                request.fromAccount(),
                request.toAccount(),
                request.customerId(),
                request.description()
        );

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created successfully with number: {}", transactionNumber);

        return TransactionResponse.fromEntity(savedTransaction);
    }

    public TransactionResponse getTransactionByNumber(String transactionNumber) {
        log.debug("Fetching transaction by number: {}", transactionNumber);

        Transaction transaction = transactionRepository.findByTransactionNumber(transactionNumber)
                .orElseThrow(() -> new TransactionNotFoundException("transactionNumber", transactionNumber));

        return TransactionResponse.fromEntity(transaction);
    }

    public TransactionResponse getTransactionById(UUID id) {
        log.debug("Fetching transaction by ID: {}", id);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("id", id.toString()));

        return TransactionResponse.fromEntity(transaction);
    }

    public List<TransactionResponse> getTransactionsByCustomerId(String customerId) {
        log.debug("Fetching transactions for customer: {}", customerId);

        List<Transaction> transactions = transactionRepository.findByCustomerId(customerId);

        return transactions.stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    public PagedResponse<TransactionResponse> getTransactionsByCustomerId(String customerId, Pageable pageable) {
        log.debug("Fetching paginated transactions for customer: {}", customerId);

        Page<Transaction> transactionPage = transactionRepository.findByCustomerId(customerId, pageable);

        return PagedResponse.fromPage(transactionPage, TransactionResponse::fromEntity);
    }

    public List<TransactionResponse> searchTransactions(LocalDate startDate, LocalDate endDate, String customerId) {
        log.debug("Searching transactions from {} to {} for customer: {}", startDate, endDate, customerId);

        validateDateRange(startDate, endDate);

        List<Transaction> transactions;
        if (customerId != null && !customerId.isBlank()) {
            transactions = transactionRepository.findByCustomerIdAndDateRange(customerId, startDate, endDate);
        } else {
            transactions = transactionRepository.findByDateRange(startDate, endDate);
        }

        return transactions.stream()
                .map(TransactionResponse::fromEntity)
                .toList();
    }

    public PagedResponse<TransactionResponse> searchTransactions(LocalDate startDate, LocalDate endDate,
                                                                  String customerId, Pageable pageable) {
        log.debug("Searching paginated transactions from {} to {} for customer: {}", startDate, endDate, customerId);

        validateDateRange(startDate, endDate);

        Page<Transaction> transactionPage;
        if (customerId != null && !customerId.isBlank()) {
            transactionPage = transactionRepository.findByCustomerIdAndDateRange(customerId, startDate, endDate, pageable);
        } else {
            transactionPage = transactionRepository.findByDateRange(startDate, endDate, pageable);
        }

        return PagedResponse.fromPage(transactionPage, TransactionResponse::fromEntity);
    }

    private void validateTransactionRequest(CreateTransactionRequest request) {
        TransactionType type = request.transactionType();

        switch (type) {
            case DEPOSIT -> {
                if (request.toAccount() == null || request.toAccount().isBlank()) {
                    throw new InvalidTransactionException("Deposit requires a destination account (toAccount)");
                }
            }
            case WITHDRAWAL -> {
                if (request.fromAccount() == null || request.fromAccount().isBlank()) {
                    throw new InvalidTransactionException("Withdrawal requires a source account (fromAccount)");
                }
            }
            case TRANSFER -> {
                if (request.fromAccount() == null || request.fromAccount().isBlank()) {
                    throw new InvalidTransactionException("Transfer requires a source account (fromAccount)");
                }
                if (request.toAccount() == null || request.toAccount().isBlank()) {
                    throw new InvalidTransactionException("Transfer requires a destination account (toAccount)");
                }
                if (request.fromAccount().equals(request.toAccount())) {
                    throw new InvalidTransactionException("Transfer source and destination accounts must be different");
                }
            }
            default -> {
            }
        }
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new InvalidTransactionException("Start date must be before or equal to end date");
        }
    }

    private String generateTransactionNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String uniquePart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String transactionNumber = "TXN-" + timestamp + "-" + uniquePart;

        int attempts = 0;
        while (transactionRepository.existsByTransactionNumber(transactionNumber) && attempts < 10) {
            uniquePart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            transactionNumber = "TXN-" + timestamp + "-" + uniquePart;
            attempts++;
        }

        if (attempts >= 10) {
            throw new InvalidTransactionException("Failed to generate unique transaction number");
        }

        return transactionNumber;
    }
}
