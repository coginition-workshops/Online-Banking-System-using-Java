package com.onlinebanking.common.exception;

public class AccountNotFoundException extends BusinessException {
    public AccountNotFoundException(String accountNumber) {
        super("ACCOUNT_NOT_FOUND", "Account not found: " + accountNumber);
    }

    public AccountNotFoundException(Long accountId) {
        super("ACCOUNT_NOT_FOUND", "Account not found with ID: " + accountId);
    }
}
