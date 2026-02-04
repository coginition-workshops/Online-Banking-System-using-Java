package com.banking.transaction.dto;

import com.banking.transaction.entity.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Request object for creating a new transaction")
public record CreateTransactionRequest(
        @Schema(description = "Type of transaction", example = "DEPOSIT", required = true)
        @NotNull(message = "Transaction type is required")
        TransactionType transactionType,

        @Schema(description = "Transaction amount", example = "100.00", required = true)
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @Schema(description = "Source account number (required for withdrawals and transfers)", example = "CHK-001")
        @Size(max = 50, message = "From account must not exceed 50 characters")
        String fromAccount,

        @Schema(description = "Destination account number (required for deposits and transfers)", example = "SAV-001")
        @Size(max = 50, message = "To account must not exceed 50 characters")
        String toAccount,

        @Schema(description = "Customer ID", example = "CUST-12345", required = true)
        @NotBlank(message = "Customer ID is required")
        @Size(max = 50, message = "Customer ID must not exceed 50 characters")
        String customerId,

        @Schema(description = "Transaction description", example = "Monthly deposit")
        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description
) {
}
