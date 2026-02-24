package com.example.UserService.services;


import com.example.UserService.model.User;
import com.example.UserService.repository.UserRepository;
import com.example.UserService.response.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final KeycloakService keycloakService;
    private final UserService userService;

    @Override
    public LoginResponse handleLogin(String keycloakUserId, HttpServletRequest request) {
        log.info("Handling login for Keycloak user: {}", keycloakUserId);

        // Check if user exists in our database
        User user = userRepository.findByKeycloakId(keycloakUserId)
                .orElseGet(() -> {
                    log.info("New user logging in for first time, syncing from Keycloak");
                    return syncUserFromKeycloak(keycloakUserId);
                });

        // Update last login time
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // Track login activity
        userService.trackLogin(user.getId().toString(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent"));

        // Build response
        return LoginResponse.builder()
                .userId(user.getId().toString())
                .email(user.getEmail())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .userType(user.getUserType())
                .isFirstLogin(user.getCreatedAt().isAfter(LocalDateTime.now().minusMinutes(5)))
                .build();
    }

    @Override
    @Transactional
    public User syncUserFromKeycloak(String keycloakUserId) {
        try {
            // Fetch user details from Keycloak
            // Note: In production, we'd use Keycloak admin client
            // For now, we'll use the JWT token from security context

            // Determine user type from Keycloak roles
            User.UserType userType = determineUserTypeFromKeycloak(keycloakUserId);

            // In a real implementation, we'd fetch these from Keycloak
            // For now, we'll create a placeholder
            User newUser = User.builder()
                    .keycloakId(keycloakUserId)
                    .email("user@" + keycloakUserId + ".com") // Placeholder
                    .username("user_" + keycloakUserId)
                    .firstName("New")
                    .lastName("User")
                    .userType(userType)
                    .build();

            return userRepository.save(newUser);

        } catch (Exception e) {
            log.error("Error syncing user from Keycloak: {}", keycloakUserId, e);
            throw new RuntimeException("Failed to sync user from Keycloak", e);
        }
    }

    @Override
    public User.UserType determineUserTypeFromKeycloak(String keycloakUserId) {
        // In production, we would:
        // 1. Fetch user roles from Keycloak
        // 2. Map Keycloak roles to our UserType enum
        // 3. Handle role hierarchy

        // For now, let's assume default is STUDENT
        // ROOT_ADMIN and ADMIN would be pre-configured in Keycloak

        // This is a simplified implementation
        // In reality, we'd check Keycloak roles
        if (keycloakUserId.contains("admin")) {
            return User.UserType.ADMIN;
        } else if (keycloakUserId.contains("instructor")) {
            return User.UserType.INSTRUCTOR;
        } else {
            return User.UserType.STUDENT;
        }
    }
}
