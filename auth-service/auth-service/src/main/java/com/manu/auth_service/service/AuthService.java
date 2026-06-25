package com.manu.auth_service.service;

import com.manu.auth_service.dto.AuthResponse;
import com.manu.auth_service.dto.LoginRequest;
import com.manu.auth_service.dto.RegisterRequest;
import com.manu.auth_service.dto.UserDto;

public interface AuthService {
    UserDto register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    boolean validateToken(String token);
    UserDto getCurrentUser(String token);
}
