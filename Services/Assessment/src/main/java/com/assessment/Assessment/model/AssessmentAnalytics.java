package com.assessment.Assessment.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "assessment_analytics")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssessmentAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_id")
    private Long assessmentId;

    @Column(name = "total_submissions")
    private Integer totalSubmissions;

    @Column(name = "average_score")
    private Double averageScore;

    @Column(name = "highest_score")
    private Double highestScore;

    @Column(name = "lowest_score")
    private Double lowestScore;

    @Column(name = "pass_rate")
    private Double passRate;

    @Column(name = "average_time_spent")
    private Double averageTimeSpent;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;

    @PrePersist
    protected void onCreate() {
        calculatedAt = LocalDateTime.now();
    }
}
