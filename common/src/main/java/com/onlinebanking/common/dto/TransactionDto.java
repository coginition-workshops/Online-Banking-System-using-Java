package com.onlinebanking.common.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDto(
    Long id,
    String transactionNumber,
    String transactionType,
    BigDecimal amount,
    String fromAccount,
    String toAccount,
    Long userId,
    LocalDateTime transactionTime,
    LocalDateTime createdAt
) {}
