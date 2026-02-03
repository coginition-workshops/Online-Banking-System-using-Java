package com.banking.repository;

import com.banking.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTransactionNumber(String transactionNumber);
    boolean existsByTransactionNumber(String transactionNumber);
    
    @Query("SELECT t FROM Transaction t WHERE t.customer.id = :customerId AND t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC, t.transactionTime DESC")
    List<Transaction> findByCustomerIdAndDateRange(
        @Param("customerId") Long customerId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    Page<Transaction> findByCustomerIdOrderByTransactionDateDescTransactionTimeDesc(Long customerId, Pageable pageable);
}
