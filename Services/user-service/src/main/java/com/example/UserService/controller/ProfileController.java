package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.response.ProfileResponse;
import com.example.UserService.response.ProfileUpdateRequest;
import com.example.UserService.services.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users/{userId}/profile")
@RequiredArgsConstructor
@Tag(name = "Profile Management", description = "User profile operations")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    @Operation(summary = "Get user profile")
    @PreAuthorize("@securityUtils.isSelf(#userId) or hasRole('ROOT_ADMIN') or hasRole('ADMIN') " +
            "or (hasRole('INSTRUCTOR') and @securityUtils.canViewUser(#userId))")
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfile(@PathVariable String userId) {
        ProfileResponse response = profileService.getProfile(userId);

        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", response));
    }

    @PutMapping
    @Operation(summary = "Update user profile")
    @PreAuthorize("@securityUtils.isSelf(#userId) or hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProfileResponse>> updateProfile(
            @PathVariable String userId,
            @Valid @RequestBody ProfileUpdateRequest request) {

        ProfileResponse response = profileService.updateProfile(userId, request);

        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", response));
    }

    @PostMapping("/avatar")
    @Operation(summary = "Upload profile avatar")
    @PreAuthorize("@securityUtils.isSelf(#userId)")
    public ResponseEntity<ApiResponse<ProfileResponse>> uploadAvatar(
            @PathVariable String userId,
            @RequestParam("avatar") MultipartFile avatarFile) {

        // In production, upload to cloud storage (S3, etc.)
        // For now, return a placeholder URL
        String avatarUrl = "https://example.com/avatars/" + userId + ".jpg";

        ProfileResponse response = profileService.updateAvatar(userId, avatarUrl);

        return ResponseEntity.ok(ApiResponse.success("Avatar uploaded successfully", response));
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Get profile by username (public)")
    public ResponseEntity<ApiResponse<ProfileResponse>> getProfileByUsername(
            @PathVariable String username) {

        ProfileResponse response = profileService.getProfileByUsername(username);

        return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", response));
    }
}
