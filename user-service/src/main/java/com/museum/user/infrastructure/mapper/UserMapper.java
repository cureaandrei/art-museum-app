package com.museum.user.infrastructure.mapper;

import com.museum.user.application.dto.UserDto;
import com.museum.user.domain.model.User;
import com.museum.user.infrastructure.persistence.UserJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserJpaEntity toJpa(User user) {
        UserJpaEntity e = new UserJpaEntity();
        e.setId(user.getId());
        e.setUsername(user.getUsername());
        e.setEmail(user.getEmail());
        e.setPasswordHash(user.getPasswordHash());
        e.setPasswordChangedAt(user.getPasswordChangedAt());
        e.setRole(user.getRole());
        e.setFirstName(user.getFirstName());
        e.setLastName(user.getLastName());
        e.setPhone(user.getPhone());
        e.setActive(user.isActive());
        e.setCreatedAt(user.getCreatedAt());
        e.setUpdatedAt(user.getUpdatedAt());
        return e;
    }

    public User toDomain(UserJpaEntity e) {
        return new User(
                e.getId(),
                e.getUsername(),
                e.getEmail(),
                e.getPasswordHash(),
                e.getPasswordChangedAt(),
                e.getRole(),
                e.getFirstName(),
                e.getLastName(),
                e.getPhone(),
                e.isActive(),
                e.getCreatedAt(),
                e.getUpdatedAt());
    }

    public UserDto toDto(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}
