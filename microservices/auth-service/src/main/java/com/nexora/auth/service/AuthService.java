package com.nexora.auth.service;

import com.nexora.auth.dto.AuthResponse;
import com.nexora.auth.dto.LoginRequest;
import com.nexora.auth.dto.RegisterRequest;

/** The business rules for accounts. The controller only talks to this interface. */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}

