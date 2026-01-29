package com.onlinebanking.dto;

import java.math.BigDecimal;

public record InterestResponse(
        String accountNumber,
        BigDecimal previousBalance,
        BigDecimal interestEarned,
        BigDecimal newBalance,
        BigDecimal interestRate
) {}
