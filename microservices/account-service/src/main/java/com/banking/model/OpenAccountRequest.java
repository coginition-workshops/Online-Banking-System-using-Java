package com.banking.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class OpenAccountRequest {
    @NotBlank(message = "Customer ID is required")
    private String customerId;
    
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    @NotNull(message = "Account type is required")
    private Account.AccountType accountType;
    
    @Positive(message = "Initial deposit must be positive")
    private double initialDeposit;

    public OpenAccountRequest() {}

    public OpenAccountRequest(String customerId, String customerName, Account.AccountType accountType, double initialDeposit) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.accountType = accountType;
        this.initialDeposit = initialDeposit;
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

    public Account.AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(Account.AccountType accountType) {
        this.accountType = accountType;
    }

    public double getInitialDeposit() {
        return initialDeposit;
    }

    public void setInitialDeposit(double initialDeposit) {
        this.initialDeposit = initialDeposit;
    }
}
