package com.onlinebanking.controller;

import com.onlinebanking.dto.AccountResponse;
import com.onlinebanking.dto.BalanceResponse;
import com.onlinebanking.dto.OpenAccountRequest;
import com.onlinebanking.dto.TransactionRequest;
import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.service.CheckingAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts/checking")
public class CheckingAccountController {

    private final CheckingAccountService checkingAccountService;

    public CheckingAccountController(CheckingAccountService checkingAccountService) {
        this.checkingAccountService = checkingAccountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> openAccount(
            Authentication authentication,
            @Valid @RequestBody OpenAccountRequest request) {
        String username = authentication.getName();
        AccountResponse response = checkingAccountService.openAccount(username, request.initialDeposit());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAccounts(Authentication authentication) {
        String username = authentication.getName();
        List<AccountResponse> accounts = checkingAccountService.getAccounts(username);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<AccountResponse> getAccount(
            Authentication authentication,
            @PathVariable String accountNumber) {
        String username = authentication.getName();
        AccountResponse account = checkingAccountService.getAccount(username, accountNumber);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            Authentication authentication,
            @PathVariable String accountNumber) {
        String username = authentication.getName();
        BalanceResponse balance = checkingAccountService.getBalance(username, accountNumber);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        String username = authentication.getName();
        TransactionResponse response = checkingAccountService.deposit(
                username, request.accountNumber(), request.amount());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        String username = authentication.getName();
        TransactionResponse response = checkingAccountService.withdraw(
                username, request.accountNumber(), request.amount());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
