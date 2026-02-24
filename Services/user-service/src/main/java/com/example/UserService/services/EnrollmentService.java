package com.example.UserService.services;
import com.example.UserService.response.EnrollmentRequest;
import com.example.UserService.response.EnrollmentResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EnrollmentService {
    EnrollmentResponse enrollUser(String userId, EnrollmentRequest request, String enrolledBy);
    Page<EnrollmentResponse> getUserEnrollments(String userId, Pageable pageable);
    EnrollmentResponse updateProgress(String userId, String courseId, Integer progressPercentage);
    EnrollmentResponse completeCourse(String userId, String courseId);
    void unenrollUser(String userId, String courseId, String unenrolledBy);
    List<EnrollmentResponse> getActiveEnrollments(String userId);
    Integer getOverallProgress(String userId);
}
