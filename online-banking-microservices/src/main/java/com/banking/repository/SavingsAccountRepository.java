package com.banking.repository;

import com.banking.entity.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {
    Optional<SavingsAccount> findByAccountNumber(String accountNumber);
    Optional<SavingsAccount> findByCustomerId(Long customerId);
    boolean existsByAccountNumber(String accountNumber);
    
    @Query("SELECT s.balance FROM SavingsAccount s WHERE s.accountNumber = :accountNumber")
    Optional<java.math.BigDecimal> findBalanceByAccountNumber(@Param("accountNumber") String accountNumber);
}
