package com.banking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(
    Long id,
    String accountNumber,
    String customerName,
    BigDecimal balance,
    String accountType,
    LocalDateTime createdAt
) {}
