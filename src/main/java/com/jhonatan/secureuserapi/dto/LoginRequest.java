package com.jhonatan.secureuserapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Credentials required to authenticate and obtain a JWT token")
public class LoginRequest {

    @NotBlank(message = "Username must not be empty")
    @Schema(description = "Registered username", example = "jhonatan")
    private String username;

    @NotBlank(message = "Password must not be empty")
    @Schema(description = "Account password", example = "securepass123")
    private String password;
}
