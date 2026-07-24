package com.autodeals.application.service;

import com.autodeals.application.dto.AuthResponse;
import com.autodeals.application.dto.LoginRequest;
import com.autodeals.application.dto.RegisterRequest;
import java.util.UUID;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);

    void logout(UUID userId);
}
