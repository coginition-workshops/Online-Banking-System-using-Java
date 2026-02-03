package com.onlinebanking.banking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OpenAccountRequest(
    @NotNull(message = "User ID is required")
    Long userId,

    @NotBlank(message = "Customer name is required")
    String customerName,

    @NotNull(message = "Initial deposit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Initial deposit must be non-negative")
    BigDecimal initialDeposit
) {}
