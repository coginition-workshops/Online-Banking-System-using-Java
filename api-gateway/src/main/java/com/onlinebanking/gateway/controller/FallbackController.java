package com.onlinebanking.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/auth")
    public Mono<ResponseEntity<Map<String, Object>>> authFallback() {
        return Mono.just(ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "success", false,
                "message", "Authentication service is currently unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString(),
                "service", "account-service"
            )));
    }

    @GetMapping("/accounts")
    public Mono<ResponseEntity<Map<String, Object>>> accountsFallback() {
        return Mono.just(ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "success", false,
                "message", "Account service is currently unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString(),
                "service", "banking-service"
            )));
    }

    @GetMapping("/transactions")
    public Mono<ResponseEntity<Map<String, Object>>> transactionsFallback() {
        return Mono.just(ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(Map.of(
                "success", false,
                "message", "Transaction service is currently unavailable. Please try again later.",
                "timestamp", LocalDateTime.now().toString(),
                "service", "transaction-service"
            )));
    }
}
