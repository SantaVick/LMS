package com.assessment.Assessment.services;

import com.assessment.Assessment.model.AssessmentAnalytics;
import com.assessment.Assessment.repository.AssessmentAnalyticsRepository;
import com.assessment.Assessment.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final SubmissionRepository submissionRepository;
    private final AssessmentAnalyticsRepository analyticsRepository;

    public AssessmentAnalytics calculateAssessmentAnalytics(Long assessmentId) {
        Integer totalSubmissions = submissionRepository.countByAssessmentId(assessmentId);
        Double averageScore = submissionRepository.findAverageScoreByAssessmentId(assessmentId);
        Double highestScore = submissionRepository.findHighestScoreByAssessmentId(assessmentId);
        Double lowestScore = submissionRepository.findLowestScoreByAssessmentId(assessmentId);

        // Calculate pass rate (assuming 60% is passing)
        Double passRate = calculatePassRate(assessmentId, 60.0);

        // For simplicity, using average time - in real scenario, calculate properly
        Double averageTimeSpent = 45.0; // This would be calculated from actual data

        AssessmentAnalytics analytics = AssessmentAnalytics.builder()
                .assessmentId(assessmentId)
                .totalSubmissions(totalSubmissions)
                .averageScore(averageScore != null ? averageScore : 0.0)
                .highestScore(highestScore != null ? highestScore : 0.0)
                .lowestScore(lowestScore != null ? lowestScore : 0.0)
                .passRate(passRate)
                .averageTimeSpent(averageTimeSpent)
                .build();

        return analyticsRepository.save(analytics);
    }

    private Double calculatePassRate(Long assessmentId, Double passingPercentage) {
        // This would be implemented with proper query to calculate actual pass rate
        // For now, returning a calculated value
        Double averageScore = submissionRepository.findAverageScoreByAssessmentId(assessmentId);
        if (averageScore == null) return 0.0;

        // Simplified calculation
        return Math.min(100.0, (averageScore / passingPercentage) * 100);
    }

    public AssessmentAnalytics getAnalyticsByAssessmentId(Long assessmentId) {
        return analyticsRepository.findByAssessmentId(assessmentId)
                .orElseGet(() -> calculateAssessmentAnalytics(assessmentId));
    }
}
