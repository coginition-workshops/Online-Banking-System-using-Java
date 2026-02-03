package com.banking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record TransactionResponse(
    Long id,
    String transactionNumber,
    String transactionType,
    BigDecimal amount,
    String fromAccount,
    String toAccount,
    LocalDate transactionDate,
    LocalTime transactionTime
) {}
