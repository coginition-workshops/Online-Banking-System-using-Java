package com.banking.model;

import java.util.List;

public class AccountOverview {
    private String customerId;
    private String customerName;
    private List<Account> accounts;
    private double totalBalance;

    public AccountOverview() {}

    public AccountOverview(String customerId, String customerName, List<Account> accounts) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.accounts = accounts;
        this.totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
        this.totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
    }

    public double getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(double totalBalance) {
        this.totalBalance = totalBalance;
    }
}
