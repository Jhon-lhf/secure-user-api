package com.jhonatan.secureuserapi.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Secure User API",
                version = "1.0.0",
                description = """
                        REST API for user management with JWT-based authentication and role-based access control.
                        
                        ## Authentication Flow
                        1. **Register** a new account via `POST /api/demo/auth/register`
                        2. **Login** via `POST /api/demo/auth/login` to receive a Bearer token
                        3. Click **Authorize** (🔒) and enter: `Bearer <your_token>`
                        4. All protected endpoints will now accept your requests
                        
                        ## Roles
                        | Role | Permissions |
                        |------|-------------|
                        | `USER` | View own profile, view user by ID (own only) |
                        | `ADMIN` | Full access to all endpoints including user listing |
                        
                        ## Error Format
                        All errors follow [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457):
                        ```json
                        {
                          "type": "https://api.demo.example.com/errors/validation-failed",
                          "title": "Validation Error",
                          "status": 400,
                          "detail": "One or more fields are invalid",
                          "errors": { "password": "Password must be at least 8 characters" },
                          "timestamp": "2026-04-01T12:00:00"
                        }
                        ```
                        """,
                contact = @Contact(
                        name = "Jhonatan",
                        email = "jhonatan.d.hernandez@gmail.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development"),
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER,
        description = "JWT token obtained from `POST /api/demo/auth/login`. Enter it as: `Bearer <token>`"
)
public class OpenApiConfig {
}
