package com.museum.user.domain.service;

import com.museum.user.application.dto.LoginResult;

public interface AuthService {
    LoginResult login(String username, String rawPassword);
    LoginResult refresh(String refreshToken);
    void logout(String refreshToken);
}
