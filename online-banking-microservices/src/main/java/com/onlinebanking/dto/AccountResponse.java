package com.onlinebanking.dto;

import com.onlinebanking.entity.CheckingAccount;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
        Long id,
        String accountNumber,
        String customerName,
        BigDecimal balance,
        LocalDateTime createdAt
) {
    public static AccountResponse fromEntity(CheckingAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getBalance(),
                account.getCreatedAt()
        );
    }
}
