package com.banking.transaction.exception;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(String message) {
        super(message);
    }

    public TransactionNotFoundException(String field, String value) {
        super(String.format("Transaction not found with %s: %s", field, value));
    }
}
