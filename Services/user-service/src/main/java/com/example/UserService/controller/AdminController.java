package com.example.UserService.controller;


import com.example.UserService.dto.ApiResponse;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.response.AnalyticsResponse;
import com.example.UserService.services.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;


@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Management", description = "Administrator operations")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/analytics")
    @Operation(summary = "Get system analytics")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        AnalyticsResponse response = adminService.getAnalytics(startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved successfully", response));
    }

    @GetMapping("/users/inactive")
    @Operation(summary = "Get inactive users")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getInactiveUsers(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<UserResponse> response = adminService.getInactiveUsers(pageable);

        return ResponseEntity.ok(ApiResponse.success("Inactive users retrieved", response));
    }

    @PostMapping("/users/{userId}/impersonate")
    @Operation(summary = "Impersonate a user (for support)")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> impersonateUser(
            @PathVariable String userId,
            @RequestHeader("X-Auth-User") String adminId) {

        adminService.impersonateUser(userId, adminId);

        return ResponseEntity.ok(ApiResponse.success("Impersonation started", null));
    }

    @GetMapping("/users/export")
    @Operation(summary = "Export users data")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> exportUsers(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "csv") String format) {

        adminService.exportUsers(startDate, endDate, format);

        return ResponseEntity.ok(ApiResponse.success("Export started", null));
    }

    @PostMapping("/notifications/bulk")
    @Operation(summary = "Send bulk notification")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> sendBulkNotification(
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam(required = false) String userType) {

        adminService.sendBulkNotification(subject, message, userType);

        return ResponseEntity.ok(ApiResponse.success("Notification sent", null));
    }
}