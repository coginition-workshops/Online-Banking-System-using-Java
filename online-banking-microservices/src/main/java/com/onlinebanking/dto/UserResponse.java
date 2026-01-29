package com.onlinebanking.dto;

import com.onlinebanking.entity.User;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String name,
        LocalDateTime createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getCreatedAt()
        );
    }
}
