package com.banking.banking.repository;

import com.banking.banking.entity.AccountStatus;
import com.banking.banking.entity.CheckingAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, UUID> {

    Optional<CheckingAccount> findByAccountNumber(String accountNumber);

    Optional<CheckingAccount> findByCustomerId(UUID customerId);

    List<CheckingAccount> findAllByCustomerId(UUID customerId);

    List<CheckingAccount> findByStatus(AccountStatus status);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByCustomerId(UUID customerId);
}
