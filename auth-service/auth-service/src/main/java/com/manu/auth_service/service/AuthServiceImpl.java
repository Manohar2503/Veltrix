package com.manu.auth_service.service;

import com.manu.auth_service.dto.AuthResponse;
import com.manu.auth_service.dto.LoginRequest;
import com.manu.auth_service.dto.RegisterRequest;
import com.manu.auth_service.dto.UserDto;
import com.manu.auth_service.entity.Role;
import com.manu.auth_service.entity.User;
import com.manu.auth_service.repository.RoleRepository;
import com.manu.auth_service.repository.UserRepository;
import com.manu.auth_service.security.JwtTokenProvider;
import com.manu.common.exception.VeltrixException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto register(RegisterRequest request) {
        log.info("Registering user with email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new VeltrixException("Email already registered", "CONFLICT", 409);
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new VeltrixException("Default USER role not found", "CONFIG_ERROR", 500));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .status("ACTIVE")
                .build();
        user.addRole(userRole);

        user = userRepository.save(user);
        log.info("User created with id: {}", user.getId());

        return toDto(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new VeltrixException("Invalid email or password", "UNAUTHORIZED", 401));

        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new VeltrixException("Account is inactive", "FORBIDDEN", 403);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new VeltrixException("Invalid email or password", "UNAUTHORIZED", 401);
        }

        List<String> roleNames = user.getRoles().stream().map(Role::getName).toList();
        String accessToken = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), roleNames);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtTokenProvider.getJwtExpirationSeconds())
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .roles(roleNames)
                .build();
    }

    @Override
    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getCurrentUser(String token) {
        Long userId = jwtTokenProvider.getUserIdFromToken(token);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new VeltrixException("User not found", "RESOURCE_NOT_FOUND", 404));

        return toDto(user);
    }

    private UserDto toDto(User user) {
        List<String> roleNames = user.getRoles().stream().map(Role::getName).toList();
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .status(user.getStatus())
                .roles(roleNames)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
