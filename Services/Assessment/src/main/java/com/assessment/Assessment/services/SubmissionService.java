package com.assessment.Assessment.services;

import com.assessment.Assessment.Dto.SubmissionDto;
import com.assessment.Assessment.model.Answer;
import com.assessment.Assessment.model.Assessment;
import com.assessment.Assessment.model.Question;
import com.assessment.Assessment.model.Submission;
import com.assessment.Assessment.repository.AssessmentRepository;
import com.assessment.Assessment.repository.QuestionRepository;
import com.assessment.Assessment.repository.SubmissionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssessmentRepository assessmentRepository;
    private final QuestionRepository questionRepository;

    @Transactional
    public Submission submitAssessment(SubmissionDto submissionDto) {
        Assessment assessment = assessmentRepository.findById(submissionDto.getAssessmentId())
                .orElseThrow(() -> new RuntimeException("Assessment not found"));

        // Check if student already submitted
        submissionRepository.findByAssessmentIdAndStudentId(
                        submissionDto.getAssessmentId(), submissionDto.getStudentId())
                .ifPresent(s -> {
                    throw new RuntimeException("Student already submitted this assessment");
                });

        Submission submission = Submission.builder()
                .studentId(submissionDto.getStudentId())
                .assessment(assessment)
                .timeSpentMinutes(submissionDto.getTimeSpentMinutes())
                .status(Submission.SubmissionStatus.SUBMITTED)
                .build();

        Submission savedSubmission = submissionRepository.save(submission);

        // Save answers
        if (submissionDto.getAnswers() != null) {
            List<Answer> answers = submissionDto.getAnswers().stream()
                    .map(answerDto -> {
                        Question question = questionRepository.findById(answerDto.getQuestionId())
                                .orElseThrow(() -> new RuntimeException("Question not found"));

                        return Answer.builder()
                                .submission(savedSubmission)
                                .question(question)
                                .answerText(answerDto.getAnswerText())
                                .pointsEarned(0.0) // Initially zero, will be graded later
                                .build();
                    })
                    .collect(Collectors.toList());

            savedSubmission.setAnswers(answers);
        }

        return submissionRepository.save(savedSubmission);
    }

    public List<Submission> getSubmissionsByAssessment(Long assessmentId) {
        return submissionRepository.findByAssessmentId(assessmentId);
    }

    public List<Submission> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
    }
}
