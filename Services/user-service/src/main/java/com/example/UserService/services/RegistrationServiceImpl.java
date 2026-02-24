package com.example.UserService.services;

import com.example.UserService.Exceptions.DuplicateEmailException;
import com.example.UserService.Exceptions.UnauthorizedAccessException;
import com.example.UserService.config.SecurityUtils;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.model.User;
import com.example.UserService.model.UserActivity;
import com.example.UserService.dto.UserCreateRequest;
import com.example.UserService.repository.UserActivityRepository;
import com.example.UserService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class RegistrationServiceImpl implements RegistrationService {

    private final UserRepository userRepository;
    private final KeycloakService keycloakService;
    private final SecurityUtils securityUtils;
    private final UserActivityRepository activityRepository;

    @Override
    public UserResponse registerStudent(UserCreateRequest request) {
        log.info("Registering new student: {}", request.getEmail());

        // Validate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }

        // Set user type to STUDENT
        request.setUserType(User.UserType.STUDENT);

        // Create in Keycloak
        String keycloakId = keycloakService.createUser(request);

        // Create in local database
        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .userType(User.UserType.STUDENT)
                .keycloakId(keycloakId)
                .build();

        User savedUser = userRepository.save(user);

        // Log registration activity
        logRegistrationActivity(savedUser, "STUDENT_REGISTRATION");

        log.info("Student registered successfully: {}", savedUser.getId());
        return UserResponse.fromEntity(savedUser);
    }

    @Override
    public UserResponse registerInstructor(UserCreateRequest request, String createdByAdminId) {
        log.info("Admin {} registering new instructor: {}", createdByAdminId, request.getEmail());

        UUID adminId = UUID.fromString(createdByAdminId);

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("Admin not found"));

        if (admin.getUserType() != User.UserType.ADMIN &&
                admin.getUserType() != User.UserType.ROOT_ADMIN) {
            throw new UnauthorizedAccessException("Only ADMIN can register instructors");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }

        request.setUserType(User.UserType.INSTRUCTOR);

        String keycloakId = keycloakService.createUser(request);

        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .userType(User.UserType.INSTRUCTOR)
                .keycloakId(keycloakId)
                .build();

        User savedUser = userRepository.save(user);
        logRegistrationActivity(savedUser, "INSTRUCTOR_REGISTRATION_BY_ADMIN");

        return UserResponse.fromEntity(savedUser);
    }

    @Override
    public UserResponse registerAdmin(UserCreateRequest request, String createdByRootAdminId) {
        log.info("Root Admin {} registering new admin: {}", createdByRootAdminId, request.getEmail());

        UUID rootAdminId = UUID.fromString(createdByRootAdminId);

        User rootAdmin = userRepository.findById(rootAdminId)
                .orElseThrow(() -> new IllegalArgumentException("Root Admin not found"));

        if (rootAdmin.getUserType() != User.UserType.ROOT_ADMIN) {
            throw new UnauthorizedAccessException("Only ROOT_ADMIN can register admins");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }

        request.setUserType(User.UserType.ADMIN);

        String keycloakId = keycloakService.createUser(request);

        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .userType(User.UserType.ADMIN)
                .keycloakId(keycloakId)
                .build();

        User savedUser = userRepository.save(user);
        logRegistrationActivity(savedUser, "ADMIN_REGISTRATION_BY_ROOT_ADMIN");

        return UserResponse.fromEntity(savedUser);
    }


    private void logRegistrationActivity(User user, String activityType) {
        UserActivity activity = UserActivity.builder()
                .user(user)
                .activityType(UserActivity.ActivityType.valueOf(activityType))
                .description("User registered as " + user.getUserType())
                .activityTime(LocalDateTime.now())
                .build();

        activityRepository.save(activity);
    }

    @Override
    public void approveInstructorRegistration(String instructorId, String approvedByAdminId) {
        // Implementation for approving instructor applications
        // Would update status, send notification, etc.
    }

    @Override
    public void rejectInstructorRegistration(String instructorId, String rejectedByAdminId, String reason) {
        // Implementation for rejecting instructor applications
    }
}
