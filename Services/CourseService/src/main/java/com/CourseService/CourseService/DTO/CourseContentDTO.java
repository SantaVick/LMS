package com.CourseService.CourseService.DTO;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class CourseContentDTO {
    private Long id; // Added missing field

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Content type is required")
    @Pattern(regexp = "VIDEO|DOCUMENT|QUIZ|ASSIGNMENT", message = "Type must be VIDEO, DOCUMENT, QUIZ, or ASSIGNMENT")
    private String type;

    private String contentUrl;

    @Min(value = 0, message = "Duration cannot be negative")
    private Integer duration;

    @Min(value = 0, message = "Order index cannot be negative")
    private Integer orderIndex;

    private Long courseId; // Added missing field
}