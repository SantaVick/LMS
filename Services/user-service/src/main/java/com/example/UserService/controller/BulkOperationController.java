package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.response.BulkEnrollmentRequest;
import com.example.UserService.response.BulkOperationResponse;
import com.example.UserService.services.BulkOperationService;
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
@RequestMapping("/api/v1/bulk")
@RequiredArgsConstructor
@Tag(name = "Bulk Operations", description = "Bulk user operations")
@SecurityRequirement(name = "bearerAuth")
public class BulkOperationController {

    private final BulkOperationService bulkOperationService;

    @PostMapping("/import")
    @Operation(summary = "Bulk import users from CSV")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BulkOperationResponse>> bulkImportUsers(
            @RequestParam("file") MultipartFile file,
            @RequestParam String userType,
            @RequestParam(defaultValue = "true") boolean sendWelcomeEmail) {

        BulkOperationResponse response = bulkOperationService.importUsersFromCsv(
                file, userType, sendWelcomeEmail);

        return ResponseEntity.ok(ApiResponse.success("Bulk import completed", response));
    }

    @PostMapping("/enroll")
    @Operation(summary = "Bulk enroll users in a course")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BulkOperationResponse>> bulkEnrollUsers(
            @Valid @RequestBody BulkEnrollmentRequest request) {

        BulkOperationResponse response = bulkOperationService.bulkEnrollUsers(request);

        return ResponseEntity.ok(ApiResponse.success("Bulk enrollment completed", response));
    }

    @PostMapping("/deactivate")
    @Operation(summary = "Bulk deactivate users")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BulkOperationResponse>> bulkDeactivateUsers(
            @RequestParam String reason,
            @RequestParam String[] userIds) {

        BulkOperationResponse response = bulkOperationService.bulkDeactivateUsers(reason, userIds);

        return ResponseEntity.ok(ApiResponse.success("Bulk deactivation completed", response));
    }

    @PostMapping("/update-type")
    @Operation(summary = "Bulk update user type")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BulkOperationResponse>> bulkUpdateUserType(
            @RequestParam String newUserType,
            @RequestParam String[] userIds) {

        BulkOperationResponse response = bulkOperationService.bulkUpdateUserType(newUserType, userIds);

        return ResponseEntity.ok(ApiResponse.success("Bulk update completed", response));
    }
}
