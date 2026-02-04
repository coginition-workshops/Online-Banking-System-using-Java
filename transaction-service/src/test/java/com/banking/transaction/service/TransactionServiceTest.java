package com.banking.transaction.service;

import com.banking.transaction.dto.CreateTransactionRequest;
import com.banking.transaction.dto.PagedResponse;
import com.banking.transaction.dto.TransactionResponse;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import com.banking.transaction.exception.InvalidTransactionException;
import com.banking.transaction.exception.TransactionNotFoundException;
import com.banking.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction sampleTransaction;
    private UUID transactionId;

    @BeforeEach
    void setUp() {
        transactionId = UUID.randomUUID();
        sampleTransaction = new Transaction();
        sampleTransaction.setId(transactionId);
        sampleTransaction.setTransactionNumber("TXN-20240115143000123-ABCD1234");
        sampleTransaction.setTransactionType(TransactionType.DEPOSIT);
        sampleTransaction.setAmount(new BigDecimal("100.00"));
        sampleTransaction.setTransactionTime(LocalTime.of(14, 30, 0));
        sampleTransaction.setTransactionDate(LocalDate.of(2024, 1, 15));
        sampleTransaction.setToAccount("SAV-001");
        sampleTransaction.setCustomerId("CUST-12345");
        sampleTransaction.setDescription("Monthly deposit");
        sampleTransaction.setCreatedAt(LocalDateTime.now());
        sampleTransaction.setUpdatedAt(LocalDateTime.now());
    }

    @Nested
    @DisplayName("createTransaction")
    class CreateTransactionTests {

        @Test
        @DisplayName("Should create deposit transaction successfully")
        void shouldCreateDepositTransaction() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.DEPOSIT,
                    new BigDecimal("100.00"),
                    null,
                    "SAV-001",
                    "CUST-12345",
                    "Monthly deposit"
            );

            when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
            when(transactionRepository.save(any(Transaction.class))).thenReturn(sampleTransaction);

            TransactionResponse response = transactionService.createTransaction(request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo(TransactionType.DEPOSIT);
            assertThat(response.amount()).isEqualByComparingTo(new BigDecimal("100.00"));
            assertThat(response.customerId()).isEqualTo("CUST-12345");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository).save(transactionCaptor.capture());
            Transaction savedTransaction = transactionCaptor.getValue();
            assertThat(savedTransaction.getTransactionNumber()).startsWith("TXN-");
        }

        @Test
        @DisplayName("Should create withdrawal transaction successfully")
        void shouldCreateWithdrawalTransaction() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.WITHDRAWAL,
                    new BigDecimal("50.00"),
                    "CHK-001",
                    null,
                    "CUST-12345",
                    "ATM withdrawal"
            );

            Transaction withdrawalTransaction = new Transaction();
            withdrawalTransaction.setId(UUID.randomUUID());
            withdrawalTransaction.setTransactionNumber("TXN-20240115143000124-EFGH5678");
            withdrawalTransaction.setTransactionType(TransactionType.WITHDRAWAL);
            withdrawalTransaction.setAmount(new BigDecimal("50.00"));
            withdrawalTransaction.setFromAccount("CHK-001");
            withdrawalTransaction.setCustomerId("CUST-12345");
            withdrawalTransaction.setTransactionTime(LocalTime.now());
            withdrawalTransaction.setTransactionDate(LocalDate.now());
            withdrawalTransaction.setCreatedAt(LocalDateTime.now());
            withdrawalTransaction.setUpdatedAt(LocalDateTime.now());

            when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
            when(transactionRepository.save(any(Transaction.class))).thenReturn(withdrawalTransaction);

            TransactionResponse response = transactionService.createTransaction(request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo(TransactionType.WITHDRAWAL);
            assertThat(response.fromAccount()).isEqualTo("CHK-001");
        }

        @Test
        @DisplayName("Should create transfer transaction successfully")
        void shouldCreateTransferTransaction() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.TRANSFER,
                    new BigDecimal("200.00"),
                    "CHK-001",
                    "SAV-001",
                    "CUST-12345",
                    "Transfer to savings"
            );

            Transaction transferTransaction = new Transaction();
            transferTransaction.setId(UUID.randomUUID());
            transferTransaction.setTransactionNumber("TXN-20240115143000125-IJKL9012");
            transferTransaction.setTransactionType(TransactionType.TRANSFER);
            transferTransaction.setAmount(new BigDecimal("200.00"));
            transferTransaction.setFromAccount("CHK-001");
            transferTransaction.setToAccount("SAV-001");
            transferTransaction.setCustomerId("CUST-12345");
            transferTransaction.setTransactionTime(LocalTime.now());
            transferTransaction.setTransactionDate(LocalDate.now());
            transferTransaction.setCreatedAt(LocalDateTime.now());
            transferTransaction.setUpdatedAt(LocalDateTime.now());

            when(transactionRepository.existsByTransactionNumber(anyString())).thenReturn(false);
            when(transactionRepository.save(any(Transaction.class))).thenReturn(transferTransaction);

            TransactionResponse response = transactionService.createTransaction(request);

            assertThat(response).isNotNull();
            assertThat(response.transactionType()).isEqualTo(TransactionType.TRANSFER);
            assertThat(response.fromAccount()).isEqualTo("CHK-001");
            assertThat(response.toAccount()).isEqualTo("SAV-001");
        }

        @Test
        @DisplayName("Should throw exception when deposit has no destination account")
        void shouldThrowExceptionWhenDepositHasNoDestinationAccount() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.DEPOSIT,
                    new BigDecimal("100.00"),
                    null,
                    null,
                    "CUST-12345",
                    "Invalid deposit"
            );

            assertThatThrownBy(() -> transactionService.createTransaction(request))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("Deposit requires a destination account");

            verify(transactionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when withdrawal has no source account")
        void shouldThrowExceptionWhenWithdrawalHasNoSourceAccount() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.WITHDRAWAL,
                    new BigDecimal("50.00"),
                    null,
                    null,
                    "CUST-12345",
                    "Invalid withdrawal"
            );

            assertThatThrownBy(() -> transactionService.createTransaction(request))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("Withdrawal requires a source account");

            verify(transactionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when transfer has no source account")
        void shouldThrowExceptionWhenTransferHasNoSourceAccount() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.TRANSFER,
                    new BigDecimal("200.00"),
                    null,
                    "SAV-001",
                    "CUST-12345",
                    "Invalid transfer"
            );

            assertThatThrownBy(() -> transactionService.createTransaction(request))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("Transfer requires a source account");

            verify(transactionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when transfer has no destination account")
        void shouldThrowExceptionWhenTransferHasNoDestinationAccount() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.TRANSFER,
                    new BigDecimal("200.00"),
                    "CHK-001",
                    null,
                    "CUST-12345",
                    "Invalid transfer"
            );

            assertThatThrownBy(() -> transactionService.createTransaction(request))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("Transfer requires a destination account");

            verify(transactionRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw exception when transfer source and destination are same")
        void shouldThrowExceptionWhenTransferSourceAndDestinationAreSame() {
            CreateTransactionRequest request = new CreateTransactionRequest(
                    TransactionType.TRANSFER,
                    new BigDecimal("200.00"),
                    "CHK-001",
                    "CHK-001",
                    "CUST-12345",
                    "Invalid transfer"
            );

            assertThatThrownBy(() -> transactionService.createTransaction(request))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("source and destination accounts must be different");

            verify(transactionRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("getTransactionByNumber")
    class GetTransactionByNumberTests {

        @Test
        @DisplayName("Should return transaction when found")
        void shouldReturnTransactionWhenFound() {
            when(transactionRepository.findByTransactionNumber("TXN-20240115143000123-ABCD1234"))
                    .thenReturn(Optional.of(sampleTransaction));

            TransactionResponse response = transactionService.getTransactionByNumber("TXN-20240115143000123-ABCD1234");

            assertThat(response).isNotNull();
            assertThat(response.transactionNumber()).isEqualTo("TXN-20240115143000123-ABCD1234");
        }

        @Test
        @DisplayName("Should throw exception when transaction not found")
        void shouldThrowExceptionWhenTransactionNotFound() {
            when(transactionRepository.findByTransactionNumber("TXN-NONEXISTENT"))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> transactionService.getTransactionByNumber("TXN-NONEXISTENT"))
                    .isInstanceOf(TransactionNotFoundException.class)
                    .hasMessageContaining("TXN-NONEXISTENT");
        }
    }

    @Nested
    @DisplayName("getTransactionById")
    class GetTransactionByIdTests {

        @Test
        @DisplayName("Should return transaction when found")
        void shouldReturnTransactionWhenFound() {
            when(transactionRepository.findById(transactionId))
                    .thenReturn(Optional.of(sampleTransaction));

            TransactionResponse response = transactionService.getTransactionById(transactionId);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(transactionId);
        }

        @Test
        @DisplayName("Should throw exception when transaction not found")
        void shouldThrowExceptionWhenTransactionNotFound() {
            UUID nonExistentId = UUID.randomUUID();
            when(transactionRepository.findById(nonExistentId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> transactionService.getTransactionById(nonExistentId))
                    .isInstanceOf(TransactionNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getTransactionsByCustomerId")
    class GetTransactionsByCustomerIdTests {

        @Test
        @DisplayName("Should return transactions for customer")
        void shouldReturnTransactionsForCustomer() {
            when(transactionRepository.findByCustomerId("CUST-12345"))
                    .thenReturn(List.of(sampleTransaction));

            List<TransactionResponse> responses = transactionService.getTransactionsByCustomerId("CUST-12345");

            assertThat(responses).hasSize(1);
            assertThat(responses.get(0).customerId()).isEqualTo("CUST-12345");
        }

        @Test
        @DisplayName("Should return empty list when no transactions found")
        void shouldReturnEmptyListWhenNoTransactionsFound() {
            when(transactionRepository.findByCustomerId("CUST-99999"))
                    .thenReturn(Collections.emptyList());

            List<TransactionResponse> responses = transactionService.getTransactionsByCustomerId("CUST-99999");

            assertThat(responses).isEmpty();
        }

        @Test
        @DisplayName("Should return paginated transactions for customer")
        void shouldReturnPaginatedTransactionsForCustomer() {
            Pageable pageable = PageRequest.of(0, 20);
            Page<Transaction> page = new PageImpl<>(List.of(sampleTransaction), pageable, 1);

            when(transactionRepository.findByCustomerId("CUST-12345", pageable))
                    .thenReturn(page);

            PagedResponse<TransactionResponse> response = transactionService.getTransactionsByCustomerId("CUST-12345", pageable);

            assertThat(response.content()).hasSize(1);
            assertThat(response.totalElements()).isEqualTo(1);
            assertThat(response.pageNumber()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("searchTransactions")
    class SearchTransactionsTests {

        @Test
        @DisplayName("Should search transactions by date range")
        void shouldSearchTransactionsByDateRange() {
            LocalDate startDate = LocalDate.of(2024, 1, 1);
            LocalDate endDate = LocalDate.of(2024, 1, 31);

            when(transactionRepository.findByDateRange(startDate, endDate))
                    .thenReturn(List.of(sampleTransaction));

            List<TransactionResponse> responses = transactionService.searchTransactions(startDate, endDate, null);

            assertThat(responses).hasSize(1);
            verify(transactionRepository).findByDateRange(startDate, endDate);
        }

        @Test
        @DisplayName("Should search transactions by date range and customer ID")
        void shouldSearchTransactionsByDateRangeAndCustomerId() {
            LocalDate startDate = LocalDate.of(2024, 1, 1);
            LocalDate endDate = LocalDate.of(2024, 1, 31);

            when(transactionRepository.findByCustomerIdAndDateRange("CUST-12345", startDate, endDate))
                    .thenReturn(List.of(sampleTransaction));

            List<TransactionResponse> responses = transactionService.searchTransactions(startDate, endDate, "CUST-12345");

            assertThat(responses).hasSize(1);
            verify(transactionRepository).findByCustomerIdAndDateRange("CUST-12345", startDate, endDate);
        }

        @Test
        @DisplayName("Should throw exception when start date is after end date")
        void shouldThrowExceptionWhenStartDateIsAfterEndDate() {
            LocalDate startDate = LocalDate.of(2024, 1, 31);
            LocalDate endDate = LocalDate.of(2024, 1, 1);

            assertThatThrownBy(() -> transactionService.searchTransactions(startDate, endDate, null))
                    .isInstanceOf(InvalidTransactionException.class)
                    .hasMessageContaining("Start date must be before or equal to end date");

            verify(transactionRepository, never()).findByDateRange(any(), any());
        }

        @Test
        @DisplayName("Should search paginated transactions by date range")
        void shouldSearchPaginatedTransactionsByDateRange() {
            LocalDate startDate = LocalDate.of(2024, 1, 1);
            LocalDate endDate = LocalDate.of(2024, 1, 31);
            Pageable pageable = PageRequest.of(0, 20);
            Page<Transaction> page = new PageImpl<>(List.of(sampleTransaction), pageable, 1);

            when(transactionRepository.findByDateRange(startDate, endDate, pageable))
                    .thenReturn(page);

            PagedResponse<TransactionResponse> response = transactionService.searchTransactions(startDate, endDate, null, pageable);

            assertThat(response.content()).hasSize(1);
            assertThat(response.totalElements()).isEqualTo(1);
        }
    }
}
