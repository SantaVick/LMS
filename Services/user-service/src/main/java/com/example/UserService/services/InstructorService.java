package com.example.UserService.services;


import com.example.UserService.dto.UserResponse;
import com.example.UserService.response.EnrollmentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InstructorService {
    Page<UserResponse> getStudentsForCourse(String instructorId, String courseId, Pageable pageable);
    List<EnrollmentResponse> getCourseEnrollments(String instructorId, String courseId);
    void updateStudentGrade(String instructorId, String studentId, String courseId, Double grade);
    void sendMessageToStudents(String instructorId, String courseId, String message);
    Page<String> getAssignedCourses(String instructorId, Pageable pageable);
}
