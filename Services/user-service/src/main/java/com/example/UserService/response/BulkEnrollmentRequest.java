package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Request for bulk enrollment")
public class BulkEnrollmentRequest {

    @NotEmpty(message = "User IDs are required")
    @Schema(description = "List of user IDs to enroll")
    private List<String> userIds;

    @NotBlank(message = "Course ID is required")
    @Schema(description = "Course ID", example = "course_123")
    private String courseId;

    @NotBlank(message = "Course name is required")
    @Schema(description = "Course name", example = "Introduction to Java")
    private String courseName;

    @Schema(description = "Certificate eligibility", example = "true")
    private boolean certificateEligible = true;
}
