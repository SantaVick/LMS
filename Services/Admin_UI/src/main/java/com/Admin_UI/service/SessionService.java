package com.Admin_UI.service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SessionService {

    public void addUserAttributesToModel(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof OAuth2User) {
                OAuth2User oauth2User = (OAuth2User) principal;
                Map<String, Object> attributes = new HashMap<>(oauth2User.getAttributes());

                // Remove sensitive information
                attributes.remove("access_token");
                attributes.remove("refresh_token");
                attributes.remove("id_token");

                model.addAttribute("user", attributes);
            }

            // Add roles
            String roles = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(", "));
            model.addAttribute("userRoles", roles);

            model.addAttribute("isAuthenticated", true);
            model.addAttribute("username", authentication.getName());
        } else {
            model.addAttribute("isAuthenticated", false);
        }
    }

    public boolean hasRole(Authentication authentication, String role) {
        if (authentication == null) return false;

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }
}
