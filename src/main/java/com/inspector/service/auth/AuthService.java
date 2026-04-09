package com.inspector.service.auth;

import com.inspector.api.dto.request.LoginRequest;
import com.inspector.api.dto.request.RegisterRequest;
import com.inspector.api.dto.response.AuthResponse;
import com.inspector.domain.model.RefreshToken;
import com.inspector.domain.model.Subscription;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.SubscriptionRepository;
import com.inspector.domain.repository.UserRepository;
import com.inspector.exception.InspectorException;
import com.inspector.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public AuthResponse register(RegisterRequest request, String ipAddress, String deviceInfo) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new InspectorException("Email already in use", HttpStatus.CONFLICT);
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        
        userRepository.save(user);

        // Provision FREE tier subscription automatically
        Subscription subscription = Subscription.builder()
                .user(user)
                .build();
        subscriptionRepository.save(subscription);

        return generateAuthResponse(user, ipAddress, deviceInfo);
    }

    public AuthResponse login(LoginRequest request, String ipAddress, String deviceInfo) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getEmail()));

        // In a real app we might update lastLoginAt here

        return generateAuthResponse(user, ipAddress, deviceInfo);
    }

    public AuthResponse refreshToken(String requestRefreshToken, String ipAddress, String deviceInfo) {
        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    // Revoke the old refresh token as it has been used (Rotation)
                    refreshTokenService.revokeToken(requestRefreshToken);
                    // generate new response with a fresh refresh token
                    return generateAuthResponse(user, ipAddress, deviceInfo);
                })
                .orElseThrow(() -> new InspectorException("Refresh token is not in database!", HttpStatus.UNAUTHORIZED));
    }
    
    public void logout(String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }

    private AuthResponse generateAuthResponse(User user, String ipAddress, String deviceInfo) {
        String jwtToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user, ipAddress, deviceInfo);

        return AuthResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken.getTokenHash()) // Raw token passed back temporarily inside tokenHash property
                .user(AuthResponse.UserDto.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .firstName(user.getFirstName())
                        .lastName(user.getLastName())
                        .role(user.getRole().name())
                        .build())
                .build();
    }
}
