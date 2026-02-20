package com.zest.product_service.service;

import com.zest.product_service.model.entity.RefreshToken;
import com.zest.product_service.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    /**
     * Create a new refresh token and revoke any existing active ones
     */
    @Transactional
    public RefreshToken createRefreshToken(String token, String username, Instant expiry) {

        // Revoke existing active tokens (DO NOT DELETE)
        List<RefreshToken> activeTokens =
                refreshTokenRepository.findAllByUsernameAndRevokedFalse(username);

        for (RefreshToken existing : activeTokens) {
            existing.setRevoked(true);
            refreshTokenRepository.save(existing);
        }

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(token);
        refreshToken.setUsername(username);
        refreshToken.setExpiryDate(expiry);
        refreshToken.setRevoked(false);

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Validate refresh token
     */
    @Transactional(readOnly = true)
    public RefreshToken validateRefreshToken(String token) {

        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid refresh token")
                );

        if (refreshToken.isRevoked()) {
            throw new BadCredentialsException("Refresh token revoked");
        }

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired");
        }

        return refreshToken;
    }

    /**
     * Explicitly revoke a refresh token
     */
    @Transactional
    public void revoke(RefreshToken refreshToken) {
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
}
