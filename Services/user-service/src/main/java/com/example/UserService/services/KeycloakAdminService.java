package com.example.UserService.services;

import com.example.UserService.model.UserType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.UserRepresentation;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakAdminService {

    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    public String createUserInKeycloak(String username, String email, String firstName,
                                       String lastName, String password, UserType userType) {

        RealmResource realmResource = keycloak.realm(realm);
        UsersResource usersResource = realmResource.users();

        // Create user representation
        UserRepresentation user = new UserRepresentation();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEnabled(true);
        user.setEmailVerified(false);

        // Set credentials
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(true); // User must change password on first login
        user.setCredentials(List.of(credential));

        // Create user in Keycloak
        Response response = usersResource.create(user);

        if (response.getStatus() == 201) {
            String userId = extractUserId(response);

            // Assign realm role based on user type
            assignRealmRole(userId, userType);

            // Assign client roles if needed
            assignClientRoles(userId, userType);

            log.info("User created in Keycloak: {}", username);
            return userId;
        } else {
            log.error("Failed to create user in Keycloak: {}", response.getStatusInfo());
            throw new RuntimeException("Failed to create user in Keycloak");
        }
    }

    private void assignRealmRole(String userId, UserType userType) {
        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(userId);

        // Get realm role based on user type
        String realmRoleName = getRealmRoleName(userType);
        var realmRole = realmResource.roles().get(realmRoleName).toRepresentation();

        // Assign realm role
        userResource.roles().realmLevel().add(List.of(realmRole));
    }

    private void assignClientRoles(String userId, UserType userType) {
        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(userId);

        // Get client resource
        var clientResource = realmResource.clients().get(clientId);

        // Assign client roles based on user type
        List<String> clientRoles = getClientRolesForUserType(userType);
        for (String roleName : clientRoles) {
            var clientRole = clientResource.roles().get(roleName).toRepresentation();
            userResource.roles().clientLevel(clientId).add(List.of(clientRole));
        }
    }

    private String getRealmRoleName(UserType userType) {
        return switch (userType) {
            case ROOT_ADMIN -> "root-admin";
            case ADMIN -> "admin";
            case INSTRUCTOR -> "instructor";
            case STUDENT -> "student";
        };
    }

    private List<String> getClientRolesForUserType(UserType userType) {
        return switch (userType) {
            case ROOT_ADMIN -> List.of("user-management", "system-config", "audit-logs");
            case ADMIN -> List.of("user-management", "course-management");
            case INSTRUCTOR -> List.of("course-management");
            case STUDENT -> List.of("course-access");
        };
    }


    public void deleteUserFromKeycloak(String keycloakId) {
        RealmResource realmResource = keycloak.realm(realm);
        realmResource.users().delete(keycloakId);
        log.info("User deleted from Keycloak: {}", keycloakId);
    }

    public void disableUserInKeycloak(String keycloakId) {
        RealmResource realmResource = keycloak.realm(realm);
        UserResource userResource = realmResource.users().get(keycloakId);

        UserRepresentation user = userResource.toRepresentation();
        user.setEnabled(false);
        userResource.update(user);

        log.info("User disabled in Keycloak: {}", keycloakId);
    }

    private String extractUserId(Response response) {
        String location = response.getLocation().getPath();
        return location.substring(location.lastIndexOf('/') + 1);
    }
}