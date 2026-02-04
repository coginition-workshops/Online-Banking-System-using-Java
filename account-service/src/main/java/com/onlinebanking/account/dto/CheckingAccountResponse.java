package com.onlinebanking.account.dto;

import com.onlinebanking.account.entity.CheckingAccount;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Checking account details response")
public record CheckingAccountResponse(
        @Schema(description = "Account ID")
        Long id,

        @Schema(description = "Account number", example = "CHK-1234567890")
        String accountNumber,

        @Schema(description = "Customer name", example = "John Doe")
        String customerName,

        @Schema(description = "Customer ID", example = "CUST001")
        String customerId,

        @Schema(description = "Current balance", example = "1500.00")
        BigDecimal balance,

        @Schema(description = "Account creation timestamp")
        LocalDateTime createdAt,

        @Schema(description = "Last update timestamp")
        LocalDateTime updatedAt
) {
    public static CheckingAccountResponse fromEntity(CheckingAccount account) {
        return new CheckingAccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerName(),
                account.getCustomerId(),
                account.getBalance(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
