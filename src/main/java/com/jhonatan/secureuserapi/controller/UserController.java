package com.jhonatan.secureuserapi.controller;

import com.jhonatan.secureuserapi.dto.PageResponse;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management. All endpoints require a valid JWT access token.")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    // Reusable example snippets declared as constants to avoid repetition across endpoints
    private static final String EXAMPLE_401_EXPIRED = """
            {
              "type": "https://api.demo.example.com/errors/token-expired",
              "title": "Token Expired",
              "status": 401,
              "detail": "Access token has expired. Use POST /api/demo/auth/refresh to obtain a new one.",
              "timestamp": "2026-04-01T10:15:00"
            }
            """;

    private static final String EXAMPLE_401_INVALID = """
            {
              "type": "https://api.demo.example.com/errors/token-invalid",
              "title": "Invalid Token",
              "status": 401,
              "detail": "The provided token is invalid or has been tampered with.",
              "timestamp": "2026-04-01T10:00:00"
            }
            """;

    private static final String EXAMPLE_403 = """
            {
              "type": "https://api.demo.example.com/errors/access-denied",
              "title": "Access Denied",
              "status": 403,
              "detail": "You don't have permission to access this resource",
              "timestamp": "2026-04-01T10:00:00"
            }
            """;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "List all users (ADMIN only)",
            description = "Returns a paginated list of all registered users. **Requires `ADMIN` role.**"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Paginated user list",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            examples = @ExampleObject(value = """
                                    {
                                      "content": [
                                        { "id": 2, "username": "alice", "email": "alice@example.com",
                                          "role": "USER", "createdAt": "2026-04-01T09:00:00" }
                                      ],
                                      "page": 0, "size": 10, "totalElements": 1, "totalPages": 1
                                    }
                                    """))
            ),
            @ApiResponse(responseCode = "401",
                    description = """
                            No token provided, token expired, or token is invalid.
                            If expired → call `POST /auth/refresh` to get a new access token.
                            """,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = {
                                    @ExampleObject(name = "Token expired", value = EXAMPLE_401_EXPIRED),
                                    @ExampleObject(name = "Token invalid", value = EXAMPLE_401_INVALID)
                            })
            ),
            @ApiResponse(responseCode = "403",
                    description = "Authenticated but does not have `ADMIN` role",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = EXAMPLE_403))
            )
    })
    public ResponseEntity<PageResponse<UserResponse>> getUsers(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Results per page", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(userService.getUsers(page, size));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.user.id")
    @Operation(
            summary = "Get user by ID",
            description = """
                    Returns a single user by their ID.

                    **Access rules:**
                    - `ADMIN`: can retrieve any user
                    - `USER`: can only retrieve their own profile (403 otherwise)
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "User found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(value = """
                                    { "id": 1, "username": "jhonatan", "email": "jhonatan@example.com",
                                      "role": "USER", "createdAt": "2026-04-01T10:00:00" }
                                    """))
            ),
            @ApiResponse(responseCode = "401",
                    description = """
                            No token provided, token expired, or token is invalid.
                            If expired → call `POST /auth/refresh` to get a new access token.
                            """,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = {
                                    @ExampleObject(name = "Token expired", value = EXAMPLE_401_EXPIRED),
                                    @ExampleObject(name = "Token invalid", value = EXAMPLE_401_INVALID)
                            })
            ),
            @ApiResponse(responseCode = "403",
                    description = "Trying to access another user's profile without `ADMIN` role",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = EXAMPLE_403))
            ),
            @ApiResponse(responseCode = "404",
                    description = "User not found",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(value = """
                                    { "type": "https://api.demo.example.com/errors/user-not-found",
                                      "title": "Resource Not Found", "status": 404,
                                      "detail": "User not found", "timestamp": "2026-04-01T10:00:00" }
                                    """))
            )
    })
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "ID of the user to retrieve", example = "1", required = true)
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/profile")
    @Operation(
            summary = "Get current user's profile",
            description = "Returns the profile of the currently authenticated user based on the JWT token."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Current user profile",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(value = """
                                    { "id": 1, "username": "jhonatan", "email": "jhonatan@example.com",
                                      "role": "USER", "createdAt": "2026-04-01T10:00:00" }
                                    """))
            ),
            @ApiResponse(responseCode = "401",
                    description = """
                            No token provided, token expired, or token is invalid.
                            If expired → call `POST /auth/refresh` to get a new access token.
                            """,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = {
                                    @ExampleObject(name = "Token expired", value = EXAMPLE_401_EXPIRED),
                                    @ExampleObject(name = "Token invalid", value = EXAMPLE_401_INVALID)
                            })
            )
    })
    public ResponseEntity<UserResponse> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }
}
