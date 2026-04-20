package com.museum.user.domain.service;

import com.museum.user.application.dto.CreateUserCommand;
import com.museum.user.application.dto.UpdateUserCommand;
import com.museum.user.application.dto.UserDto;
import com.museum.user.domain.model.UserRole;

import java.util.List;
import java.util.UUID;

public interface UserService {
    UserDto create(CreateUserCommand cmd, UUID performedBy);
    UserDto update(UUID id, UpdateUserCommand cmd, UUID performedBy);
    void delete(UUID id, UUID performedBy);
    UserDto getById(UUID id);
    List<UserDto> listAll();
    List<UserDto> listByRole(UserRole role);
}
