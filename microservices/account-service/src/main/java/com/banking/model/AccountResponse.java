package com.banking.model;

public class AccountResponse {
    private Account account;
    private String message;
    private boolean success;

    public AccountResponse() {}

    public AccountResponse(Account account, boolean success, String message) {
        this.account = account;
        this.success = success;
        this.message = message;
    }

    public static AccountResponse success(Account account) {
        return new AccountResponse(account, true, "Success");
    }

    public static AccountResponse success(Account account, String message) {
        return new AccountResponse(account, true, message);
    }

    public static AccountResponse failure(String message) {
        return new AccountResponse(null, false, message);
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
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
