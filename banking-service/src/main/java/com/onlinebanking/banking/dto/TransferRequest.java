package com.onlinebanking.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TransferRequest(
    @NotBlank(message = "Source account number is required")
    String fromAccountNumber,

    @NotBlank(message = "Source account type is required")
    String fromAccountType,

    @NotBlank(message = "Destination account number is required")
    String toAccountNumber,

    @NotBlank(message = "Destination account type is required")
    String toAccountType,

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Transfer amount must be greater than zero")
    BigDecimal amount,

    @NotNull(message = "User ID is required")
    Long userId
) {}
