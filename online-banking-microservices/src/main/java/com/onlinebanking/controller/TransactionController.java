package com.onlinebanking.controller;

import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getTransactions(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String username = authentication.getName();

        List<TransactionResponse> transactions;
        if (startDate != null && endDate != null) {
            transactions = transactionService.searchTransactions(username, startDate, endDate);
        } else {
            transactions = transactionService.getTransactions(username);
        }

        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{transactionNumber}")
    public ResponseEntity<TransactionResponse> getTransaction(
            Authentication authentication,
            @PathVariable String transactionNumber) {
        String username = authentication.getName();
        TransactionResponse transaction = transactionService.getTransaction(username, transactionNumber);
        return ResponseEntity.ok(transaction);
    }
}
