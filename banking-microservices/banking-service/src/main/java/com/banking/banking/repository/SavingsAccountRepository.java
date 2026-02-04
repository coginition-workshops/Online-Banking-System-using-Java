package com.banking.banking.repository;

import com.banking.banking.entity.AccountStatus;
import com.banking.banking.entity.SavingsAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, UUID> {

    Optional<SavingsAccount> findByAccountNumber(String accountNumber);

    Optional<SavingsAccount> findByCustomerId(UUID customerId);

    List<SavingsAccount> findAllByCustomerId(UUID customerId);

    List<SavingsAccount> findByStatus(AccountStatus status);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByCustomerId(UUID customerId);
}
