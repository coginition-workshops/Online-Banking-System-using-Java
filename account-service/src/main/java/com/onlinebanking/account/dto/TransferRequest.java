package com.onlinebanking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request to transfer funds between accounts")
public record TransferRequest(
        @Schema(description = "Customer ID for verification", example = "CUST001")
        @NotBlank(message = "Customer ID is required")
        String customerId,

        @Schema(description = "Source account number", example = "CHK-1234567890")
        @NotBlank(message = "From account number is required")
        String fromAccountNumber,

        @Schema(description = "Source account type (CHECKING or SAVINGS)", example = "CHECKING")
        @NotBlank(message = "From account type is required")
        String fromAccountType,

        @Schema(description = "Destination account number", example = "SAV-0987654321")
        @NotBlank(message = "To account number is required")
        String toAccountNumber,

        @Schema(description = "Destination account type (CHECKING or SAVINGS)", example = "SAVINGS")
        @NotBlank(message = "To account type is required")
        String toAccountType,

        @Schema(description = "Amount to transfer", example = "300.00")
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Transfer amount must be greater than zero")
        BigDecimal amount
) {}
