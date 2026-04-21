package com.jhonatan.secureuserapi.controller;

import com.jhonatan.secureuserapi.dto.PageResponse;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.exception.UserNotFoundException;
import com.jhonatan.secureuserapi.model.enums.Role;
import com.jhonatan.secureuserapi.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserResponse mockUser(Long id, String username, Role role) {
        return UserResponse.builder()
                .id(id)
                .username(username)
                .email(username + "@example.com")
                .role(role)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // -------------------------------------------------------------------------
    // GET /api/demo/users  (ADMIN only)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /users - unauthenticated returns 401")
    void getUsers_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/demo/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /users - USER role returns 403")
    @WithMockUser(roles = "USER")
    void getUsers_userRole_returns403() throws Exception {
        mockMvc.perform(get("/api/demo/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /users - ADMIN role returns 200 with page")
    @WithMockUser(roles = "ADMIN")
    void getUsers_adminRole_returns200() throws Exception {
        PageResponse<UserResponse> mockPage = new PageResponse<>(
                List.of(mockUser(1L, "jhonatan", Role.USER)),
                0, 10, 1L, 1
        );
        when(userService.getUsers(anyInt(), anyInt())).thenReturn(mockPage);

        mockMvc.perform(get("/api/demo/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].username").value("jhonatan"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    // -------------------------------------------------------------------------
    // GET /api/demo/users/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /users/{id} - unauthenticated returns 401")
    void getUserById_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/demo/users/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /users/{id} - ADMIN can access any user")
    @WithMockUser(roles = "ADMIN")
    void getUserById_adminRole_returns200() throws Exception {
        when(userService.getUserById(anyLong())).thenReturn(mockUser(2L, "otheruser", Role.USER));

        mockMvc.perform(get("/api/demo/users/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.username").value("otheruser"));
    }

    @Test
    @DisplayName("GET /users/{id} - not found returns 404")
    @WithMockUser(roles = "ADMIN")
    void getUserById_notFound_returns404() throws Exception {
        when(userService.getUserById(anyLong()))
                .thenThrow(new UserNotFoundException("User not found with ID: 99"));

        mockMvc.perform(get("/api/demo/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    // -------------------------------------------------------------------------
    // GET /api/demo/users/profile
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /users/profile - unauthenticated returns 401")
    void getProfile_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/demo/users/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /users/profile - authenticated returns own profile")
    @WithMockUser(username = "jhonatan", roles = "USER")
    void getProfile_authenticated_returns200() throws Exception {
        when(userService.getCurrentUser()).thenReturn(mockUser(1L, "jhonatan", Role.USER));

        mockMvc.perform(get("/api/demo/users/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("jhonatan"))
                .andExpect(jsonPath("$.role").value("USER"));
    }
}
