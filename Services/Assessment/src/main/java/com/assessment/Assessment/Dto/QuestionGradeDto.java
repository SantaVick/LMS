package com.assessment.Assessment.Dto;

import lombok.Data;

@Data
public class QuestionGradeDto {
    private Long questionId;
    private Double pointsEarned;
    private String feedback;
}
