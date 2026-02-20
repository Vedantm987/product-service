package com.zest.product_service.service;

import com.zest.product_service.exception.ResourceNotFoundException;
import com.zest.product_service.model.dto.request.LoginRequest;
import com.zest.product_service.model.dto.request.RegisterRequest;
import com.zest.product_service.model.dto.response.AuthResponse;
import com.zest.product_service.model.entity.RefreshToken;
import com.zest.product_service.model.entity.User;
import com.zest.product_service.repository.UserRepository;
import com.zest.product_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    @Override
    public String register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        userRepository.save(user);
        return user.getUsername()+" registered successfully!";
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResourceNotFoundException("Invalid credentials");
        }

        String accessToken =
                jwtUtil.generateAccessToken(user.getUsername(), user.getRole().name());

        String refreshToken =
                jwtUtil.generateRefreshToken(user.getUsername());

        refreshTokenService.createRefreshToken(
                refreshToken,
                user.getUsername(),
                Instant.now().plusMillis(jwtUtil.getRefreshTokenValidityMillis())
        );

        return new AuthResponse(accessToken, refreshToken);
    }

    @Override
    public AuthResponse refresh(String refreshToken) {

        RefreshToken storedToken =
                refreshTokenService.validateRefreshToken(refreshToken);

        // Explicit rotation (revoke old)
        refreshTokenService.revoke(storedToken);

        User user = userRepository.findByUsername(storedToken.getUsername())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid refresh token")
                );

        String newAccessToken =
                jwtUtil.generateAccessToken(
                        user.getUsername(),
                        user.getRole().name()
                );

        String newRefreshToken =
                jwtUtil.generateRefreshToken(user.getUsername());

        refreshTokenService.createRefreshToken(
                newRefreshToken,
                user.getUsername(),
                Instant.now().plusMillis(jwtUtil.getRefreshTokenValidityMillis())
        );

        return new AuthResponse(newAccessToken, newRefreshToken);
    }
}
