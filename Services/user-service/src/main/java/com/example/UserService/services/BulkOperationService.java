package com.example.UserService.services;


import com.example.UserService.response.BulkEnrollmentRequest;
import com.example.UserService.response.BulkOperationResponse;
import org.springframework.web.multipart.MultipartFile;

public interface BulkOperationService {
    BulkOperationResponse importUsersFromCsv(MultipartFile file, String userType, boolean sendWelcomeEmail);
    BulkOperationResponse bulkEnrollUsers(BulkEnrollmentRequest request);
    BulkOperationResponse bulkDeactivateUsers(String reason, String... userIds);
    BulkOperationResponse bulkUpdateUserType(String newUserType, String... userIds);
}
