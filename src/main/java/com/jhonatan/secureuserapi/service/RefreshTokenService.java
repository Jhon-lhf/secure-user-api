package com.jhonatan.secureuserapi.service;

import com.jhonatan.secureuserapi.exception.RefreshTokenExpiredException;
import com.jhonatan.secureuserapi.exception.RefreshTokenNotFoundException;
import com.jhonatan.secureuserapi.model.RefreshToken;
import com.jhonatan.secureuserapi.model.User;
import com.jhonatan.secureuserapi.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${application.security.jwt.refresh-expiration}")
    private Long refreshExpiration; // milliseconds

    // Creates (or replaces) a refresh token for the given user.
    // We delete the old one first so each user only has one active refresh token at a time.
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        refreshTokenRepository.deleteByUser(user);

        RefreshToken token = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiresAt(Instant.now().plusMillis(refreshExpiration))
                .build();

        return refreshTokenRepository.save(token);
    }

    // Validates the token: first checks it exists, then checks it hasn't expired.
    // If expired, deletes it from the DB so it can't be reused.
    public RefreshToken validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new RefreshTokenNotFoundException("Refresh token not found or already used"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(refreshToken);
            throw new RefreshTokenExpiredException("Refresh token expired — please log in again");
        }

        return refreshToken;
    }

    @Transactional
    public void revokeByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
    }
}
