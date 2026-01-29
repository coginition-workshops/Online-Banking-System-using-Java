package com.onlinebanking.common.exception;

public class InsufficientFundsException extends BusinessException {
    public InsufficientFundsException(String accountNumber) {
        super("INSUFFICIENT_FUNDS", "Insufficient funds in account: " + accountNumber);
    }
}
