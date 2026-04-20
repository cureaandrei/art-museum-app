package com.museum.user.presentation.controller;

import com.museum.user.application.dto.LoginResult;
import com.museum.user.domain.service.AuthService;
import com.museum.user.presentation.request.LoginRequest;
import com.museum.user.presentation.request.RefreshRequest;
import com.museum.user.presentation.response.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        LoginResult r = authService.login(req.username(), req.password());
        return LoginResponse.from(r);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@Valid @RequestBody RefreshRequest req) {
        LoginResult r = authService.refresh(req.refreshToken());
        return LoginResponse.from(r);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest req) {
        authService.logout(req.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
