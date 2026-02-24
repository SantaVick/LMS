package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import com.example.UserService.dto.UserCreateRequest;
import com.example.UserService.services.RegistrationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/register")
@RequiredArgsConstructor
@Tag(name = "Registration", description = "User registration endpoints")
public class RegistrationController {

    private final RegistrationService registrationService;

    @PostMapping("/student")
    @Operation(summary = "Register as a student (public endpoint)")
    public ResponseEntity<ApiResponse<UserResponse>> registerStudent(
            @Valid @RequestBody UserCreateRequest request) {

        UserResponse response = registrationService.registerStudent(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student registered successfully", response));
    }

    @PostMapping("/instructor")
    @Operation(summary = "Register an instructor (admin only)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ROOT_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> registerInstructor(
            @Valid @RequestBody UserCreateRequest request,
            @RequestHeader("X-Auth-User") String adminId) {

        UserResponse response = registrationService.registerInstructor(request, adminId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Instructor registered successfully", response));
    }

    @PostMapping("/admin")
    @Operation(summary = "Register an admin (root admin only)")
    @SecurityRequirement(name = "bearerAuth")
    @PreAuthorize("hasRole('ROOT_ADMIN')")
    public ResponseEntity<ApiResponse<UserResponse>> registerAdmin(
            @Valid @RequestBody UserCreateRequest request,
            @RequestHeader("X-Auth-User") String rootAdminId) {

        UserResponse response = registrationService.registerAdmin(request, rootAdminId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Admin registered successfully", response));
    }
}
