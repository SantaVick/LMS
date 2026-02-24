package com.assessment.Assessment.repository;

import com.assessment.Assessment.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAssessmentId(Long assessmentId);
    List<Submission> findByStudentId(Long studentId);
    Optional<Submission> findByAssessmentIdAndStudentId(Long assessmentId, Long studentId);
    Integer countByAssessmentId(Long assessmentId);

    @Query("SELECT AVG(s.totalScore) FROM Submission s WHERE s.assessment.id = :assessmentId AND s.status = 'GRADED'")
    Double findAverageScoreByAssessmentId(@Param("assessmentId") Long assessmentId);

    @Query("SELECT MAX(s.totalScore) FROM Submission s WHERE s.assessment.id = :assessmentId AND s.status = 'GRADED'")
    Double findHighestScoreByAssessmentId(@Param("assessmentId") Long assessmentId);

    @Query("SELECT MIN(s.totalScore) FROM Submission s WHERE s.assessment.id = :assessmentId AND s.status = 'GRADED'")
    Double findLowestScoreByAssessmentId(@Param("assessmentId") Long assessmentId);
}
