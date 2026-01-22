package com.banking.controller;

import com.banking.dto.ApiResponse;
import com.banking.dto.TransactionResponse;
import com.banking.dto.TransactionSearchRequest;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getTransactions(Authentication authentication) {
        try {
            List<TransactionResponse> transactions = transactionService.getTransactions(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success(transactions));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> searchTransactions(
            Authentication authentication,
            @Valid @RequestBody TransactionSearchRequest request) {
        try {
            List<TransactionResponse> transactions = transactionService.searchTransactions(
                    authentication.getName(), request.getStartDate(), request.getEndDate());
            return ResponseEntity.ok(ApiResponse.success(transactions));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
