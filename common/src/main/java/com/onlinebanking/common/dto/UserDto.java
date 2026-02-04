package com.onlinebanking.common.dto;

import java.time.LocalDateTime;

public record UserDto(
    Long id,
    String username,
    String name,
    String email,
    LocalDateTime createdAt
) {}
