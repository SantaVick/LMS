package com.example.UserService.services;

import com.example.UserService.model.User;
import com.example.UserService.dto.UserCreateRequest;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakService {

    private final Keycloak keycloak;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.client-id}")
    private String clientId;

    // ================== Admin operations ==================

    public String createUser(UserCreateRequest request) {
        UsersResource usersResource = getUsersResource();

        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmailVerified(true);

        // Set credentials
        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(request.getPassword());
        credential.setTemporary(false);
        user.setCredentials(Collections.singletonList(credential));

        Response response = usersResource.create(user);

        if (response.getStatus() != 201) {
            throw new RuntimeException("Failed to create user in Keycloak");
        }

        String userId = response.getLocation().getPath()
                .replaceAll(".*/([^/]+)$", "$1");

        assignRole(userId, request.getUserType().name());

        log.info("User created in Keycloak with ID: {}", userId);
        return userId;
    }

    private void assignRole(String userId, String roleName) {
        UserResource userResource = getUserResource(userId);
        RealmResource realmResource = getRealmResource();

        // Assign realm role
        RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
        userResource.roles().realmLevel().add(Collections.singletonList(role));

        // Assign client role
        RoleRepresentation clientRole = realmResource.clients()
                .get(getClientUuid())
                .roles()
                .get(roleName.toLowerCase())
                .toRepresentation();

        userResource.roles().clientLevel(getClientUuid())
                .add(Collections.singletonList(clientRole));
    }

    public void updateUserEmail(String keycloakId, String email) {
        UserResource userResource = getUserResource(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEmail(email);
        userResource.update(user);
    }

    public void deactivateUser(String keycloakId) {
        UserResource userResource = getUserResource(keycloakId);
        UserRepresentation user = userResource.toRepresentation();
        user.setEnabled(false);
        userResource.update(user);
    }

    // ================== JWT-based info for logged-in users ==================

    public String getCurrentUserEmail() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("email");
    }

    public String getCurrentUserId() {
        Jwt jwt = getJwt();
        return jwt.getSubject();
    }

    public String getCurrentUserFirstName() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("given_name");
    }

    public String getCurrentUserLastName() {
        Jwt jwt = getJwt();
        return jwt.getClaimAsString("family_name");
    }

    public User.UserType extractUserType() {
        Jwt jwt = getJwt();
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");

        if (realmAccess == null) return User.UserType.STUDENT;

        List<String> roles = (List<String>) realmAccess.get("roles");
        if (roles.contains("ROOT_ADMIN")) return User.UserType.ROOT_ADMIN;
        if (roles.contains("ADMIN")) return User.UserType.ADMIN;
        if (roles.contains("INSTRUCTOR")) return User.UserType.INSTRUCTOR;
        return User.UserType.STUDENT;
    }

    private Jwt getJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new IllegalStateException("Unable to retrieve current user JWT");
    }

    // ================== Helpers ==================

    private UsersResource getUsersResource() {
        return getRealmResource().users();
    }

    private UserResource getUserResource(String userId) {
        return getUsersResource().get(userId);
    }

    private RealmResource getRealmResource() {
        return keycloak.realm(realm);
    }

    private String getClientUuid() {
        return getRealmResource().clients()
                .findByClientId(clientId)
                .get(0)
                .getId();
    }
}