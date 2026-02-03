package com.banking.model;

public class AuthResponse {
    private String token;
    private String username;
    private String name;
    private String message;
    private boolean success;

    public AuthResponse() {}

    public AuthResponse(String token, String username, String name, boolean success, String message) {
        this.token = token;
        this.username = username;
        this.name = name;
        this.success = success;
        this.message = message;
    }

    public static AuthResponse success(String token, String username, String name) {
        return new AuthResponse(token, username, name, true, "Success");
    }

    public static AuthResponse failure(String message) {
        return new AuthResponse(null, null, null, false, message);
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
