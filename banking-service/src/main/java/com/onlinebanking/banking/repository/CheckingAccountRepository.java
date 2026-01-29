package com.onlinebanking.banking.repository;

import com.onlinebanking.banking.entity.CheckingAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, Long> {
    Optional<CheckingAccount> findByAccountNumber(String accountNumber);
    Optional<CheckingAccount> findByUserId(Long userId);
    List<CheckingAccount> findAllByUserId(Long userId);
    boolean existsByAccountNumber(String accountNumber);
    boolean existsByUserId(Long userId);
}
