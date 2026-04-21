package com.jhonatan.secureuserapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Tokens returned after a successful login or refresh")
public class AuthResponse {

    @Schema(
            description = "JWT access token — valid for 15 minutes. Use as: Authorization: Bearer <token>",
            example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqaG9uYXRhbiJ9.signature"
    )
    private String token;

    @Schema(
            description = "Refresh token — valid for 7 days. Use it at POST /auth/refresh to get a new access token.",
            example = "550e8400-e29b-41d4-a716-446655440000"
    )
    private String refreshToken;
}
