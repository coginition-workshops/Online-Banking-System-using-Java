package com.onlinebanking.dto;

import com.onlinebanking.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        String transactionNumber,
        String transactionType,
        BigDecimal amount,
        String fromAccount,
        String toAccount,
        LocalDateTime createdAt
) {
    public static TransactionResponse fromEntity(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionNumber(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getFromAccount(),
                transaction.getToAccount(),
                transaction.getCreatedAt()
        );
    }
}
