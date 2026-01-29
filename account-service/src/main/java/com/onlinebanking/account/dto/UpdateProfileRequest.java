package com.onlinebanking.account.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 100, message = "Name must not exceed 100 characters")
    String name,

    @Size(max = 100, message = "Email must not exceed 100 characters")
    String email
) {}
