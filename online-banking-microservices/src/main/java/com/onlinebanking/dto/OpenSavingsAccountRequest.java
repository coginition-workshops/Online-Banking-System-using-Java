package com.onlinebanking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OpenSavingsAccountRequest(
        @NotNull(message = "Initial deposit is required")
        @DecimalMin(value = "0.00", message = "Initial deposit must be non-negative")
        BigDecimal initialDeposit,

        @DecimalMin(value = "0.0001", message = "Interest rate must be positive")
        BigDecimal interestRate
) {}
