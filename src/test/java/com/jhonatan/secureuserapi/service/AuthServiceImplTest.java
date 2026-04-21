package com.jhonatan.secureuserapi.service;

import com.jhonatan.secureuserapi.dto.AuthResponse;
import com.jhonatan.secureuserapi.dto.LoginRequest;
import com.jhonatan.secureuserapi.dto.RegisterRequest;
import com.jhonatan.secureuserapi.dto.UserResponse;
import com.jhonatan.secureuserapi.exception.CustomAuthenticationException;
import com.jhonatan.secureuserapi.exception.UserAlreadyExistsException;
import com.jhonatan.secureuserapi.model.User;
import com.jhonatan.secureuserapi.model.enums.Role;
import com.jhonatan.secureuserapi.repository.UserRepository;
import com.jhonatan.secureuserapi.security.CustomUserDetails;
import com.jhonatan.secureuserapi.security.JwtService;
import com.jhonatan.secureuserapi.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    private User buildUser() {
        return User.builder()
                .id(1L)
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("encoded_pass")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // -------------------------------------------------------------------------
    // register()
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("register - success returns UserResponse")
    void register_success() {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("securepass123")
                .build();

        when(userRepository.existsByUsername("jhonatan")).thenReturn(false);
        when(userRepository.existsByEmail("jhonatan@example.com")).thenReturn(false);
        when(passwordEncoder.encode("securepass123")).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenReturn(buildUser());

        UserResponse response = authService.register(request);

        assertThat(response.getUsername()).isEqualTo("jhonatan");
        assertThat(response.getEmail()).isEqualTo("jhonatan@example.com");
        assertThat(response.getRole()).isEqualTo(Role.USER);
        verify(passwordEncoder).encode("securepass123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("register - duplicate username throws UserAlreadyExistsException")
    void register_duplicateUsername_throwsException() {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("securepass123")
                .build();

        when(userRepository.existsByUsername("jhonatan")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("jhonatan");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register - duplicate email throws UserAlreadyExistsException")
    void register_duplicateEmail_throwsException() {
        RegisterRequest request = RegisterRequest.builder()
                .username("jhonatan")
                .email("jhonatan@example.com")
                .password("securepass123")
                .build();

        when(userRepository.existsByUsername("jhonatan")).thenReturn(false);
        when(userRepository.existsByEmail("jhonatan@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(UserAlreadyExistsException.class);

        verify(userRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // login()
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("login - valid credentials returns token")
    void login_validCredentials_returnsToken() {
        LoginRequest request = LoginRequest.builder()
                .username("jhonatan")
                .password("securepass123")
                .build();

        User user = buildUser();
        CustomUserDetails userDetails = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(authToken);
        when(jwtService.generateToken(userDetails)).thenReturn("mocked.jwt.token");

        AuthResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("mocked.jwt.token");
    }

    @Test
    @DisplayName("login - bad credentials throws CustomAuthenticationException")
    void login_badCredentials_throwsException() {
        LoginRequest request = LoginRequest.builder()
                .username("jhonatan")
                .password("wrongpass")
                .build();

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(CustomAuthenticationException.class)
                .hasMessage("Invalid credentials");
    }

    @Test
    @DisplayName("login - does not leak whether user exists")
    void login_doesNotLeakUserExistence() {
        // Both "user not found" and "bad password" should throw the same exception
        LoginRequest request = LoginRequest.builder()
                .username("nonexistent")
                .password("anypass")
                .build();

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(CustomAuthenticationException.class)
                .hasMessage("Invalid credentials");

        // Ensure we never called existsByUsername — no pre-check
        verify(userRepository, never()).existsByUsername(any());
    }
}
