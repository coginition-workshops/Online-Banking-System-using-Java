package com.banking.transaction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "Request object for searching transactions by date range")
public record TransactionSearchRequest(
        @Schema(description = "Start date for search range", example = "2024-01-01", required = true)
        @NotNull(message = "Start date is required")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate startDate,

        @Schema(description = "End date for search range", example = "2024-01-31", required = true)
        @NotNull(message = "End date is required")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate endDate,

        @Schema(description = "Customer ID (optional, if not provided returns all transactions in date range)", example = "CUST-12345")
        String customerId
) {
}
