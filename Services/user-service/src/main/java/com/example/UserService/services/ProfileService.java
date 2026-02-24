package com.example.UserService.services;

import com.example.UserService.response.ProfileResponse;
import com.example.UserService.response.ProfileUpdateRequest;

public interface ProfileService {
    ProfileResponse getProfile(String userId);
    ProfileResponse updateProfile(String userId, ProfileUpdateRequest request);
    ProfileResponse updateAvatar(String userId, String avatarUrl);
    ProfileResponse getProfileByUsername(String username);
}
