package com.onlinebanking.banking.controller;

import com.onlinebanking.banking.dto.DepositRequest;
import com.onlinebanking.banking.dto.OpenAccountRequest;
import com.onlinebanking.banking.dto.WithdrawRequest;
import com.onlinebanking.banking.service.SavingsAccountService;
import com.onlinebanking.common.dto.AccountDto;
import com.onlinebanking.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts/savings")
@Tag(name = "Savings Account", description = "Savings account operations")
public class SavingsAccountController {

    private final SavingsAccountService savingsAccountService;

    public SavingsAccountController(SavingsAccountService savingsAccountService) {
        this.savingsAccountService = savingsAccountService;
    }

    @PostMapping
    @Operation(summary = "Open a new savings account")
    public ResponseEntity<ApiResponse<AccountDto>> openAccount(@Valid @RequestBody OpenAccountRequest request) {
        AccountDto account = savingsAccountService.openAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Savings account opened successfully", account));
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit funds to savings account")
    public ResponseEntity<ApiResponse<AccountDto>> deposit(@Valid @RequestBody DepositRequest request) {
        AccountDto account = savingsAccountService.deposit(request);
        return ResponseEntity.ok(ApiResponse.success("Deposit successful", account));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw funds from savings account")
    public ResponseEntity<ApiResponse<AccountDto>> withdraw(@Valid @RequestBody WithdrawRequest request) {
        AccountDto account = savingsAccountService.withdraw(request);
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", account));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Get savings account balance")
    public ResponseEntity<ApiResponse<AccountDto>> getBalance(@PathVariable String accountNumber) {
        AccountDto account = savingsAccountService.getBalance(accountNumber);
        return ResponseEntity.ok(ApiResponse.success(account));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get savings accounts by user ID")
    public ResponseEntity<ApiResponse<List<AccountDto>>> getAccountsByUserId(@PathVariable Long userId) {
        List<AccountDto> accounts = savingsAccountService.getAllAccountsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/{accountNumber}/interest")
    @Operation(summary = "Calculate interest for savings account")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateInterest(@PathVariable String accountNumber) {
        BigDecimal interest = savingsAccountService.calculateInterest(accountNumber);
        return ResponseEntity.ok(ApiResponse.success("Interest calculated", interest));
    }
}
