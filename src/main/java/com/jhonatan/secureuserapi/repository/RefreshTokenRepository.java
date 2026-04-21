package com.jhonatan.secureuserapi.repository;

import com.jhonatan.secureuserapi.model.RefreshToken;
import com.jhonatan.secureuserapi.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
}
