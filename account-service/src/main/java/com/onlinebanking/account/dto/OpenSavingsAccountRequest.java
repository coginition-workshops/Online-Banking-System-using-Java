package com.onlinebanking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request to open a new savings account")
public record OpenSavingsAccountRequest(
        @Schema(description = "Customer ID", example = "CUST001")
        @NotBlank(message = "Customer ID is required")
        @Size(max = 50, message = "Customer ID must not exceed 50 characters")
        String customerId,

        @Schema(description = "Customer name", example = "John Doe")
        @NotBlank(message = "Customer name is required")
        @Size(max = 100, message = "Customer name must not exceed 100 characters")
        String customerName,

        @Schema(description = "Initial deposit amount", example = "1000.00")
        @NotNull(message = "Initial deposit is required")
        @DecimalMin(value = "0.00", message = "Initial deposit must be non-negative")
        BigDecimal initialDeposit,

        @Schema(description = "Interest rate (optional, defaults to 2.5%)", example = "0.025")
        @DecimalMin(value = "0.00", message = "Interest rate must be non-negative")
        BigDecimal interestRate
) {}
