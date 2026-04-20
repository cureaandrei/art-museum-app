package com.museum.user.presentation.request;

import com.museum.user.domain.model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/**
 * All fields optional. Only non-null values are applied.
 * Setting newUsername or newPassword fires the credentials-changed observer.
 */
public record UpdateUserRequest(
        @Size(min = 3, max = 100) String newUsername,
        @Size(min = 8, max = 100) String newPassword,
        @Email String email,
        @Size(max = 100) String firstName,
        @Size(max = 100) String lastName,
        @Size(max = 20) String phone,
        UserRole role,
        Boolean active) {
}
