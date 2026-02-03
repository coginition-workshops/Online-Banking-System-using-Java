package com.onlinebanking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Account balance response")
public record BalanceResponse(
        @Schema(description = "Account number", example = "CHK-1234567890")
        String accountNumber,

        @Schema(description = "Account type (CHECKING or SAVINGS)", example = "CHECKING")
        String accountType,

        @Schema(description = "Current balance", example = "1500.00")
        BigDecimal balance
) {}
