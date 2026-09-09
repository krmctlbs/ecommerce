package com.ecommerce.authservice.core.service;

import com.ecommerce.authservice.core.dto.AuthResponse;
import com.ecommerce.authservice.core.dto.LoginRequest;
import com.ecommerce.authservice.core.dto.RegisterRequest;

public interface AuthService {

    AuthResponse registerUser(RegisterRequest request);

    AuthResponse authenticateUser(LoginRequest request);
}
