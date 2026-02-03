package com.onlinebanking.transaction.repository;

import com.onlinebanking.transaction.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByTransactionNumber(String transactionNumber);
    
    List<Transaction> findByUserId(Long userId);
    
    Page<Transaction> findByUserId(Long userId, Pageable pageable);
    
    @Query("SELECT t FROM Transaction t WHERE t.userId = :userId AND t.transactionTime BETWEEN :startDate AND :endDate ORDER BY t.transactionTime DESC")
    List<Transaction> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.transactionTime BETWEEN :startDate AND :endDate ORDER BY t.transactionTime DESC")
    List<Transaction> findByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.userId = :userId AND t.transactionTime BETWEEN :startDate AND :endDate ORDER BY t.transactionTime DESC")
    Page<Transaction> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable
    );
    
    List<Transaction> findByFromAccountOrToAccount(String fromAccount, String toAccount);
    
    boolean existsByTransactionNumber(String transactionNumber);
}
