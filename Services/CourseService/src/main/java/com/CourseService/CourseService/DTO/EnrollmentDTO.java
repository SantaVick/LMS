package com.CourseService.CourseService.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EnrollmentDTO {

    @NotBlank(message = "Student ID is required")
    private String studentId;
}
