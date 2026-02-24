package com.example.UserService.services;

import com.example.UserService.model.User;
import com.example.UserService.response.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    LoginResponse handleLogin(String keycloakUserId, HttpServletRequest request);
    User syncUserFromKeycloak(String keycloakUserId);
    User.UserType determineUserTypeFromKeycloak(String keycloakUserId);
}
