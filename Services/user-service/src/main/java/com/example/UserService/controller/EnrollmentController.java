package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.response.EnrollmentRequest;
import com.example.UserService.response.EnrollmentResponse;
import com.example.UserService.services.EnrollmentService;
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
@RequestMapping("/api/v1/users/{userId}/enrollments")
@RequiredArgsConstructor
@Tag(name = "Enrollment Management", description = "Course enrollment operations")
@SecurityRequirement(name = "bearerAuth")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    @Operation(summary = "Enroll user in a course")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN') or " +
            "@securityUtils.isSelf(#userId)")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollUser(
            @PathVariable String userId,
            @Valid @RequestBody EnrollmentRequest request,
            @RequestHeader("X-Auth-User") String enrolledBy) {

        EnrollmentResponse response = enrollmentService.enrollUser(userId, request, enrolledBy);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User enrolled successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get user enrollments")
    @PreAuthorize("@securityUtils.isSelf(#userId) or hasRole('ROOT_ADMIN') or hasRole('ADMIN') " +
            "or (hasRole('INSTRUCTOR') and @securityUtils.canViewUserEnrollments(#userId))")
    public ResponseEntity<ApiResponse<Page<EnrollmentResponse>>> getUserEnrollments(
            @PathVariable String userId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<EnrollmentResponse> response = enrollmentService.getUserEnrollments(userId, pageable);

        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved successfully", response));
    }

    @DeleteMapping("/{courseId}")
    @Operation(summary = "Unenroll user from a course")
    @PreAuthorize("hasRole('ROOT_ADMIN') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> unenrollUser(
            @PathVariable String userId,
            @PathVariable String courseId,
            @RequestHeader("X-Auth-User") String unenrolledBy) {

        enrollmentService.unenrollUser(userId, courseId, unenrolledBy);

        return ResponseEntity.ok(ApiResponse.success("User unenrolled successfully", null));
    }

    @PutMapping("/{courseId}/progress")
    @Operation(summary = "Update course progress")
    @PreAuthorize("@securityUtils.isSelf(#userId) or hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> updateProgress(
            @PathVariable String userId,
            @PathVariable String courseId,
            @RequestParam Integer progressPercentage) {

        EnrollmentResponse response = enrollmentService.updateProgress(userId, courseId, progressPercentage);

        return ResponseEntity.ok(ApiResponse.success("Progress updated successfully", response));
    }

    @PutMapping("/{courseId}/complete")
    @Operation(summary = "Mark course as completed")
    @PreAuthorize("@securityUtils.isSelf(#userId) or hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> completeCourse(
            @PathVariable String userId,
            @PathVariable String courseId) {

        EnrollmentResponse response = enrollmentService.completeCourse(userId, courseId);

        return ResponseEntity.ok(ApiResponse.success("Course marked as completed", response));
    }
}
