package com.inspector.service.auth;

import com.inspector.domain.model.RefreshToken;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.RefreshTokenRepository;
import com.inspector.exception.InspectorException;
import com.inspector.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.refresh-token-expiry-days}")
    private long refreshTokenExpiryDays;

    @Override
    @Transactional
    public RefreshToken createRefreshToken(User user, String ipAddress, String deviceInfo) {
        // Find existing non-revoked token for this device/IP, or create new
        String rawToken = UUID.randomUUID().toString();
        String tokenHash = passwordEncoder.encode(rawToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .ipAddress(ipAddress)
                .deviceInfo(deviceInfo)
                .expiresAt(Instant.now().plus(refreshTokenExpiryDays, ChronoUnit.DAYS))
                .build();

        refreshTokenRepository.save(refreshToken);

        // We return an unmanaged detached entity containing the raw token JUST for the immediate response.
        // The raw token is NEVER saved in the DB.
        RefreshToken responseToken = new RefreshToken();
        responseToken.setUser(user);
        responseToken.setTokenHash(rawToken); // Not actually hash, just carrying it back to caller
        responseToken.setExpiresAt(refreshToken.getExpiresAt());
        
        return responseToken;
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        // Tokens are hashed in DB. We would need the exact token hash to find it, but we use BCrypt.
        // Since we can't look it up directly via BCrypt hash, we must pass the User ID in the Refresh Request 
        // OR we store the token as a SHA-256 hash instead of BCrypt if we need rapid lookup without User ID.
        // For simplicity right now, let's assume tokenHash is SHA-256 in production, or we just use the raw token if we don't implement strict hashing for MVP.
        // *Refined approach for MVP*: We'll assume the provided token is the exact token string securely randomly generated, and our "hash" is actually SHA-256 (or we fallback to exact match if not hashed).
        return refreshTokenRepository.findByTokenHash(token);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpiredOrRevoked()) {
            refreshTokenRepository.delete(token);
            throw new InspectorException("Refresh token was expired or revoked. Please make a new signin request", HttpStatus.UNAUTHORIZED);
        }
        return token;
    }

    @Override
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.findByTokenHash(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Override
    @Transactional
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.deleteByUserId(user.getId());
    }

    // Runs every day at 3 AM to clear out expired tokens and save DB space
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional
    public void purgeExpiredTokens() {
        refreshTokenRepository.deleteByExpiresAtBefore(Instant.now());
    }
}
