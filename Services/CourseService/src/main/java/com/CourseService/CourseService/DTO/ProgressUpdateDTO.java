package com.CourseService.CourseService.DTO;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class ProgressUpdateDTO {
    @NotNull(message = "Content ID is required")
    private Long contentId;

    @Min(0)
    @Max(100)
    private Double progressPercentage;

    @Min(0)
    private Integer timeSpent;

    private Boolean isCompleted;
}