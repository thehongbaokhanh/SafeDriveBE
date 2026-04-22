package com.project.safedrive.service.impl;

import com.project.safedrive.config.security.JwtUtil;
import com.project.safedrive.model.CustomUserDetails;
import com.project.safedrive.model.DTO.AuthResponse;
import com.project.safedrive.model.DTO.LoginRequest;
import com.project.safedrive.model.DTO.RegisterRequest;
import com.project.safedrive.model.User;
import com.project.safedrive.repository.user.UserRepository;
import com.project.safedrive.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("🔐 Login attempt for email: {}", request.getEmail());

        try {
            // Sử dụng AuthenticationManager để xác thực
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Lấy user từ database
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Tạo tokens
            String accessToken = jwtUtil.generateToken(user.getEmail());
            String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

            // Build response
            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .userId(user.getId())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole().name())
                    .avatarUrl(user.getAvatarUrl())
                    .build();

        } catch (Exception e) {
            log.error("❌ Login failed: {}", e.getMessage());
            throw new RuntimeException("Invalid email or password");
        }
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("📝 Register attempt for email: {}", request.getEmail());

        // Check email exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        // Check username exists (if provided)
        if (request.getUsername() != null &&
                userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // Check phone exists (if provided)
        if (request.getPhone() != null &&
                userRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new RuntimeException("Phone number already exists");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername() != null ? request.getUsername() : request.getEmail());
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(User.Role.CUSTOMER);
        user.setStatus(User.Status.ACTIVE);

        // Save user
        user = userRepository.save(user);
        log.info("✅ User registered successfully: {}", user.getEmail());

        // Generate tokens
        String accessToken = jwtUtil.generateToken(user.getEmail());
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        // Build response
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .avatarUrl(user.getAvatarUrl())
                .build();
    }

    public AuthResponse refreshToken(String refreshToken) {
        try {
            // Validate refresh token
            if (!jwtUtil.validateRefreshToken(refreshToken)) {
                throw new RuntimeException("Invalid refresh token");
            }

            // Extract username from token
            String username = jwtUtil.extractUsername(refreshToken);

            // Load user
            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Generate new tokens
            String newAccessToken = jwtUtil.generateToken(user.getEmail());
            String newRefreshToken = jwtUtil.generateRefreshToken(user.getEmail());

            return AuthResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .userId(user.getId())
                    .email(user.getEmail())
                    .fullName(user.getFullName())
                    .role(user.getRole().name())
                    .avatarUrl(user.getAvatarUrl())
                    .build();

        } catch (Exception e) {
            log.error("❌ Token refresh failed: {}", e.getMessage());
            throw new RuntimeException("Failed to refresh token");
        }
    }
}