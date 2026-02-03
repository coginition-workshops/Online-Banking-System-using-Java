package com.onlinebanking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request to withdraw funds from an account")
public record WithdrawRequest(
        @Schema(description = "Customer ID for verification", example = "CUST001")
        @NotBlank(message = "Customer ID is required")
        String customerId,

        @Schema(description = "Amount to withdraw", example = "200.00")
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Withdrawal amount must be greater than zero")
        BigDecimal amount
) {}
