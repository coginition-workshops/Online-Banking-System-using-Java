package com.banking.controller;

import com.banking.dto.*;
import com.banking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<AccountOverviewResponse>> getAccountOverview(Authentication authentication) {
        try {
            AccountOverviewResponse response = accountService.getAccountOverview(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/open")
    public ResponseEntity<ApiResponse<AccountOverviewResponse>> openAccount(
            Authentication authentication,
            @Valid @RequestBody OpenAccountRequest request) {
        try {
            AccountOverviewResponse response = accountService.openAccount(authentication.getName(), request);
            return ResponseEntity.ok(ApiResponse.success("Account(s) opened successfully", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<AccountOverviewResponse>> deposit(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        try {
            AccountOverviewResponse response = accountService.deposit(
                    authentication.getName(), request.getAccountType(), request.getAmount());
            return ResponseEntity.ok(ApiResponse.success("Deposit successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<AccountOverviewResponse>> withdraw(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        try {
            AccountOverviewResponse response = accountService.withdraw(
                    authentication.getName(), request.getAccountType(), request.getAmount());
            return ResponseEntity.ok(ApiResponse.success("Withdrawal successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<AccountOverviewResponse>> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request) {
        try {
            AccountOverviewResponse response = accountService.transfer(
                    authentication.getName(),
                    request.getFromAccountType(),
                    request.getToAccountType(),
                    request.getAmount());
            return ResponseEntity.ok(ApiResponse.success("Transfer successful", response));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
