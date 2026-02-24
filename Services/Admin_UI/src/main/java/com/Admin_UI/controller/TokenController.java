package com.Admin_UI.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:8082")
public class TokenController {

    private final OAuth2AuthorizedClientService authorizedClientService;

    public TokenController(OAuth2AuthorizedClientService authorizedClientService) {
        this.authorizedClientService = authorizedClientService;
    }

    @GetMapping("/token")
    public Map<String, String> getToken() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                    oauthToken.getAuthorizedClientRegistrationId(),
                    oauthToken.getName()
            );

            if (client != null && client.getAccessToken() != null) {
                Map<String, String> response = new HashMap<>();
                response.put("access_token", client.getAccessToken().getTokenValue());
                response.put("token_type", client.getAccessToken().getTokenType().getValue());
                return response;
            }
        }

        throw new RuntimeException("No authenticated user found");
    }

    @GetMapping("/user-info")
    public Map<String, Object> getUserInfo() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("name", authentication.getName());
            userInfo.put("authorities", authentication.getAuthorities());

            // Add claims from OIDC if available
            if (authentication.getPrincipal() instanceof org.springframework.security.oauth2.core.oidc.user.OidcUser) {
                var oidcUser = (org.springframework.security.oauth2.core.oidc.user.OidcUser) authentication.getPrincipal();
                userInfo.put("email", oidcUser.getEmail());
                userInfo.put("preferred_username", oidcUser.getPreferredUsername());
                userInfo.put("given_name", oidcUser.getGivenName());
                userInfo.put("family_name", oidcUser.getFamilyName());
            }

            return userInfo;
        }

        throw new RuntimeException("No authenticated user found");
    }
}