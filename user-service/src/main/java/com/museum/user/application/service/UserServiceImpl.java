package com.museum.user.application.service;

import com.museum.user.application.dto.CreateUserCommand;
import com.museum.user.application.dto.UpdateUserCommand;
import com.museum.user.application.dto.UserDto;
import com.museum.user.domain.model.User;
import com.museum.user.domain.model.UserRole;
import com.museum.user.domain.repository.AuditLogRepository;
import com.museum.user.domain.repository.UserRepository;
import com.museum.user.domain.service.NotificationTriggerService;
import com.museum.user.domain.service.UserService;
import com.museum.user.infrastructure.mapper.UserMapper;
import com.museum.user.presentation.controller.NotFoundException;
import com.museum.user.presentation.controller.ConflictException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository users;
    private final AuditLogRepository auditLog;
    private final NotificationTriggerService notificationTrigger;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    public UserServiceImpl(UserRepository users,
                           AuditLogRepository auditLog,
                           NotificationTriggerService notificationTrigger,
                           PasswordEncoder passwordEncoder,
                           UserMapper mapper) {
        this.users = users;
        this.auditLog = auditLog;
        this.notificationTrigger = notificationTrigger;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public UserDto create(CreateUserCommand cmd, UUID performedBy) {
        if (users.existsByUsername(cmd.username())) {
            throw new ConflictException("Username already taken: " + cmd.username());
        }
        if (users.existsByEmail(cmd.email())) {
            throw new ConflictException("Email already registered: " + cmd.email());
        }
        User user = User.register(
                cmd.username(),
                cmd.email(),
                passwordEncoder.encode(cmd.rawPassword()),
                cmd.role(),
                cmd.firstName(),
                cmd.lastName(),
                cmd.phone());
        User saved = users.save(user);
        auditLog.record(saved.getId(), "USER_CREATED", performedBy, Instant.now());
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public UserDto update(UUID id, UpdateUserCommand cmd, UUID performedBy) {
        User user = users.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));

        // Profile-level changes
        user.updateProfile(cmd.email(), cmd.firstName(), cmd.lastName(),
                cmd.phone(), cmd.role(), cmd.active());

        // Credential-level changes — these trigger the Observer
        String newUsername = cmd.newUsername();
        String newPasswordHash = cmd.newRawPassword() == null
                ? null
                : passwordEncoder.encode(cmd.newRawPassword());

        boolean credentialsChanged = false;
        if (newUsername != null || newPasswordHash != null) {
            if (newUsername != null && !newUsername.equals(user.getUsername())
                    && users.existsByUsername(newUsername)) {
                throw new ConflictException("Username already taken: " + newUsername);
            }
            credentialsChanged = user.changeCredentials(newUsername, newPasswordHash);
        }

        User saved = users.save(user);
        auditLog.record(saved.getId(), "USER_UPDATED", performedBy, Instant.now());

        // Observer fires only when credentials actually changed
        if (credentialsChanged) {
            auditLog.record(saved.getId(), "CREDENTIALS_CHANGED", performedBy, Instant.now());
            notificationTrigger.notifyCredentialsChanged(saved);
        }

        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void delete(UUID id, UUID performedBy) {
        if (users.findById(id).isEmpty()) {
            throw new NotFoundException("User not found: " + id);
        }
        // audit_log has FK to users(id) ON DELETE CASCADE — write the record before
        // the cascade purges historic entries; future audit reads will only see them
        // if the user still exists, which is the intended trade-off for this app.
        auditLog.record(id, "USER_DELETED", performedBy, Instant.now());
        users.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getById(UUID id) {
        return users.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> listAll() {
        return users.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> listByRole(UserRole role) {
        return users.findByRole(role).stream().map(mapper::toDto).toList();
    }
}
