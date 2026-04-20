package com.museum.user.presentation.response;

import com.museum.user.application.dto.UserDto;
import com.museum.user.domain.model.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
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

    public static UserResponse from(UserDto u) {
        return new UserResponse(u.id(), u.username(), u.email(), u.role(),
                u.firstName(), u.lastName(), u.phone(), u.active(),
                u.createdAt(), u.updatedAt());
    }
}
