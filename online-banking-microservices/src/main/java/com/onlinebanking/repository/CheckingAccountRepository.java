package com.onlinebanking.repository;

import com.onlinebanking.entity.CheckingAccount;
import com.onlinebanking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CheckingAccountRepository extends JpaRepository<CheckingAccount, Long> {
    
    Optional<CheckingAccount> findByAccountNumber(String accountNumber);
    
    List<CheckingAccount> findByUser(User user);
    
    Optional<CheckingAccount> findByUserAndAccountNumber(User user, String accountNumber);
    
    boolean existsByAccountNumber(String accountNumber);
}
