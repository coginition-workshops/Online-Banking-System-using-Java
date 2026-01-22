package com.banking.repository;

import com.banking.entity.Transaction;
import com.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserOrderByTransactionDateDescTransactionTimeDesc(User user);
    List<Transaction> findByUserAndTransactionDateBetweenOrderByTransactionDateDescTransactionTimeDesc(
            User user, LocalDate startDate, LocalDate endDate);
    boolean existsByTransactionNumber(String transactionNumber);
}
