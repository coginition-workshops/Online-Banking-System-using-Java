package com.onlinebanking.transaction.service;

import com.onlinebanking.common.dto.TransactionDto;
import com.onlinebanking.common.exception.BusinessException;
import com.onlinebanking.transaction.dto.RecordTransactionRequest;
import com.onlinebanking.transaction.dto.TransactionSearchRequest;
import com.onlinebanking.transaction.entity.Transaction;
import com.onlinebanking.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        testTransaction = new Transaction();
        testTransaction.setId(1L);
        testTransaction.setTransactionNumber("TXN123456789");
        testTransaction.setTransactionType("DEPOSIT");
        testTransaction.setAmount(new BigDecimal("500.00"));
        testTransaction.setFromAccount(null);
        testTransaction.setToAccount("CHK12345678");
        testTransaction.setUserId(1L);
        testTransaction.setTransactionTime(LocalDateTime.now());
        testTransaction.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void recordTransaction_Success() {
        RecordTransactionRequest request = new RecordTransactionRequest(
            "DEPOSIT", new BigDecimal("500.00"), null, "CHK12345678", 1L
        );

        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(1L);
            transaction.setCreatedAt(LocalDateTime.now());
            return transaction;
        });

        TransactionDto result = transactionService.recordTransaction(request);

        assertNotNull(result);
        assertEquals("DEPOSIT", result.transactionType());
        assertEquals(new BigDecimal("500.00"), result.amount());
        assertEquals("CHK12345678", result.toAccount());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void getTransactionByNumber_Success() {
        when(transactionRepository.findByTransactionNumber("TXN123456789"))
            .thenReturn(Optional.of(testTransaction));

        TransactionDto result = transactionService.getTransactionByNumber("TXN123456789");

        assertNotNull(result);
        assertEquals("TXN123456789", result.transactionNumber());
        assertEquals("DEPOSIT", result.transactionType());
    }

    @Test
    void getTransactionByNumber_NotFound_ThrowsException() {
        when(transactionRepository.findByTransactionNumber("NONEXISTENT"))
            .thenReturn(Optional.empty());

        assertThrows(BusinessException.class, 
            () -> transactionService.getTransactionByNumber("NONEXISTENT"));
    }

    @Test
    void searchTransactions_Success() {
        Transaction transaction1 = new Transaction();
        transaction1.setId(1L);
        transaction1.setTransactionNumber("TXN1");
        transaction1.setTransactionType("DEPOSIT");
        transaction1.setAmount(new BigDecimal("100.00"));
        transaction1.setUserId(1L);
        transaction1.setTransactionTime(LocalDateTime.now());
        transaction1.setCreatedAt(LocalDateTime.now());

        Transaction transaction2 = new Transaction();
        transaction2.setId(2L);
        transaction2.setTransactionNumber("TXN2");
        transaction2.setTransactionType("WITHDRAW");
        transaction2.setAmount(new BigDecimal("50.00"));
        transaction2.setUserId(1L);
        transaction2.setTransactionTime(LocalDateTime.now());
        transaction2.setCreatedAt(LocalDateTime.now());

        when(transactionRepository.findByUserIdAndDateRange(any(), any(), any()))
            .thenReturn(Arrays.asList(transaction1, transaction2));

        TransactionSearchRequest request = new TransactionSearchRequest(
            LocalDate.now().minusDays(7), LocalDate.now(), 1L, null, null
        );

        List<TransactionDto> results = transactionService.searchTransactions(request);

        assertNotNull(results);
        assertEquals(2, results.size());
    }

    @Test
    void getTransactionsByUserId_Success() {
        when(transactionRepository.findByUserId(1L))
            .thenReturn(Arrays.asList(testTransaction));

        List<TransactionDto> results = transactionService.getTransactionsByUserId(1L);

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("TXN123456789", results.get(0).transactionNumber());
    }

    @Test
    void getTransactionById_Success() {
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(testTransaction));

        TransactionDto result = transactionService.getTransactionById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("TXN123456789", result.transactionNumber());
    }

    @Test
    void getTransactionById_NotFound_ThrowsException() {
        when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> transactionService.getTransactionById(999L));
    }
}
