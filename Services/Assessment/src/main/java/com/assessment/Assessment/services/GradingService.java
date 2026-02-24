package com.assessment.Assessment.services;


import com.assessment.Assessment.Dto.GradeSubmissionDto;
import com.assessment.Assessment.Dto.QuestionGradeDto;
import com.assessment.Assessment.model.Answer;
import com.assessment.Assessment.model.Question;
import com.assessment.Assessment.model.Submission;
import com.assessment.Assessment.repository.AnswerRepository;
import com.assessment.Assessment.repository.QuestionRepository;
import com.assessment.Assessment.repository.SubmissionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class GradingService {
    private final SubmissionRepository submissionRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;

    @Transactional
    public Submission gradeSubmission(Long submissionId, GradeSubmissionDto gradeDto) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        Double totalScore = 0.0;
        Double maxPossibleScore = 0.0;

        for (QuestionGradeDto grade : gradeDto.getGrades()) {
            Answer answer = answerRepository.findBySubmissionIdAndQuestionId(submissionId, grade.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Answer not found for question: " + grade.getQuestionId()));

            Question question = answer.getQuestion();
            maxPossibleScore += question.getPoints();

            answer.setPointsEarned(grade.getPointsEarned());
            answer.setFeedback(grade.getFeedback());
            answerRepository.save(answer);

            totalScore += grade.getPointsEarned();
        }

        submission.setTotalScore(totalScore);
        submission.setMaxPossibleScore(maxPossibleScore);
        submission.setFeedback(gradeDto.getOverallFeedback());
        submission.setStatus(Submission.SubmissionStatus.GRADED);
        submission.setGradedAt(LocalDateTime.now());

        return submissionRepository.save(submission);
    }

    public Double autoGradeMultipleChoice(Answer answer) {
        Question question = answer.getQuestion();

        if (question.getType() != Question.QuestionType.MULTIPLE_CHOICE &&
                question.getType() != Question.QuestionType.TRUE_FALSE) {
            throw new RuntimeException("Auto-grading only supported for multiple choice and true/false questions");
        }

        if (answer.getAnswerText() != null &&
                answer.getAnswerText().equalsIgnoreCase(question.getCorrectAnswer())) {
            return question.getPoints();
        }

        return 0.0;
    }
}
