package com.onlinebanking.transaction.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record TransactionSearchRequest(
    @NotNull(message = "Start date is required")
    LocalDate startDate,

    @NotNull(message = "End date is required")
    LocalDate endDate,

    Long userId,

    Integer page,

    Integer size
) {
    public TransactionSearchRequest {
        if (page == null) page = 0;
        if (size == null) size = 20;
    }
}
