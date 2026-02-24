package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Request for enrolling a user in a course")
public class EnrollmentRequest {

    @NotBlank(message = "Course ID is required")
    @Schema(description = "Course ID", example = "course_123")
    private String courseId;

    @NotBlank(message = "Course name is required")
    @Schema(description = "Course name", example = "Introduction to Java")
    private String courseName;

    @Schema(description = "Is user eligible for certificate?", example = "true")
    private boolean certificateEligible = true;
}