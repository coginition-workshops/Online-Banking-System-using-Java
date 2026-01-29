package com.onlinebanking.dto;

public record AuthResponse(
        String token,
        String username,
        String name
) {}
