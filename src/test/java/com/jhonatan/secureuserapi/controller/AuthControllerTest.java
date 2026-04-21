package com.jhonatan.secureuserapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jhonatan.secureuserapi.dto.AuthResponse;
import com.jhonatan.secureuserapi.dto.LoginRequest;
import com.jhonatan.secureuserapi.dto.RegisterRequest;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.exception.CustomAuthenticationException;
import com.jhonatan.secureuserapi.exception.UserAlreadyExistsException;
import com.jhonatan.secureuserapi.model.enums.Role;
import com.jhonatan.secureuserapi.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    // -------------------------------------------------------------------------
    // POST /api/demo/auth/register
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /register - success returns 200 with user data")
    void register_success() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("securepass123")
                .build();

        UserResponse mockResponse = UserResponse.builder()
                .id(1L)
                .username("jhonatan")
                .email("jhonatan@example.com")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .build();

        when(authService.register(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/demo/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value("jhonatan"))
                .andExpect(jsonPath("$.email").value("jhonatan@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /register - blank username returns 400")
    void register_blankUsername_returns400() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("")
                .email("jhonatan@example.com")
                .password("securepass123")
                .build();

        mockMvc.perform(post("/api/demo/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.username").exists());
    }

    @Test
    @DisplayName("POST /register - invalid email returns 400")
    void register_invalidEmail_returns400() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("not-an-email")
                .password("securepass123")
                .build();

        mockMvc.perform(post("/api/demo/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    @DisplayName("POST /register - short password returns 400")
    void register_shortPassword_returns400() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("123")
                .build();

        mockMvc.perform(post("/api/demo/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    @DisplayName("POST /register - duplicate user returns 409")
    void register_duplicateUser_returns409() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("securepass123")
                .build();

        when(authService.register(any()))
                .thenThrow(new UserAlreadyExistsException("Username already in use"));

        mockMvc.perform(post("/api/demo/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflict"));
    }

    // -------------------------------------------------------------------------
    // POST /api/demo/auth/login
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /login - success returns 200 with token")
    void login_success() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("jhonatan")
                .password("securepass123")
                .build();

        AuthResponse mockResponse = AuthResponse.builder()
                .token("eyJhbGciOiJIUzI1NiJ9.mock.token")
                .build();

        when(authService.login(any())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/demo/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @DisplayName("POST /login - invalid credentials returns 401")
    void login_invalidCredentials_returns401() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("jhonatan")
                .password("wrongpassword")
                .build();

        when(authService.login(any()))
                .thenThrow(new CustomAuthenticationException("Invalid credentials"));

        mockMvc.perform(post("/api/demo/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Authentication Failed"));
    }

    @Test
    @DisplayName("POST /login - blank fields returns 400")
    void login_blankFields_returns400() throws Exception {
        LoginRequest request = LoginRequest.builder()
                .username("")
                .password("")
                .build();

        mockMvc.perform(post("/api/demo/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }
}
