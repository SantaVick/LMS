package com.assessment.Assessment.Dto;

import lombok.Data;

import java.util.List;

@Data
public class GradeSubmissionDto {

    private List<QuestionGradeDto> grades;
    private String overallFeedback;
}
