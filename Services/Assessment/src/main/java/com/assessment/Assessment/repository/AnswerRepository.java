package com.assessment.Assessment.repository;

import com.assessment.Assessment.model.Answer;
import com.assessment.Assessment.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AnswerRepository extends JpaRepository<Answer, Long> {

    @Query("SELECT a FROM Answer a WHERE a.submission.id = :submissionId AND a.question.id = :questionId")
    Optional<Answer> findBySubmissionIdAndQuestionId(@Param("submissionId") Long submissionId,
                                                     @Param("questionId") Long questionId);
}
