package com.banking.controller;

import com.banking.dto.AccountRequest;
import com.banking.dto.AccountResponse;
import com.banking.dto.BalanceResponse;
import com.banking.entity.User;
import com.banking.service.CheckingAccountService;
import com.banking.service.SavingsAccountService;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final CheckingAccountService checkingAccountService;
    private final SavingsAccountService savingsAccountService;
    private final UserService userService;

    @PostMapping("/checking")
    public ResponseEntity<AccountResponse> openCheckingAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AccountRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        AccountResponse response = checkingAccountService.openAccount(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/savings")
    public ResponseEntity<AccountResponse> openSavingsAccount(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AccountRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        AccountResponse response = savingsAccountService.openAccount(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/checking/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getCheckingBalance(@PathVariable String accountNumber) {
        BalanceResponse response = checkingAccountService.getBalance(accountNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/savings/{accountNumber}/balance")
    public ResponseEntity<BalanceResponse> getSavingsBalance(@PathVariable String accountNumber) {
        BalanceResponse response = savingsAccountService.getBalance(accountNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/overview")
    public ResponseEntity<Map<String, AccountResponse>> getAccountOverview(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        Map<String, AccountResponse> overview = new HashMap<>();
        
        try {
            overview.put("checking", checkingAccountService.getAccountByCustomerId(user.getId()));
        } catch (Exception e) {
            overview.put("checking", null);
        }
        
        try {
            overview.put("savings", savingsAccountService.getAccountByCustomerId(user.getId()));
        } catch (Exception e) {
            overview.put("savings", null);
        }
        
        return ResponseEntity.ok(overview);
    }
}
