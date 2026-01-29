package com.onlinebanking.dto;

import com.onlinebanking.entity.SavingsAccount;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SavingsAccountResponse(
        Long id,
        String accountNumber,
        String customerName,
        BigDecimal balance,
        BigDecimal interestRate,
        LocalDateTime createdAt
) {
    public static SavingsAccountResponse fromEntity(SavingsAccount account) {
        return new SavingsAccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getBalance(),
                account.getInterestRate(),
                account.getCreatedAt()
        );
    }
}
