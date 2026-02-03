package com.banking.transaction.dto;

import com.banking.transaction.entity.Transaction;
import com.banking.transaction.entity.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Schema(description = "Response object containing transaction details")
public record TransactionResponse(
        @Schema(description = "Unique transaction ID")
        UUID id,

        @Schema(description = "Transaction number", example = "TXN-1234567890")
        String transactionNumber,

        @Schema(description = "Type of transaction", example = "DEPOSIT")
        TransactionType transactionType,

        @Schema(description = "Transaction amount", example = "100.00")
        BigDecimal amount,

        @Schema(description = "Transaction time", example = "14:30:00")
        LocalTime transactionTime,

        @Schema(description = "Transaction date", example = "2024-01-15")
        LocalDate transactionDate,

        @Schema(description = "Source account number", example = "CHK-001")
        String fromAccount,

        @Schema(description = "Destination account number", example = "SAV-001")
        String toAccount,

        @Schema(description = "Customer ID", example = "CUST-12345")
        String customerId,

        @Schema(description = "Transaction description", example = "Monthly deposit")
        String description,

        @Schema(description = "Record creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Record last update timestamp")
        LocalDateTime updatedAt
) {
    public static TransactionResponse fromEntity(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionNumber(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getTransactionTime(),
                transaction.getTransactionDate(),
                transaction.getFromAccount(),
                transaction.getToAccount(),
                transaction.getCustomerId(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }
}
