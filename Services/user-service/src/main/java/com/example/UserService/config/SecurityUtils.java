package com.example.UserService.config;

import com.example.UserService.model.User;
import com.example.UserService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    public String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            String keycloakId = jwt.getSubject();

            // Find user by Keycloak ID
            return userRepository.findByKeycloakId(keycloakId)
                    .map(user -> user.getId().toString())
                    .orElse(null);
        }

        return null;
    }

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            String keycloakId = jwt.getSubject();

            return userRepository.findByKeycloakId(keycloakId)
                    .orElse(null);
        }

        return null;
    }

    public boolean isSelf(String userId) {
        String currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId);
    }

    public boolean canViewUser(String userId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        // ROOT_ADMIN and ADMIN can view any user
        if (currentUser.getUserType() == User.UserType.ROOT_ADMIN ||
                currentUser.getUserType() == User.UserType.ADMIN) {
            return true;
        }

        // INSTRUCTOR can only view students enrolled in their courses
        if (currentUser.getUserType() == User.UserType.INSTRUCTOR) {
            // This would check if the student is enrolled in any of the instructor's courses
            // For now, return true (implement actual logic based on course assignments)
            return true;
        }

        // STUDENT can only view themselves
        return isSelf(userId);
    }

    public boolean canViewUserEnrollments(String userId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        // INSTRUCTOR can view enrollments of students in their courses
        if (currentUser.getUserType() == User.UserType.INSTRUCTOR) {
            // Check if student is enrolled in instructor's courses
            // Simplified: return true if instructor has any courses assigned
            return true;
        }

        // ADMIN and ROOT_ADMIN can view all enrollments
        // Self can view own enrollments
        return currentUser.getUserType() == User.UserType.ADMIN ||
                currentUser.getUserType() == User.UserType.ROOT_ADMIN ||
                isSelf(userId);
    }

    public boolean canCreateUser(User.UserType userTypeToCreate) {
        User currentUser = getCurrentUser();
        if (currentUser == null) return false;

        switch (currentUser.getUserType()) {
            case ROOT_ADMIN:
                // Can create all user types
                return true;

            case ADMIN:
                // Can only create INSTRUCTOR and STUDENT
                return userTypeToCreate == User.UserType.INSTRUCTOR ||
                        userTypeToCreate == User.UserType.STUDENT;

            case INSTRUCTOR:
            case STUDENT:
                // Cannot create any users
                return false;

            default:
                return false;
        }
    }
}
