package com.banking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountOverviewResponse {
    private String checkingAccountNumber;
    private BigDecimal checkingBalance;
    private String savingsAccountNumber;
    private BigDecimal savingsBalance;
    private BigDecimal interestRate;
    private String customerName;
}
