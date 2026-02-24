package com.assessment.Assessment.repository;

import com.assessment.Assessment.model.AssessmentAnalytics;
import com.assessment.Assessment.services.AnalyticsService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssessmentAnalyticsRepository extends JpaRepository<AssessmentAnalytics, Long> {
    Optional<AssessmentAnalytics> findByAssessmentId(Long assessmentId);

}
