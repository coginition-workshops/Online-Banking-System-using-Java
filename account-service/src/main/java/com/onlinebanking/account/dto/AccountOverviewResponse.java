package com.onlinebanking.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Account overview response containing all accounts for a customer")
public record AccountOverviewResponse(
        @Schema(description = "Customer ID", example = "CUST001")
        String customerId,

        @Schema(description = "List of checking accounts")
        List<CheckingAccountResponse> checkingAccounts,

        @Schema(description = "List of savings accounts")
        List<SavingsAccountResponse> savingsAccounts
) {}
