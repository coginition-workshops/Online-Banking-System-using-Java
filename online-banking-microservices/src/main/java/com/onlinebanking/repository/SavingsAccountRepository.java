package com.onlinebanking.repository;

import com.onlinebanking.entity.SavingsAccount;
import com.onlinebanking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {
    
    Optional<SavingsAccount> findByAccountNumber(String accountNumber);
    
    List<SavingsAccount> findByUser(User user);
    
    Optional<SavingsAccount> findByUserAndAccountNumber(User user, String accountNumber);
    
    boolean existsByAccountNumber(String accountNumber);
}
