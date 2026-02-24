package com.assessment.Assessment.services;

import com.assessment.Assessment.Dto.AssessmentDto;
import com.assessment.Assessment.model.Assessment;
import com.assessment.Assessment.repository.AssessmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;


    public Assessment createAssessment(AssessmentDto assessmentDto) {
        Assessment assessment = Assessment.builder()
                .title(assessmentDto.getTitle())
                .description(assessmentDto.getDescription())
                .type(Assessment.AssessmentType.valueOf(assessmentDto.getType()))
                .courseId(assessmentDto.getCourseId())
                .instructorId(assessmentDto.getInstructorId())
                .maxScore(assessmentDto.getMaxScore())
                .timeLimitMinutes(assessmentDto.getTimeLimitMinutes())
                .dueDate(assessmentDto.getDueDate())
                .isPublished(assessmentDto.getIsPublished())
                .build();

        return assessmentRepository.save(assessment);
    }

    public List<Assessment> getCourseAsssessment(Long courseId) {
        return assessmentRepository.findByCourseId(courseId);
    }

    public Assessment getAssessmentById(Long id) {
        return assessmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assessment not found"));
    }

    public Assessment updateAssessment(Long id, AssessmentDto assessmentDto) {
        Assessment assessment = getAssessmentById(id);
        assessment.setTitle(assessmentDto.getTitle());
        assessment.setDescription(assessmentDto.getDescription());
        assessment.setMaxScore(assessmentDto.getMaxScore());
        assessment.setTimeLimitMinutes(assessmentDto.getTimeLimitMinutes());
        assessment.setDueDate(assessmentDto.getDueDate());
        assessment.setIsPublished(assessmentDto.getIsPublished());

        return assessmentRepository.save(assessment);
    }

    public void deleteAssessment(Long id) {
        assessmentRepository.deleteById(id);
    }

    public Assessment publishAssessment(Long id) {
        Assessment assessment = getAssessmentById(id);
        assessment.setIsPublished(true);
        return assessmentRepository.save(assessment);
    }


}
