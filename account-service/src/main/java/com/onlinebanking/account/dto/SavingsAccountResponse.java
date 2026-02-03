package com.onlinebanking.account.dto;

import com.onlinebanking.account.entity.SavingsAccount;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Savings account details response")
public record SavingsAccountResponse(
        @Schema(description = "Account ID")
        Long id,

        @Schema(description = "Account number", example = "SAV-1234567890")
        String accountNumber,

        @Schema(description = "Customer name", example = "John Doe")
        String customerName,

        @Schema(description = "Customer ID", example = "CUST001")
        String customerId,

        @Schema(description = "Current balance", example = "2500.00")
        BigDecimal balance,

        @Schema(description = "Interest rate", example = "0.025")
        BigDecimal interestRate,

        @Schema(description = "Account creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp")
        LocalDateTime updatedAt
) {
    public static SavingsAccountResponse fromEntity(SavingsAccount account) {
        return new SavingsAccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getCustomerId(),
                account.getBalance(),
                account.getInterestRate(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
