package com.banking.dto;

import java.math.BigDecimal;

public record BalanceResponse(
    String accountNumber,
    String accountType,
    BigDecimal balance,
    String customerName
) {}
