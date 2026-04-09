package com.inspector.service.auth;

import com.inspector.domain.model.RefreshToken;
import com.inspector.domain.model.User;

import java.util.Optional;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(User user, String ipAddress, String deviceInfo);
    Optional<RefreshToken> findByToken(String token);
    RefreshToken verifyExpiration(RefreshToken token);
    void revokeToken(String token);
    void revokeAllUserTokens(User user);
}
