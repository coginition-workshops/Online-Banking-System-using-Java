package com.onlinebanking.account.repository;

import com.onlinebanking.account.entity.SavingsAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    Optional<SavingsAccount> findByAccountNumber(String accountNumber);

    List<SavingsAccount> findByCustomerId(String customerId);

    boolean existsByAccountNumber(String accountNumber);
}
