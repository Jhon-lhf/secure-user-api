package com.jhonatan.secureuserapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

// This entity stores refresh tokens in the database.
// Unlike JWT access tokens (which are stateless and self-contained),
// refresh tokens are stored so we can invalidate them individually —
// for example on logout or if the account is compromised.
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The actual token string sent to the client
    @Column(nullable = false, unique = true)
    private String token;

    // When this refresh token stops being valid
    @Column(nullable = false)
    private Instant expiresAt;

    // Each user has at most one active refresh token
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
}
