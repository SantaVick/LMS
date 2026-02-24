package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.dto.UserUpdateRequest;
import com.example.UserService.model.User;
import com.example.UserService.dto.UserCreateRequest;
import com.example.UserService.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User CRUD operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new user")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserCreateRequest request,
            @RequestHeader("X-Auth-User") String createdBy) {

        UserResponse response = userService.createUser(request, createdBy);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", response));
    }

    @GetMapping("/{id:[0-9a-fA-F-]{36}}")
    @Operation(summary = "Get user by ID")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN') or " +
            "(hasRole('INSTRUCTOR') and @securityUtils.canViewUser(#id)) or " +
            "@securityUtils.isSelf(#id)")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable String id) {
        UserResponse response = userService.getUserById(id);

        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    @PreAuthorize("@securityUtils.isSelf(#id) or hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateRequest request) {

        UserResponse response = userService.updateUser(id, request);

        return ResponseEntity.ok(ApiResponse.success("User updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable String id,
            @RequestHeader("X-Auth-User") String deletedBy) {

        userService.deleteUser(id, deletedBy);

        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @GetMapping
    @Operation(summary = "Get all users with pagination")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<UserResponse> response = userService.getAllUsers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search users")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> searchUsers(
            @RequestParam String query,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<UserResponse> response = userService.searchUsers(query, pageable);

        return ResponseEntity.ok(ApiResponse.success("Search results retrieved", response));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Get users by role")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsersByRole(
            @PathVariable User.UserType role,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<UserResponse> response = userService.getUsersByType(role, pageable);

        return ResponseEntity.ok(ApiResponse.success("Users retrieved by role", response));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        UserResponse response = userService.getCurrentUser();

        return ResponseEntity.ok(ApiResponse.success("Current user retrieved", response));
    }
}
