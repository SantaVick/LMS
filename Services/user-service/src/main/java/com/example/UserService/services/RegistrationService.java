package com.example.UserService.services;


import com.example.UserService.dto.UserResponse;
import com.example.UserService.dto.UserCreateRequest;

public interface RegistrationService {
    UserResponse registerStudent(UserCreateRequest request);
    UserResponse registerInstructor(UserCreateRequest request, String createdByAdminId);
    UserResponse registerAdmin(UserCreateRequest request, String createdByRootAdminId);
    void approveInstructorRegistration(String instructorId, String approvedByAdminId);
    void rejectInstructorRegistration(String instructorId, String rejectedByAdminId, String reason);
}
