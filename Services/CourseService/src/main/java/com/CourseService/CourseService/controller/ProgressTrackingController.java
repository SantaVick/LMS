package com.CourseService.CourseService.controller;

import com.CourseService.CourseService.DTO.CourseProgressDTO;
import com.CourseService.CourseService.DTO.ProgressUpdateDTO;
import com.CourseService.CourseService.Impl.ProgressTrackingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
public class ProgressTrackingController {

    private final ProgressTrackingService progressTrackingService;

    public ProgressTrackingController(ProgressTrackingService progressTrackingService) {
        this.progressTrackingService = progressTrackingService;
    }

    @PostMapping("/students/{studentId}")
    public ResponseEntity<Void> updateProgress(@PathVariable String studentId, @Valid @RequestBody ProgressUpdateDTO progressUpdateDTO){
        progressTrackingService.updateProgress(studentId, progressUpdateDTO);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/students/{studentId}/courses/{coursesId}")
    public ResponseEntity<CourseProgressDTO> getCourseProgress(@PathVariable String studentId, @PathVariable Long courseId){
        CourseProgressDTO progress = progressTrackingService.getCourseProgress(studentId, courseId);
        return ResponseEntity.ok(progress);
    }
}
