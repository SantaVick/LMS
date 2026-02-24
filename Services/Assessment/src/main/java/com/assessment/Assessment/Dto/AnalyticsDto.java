package com.assessment.Assessment.Dto;

import lombok.Data;

@Data
public class AnalyticsDto {
    private Long assessmentId;
    private Integer totalSubmissions;
    private Double averageScore;
    private Double highestScore;
    private Double lowestScore;
    private Double passRate;
    private Double averageTimeSpent;
}
