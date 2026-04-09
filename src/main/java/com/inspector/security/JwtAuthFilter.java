package com.inspector.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inspector.service.auth.JwtService;
import com.inspector.util.MdcUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        try {
            // Trace ID for every request
            MdcUtils.setTraceId(UUID.randomUUID().toString());

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            jwt = authHeader.substring(7);
            userEmail = jwtService.extractUsername(jwt);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // Set User ID in MDC for logging
                    MdcUtils.setUserId(userEmail);
                }
            }

            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            log.error("JWT Authentication failed: {}", ex.getMessage(), ex);   // ← Added full stack trace
            handleAuthenticationError(response, ex);

        } finally {
            MdcUtils.clear();
        }
    }

    private void handleAuthenticationError(HttpServletResponse response, Exception ex) throws IOException {
        try {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);

            ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                    ex.getMessage() != null ? ex.getMessage() : "Invalid or expired JWT token");
            problemDetail.setTitle("Unauthorized");
            problemDetail.setProperty("timestamp", Instant.now());

            objectMapper.writeValue(response.getOutputStream(), problemDetail);
        } catch (Exception e) {
            // Last resort fallback
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            log.error("Failed to write error response", e);
        }
    }}
