package com.onlinebanking.transaction.controller;

import com.onlinebanking.common.dto.ApiResponse;
import com.onlinebanking.common.dto.TransactionDto;
import com.onlinebanking.transaction.dto.RecordTransactionRequest;
import com.onlinebanking.transaction.dto.TransactionPageResponse;
import com.onlinebanking.transaction.dto.TransactionSearchRequest;
import com.onlinebanking.transaction.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transaction", description = "Transaction recording and inquiry operations")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/record")
    @Operation(summary = "Record a new transaction")
    public ResponseEntity<ApiResponse<TransactionDto>> recordTransaction(
            @Valid @RequestBody RecordTransactionRequest request) {
        TransactionDto transaction = transactionService.recordTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transaction recorded successfully", transaction));
    }

    @GetMapping("/{transactionNumber}")
    @Operation(summary = "Get transaction by transaction number")
    public ResponseEntity<ApiResponse<TransactionDto>> getTransaction(
            @PathVariable String transactionNumber) {
        TransactionDto transaction = transactionService.getTransactionByNumber(transactionNumber);
        return ResponseEntity.ok(ApiResponse.success(transaction));
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<ApiResponse<TransactionDto>> getTransactionById(@PathVariable Long id) {
        TransactionDto transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success(transaction));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get all transactions for a user")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> getTransactionsByUserId(
            @PathVariable Long userId) {
        List<TransactionDto> transactions = transactionService.getTransactionsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/user/{userId}/paginated")
    @Operation(summary = "Get paginated transactions for a user")
    public ResponseEntity<ApiResponse<TransactionPageResponse>> getTransactionsByUserIdPaginated(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        TransactionPageResponse response = transactionService.getTransactionsByUserIdPaginated(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search transactions by date range")
    public ResponseEntity<ApiResponse<List<TransactionDto>>> searchTransactions(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long userId) {
        TransactionSearchRequest request = new TransactionSearchRequest(startDate, endDate, userId, null, null);
        List<TransactionDto> transactions = transactionService.searchTransactions(request);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }

    @GetMapping("/search/paginated")
    @Operation(summary = "Search transactions by date range with pagination")
    public ResponseEntity<ApiResponse<TransactionPageResponse>> searchTransactionsPaginated(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        TransactionSearchRequest request = new TransactionSearchRequest(startDate, endDate, userId, page, size);
        TransactionPageResponse response = transactionService.searchTransactionsPaginated(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
