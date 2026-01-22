package com.banking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private String transactionNumber;
    private String transactionType;
    private BigDecimal transactionAmount;
    private LocalTime transactionTime;
    private LocalDate transactionDate;
    private String fromAccount;
    private String toAccount;
}
