package com.onlinebanking.controller;

import com.onlinebanking.dto.BalanceResponse;
import com.onlinebanking.dto.InterestResponse;
import com.onlinebanking.dto.OpenSavingsAccountRequest;
import com.onlinebanking.dto.SavingsAccountResponse;
import com.onlinebanking.dto.TransactionRequest;
import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.service.SavingsAccountService;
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
@RequestMapping("/api/v1/accounts/savings")
public class SavingsAccountController {

    private final SavingsAccountService savingsAccountService;

    public SavingsAccountController(SavingsAccountService savingsAccountService) {
        this.savingsAccountService = savingsAccountService;
    }

    @PostMapping
    public ResponseEntity<SavingsAccountResponse> openAccount(
            Authentication authentication,
            @Valid @RequestBody OpenSavingsAccountRequest request) {
        String username = authentication.getName();
        SavingsAccountResponse response = savingsAccountService.openAccount(
                username, request.initialDeposit(), request.interestRate());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SavingsAccountResponse>> getAccounts(Authentication authentication) {
        String username = authentication.getName();
        List<SavingsAccountResponse> accounts = savingsAccountService.getAccounts(username);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<SavingsAccountResponse> getAccount(
            Authentication authentication,
            @PathVariable String accountNumber) {
        String username = authentication.getName();
        SavingsAccountResponse account = savingsAccountService.getAccount(username, accountNumber);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            Authentication authentication,
            @PathVariable String accountNumber) {
        String username = authentication.getName();
        BalanceResponse balance = savingsAccountService.getBalance(username, accountNumber);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        String username = authentication.getName();
        TransactionResponse response = savingsAccountService.deposit(
                username, request.accountNumber(), request.amount());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        String username = authentication.getName();
        TransactionResponse response = savingsAccountService.withdraw(
                username, request.accountNumber(), request.amount());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{accountNumber}/interest")
    public ResponseEntity<InterestResponse> calculateInterest(
            Authentication authentication,
            @PathVariable String accountNumber) {
        String username = authentication.getName();
        InterestResponse response = savingsAccountService.calculateAndApplyInterest(username, accountNumber);
        return ResponseEntity.ok(response);
    }
}
