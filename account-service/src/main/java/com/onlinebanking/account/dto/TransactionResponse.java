package com.onlinebanking.account.dto;

import com.onlinebanking.account.entity.Transaction;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Schema(description = "Transaction details response")
public record TransactionResponse(
        @Schema(description = "Transaction number", example = "TXN-1234567890")
        String transactionNumber,

        @Schema(description = "Transaction type", example = "DEPOSIT")
        String transactionType,

        @Schema(description = "Transaction amount", example = "500.00")
        BigDecimal amount,

        @Schema(description = "Source account number")
        String fromAccount,

        @Schema(description = "Destination account number")
        String toAccount,

        @Schema(description = "Customer ID", example = "CUST001")
        String customerId,

        @Schema(description = "Transaction date")
        LocalDate transactionDate,

        @Schema(description = "Transaction time")
        LocalTime transactionTime
) {
    public static TransactionResponse fromEntity(Transaction transaction) {
        return new TransactionResponse(
                transaction.getTransactionNumber(),
                transaction.getTransactionType().name(),
                transaction.getAmount(),
                transaction.getFromAccount(),
                transaction.getToAccount(),
                transaction.getCustomerId(),
                transaction.getTransactionDate(),
                transaction.getTransactionTime()
        );
    }
}
