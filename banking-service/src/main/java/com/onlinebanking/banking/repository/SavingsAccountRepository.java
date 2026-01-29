package com.onlinebanking.banking.repository;

import com.onlinebanking.banking.entity.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {
    Optional<SavingsAccount> findByAccountNumber(String accountNumber);
    Optional<SavingsAccount> findByUserId(Long userId);
    List<SavingsAccount> findAllByUserId(Long userId);
    boolean existsByAccountNumber(String accountNumber);
    boolean existsByUserId(Long userId);
}
