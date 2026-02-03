package com.banking.model;

import java.io.Serializable;

public class Account implements Serializable {
    private String accountNumber;
    private String customerName;
    private String customerId;
    private double balance;
    private AccountType accountType;

    public enum AccountType {
        CHECKING, SAVINGS
    }

    public Account() {}

    public Account(String accountNumber, String customerName, String customerId, double balance, AccountType accountType) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.customerId = customerId;
        this.balance = balance;
        this.accountType = accountType;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
}
