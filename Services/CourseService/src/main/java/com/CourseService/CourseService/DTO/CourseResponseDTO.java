package com.CourseService.CourseService.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CourseResponseDTO {

    private Long id;
    private String title;
    private String description;
    private String instructorId;
    private String status;
    private String level;
    private Double price;
    private String category;
    private String thumbnailUrl;
    private Double averageRating;
    private Integer totalStudents;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
