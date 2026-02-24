package com.CourseService.CourseService.DTO;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class CourseRequestDTO {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Instructor ID is required")
    private String instructorId;

    @NotBlank(message = "Level is required")
    @Pattern(regexp = "BEGINNER|INTERMEDIATE|ADVANCED", message = "Level must be BEGINNER, INTERMEDIATE, or ADVANCED")
    private String level;

    @Min(value = 0, message = "Price cannot be negative")
    private Double price; // Changed from String to Double

    private String category;
    private String thumbnailUrl;
}