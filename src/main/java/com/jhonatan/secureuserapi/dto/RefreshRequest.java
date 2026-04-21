package com.jhonatan.secureuserapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Payload to obtain a new access token using a refresh token")
public class RefreshRequest {

    @NotBlank(message = "Refresh token must not be empty")
    @Schema(description = "Refresh token obtained during login", example = "550e8400-e29b-41d4-a716-446655440000")
    private String refreshToken;
}
