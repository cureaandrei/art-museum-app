package com.museum.user.presentation.controller;

import com.museum.user.application.dto.CreateUserCommand;
import com.museum.user.application.dto.UpdateUserCommand;
import com.museum.user.application.dto.UserDto;
import com.museum.user.domain.model.UserRole;
import com.museum.user.domain.service.UserService;
import com.museum.user.presentation.request.CreateUserRequest;
import com.museum.user.presentation.request.UpdateUserRequest;
import com.museum.user.presentation.response.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> list(@RequestParam(value = "role", required = false) UserRole role) {
        List<UserDto> dtos = (role == null) ? userService.listAll() : userService.listByRole(role);
        return dtos.stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable UUID id) {
        return UserResponse.from(userService.getById(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest req,
                                               @AuthenticationPrincipal UUID performedBy) {
        CreateUserCommand cmd = new CreateUserCommand(
                req.username(), req.email(), req.password(),
                req.role(), req.firstName(), req.lastName(), req.phone());
        UserDto created = userService.create(cmd, performedBy);
        return ResponseEntity.status(201).body(UserResponse.from(created));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable UUID id,
                               @Valid @RequestBody UpdateUserRequest req,
                               @AuthenticationPrincipal UUID performedBy) {
        UpdateUserCommand cmd = new UpdateUserCommand(
                req.newUsername(), req.newPassword(), req.email(),
                req.firstName(), req.lastName(), req.phone(),
                req.role(), req.active());
        return UserResponse.from(userService.update(id, cmd, performedBy));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id,
                                       @AuthenticationPrincipal UUID performedBy) {
        userService.delete(id, performedBy);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/export/csv", produces = "text/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(value = "role", required = false) UserRole role)
            throws IOException {
        List<UserDto> rows = (role == null) ? userService.listAll() : userService.listByRole(role);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (OutputStreamWriter w = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            w.write("id,username,email,role,first_name,last_name,phone,active,created_at\n");
            for (UserDto u : rows) {
                w.write(String.join(",",
                        u.id().toString(),
                        csv(u.username()),
                        csv(u.email()),
                        u.role().name(),
                        csv(u.firstName()),
                        csv(u.lastName()),
                        csv(u.phone()),
                        Boolean.toString(u.active()),
                        u.createdAt().toString()));
                w.write("\n");
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=users.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(out.toByteArray());
    }

    private static String csv(String s) {
        if (s == null) return "";
        boolean needsQuoting = s.contains(",") || s.contains("\"") || s.contains("\n");
        String escaped = s.replace("\"", "\"\"");
        return needsQuoting ? "\"" + escaped + "\"" : escaped;
    }
}
