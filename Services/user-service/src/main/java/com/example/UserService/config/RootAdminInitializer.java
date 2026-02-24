package com.example.UserService.config;

import com.example.UserService.model.User;
import com.example.UserService.model.UserPreference;
import com.example.UserService.model.UserProfile;
import com.example.UserService.repository.UserPreferenceRepository;
import com.example.UserService.repository.UserProfileRepository;
import com.example.UserService.repository.UserRepository;
import com.example.UserService.services.KeycloakService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RootAdminInitializer {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final KeycloakService keycloakService;

    @Value("${app.root-admin.email}")
    private String rootAdminEmail;

    @Value("${app.root-admin.username}")
    private String rootAdminUsername;

    @Value("${app.root-admin.firstName}")
    private String rootAdminFirstName;

    @Value("${app.root-admin.lastName}")
    private String rootAdminLastName;

    @PostConstruct
    @Transactional
    public void initRootAdmin() {
        if (userRepository.findByEmail(rootAdminEmail).isEmpty()) {
            log.info("Creating ROOT_ADMIN user...");

            // This would typically create the user in Keycloak first
            // For now, we'll create a local user without Keycloak ID


            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            String hashedPassword = encoder.encode("admin123");

            User rootAdmin = User.builder()
                    .email("admin@example.com")
                    .username("admin")
                    .firstName("System")
                    .lastName("Administrator")
                    .userType(User.UserType.ROOT_ADMIN)
                    .keycloakId("root-admin-system")
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .enabled(true)
                    .password(hashedPassword) // ✅ must not be nul
                    .build();

            userRepository.save(rootAdmin);


            User savedUser = userRepository.save(rootAdmin);

            // Create profile
            UserProfile profile = UserProfile.builder()
                    .user(savedUser)
                    .bio("System Administrator")
                    .timezone("UTC")
                    .language("en")
                    .build();
            profileRepository.save(profile);

            // Create preferences
            UserPreference preference = UserPreference.builder()
                    .user(savedUser)
                    .emailNotifications(true)
                    .pushNotifications(true)
                    .inAppNotifications(true)
                    .profilePublic(false)
                    .showEmailPublic(false)
                    .build();
            preferenceRepository.save(preference);

            log.info("ROOT_ADMIN user created successfully");
        } else {
            log.info("ROOT_ADMIN user already exists");
        }
    }
}