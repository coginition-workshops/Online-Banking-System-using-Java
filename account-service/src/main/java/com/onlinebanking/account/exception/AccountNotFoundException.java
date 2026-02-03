package com.onlinebanking.account.exception;

public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String message) {
        super(message);
    }

    public AccountNotFoundException(String accountNumber, String accountType) {
        super(String.format("%s account not found with account number: %s", accountType, accountNumber));
    }
}
