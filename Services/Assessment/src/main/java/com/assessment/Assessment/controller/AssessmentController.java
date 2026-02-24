package com.assessment.Assessment.controller;

import com.assessment.Assessment.Dto.AssessmentDto;
import com.assessment.Assessment.model.Assessment;
import com.assessment.Assessment.services.AssessmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
public class AssessmentController {

    private final AssessmentService assessmentService;

    @PostMapping
    public ResponseEntity<Assessment> createAssessment(@RequestBody AssessmentDto assessmentDto) {
        return ResponseEntity.ok(assessmentService.createAssessment(assessmentDto));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Assessment>> getCourseAsssessment(@PathVariable Long courseId) {
        List<Assessment> assessments = assessmentService.getCourseAsssessment(courseId);
        return ResponseEntity.ok(assessments);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Assessment> getAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.getAssessmentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Assessment> updateAssessment(@PathVariable Long id,
                                                       @RequestBody AssessmentDto assessmentDto) {
        return ResponseEntity.ok(assessmentService.updateAssessment(id, assessmentDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAssessment(@PathVariable Long id) {
        assessmentService.deleteAssessment(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<Assessment> publishAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(assessmentService.publishAssessment(id));
    }
}
