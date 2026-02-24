package com.assessment.Assessment.Dto;

import lombok.Data;

import java.util.List;

@Data
public class QuestionDto {
    private Long id;
    private String questionText;
    private String type;
    private List<String> options;
    private String correctAnswer;
    private Double points;
}
