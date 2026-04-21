package com.jhonatan.secureuserapi.controller;

import com.jhonatan.secureuserapi.dto.AuthResponse;
import com.jhonatan.secureuserapi.dto.LoginRequest;
import com.jhonatan.secureuserapi.dto.RefreshRequest;
import com.jhonatan.secureuserapi.dto.RegisterRequest;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Register, login, token refresh and logout. No JWT required.")
@SecurityRequirement(name = "")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user",
            description = "Creates a new account with role `USER`. Returns the created user profile.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User registered successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(value = """
                                    { "id": 1, "username": "jhonatan", "email": "jhonatan@example.com",
                                      "role": "USER", "createdAt": "2026-04-01T10:00:00" }"""))),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    { "type": "https://api.demo.example.com/errors/validation-failed",
                                      "title": "Validation Error", "status": 400,
                                      "errors": { "password": "Password must be at least 8 characters" },
                                      "timestamp": "2026-04-01T10:00:00" }"""))),
            @ApiResponse(responseCode = "409", description = "Username or email already registered",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    { "type": "https://api.demo.example.com/errors/user-already-exists",
                                      "title": "Conflict", "status": 409,
                                      "detail": "User already exists", "timestamp": "2026-04-01T10:00:00" }""")))
    })
    public ResponseEntity<UserResponse> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = """
                            { "username": "jhonatan", "email": "jhonatan@example.com", "password": "securepass123" }""")))
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and obtain tokens",
            description = """
                    Authenticates credentials and returns two tokens:
                    - **access token** (JWT): valid for **15 minutes** — use in `Authorization: Bearer <token>`
                    - **refresh token**: valid for **7 days** — use at `POST /auth/refresh` to get a new access token without logging in again
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                    { "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqaG9uYXRhbiJ9.sig",
                                      "refreshToken": "550e8400-e29b-41d4-a716-446655440000" }"""))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    { "type": "https://api.demo.example.com/errors/authentication-failed",
                                      "title": "Authentication Failed", "status": 401,
                                      "detail": "Invalid credentials", "timestamp": "2026-04-01T10:00:00" }""")))
    })
    public ResponseEntity<AuthResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = """
                            { "username": "jhonatan", "password": "securepass123" }""")))
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token",
            description = """
                    Exchanges a valid refresh token for a new access token.
                    Use this when the access token expires (after 15 min) to avoid asking the user to log in again.
                    The refresh token itself stays the same until it expires (7 days).
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "New access token issued",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AuthResponse.class),
                            examples = @ExampleObject(value = """
                                    { "token": "eyJhbGciOiJIUzI1NiJ9.newtoken.sig",
                                      "refreshToken": "550e8400-e29b-41d4-a716-446655440000" }"""))),
            @ApiResponse(responseCode = "401", description = "Refresh token expired or not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    { "type": "https://api.demo.example.com/errors/token-expired",
                                      "title": "Token Expired", "status": 401,
                                      "detail": "Refresh token expired — please log in again",
                                      "timestamp": "2026-04-01T10:00:00" }""")))
    })
    public ResponseEntity<AuthResponse> refresh(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = """
                            { "refreshToken": "550e8400-e29b-41d4-a716-446655440000" }""")))
            @Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout — revoke refresh token",
            description = """
                    Invalidates the refresh token server-side.
                    After this, the access token will still work until it expires (max 15 min),
                    but no new access tokens can be issued without logging in again.
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Logged out successfully — no content"),
            @ApiResponse(responseCode = "401", description = "Refresh token not found or already revoked",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class)))
    })
    public ResponseEntity<Void> logout(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true,
                    content = @Content(examples = @ExampleObject(value = """
                            { "refreshToken": "550e8400-e29b-41d4-a716-446655440000" }""")))
            @Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
