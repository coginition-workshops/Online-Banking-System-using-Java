package com.onlinebanking.common.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountDto(
    Long id,
    String accountNumber,
    String accountType,
    String customerName,
    BigDecimal balance,
    BigDecimal interestRate,
    Long userId,
    LocalDateTime createdAt
) {}
