package com.example.UserService.controller;

import com.example.UserService.dto.ApiResponse;
import com.example.UserService.dto.UserResponse;
import com.example.UserService.response.EnrollmentResponse;
import com.example.UserService.services.InstructorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/instructors")
@RequiredArgsConstructor
@Tag(name = "Instructor Management", description = "Instructor-specific operations")
@SecurityRequirement(name = "bearerAuth")
public class InstructorController {

    private final InstructorService instructorService;

    @GetMapping("/{instructorId}/courses/{courseId}/students")
    @Operation(summary = "Get students for a course")
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getCourseStudents(
            @PathVariable String instructorId,
            @PathVariable String courseId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<UserResponse> response = instructorService.getStudentsForCourse(instructorId, courseId, pageable);

        return ResponseEntity.ok(ApiResponse.success("Students retrieved successfully", response));
    }

    @GetMapping("/{instructorId}/courses/{courseId}/enrollments")
    @Operation(summary = "Get course enrollments")
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getCourseEnrollments(
            @PathVariable String instructorId,
            @PathVariable String courseId) {

        List<EnrollmentResponse> response = instructorService.getCourseEnrollments(instructorId, courseId);

        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved successfully", response));
    }

    @PutMapping("/{instructorId}/courses/{courseId}/students/{studentId}/grade")
    @Operation(summary = "Update student grade")
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public ResponseEntity<ApiResponse<Void>> updateStudentGrade(
            @PathVariable String instructorId,
            @PathVariable String courseId,
            @PathVariable String studentId,
            @RequestParam Double grade) {

        instructorService.updateStudentGrade(instructorId, studentId, courseId, grade);

        return ResponseEntity.ok(ApiResponse.success("Grade updated successfully", null));
    }

    @PostMapping("/{instructorId}/courses/{courseId}/messages")
    @Operation(summary = "Send message to course students")
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public ResponseEntity<ApiResponse<Void>> sendMessageToStudents(
            @PathVariable String instructorId,
            @PathVariable String courseId,
            @RequestParam String message) {

        instructorService.sendMessageToStudents(instructorId, courseId, message);

        return ResponseEntity.ok(ApiResponse.success("Message sent successfully", null));
    }

    @GetMapping("/{instructorId}/courses")
    @Operation(summary = "Get assigned courses")
    @PreAuthorize("hasRole('INSTRUCTOR') and @securityUtils.isSelf(#instructorId)")
    public ResponseEntity<ApiResponse<Page<String>>> getAssignedCourses(
            @PathVariable String instructorId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<String> response = instructorService.getAssignedCourses(instructorId, pageable);

        return ResponseEntity.ok(ApiResponse.success("Assigned courses retrieved", response));
    }
}