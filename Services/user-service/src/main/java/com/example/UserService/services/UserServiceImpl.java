package com.example.UserService.services;

import com.example.UserService.Exceptions.DuplicateEmailException;
import com.example.UserService.Exceptions.UserNotFoundException;
import com.example.UserService.dto.UserCreateRequest;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.dto.UserUpdateRequest;
import com.example.UserService.model.User;
import com.example.UserService.model.UserActivity;
import com.example.UserService.repository.UserActivityRepository;
import com.example.UserService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserActivityRepository activityRepository;
    private final KeycloakService keycloakService;

    // ================= ADMIN CREATE =================

    @Override
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public UserResponse createUser(UserCreateRequest request, String createdBy) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .userType(request.getUserType())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .build();

        return UserResponse.fromEntity(userRepository.save(user));
    }

    // ================= GET CURRENT USER (AUTO PROVISION) =================

    @Override
    public UserResponse getCurrentUser() {

        String keycloakId = keycloakService.getCurrentUserId();

        User user = userRepository.findByKeycloakId(keycloakId)
                .orElseGet(this::provisionUser);

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return UserResponse.fromEntity(user);
    }

    private User provisionUser() {

        String keycloakId = keycloakService.getCurrentUserId();
        String email = keycloakService.getCurrentUserEmail();
        String firstName = keycloakService.getCurrentUserFirstName();
        String lastName = keycloakService.getCurrentUserLastName();
        User.UserType userType = keycloakService.extractUserType();

        log.info("Provisioning new user from Keycloak: {}", email);

        User user = User.builder()
                .keycloakId(keycloakId)
                .email(email)
                .username(email)
                .firstName(firstName != null ? firstName : "Unknown")
                .lastName(lastName != null ? lastName : "Unknown")
                .userType(userType)
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .lastLoginAt(LocalDateTime.now())
                .build();

        return userRepository.save(user);
    }

    // ================= GET BY ID =================

    @Override
    public UserResponse getUserById(String id) {

        UUID userId = UUID.fromString(id);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        return UserResponse.fromEntity(user);
    }

    // ================= UPDATE USER =================

    @Override
    public UserResponse updateUser(String id, UserUpdateRequest request) {

        UUID userId = UUID.fromString(id);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {

            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateEmailException("Email already exists: " + request.getEmail());
            }

            user.setEmail(request.getEmail());
        }

        return UserResponse.fromEntity(userRepository.save(user));
    }

    // ================= DELETE USER =================

    @Override
    public void deleteUser(String id, String deletedBy) {

        UUID userId = UUID.fromString(id);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + id));

        if (user.getUserType() == User.UserType.ROOT_ADMIN) {
            throw new IllegalArgumentException("ROOT_ADMIN cannot be deleted");
        }

        user.setEnabled(false);
        userRepository.save(user);
    }

    // ================= SEARCH & PAGINATION =================

    @Override
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::fromEntity);
    }

    @Override
    public Page<UserResponse> searchUsers(String query, Pageable pageable) {
        return userRepository.searchUsers(query, pageable).map(UserResponse::fromEntity);
    }

    @Override
    public Page<UserResponse> getUsersByType(User.UserType userType, Pageable pageable) {
        return userRepository.findByUserType(userType, pageable).map(UserResponse::fromEntity);
    }

    // ================= TRACK LOGIN =================

    @Override
    public void trackLogin(String userId, String ipAddress, String userAgent) {

        UUID uuid = UUID.fromString(userId);

        User user = userRepository.findById(uuid)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        UserActivity activity = UserActivity.builder()
                .user(user)
                .activityType(UserActivity.ActivityType.LOGIN)
                .description("User logged in")
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .activityTime(LocalDateTime.now())
                .build();

        activityRepository.save(activity);
    }
}