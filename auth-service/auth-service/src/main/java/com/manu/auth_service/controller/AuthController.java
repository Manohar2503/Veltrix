package com.manu.auth_service.controller;

import com.manu.auth_service.dto.AuthResponse;
import com.manu.auth_service.dto.LoginRequest;
import com.manu.auth_service.dto.RegisterRequest;
import com.manu.auth_service.dto.UserDto;
import com.manu.auth_service.dto.ValidateTokenResponse;
import com.manu.auth_service.service.AuthService;
import com.manu.common.dto.ApiResponse;
import com.manu.common.exception.VeltrixException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> register(@Valid @RequestBody RegisterRequest request) {
        UserDto user = authService.register(request);
        return ResponseEntity.status(201).body(ApiResponse.success("User registered successfully", user));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<ValidateTokenResponse>> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new VeltrixException("No token provided", "UNAUTHORIZED", 401);
        }

        boolean isValid = authService.validateToken(authHeader.substring(7));
        if (!isValid) {
            throw new VeltrixException("Invalid or expired token", "UNAUTHORIZED", 401);
        }

        return ResponseEntity.ok(ApiResponse.success("Token is valid", ValidateTokenResponse.builder().valid(true).build()));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new VeltrixException("No token provided", "UNAUTHORIZED", 401);
        }

        UserDto user = authService.getCurrentUser(authHeader.substring(7));
        return ResponseEntity.ok(ApiResponse.success("Current user", user));
    }
}
