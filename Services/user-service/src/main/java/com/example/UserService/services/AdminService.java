package com.example.UserService.services;

import com.example.UserService.dto.UserResponse;
import com.example.UserService.response.AnalyticsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface AdminService {
    AnalyticsResponse getAnalytics(LocalDate startDate, LocalDate endDate);
    Page<UserResponse> getInactiveUsers(Pageable pageable);
    void impersonateUser(String userId, String adminId);
    void exportUsers(LocalDate startDate, LocalDate endDate, String format);
    void sendBulkNotification(String subject, String message, String userType);
}
