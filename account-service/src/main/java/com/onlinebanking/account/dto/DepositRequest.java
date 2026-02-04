package com.onlinebanking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request to deposit funds into an account")
public record DepositRequest(
        @Schema(description = "Customer ID for verification", example = "CUST001")
        @NotBlank(message = "Customer ID is required")
        String customerId,

        @Schema(description = "Amount to deposit", example = "500.00")
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Deposit amount must be greater than zero")
        BigDecimal amount
) {}
