package com.jhonatan.secureuserapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Payload required to create a new user account")
public class RegisterRequest {

    @NotBlank(message = "Username must not be empty")
    @Size(min = 3, max = 30, message = "Username must be between 3 and 30 characters")
    @Schema(description = "Unique username", example = "jhonatan", minLength = 3, maxLength = 30)
    private String username;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email must not be empty")
    @Schema(description = "Valid and unique email address", example = "jhonatan@example.com")
    private String email;

    @NotBlank(message = "Password must not be empty")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Schema(description = "Password (min 8 characters)", example = "securepass123", minLength = 8)
    private String password;
}
