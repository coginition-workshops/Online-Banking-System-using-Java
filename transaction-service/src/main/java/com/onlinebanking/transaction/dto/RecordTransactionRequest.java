package com.onlinebanking.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RecordTransactionRequest(
    @NotBlank(message = "Transaction type is required")
    String transactionType,

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    BigDecimal amount,

    String fromAccount,

    String toAccount,

    @NotNull(message = "User ID is required")
    Long userId
) {}
