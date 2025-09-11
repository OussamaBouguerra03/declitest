package com.decliquiz.decliquiz.repository;

import com.decliquiz.decliquiz.entity.RefreshToken;
import com.decliquiz.decliquiz.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
    Optional<RefreshToken> findByUserId(Long userId);
    @Modifying
    @Transactional
    void deleteAllByUserId(Long userId);

    boolean existsByToken(String token);

}
