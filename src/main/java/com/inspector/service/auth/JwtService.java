package com.inspector.service.auth;

import com.inspector.domain.model.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {
    String extractUsername(String token);
    String generateToken(User user);
    String generateToken(java.util.Map<String, Object> extraClaims, User user);
    boolean isTokenValid(String token, UserDetails userDetails);
}
