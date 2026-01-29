package com.onlinebanking.controller;

import com.onlinebanking.dto.TransactionResponse;
import com.onlinebanking.dto.TransferRequest;
import com.onlinebanking.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request) {
        String username = authentication.getName();
        TransactionResponse response = transferService.transfer(
                username, 
                request.fromAccountNumber(), 
                request.toAccountNumber(), 
                request.amount());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
