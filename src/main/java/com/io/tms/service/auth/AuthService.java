package com.io.tms.service.auth;

import com.io.tms.dto.auth.AuthRequest;
import com.io.tms.dto.auth.AuthResponse;
import com.io.tms.dto.auth.LoginRequest;

public interface AuthService {

    AuthResponse register(AuthRequest request);

    AuthResponse login(LoginRequest request);
}