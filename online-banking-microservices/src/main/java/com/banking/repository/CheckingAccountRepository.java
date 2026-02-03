package com.banking.repository;

import com.banking.entity.CheckingAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, Long> {
    Optional<CheckingAccount> findByAccountNumber(String accountNumber);
    Optional<CheckingAccount> findByCustomerId(Long customerId);
    boolean existsByAccountNumber(String accountNumber);
    
    @Query("SELECT c.balance FROM CheckingAccount c WHERE c.accountNumber = :accountNumber")
    Optional<java.math.BigDecimal> findBalanceByAccountNumber(@Param("accountNumber") String accountNumber);
}
