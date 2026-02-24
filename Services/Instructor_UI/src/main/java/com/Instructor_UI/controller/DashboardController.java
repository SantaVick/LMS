package com.Instructor_UI.controller;



import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal OidcUser principal, Model model) {
        if (principal != null) {
            // Extract user info from JWT claims
            Map<String, Object> claims = principal.getClaims();

            model.addAttribute("userId", claims.get("sub"));
            model.addAttribute("username", claims.get("preferred_username"));
            model.addAttribute("email", claims.get("email"));
            model.addAttribute("fullName", claims.get("name"));

            // Extract roles from resource_access claim
            Map<String, Object> resourceAccess = (Map<String, Object>) claims.get("resource_access");
            if (resourceAccess != null) {
                Map<String, Object> client = (Map<String, Object>) resourceAccess.get("spring-cloud-gateway-client");
                if (client != null) {
                    var roles = (java.util.List<String>) client.get("roles");
                    if (roles != null) {
                        model.addAttribute("roles", roles);

                        // Check specific roles for UI
                        boolean isAdmin = roles.contains("ADMIN");
                        boolean isInstructor = roles.contains("INSTRUCTOR");
                        boolean isStudent = roles.contains("STUDENT");

                        model.addAttribute("isAdmin", isAdmin);
                        model.addAttribute("isInstructor", isInstructor);
                        model.addAttribute("isStudent", isStudent);
                    }
                }
            }

            // Add all claims for debugging/inspection
            model.addAttribute("allClaims", claims.entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        }

        return "dashboard";
    }
}