package com.banking.controller;

import com.banking.model.*;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/record")
    public ResponseEntity<TransactionResponse> recordTransaction(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = transactionService.recordTransaction(request);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/search")
    public ResponseEntity<List<Transaction>> searchTransactions(@Valid @RequestBody TransactionSearchRequest request) {
        List<Transaction> transactions = transactionService.searchTransactions(
                request.getCustomerId(),
                request.getStartDate(),
                request.getEndDate()
        );
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Transaction>> getTransactionsByCustomer(@PathVariable String customerId) {
        List<Transaction> transactions = transactionService.getTransactionsByCustomer(customerId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{transactionNumber}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String transactionNumber) {
        TransactionResponse response = transactionService.getTransaction(transactionNumber);
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Transaction Service is running");
    }
}
