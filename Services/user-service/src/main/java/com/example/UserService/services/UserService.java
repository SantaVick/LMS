package com.example.UserService.services;

import com.example.UserService.dto.UserResponse;
import com.example.UserService.dto.UserUpdateRequest;
import com.example.UserService.model.User;
import com.example.UserService.dto.UserCreateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponse createUser(UserCreateRequest request, String createdBy);
    UserResponse getUserById(String id);
    UserResponse updateUser(String id, UserUpdateRequest request);
    void deleteUser(String id, String deletedBy);
    Page<UserResponse> getAllUsers(Pageable pageable);
    Page<UserResponse> searchUsers(String query, Pageable pageable);
    Page<UserResponse> getUsersByType(User.UserType userType, Pageable pageable);
    UserResponse getCurrentUser();
    void trackLogin(String userId, String ipAddress, String userAgent);
}