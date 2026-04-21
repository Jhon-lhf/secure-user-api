package com.jhonatan.secureuserapi.service;

import com.jhonatan.secureuserapi.dto.AuthResponse;
import com.jhonatan.secureuserapi.dto.LoginRequest;
import com.jhonatan.secureuserapi.dto.RefreshRequest;
import com.jhonatan.secureuserapi.dto.RegisterRequest;
import com.jhonatan.secureuserapi.dto.UserResponse;

public interface AuthService {
    UserResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshRequest request);
    void logout(RefreshRequest request);
}
