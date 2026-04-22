package com.project.safedrive.service;

import com.project.safedrive.model.DTO.AuthResponse;
import com.project.safedrive.model.DTO.LoginRequest;
import com.project.safedrive.model.DTO.RegisterRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
    AuthResponse refreshToken(String refreshToken);
}