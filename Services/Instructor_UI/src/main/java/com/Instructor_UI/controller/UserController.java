package com.Instructor_UI.controller;


import com.Instructor_UI.dto.UserDto;
import com.Instructor_UI.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;


@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String getUsers(@AuthenticationPrincipal OidcUser principal, Model model) {
        if (principal != null) {
            Map<String, Object> claims = principal.getClaims();
            model.addAttribute("username", claims.get("preferred_username"));
            model.addAttribute("email", claims.get("email"));

            // Extract roles for UI
            Map<String, Object> resourceAccess = (Map<String, Object>) claims.get("resource_access");
            if (resourceAccess != null) {
                Map<String, Object> client = (Map<String, Object>) resourceAccess.get("spring-cloud-gateway-client");
                if (client != null) {
                    var roles = (java.util.List<String>) client.get("roles");
                    if (roles != null) {
                        boolean isAdmin = roles.contains("ADMIN");
                        boolean isInstructor = roles.contains("INSTRUCTOR");

                        model.addAttribute("isAdmin", isAdmin);
                        model.addAttribute("isInstructor", isInstructor);

                        // Fetch users from backend service
                        try {
                            List<UserDto> users = userService.getAllUsers(principal.getIdToken().getTokenValue());
                            model.addAttribute("users", users);
                        } catch (Exception e) {
                            model.addAttribute("error", "Unable to fetch users: " + e.getMessage());
                        }
                    }
                }
            }
        }

        return "users";
    }
}