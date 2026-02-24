package com.assessment.Assessment.controller;

import com.assessment.Assessment.Dto.GradeSubmissionDto;
import com.assessment.Assessment.Dto.SubmissionDto;
import com.assessment.Assessment.model.Submission;
import com.assessment.Assessment.services.GradingService;
import com.assessment.Assessment.services.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;
    private final GradingService gradingService;

    @PostMapping
    public ResponseEntity<Submission> submitAssessment(@RequestBody SubmissionDto submissionDto) {
        return ResponseEntity.ok(submissionService.submitAssessment(submissionDto));
    }

    @GetMapping("/assessment/{assessmentId}")
    public ResponseEntity<List<Submission>> getAssessmentSubmissions(@PathVariable Long assessmentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByAssessment(assessmentId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Submission>> getStudentSubmissions(@PathVariable Long studentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByStudent(studentId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Submission> getSubmission(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.getSubmissionById(id));
    }

    @PostMapping("/{id}/grade")
    public ResponseEntity<Submission> gradeSubmission(@PathVariable Long id,
                                                      @RequestBody GradeSubmissionDto gradeDto) {
        return ResponseEntity.ok(gradingService.gradeSubmission(id, gradeDto));
    }
}
