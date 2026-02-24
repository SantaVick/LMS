package com.assessment.Assessment.Dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SubmissionDto {
    private Long id;
    private Long studentId;
    private Long assessmentId;
    private List<AnswerDto> answers;
    private LocalDateTime submittedAt;
    private Integer timeSpentMinutes;
    private Double totalScore;
    private Double maxPossibleScore;
    private String feedback;
    private String status;
}
