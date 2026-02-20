package com.zest.product_service.service;

import com.zest.product_service.model.dto.request.LoginRequest;
import com.zest.product_service.model.dto.request.RegisterRequest;
import com.zest.product_service.model.dto.response.AuthResponse;

public interface AuthService {

    String register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(String refreshToken);
}