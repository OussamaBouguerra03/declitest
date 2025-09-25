package com.decliquiz.decliquiz.service;

import com.decliquiz.decliquiz.entity.RefreshToken;
import com.decliquiz.decliquiz.entity.User;
import com.decliquiz.decliquiz.repository.RefreshTokenRepository;
import com.decliquiz.decliquiz.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        refreshTokenRepository.deleteAllByUserId(userId);

        String token;
        do {
            token = UUID.randomUUID().toString();
        } while (refreshTokenRepository.existsByToken(token));

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setToken(token);

        return refreshTokenRepository.save(refreshToken);
    }


    public boolean verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            return false;
        }
        return true;
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    public void deleteByUserId(Long userId) {
        Optional<RefreshToken> tokenOpt = refreshTokenRepository.findByUserId(userId);

        if (tokenOpt.isPresent()) {
            refreshTokenRepository.delete(tokenOpt.get());
        } else {
            // Optionnel : log ou rien
            System.out.println("No refresh token found for user with id " + userId);
        }
    }

    public void deleteByToken(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);
        refreshToken.ifPresent(refreshTokenRepository::delete);
    }

}
