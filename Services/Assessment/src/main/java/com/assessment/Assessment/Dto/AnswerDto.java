package com.assessment.Assessment.Dto;

import lombok.Data;

@Data
public class AnswerDto {
    private Long id;
    private Long questionId;
    private String answerText;
    private Double pointsEarned;
    private String feedback;
}
