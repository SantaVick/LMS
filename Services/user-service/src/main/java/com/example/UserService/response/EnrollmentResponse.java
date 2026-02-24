package com.example.UserService.response;

import com.example.UserService.model.UserEnrollment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Schema(description = "Enrollment response DTO")
public class EnrollmentResponse {

    @Schema(description = "Enrollment ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @Schema(description = "User ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;

    @Schema(description = "Course ID", example = "course_123")
    private String courseId;

    @Schema(description = "Course name", example = "Introduction to Java")
    private String courseName;

    @Schema(description = "Enrollment status", example = "ACTIVE")
    private UserEnrollment.EnrollmentStatus status;

    @Schema(description = "Enrollment date")
    private LocalDateTime enrolledAt;

    @Schema(description = "Completion date")
    private LocalDateTime completedAt;

    @Schema(description = "Progress percentage", example = "75")
    private Integer progressPercentage;

    @Schema(description = "Last accessed date")
    private LocalDateTime lastAccessedAt;

    @Schema(description = "Grade", example = "85.5")
    private Double grade;

    @Schema(description = "Certificate eligibility", example = "true")
    private boolean certificateEligible;

    public static EnrollmentResponse fromEntity(UserEnrollment enrollment) {
        return EnrollmentResponse.builder()
                .id(enrollment.getId().toString())
                .userId(enrollment.getUser().getId().toString())
                .courseId(enrollment.getCourseId().toString())
                .courseName(enrollment.getCourseName())
                .status(enrollment.getStatus())
                .enrolledAt(enrollment.getEnrolledAt())
                .completedAt(enrollment.getCompletedAt())
                .progressPercentage(enrollment.getProgressPercentage())
                .lastAccessedAt(enrollment.getLastAccessedAt())
                .grade(enrollment.getGrade())
                .certificateEligible(enrollment.isCertificateEligible())
                .build();
    }
}


