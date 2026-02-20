package com.zest.product_service.controller;

import com.zest.product_service.model.dto.request.LoginRequest;
import com.zest.product_service.model.dto.request.RefreshTokenRequest;
import com.zest.product_service.model.dto.request.RegisterRequest;
import com.zest.product_service.model.dto.response.ApiResponse;
import com.zest.product_service.model.dto.response.AuthResponse;
import com.zest.product_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register new user")
    @PostMapping("/user/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request)
    {
        String result = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("User registered successfully", result));
    }

    @Operation(summary = "Login and get token")
    @PostMapping("/user/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request)
    {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @Operation(summary = "Get refreshed token")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request)
    {
        AuthResponse response = authService.refresh(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", response));
    }
}