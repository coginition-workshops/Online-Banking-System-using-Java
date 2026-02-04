package com.banking.auth.dto;

public record AuthResponse(
    String token,
    String username,
    String name,
    String message
) {
    public static AuthResponse success(String token, String username, String name) {
        return new AuthResponse(token, username, name, "Authentication successful");
    }

    public static AuthResponse registered(String username, String name) {
        return new AuthResponse(null, username, name, "Registration successful");
    }
}
