package com.banking.controller;

import com.banking.model.*;
import com.banking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/open")
    public ResponseEntity<AccountResponse> openAccount(@Valid @RequestBody OpenAccountRequest request) {
        AccountResponse response = accountService.openAccount(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/overview/{customerId}")
    public ResponseEntity<AccountOverview> getAccountOverview(@PathVariable String customerId) {
        AccountOverview overview = accountService.getAccountOverview(customerId);
        return ResponseEntity.ok(overview);
    }

    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<AccountResponse> getBalance(@PathVariable String accountNumber) {
        AccountResponse response = accountService.getBalance(accountNumber);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/balance/{customerId}/{accountType}")
    public ResponseEntity<AccountResponse> getBalanceByType(
            @PathVariable String customerId,
            @PathVariable Account.AccountType accountType) {
        AccountResponse response = accountService.getBalanceByCustomerAndType(customerId, accountType);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/deposit/{accountNumber}")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable String accountNumber,
            @RequestParam double amount) {
        AccountResponse response = accountService.deposit(accountNumber, amount);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/withdraw/{accountNumber}")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable String accountNumber,
            @RequestParam double amount) {
        AccountResponse response = accountService.withdraw(accountNumber, amount);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<AccountResponse> transfer(
            @RequestParam String fromAccount,
            @RequestParam String toAccount,
            @RequestParam double amount) {
        AccountResponse response = accountService.transfer(fromAccount, toAccount, amount);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Account Service is running");
    }
}
