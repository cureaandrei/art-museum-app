package com.museum.user.application.dto;

import com.museum.user.domain.model.UserRole;

public record CreateUserCommand(
        String username,
        String email,
        String rawPassword,
        UserRole role,
        String firstName,
        String lastName,
        String phone) {
}
