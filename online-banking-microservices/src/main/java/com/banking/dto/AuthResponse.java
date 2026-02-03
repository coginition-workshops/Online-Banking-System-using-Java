package com.banking.dto;

public record AuthResponse(
    String token,
    String username,
    String name,
    Long userId
) {}
