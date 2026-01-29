package com.onlinebanking.banking.controller;

import com.onlinebanking.banking.dto.DepositRequest;
import com.onlinebanking.banking.dto.OpenAccountRequest;
import com.onlinebanking.banking.dto.WithdrawRequest;
import com.onlinebanking.banking.service.CheckingAccountService;
import com.onlinebanking.common.dto.AccountDto;
import com.onlinebanking.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts/checking")
@Tag(name = "Checking Account", description = "Checking account operations")
public class CheckingAccountController {

    private final CheckingAccountService checkingAccountService;

    public CheckingAccountController(CheckingAccountService checkingAccountService) {
        this.checkingAccountService = checkingAccountService;
    }

    @PostMapping
    @Operation(summary = "Open a new checking account")
    public ResponseEntity<ApiResponse<AccountDto>> openAccount(@Valid @RequestBody OpenAccountRequest request) {
        AccountDto account = checkingAccountService.openAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Checking account opened successfully", account));
    }

    @PostMapping("/deposit")
    @Operation(summary = "Deposit funds to checking account")
    public ResponseEntity<ApiResponse<AccountDto>> deposit(@Valid @RequestBody DepositRequest request) {
        AccountDto account = checkingAccountService.deposit(request);
        return ResponseEntity.ok(ApiResponse.success("Deposit successful", account));
    }

    @PostMapping("/withdraw")
    @Operation(summary = "Withdraw funds from checking account")
    public ResponseEntity<ApiResponse<AccountDto>> withdraw(@Valid @RequestBody WithdrawRequest request) {
        AccountDto account = checkingAccountService.withdraw(request);
        return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", account));
    }

    @GetMapping("/{accountNumber}")
    @Operation(summary = "Get checking account balance")
    public ResponseEntity<ApiResponse<AccountDto>> getBalance(@PathVariable String accountNumber) {
        AccountDto account = checkingAccountService.getBalance(accountNumber);
        return ResponseEntity.ok(ApiResponse.success(account));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get checking accounts by user ID")
    public ResponseEntity<ApiResponse<List<AccountDto>>> getAccountsByUserId(@PathVariable Long userId) {
        List<AccountDto> accounts = checkingAccountService.getAllAccountsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }
}
