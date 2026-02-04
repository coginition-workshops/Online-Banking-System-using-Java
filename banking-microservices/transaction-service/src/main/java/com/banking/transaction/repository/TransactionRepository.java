package com.banking.transaction.repository;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Optional<Transaction> findByTransactionNumber(String transactionNumber);

    List<Transaction> findByCustomerId(UUID customerId);

    Page<Transaction> findByCustomerId(UUID customerId, Pageable pageable);

    List<Transaction> findByTransactionType(TransactionType transactionType);

    @Query("SELECT t FROM Transaction t WHERE t.customerId = :customerId " +
           "AND t.transactionTime BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionTime DESC")
    List<Transaction> findByCustomerIdAndDateRange(
            @Param("customerId") UUID customerId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate);

    @Query("SELECT t FROM Transaction t WHERE t.transactionTime BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionTime DESC")
    Page<Transaction> findByDateRange(
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate,
            Pageable pageable);

    List<Transaction> findByFromAccountOrToAccount(String fromAccount, String toAccount);

    @Query("SELECT t FROM Transaction t WHERE t.fromAccount = :accountNumber OR t.toAccount = :accountNumber " +
           "ORDER BY t.transactionTime DESC")
    Page<Transaction> findByAccountNumber(@Param("accountNumber") String accountNumber, Pageable pageable);
}
