package com.CourseService.CourseService.Impl;

import com.CourseService.CourseService.DTO.CourseProgressDTO;
import com.CourseService.CourseService.DTO.ProgressUpdateDTO;
import com.CourseService.CourseService.Exceptions.ResourceNotFoundException;
import com.CourseService.CourseService.model.Course;
import com.CourseService.CourseService.model.CourseContent;
import com.CourseService.CourseService.model.ProgressTracking;
import com.CourseService.CourseService.repository.CourseContentRepository;
import com.CourseService.CourseService.repository.CourseRepository;
import com.CourseService.CourseService.repository.ProgressTrackingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Service
public class ProgressTrackingService {

    private final ProgressTrackingRepository progressRepository;
    private final CourseRepository courseRepository;
    private final CourseContentRepository contentRepository;

    @Transactional
    public void updateProgress(String studentId, ProgressUpdateDTO progressUpdateDTO) {
        log.info("Updating progress for student {} on content ID {}", studentId, progressUpdateDTO.getContentId());

        CourseContent content = getContentEntity(progressUpdateDTO.getContentId()); // Fixed variable name
        Course course = content.getCourse();

        Optional<ProgressTracking> existingProgress =
                progressRepository.findByStudentIdAndContentId(studentId, progressUpdateDTO.getContentId()); // Fixed variable name

        ProgressTracking progress; // Fixed variable declaration

        if (existingProgress.isPresent()) {
            progress = existingProgress.get();
            progress.setProgressPercentage(progressUpdateDTO.getProgressPercentage()); // Fixed variable name
            progress.setTimeSpent(progress.getTimeSpent() + progressUpdateDTO.getTimeSpent()); // Fixed variable name
            progress.setIsCompleted(progressUpdateDTO.getIsCompleted()); // Fixed variable name
            progress.setLastAccessed(LocalDateTime.now());
        } else {
            progress = ProgressTracking.builder()
                    .studentId(studentId)
                    .content(content)
                    .course(course)
                    .progressPercentage(progressUpdateDTO.getProgressPercentage()) // Fixed variable name
                    .timeSpent(progressUpdateDTO.getTimeSpent()) // Fixed variable name
                    .isCompleted(progressUpdateDTO.getIsCompleted()) // Fixed variable name
                    .build();
        }

        progressRepository.save(progress);
        log.info("Progress updated successfully for student {} on content ID: {}", studentId, progressUpdateDTO.getContentId()); // Fixed variable name
    } // Added missing closing brace for method

    public CourseProgressDTO getCourseProgress(String studentId, Long courseId) {
        log.info("Fetching course progress for student {} in course ID: {}", studentId, courseId);

        Course course = getCourseEntity(courseId);
        List<ProgressTracking> progressList = progressRepository.findByStudentIdAndCourseId(studentId, courseId);

        Double overallProgress = progressRepository.findAverageProgressByStudentAndCourse(studentId, courseId);
        Long completedContents = progressRepository.countCompletedContents(studentId, courseId);
        Long totalContents = contentRepository.countByCourseId(courseId);

        Integer totalTimeSpent = progressList.stream()
                .mapToInt(ProgressTracking::getTimeSpent)
                .sum();

        LocalDateTime lastAccessed = progressList.stream()
                .map(ProgressTracking::getLastAccessed)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        CourseProgressDTO progressDTO = new CourseProgressDTO();
        progressDTO.setCourseId(courseId);
        progressDTO.setCourseTitle(course.getTitle());
        progressDTO.setStudentId(studentId);
        progressDTO.setOverallProgress(overallProgress != null ? overallProgress : 0.0);
        progressDTO.setCompletedContents(completedContents);
        progressDTO.setTotalContents(totalContents);
        progressDTO.setTotalTimeSpent(totalTimeSpent);
        progressDTO.setLastAccessed(lastAccessed);

        return progressDTO;
    }

    private Course getCourseEntity(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
    }

    private CourseContent getContentEntity(Long contentId) {
        return contentRepository.findById(contentId)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found with id: " + contentId));
    }


}