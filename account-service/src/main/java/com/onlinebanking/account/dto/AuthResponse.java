package com.onlinebanking.account.dto;

public record AuthResponse(
    String token,
    String tokenType,
    Long userId,
    String username,
    String name
) {
    public AuthResponse(String token, Long userId, String username, String name) {
        this(token, "Bearer", userId, username, name);
    }
}
