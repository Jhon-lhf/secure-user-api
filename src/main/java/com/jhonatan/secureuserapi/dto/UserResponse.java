package com.jhonatan.secureuserapi.dto;

import com.jhonatan.secureuserapi.model.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@Schema(description = "User profile data returned by the API")
public class UserResponse {

    @Schema(description = "Unique user identifier", example = "1")
    private Long id;

    @Schema(description = "Username", example = "jhonatan")
    private String username;

    @Schema(description = "Email address", example = "jhonatan@example.com")
    private String email;

    @Schema(description = "Assigned role", example = "USER", allowableValues = {"USER", "ADMIN"})
    private Role role;

    @Schema(description = "Account creation timestamp", example = "2026-04-01T10:00:00")
    private LocalDateTime createdAt;
}
