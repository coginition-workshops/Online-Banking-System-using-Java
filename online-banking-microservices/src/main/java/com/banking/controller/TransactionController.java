package com.banking.controller;

import com.banking.dto.TransactionRequest;
import com.banking.dto.TransactionResponse;
import com.banking.dto.TransferRequest;
import com.banking.entity.User;
import com.banking.service.TransactionService;
import com.banking.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TransactionRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        TransactionResponse response = transactionService.recordDeposit(
                user, request.accountNumber(), request.amount(), request.accountType());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TransactionRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        TransactionResponse response = transactionService.recordWithdrawal(
                user, request.accountNumber(), request.amount(), request.accountType());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody TransferRequest request) {
        User user = userService.findByUsername(userDetails.getUsername());
        TransactionResponse response = transactionService.transfer(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> searchTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<TransactionResponse> transactions = transactionService.searchTransactions(
                user.getId(), startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{transactionNumber}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String transactionNumber) {
        TransactionResponse response = transactionService.getTransaction(transactionNumber);
        return ResponseEntity.ok(response);
    }
}
