package com.tech.wixblog.identity.auth.repository;

import com.tech.wixblog.identity.auth.domain.RefreshToken;
import com.tech.wixblog.identity.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken (String token);

    @Modifying
    int deleteByUser (User user);
}