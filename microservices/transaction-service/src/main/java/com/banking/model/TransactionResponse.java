package com.banking.model;

public class TransactionResponse {
    private Transaction transaction;
    private String message;
    private boolean success;

    public TransactionResponse() {}

    public TransactionResponse(Transaction transaction, boolean success, String message) {
        this.transaction = transaction;
        this.success = success;
        this.message = message;
    }

    public static TransactionResponse success(Transaction transaction) {
        return new TransactionResponse(transaction, true, "Success");
    }

    public static TransactionResponse success(Transaction transaction, String message) {
        return new TransactionResponse(transaction, true, message);
    }

    public static TransactionResponse failure(String message) {
        return new TransactionResponse(null, false, message);
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction transaction) {
        this.transaction = transaction;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
