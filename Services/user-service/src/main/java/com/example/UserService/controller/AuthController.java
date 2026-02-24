package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.response.LoginResponse;
import com.example.UserService.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Handle user login (called after Keycloak authentication)")
    public ResponseEntity<ApiResponse<LoginResponse>> handleLogin(
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest request) {

        String keycloakUserId = jwt.getSubject();
        log.info("Processing login for Keycloak user: {}", keycloakUserId);

        LoginResponse response = authService.handleLogin(keycloakUserId, request);

        // Add tokens from JWT
        response.setAccessToken(jwt.getTokenValue());
        response.setExpiresIn(jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/logout")
    @Operation(summary = "Handle user logout")
    public ResponseEntity<ApiResponse<Void>> handleLogout(
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest request) {

        String keycloakUserId = jwt.getSubject();
        log.info("Processing logout for Keycloak user: {}", keycloakUserId);

        // Logout logic (would invalidate tokens in Keycloak)
        // For now, just log the event

        return ResponseEntity.ok(ApiResponse.success("Logout successful", null));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(
            @AuthenticationPrincipal Jwt jwt,
            HttpServletRequest request) {

        String keycloakUserId = jwt.getSubject();
        log.info("Refreshing token for Keycloak user: {}", keycloakUserId);

        LoginResponse response = authService.handleLogin(keycloakUserId, request);
        response.setAccessToken(jwt.getTokenValue());
        response.setExpiresIn(jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());

        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }
}