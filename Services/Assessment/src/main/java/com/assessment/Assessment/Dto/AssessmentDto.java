package com.assessment.Assessment.Dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AssessmentDto {
    private Long id;
    private String title;
    private String description;
    private String type;
    private Long courseId;
    private Long instructorId;
    private Double maxScore;
    private Integer timeLimitMinutes;
    private LocalDateTime dueDate;
    private Boolean isPublished;
    private List<QuestionDto> questions;
    private LocalDateTime createdAt;
}
