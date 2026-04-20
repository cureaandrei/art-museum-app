package com.museum.user.application.dto;

import com.museum.user.domain.model.UserRole;

/**
 * All fields nullable — only non-null fields are applied.
 * If newUsername or newRawPassword is non-null AND differs from current,
 * the credentials-changed observer fires.
 */
public record UpdateUserCommand(
        String newUsername,
        String newRawPassword,
        String email,
        String firstName,
        String lastName,
        String phone,
        UserRole role,
        Boolean active) {
}
