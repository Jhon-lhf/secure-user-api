package com.jhonatan.secureuserapi.service.impl;

import com.jhonatan.secureuserapi.dto.AuthResponse;
import com.jhonatan.secureuserapi.dto.LoginRequest;
import com.jhonatan.secureuserapi.dto.RefreshRequest;
import com.jhonatan.secureuserapi.dto.RegisterRequest;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.exception.CustomAuthenticationException;
import com.jhonatan.secureuserapi.exception.UserAlreadyExistsException;
import com.jhonatan.secureuserapi.mapper.UserMapper;
import com.jhonatan.secureuserapi.model.RefreshToken;
import com.jhonatan.secureuserapi.model.User;
import com.jhonatan.secureuserapi.model.enums.Role;
import com.jhonatan.secureuserapi.repository.UserRepository;
import com.jhonatan.secureuserapi.security.CustomUserDetails;
import com.jhonatan.secureuserapi.security.JwtService;
import com.jhonatan.secureuserapi.service.AuthService;
import com.jhonatan.secureuserapi.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    @Override
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already in use: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email already in use: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        return UserMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user = ((CustomUserDetails) userDetails).getUser();

            // Issue both tokens: short-lived JWT + long-lived refresh token
            String accessToken = jwtService.generateToken(userDetails);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

            return AuthResponse.builder()
                    .token(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .build();

        } catch (BadCredentialsException | UsernameNotFoundException ex) {
            throw new CustomAuthenticationException("Invalid credentials");
        }
    }

    @Override
    public AuthResponse refresh(RefreshRequest request) {
        // Validate the refresh token — throws if expired or not found
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(request.getRefreshToken());

        User user = refreshToken.getUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);

        // Issue a brand-new access token. Refresh token stays the same until it expires.
        String newAccessToken = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }

    @Override
    public void logout(RefreshRequest request) {
        RefreshToken refreshToken = refreshTokenService.validateRefreshToken(request.getRefreshToken());
        refreshTokenService.revokeByUser(refreshToken.getUser());
    }
}
