package com.museum.user.application.dto;

import com.museum.user.domain.model.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        String email,
        UserRole role,
        String firstName,
        String lastName,
        String phone,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
