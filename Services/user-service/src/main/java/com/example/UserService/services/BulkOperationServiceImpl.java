package com.example.UserService.services;

import com.example.UserService.response.BulkEnrollmentRequest;
import com.example.UserService.response.BulkOperationResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class BulkOperationServiceImpl implements BulkOperationService {

    @Override
    public BulkOperationResponse importUsersFromCsv(MultipartFile file, String userType, boolean sendWelcomeEmail) {
        log.info("Importing users from CSV. userType={}, sendWelcomeEmail={}", userType, sendWelcomeEmail);
        // TODO: implement CSV parsing & user creation
        return BulkOperationResponse.builder()
                .status("COMPLETED")
                .totalRecords(0)
                .successfulRecords(0)
                .failedRecords(0)
                .build();
    }

    @Override
    public BulkOperationResponse bulkEnrollUsers(BulkEnrollmentRequest request) {
        log.info("Bulk enrolling users: {}", request);
        // TODO: implement bulk enrollment
        return BulkOperationResponse.builder()
                .status("COMPLETED")
                .totalRecords(request.getUserIds().size())
                .successfulRecords(request.getUserIds().size())
                .failedRecords(0)
                .build();
    }

    @Override
    public BulkOperationResponse bulkDeactivateUsers(String reason, String... userIds) {
        log.info("Bulk deactivating users: {}. Reason: {}", (Object) userIds, reason);
        // TODO: implement bulk deactivation
        return BulkOperationResponse.builder()
                .status("COMPLETED")
                .totalRecords(userIds.length)
                .successfulRecords(userIds.length)
                .failedRecords(0)
                .build();
    }

    @Override
    public BulkOperationResponse bulkUpdateUserType(String newUserType, String... userIds) {
        log.info("Bulk updating user type to {} for users: {}", newUserType, (Object) userIds);
        // TODO: implement bulk user type update
        return BulkOperationResponse.builder()
                .status("COMPLETED")
                .totalRecords(userIds.length)
                .successfulRecords(userIds.length)
                .failedRecords(0)
                .build();
    }
}
