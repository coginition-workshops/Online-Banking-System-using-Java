/******************************************************************************
*   Java 21 Record class for Account information transfer                     *
*   Created: February 2026                                                    *
*******************************************************************************/
package com.mishra.dto;

public record AccountInfo(
    String accountNumber,
    String customerName,
    String customerID,
    float balance
) {
    public AccountInfo {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number cannot be null or blank");
        }
    }

    public String getLastFourDigits() {
        if (accountNumber.length() >= 4) {
            return accountNumber.substring(accountNumber.length() - 4);
        }
        return accountNumber;
    }
}
