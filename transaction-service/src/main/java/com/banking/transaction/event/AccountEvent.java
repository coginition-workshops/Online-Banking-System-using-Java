package com.banking.transaction.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountEvent(
        String eventType,
        String customerId,
        String accountNumber,
        String accountType,
        BigDecimal amount,
        String description,
        LocalDateTime timestamp
) {
    public static final String EVENT_DEPOSIT = "DEPOSIT";
    public static final String EVENT_WITHDRAWAL = "WITHDRAWAL";
    public static final String EVENT_TRANSFER = "TRANSFER";
    public static final String EVENT_ACCOUNT_OPENED = "ACCOUNT_OPENED";
}
