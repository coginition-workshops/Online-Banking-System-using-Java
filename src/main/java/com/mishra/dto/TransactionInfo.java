/******************************************************************************
*   Java 21 Record class for Transaction information transfer                 *
*   Created: February 2026                                                    *
*******************************************************************************/
package com.mishra.dto;

public record TransactionInfo(
    String transactionNumber,
    String transactionType,
    float amount,
    String transactionTime,
    String transactionDate,
    String fromAccount,
    String toAccount,
    String customerID
) {
    public TransactionInfo {
        if (transactionNumber == null || transactionNumber.isBlank()) {
            throw new IllegalArgumentException("Transaction number cannot be null or blank");
        }
    }

    public String getFormattedAmount() {
        return String.format("$%.2f", amount);
    }

    public boolean isDeposit() {
        return "Deposit".equalsIgnoreCase(transactionType);
    }

    public boolean isWithdrawal() {
        return "Withdraw".equalsIgnoreCase(transactionType);
    }

    public boolean isTransfer() {
        return "Transfer".equalsIgnoreCase(transactionType);
    }
}
