package com.onlinebanking.banking.controller;

import com.onlinebanking.banking.dto.TransferRequest;
import com.onlinebanking.banking.service.TransferService;
import com.onlinebanking.common.dto.ApiResponse;
import com.onlinebanking.common.dto.TransactionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transfer", description = "Fund transfer operations")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer funds between accounts")
    public ResponseEntity<ApiResponse<TransactionDto>> transfer(@Valid @RequestBody TransferRequest request) {
        TransactionDto transaction = transferService.transfer(request);
        return ResponseEntity.ok(ApiResponse.success("Transfer successful", transaction));
    }
}
