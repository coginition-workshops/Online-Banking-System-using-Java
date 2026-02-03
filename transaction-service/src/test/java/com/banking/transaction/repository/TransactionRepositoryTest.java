package com.banking.transaction.repository;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    private Transaction depositTransaction;
    private Transaction withdrawalTransaction;
    private Transaction transferTransaction;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();

        depositTransaction = new Transaction(
                "TXN-001",
                TransactionType.DEPOSIT,
                new BigDecimal("100.00"),
                null,
                "SAV-001",
                "CUST-12345",
                "Monthly deposit"
        );
        depositTransaction.setTransactionDate(LocalDate.of(2024, 1, 15));
        depositTransaction.setTransactionTime(LocalTime.of(10, 30, 0));

        withdrawalTransaction = new Transaction(
                "TXN-002",
                TransactionType.WITHDRAWAL,
                new BigDecimal("50.00"),
                "CHK-001",
                null,
                "CUST-12345",
                "ATM withdrawal"
        );
        withdrawalTransaction.setTransactionDate(LocalDate.of(2024, 1, 20));
        withdrawalTransaction.setTransactionTime(LocalTime.of(14, 0, 0));

        transferTransaction = new Transaction(
                "TXN-003",
                TransactionType.TRANSFER,
                new BigDecimal("200.00"),
                "CHK-001",
                "SAV-001",
                "CUST-67890",
                "Transfer to savings"
        );
        transferTransaction.setTransactionDate(LocalDate.of(2024, 1, 25));
        transferTransaction.setTransactionTime(LocalTime.of(16, 45, 0));

        transactionRepository.saveAll(List.of(depositTransaction, withdrawalTransaction, transferTransaction));
    }

    @Test
    @DisplayName("Should find transaction by transaction number")
    void shouldFindTransactionByTransactionNumber() {
        Optional<Transaction> found = transactionRepository.findByTransactionNumber("TXN-001");

        assertThat(found).isPresent();
        assertThat(found.get().getTransactionType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(found.get().getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Should return empty when transaction number not found")
    void shouldReturnEmptyWhenTransactionNumberNotFound() {
        Optional<Transaction> found = transactionRepository.findByTransactionNumber("TXN-NONEXISTENT");

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should find transactions by customer ID")
    void shouldFindTransactionsByCustomerId() {
        List<Transaction> transactions = transactionRepository.findByCustomerId("CUST-12345");

        assertThat(transactions).hasSize(2);
        assertThat(transactions).allMatch(t -> t.getCustomerId().equals("CUST-12345"));
    }

    @Test
    @DisplayName("Should find paginated transactions by customer ID")
    void shouldFindPaginatedTransactionsByCustomerId() {
        Page<Transaction> page = transactionRepository.findByCustomerId("CUST-12345", PageRequest.of(0, 1));

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should find transactions by customer ID and date range")
    void shouldFindTransactionsByCustomerIdAndDateRange() {
        List<Transaction> transactions = transactionRepository.findByCustomerIdAndDateRange(
                "CUST-12345",
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 18)
        );

        assertThat(transactions).hasSize(1);
        assertThat(transactions.get(0).getTransactionNumber()).isEqualTo("TXN-001");
    }

    @Test
    @DisplayName("Should find transactions by date range")
    void shouldFindTransactionsByDateRange() {
        List<Transaction> transactions = transactionRepository.findByDateRange(
                LocalDate.of(2024, 1, 15),
                LocalDate.of(2024, 1, 25)
        );

        assertThat(transactions).hasSize(3);
    }

    @Test
    @DisplayName("Should find paginated transactions by date range")
    void shouldFindPaginatedTransactionsByDateRange() {
        Page<Transaction> page = transactionRepository.findByDateRange(
                LocalDate.of(2024, 1, 15),
                LocalDate.of(2024, 1, 25),
                PageRequest.of(0, 2)
        );

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should find transactions by transaction type")
    void shouldFindTransactionsByTransactionType() {
        List<Transaction> deposits = transactionRepository.findByTransactionType(TransactionType.DEPOSIT);

        assertThat(deposits).hasSize(1);
        assertThat(deposits.get(0).getTransactionNumber()).isEqualTo("TXN-001");
    }

    @Test
    @DisplayName("Should find transactions by from or to account")
    void shouldFindTransactionsByFromOrToAccount() {
        List<Transaction> transactions = transactionRepository.findByFromAccountOrToAccount("CHK-001", "CHK-001");

        assertThat(transactions).hasSize(2);
    }

    @Test
    @DisplayName("Should check if transaction number exists")
    void shouldCheckIfTransactionNumberExists() {
        boolean exists = transactionRepository.existsByTransactionNumber("TXN-001");
        boolean notExists = transactionRepository.existsByTransactionNumber("TXN-NONEXISTENT");

        assertThat(exists).isTrue();
        assertThat(notExists).isFalse();
    }
}
