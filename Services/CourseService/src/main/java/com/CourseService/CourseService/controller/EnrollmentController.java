package com.CourseService.CourseService.controller;

import com.CourseService.CourseService.DTO.EnrollmentDTO;
import com.CourseService.CourseService.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses/{courseId}/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<EnrollmentDTO> enrollStudent(@PathVariable Long courseId, @Valid @RequestBody EnrollmentDTO enrollmentDTO){
        EnrollmentDTO enrollment = enrollmentService.enrollStudent(courseId, enrollmentDTO);

        return new ResponseEntity<>(enrollment, HttpStatus.CREATED);
    }

    @DeleteMapping("/student/{studentId}")
    public ResponseEntity<Void> unenrollStudent(@PathVariable Long courseId, @PathVariable String studentId){
        enrollmentService.unenrollStudent(courseId, studentId);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/student/{studentId}")
    public ResponseEntity<EnrollmentDTO> completeEnrollment(
            @PathVariable Long courseId,
            @PathVariable String studentId) {
        EnrollmentDTO enrollment = enrollmentService.completeEnrollment(courseId, studentId);
        return ResponseEntity.ok(enrollment);
}

    @GetMapping("/students/{studentId}")
    public ResponseEntity<List<EnrollmentDTO>> getStudentEnrollments(@PathVariable String studentId) {
        List<EnrollmentDTO> enrollments = enrollmentService.getStudentEnrollments(studentId);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping
    public ResponseEntity<List<EnrollmentDTO>> getCourseEnrollments(@PathVariable Long courseId) {
        List<EnrollmentDTO> enrollments = enrollmentService.getCourseEnrollments(courseId);
        return ResponseEntity.ok(enrollments);
    }


}
