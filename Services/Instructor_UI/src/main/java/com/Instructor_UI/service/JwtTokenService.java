package com.Instructor_UI.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class JwtTokenService {

    public String extractUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken token) {
            if (token.getPrincipal() instanceof OidcUser oidcUser) {
                return oidcUser.getSubject();
            }
        }
        return null;
    }

    public String extractUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken token) {
            if (token.getPrincipal() instanceof OidcUser oidcUser) {
                return oidcUser.getPreferredUsername();
            }
        }
        return null;
    }

    public String extractEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken token) {
            if (token.getPrincipal() instanceof OidcUser oidcUser) {
                return oidcUser.getEmail();
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken token) {
            if (token.getPrincipal() instanceof OidcUser oidcUser) {
                Map<String, Object> realmAccess = oidcUser.getClaim("realm_access");
                if (realmAccess != null) {
                    return (List<String>) realmAccess.get("roles");
                }
            }
        }
        return List.of();
    }

    public boolean hasRole(String role) {
        List<String> roles = extractRoles();
        return roles.contains(role);
    }

}