package com.onlinebanking.account.exception;

public class AccountAlreadyExistsException extends RuntimeException {

    public AccountAlreadyExistsException(String message) {
        super(message);
    }

    public AccountAlreadyExistsException(String accountNumber, String accountType) {
        super(String.format("%s account already exists with account number: %s", accountType, accountNumber));
    }
}
