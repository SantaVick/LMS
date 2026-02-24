package com.CourseService.CourseService.service;

import com.CourseService.CourseService.DTO.EnrollmentDTO;
import jakarta.validation.Valid;

import java.util.List;

public interface EnrollmentService {
    EnrollmentDTO enrollStudent(Long courseId, @Valid EnrollmentDTO enrollmentDTO);

    void unenrollStudent(Long courseId, String studentId);

    EnrollmentDTO completeEnrollment(Long courseId, String studentId);

    List<EnrollmentDTO> getStudentEnrollments(String studentId);

    List<EnrollmentDTO> getCourseEnrollments(Long courseId);
}
