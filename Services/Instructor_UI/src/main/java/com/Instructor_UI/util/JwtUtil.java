package com.Instructor_UI.util;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class JwtUtil {

    public String extractUserId(OidcUser principal) {
        return principal.getClaimAsString("sub");
    }

    public String extractUsername(OidcUser principal) {
        return principal.getClaimAsString("preferred_username");
    }

    public String extractEmail(OidcUser principal) {
        return principal.getClaimAsString("email");
    }

    public List<String> extractRoles(OidcUser principal) {
        try {
            Map<String, Object> resourceAccess = principal.getClaimAsMap("resource_access");
            if (resourceAccess != null) {
                Map<String, Object> client = (Map<String, Object>) resourceAccess.get("spring-cloud-gateway-client");
                if (client != null) {
                    return (List<String>) client.get("roles");
                }
            }
        } catch (Exception e) {
            // Log warning
        }
        return List.of();
    }

    public boolean hasRole(OidcUser principal, String role) {
        return extractRoles(principal).contains(role);
    }

    public boolean hasAnyRole(OidcUser principal, String... roles) {
        List<String> userRoles = extractRoles(principal);
        for (String role : roles) {
            if (userRoles.contains(role)) {
                return true;
            }
        }
        return false;
    }
}
