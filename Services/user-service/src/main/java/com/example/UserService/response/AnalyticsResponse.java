package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.Map;

@Data
@Builder
@Schema(description = "Analytics response DTO")
public class AnalyticsResponse {

    @Schema(description = "Total number of users")
    private Long totalUsers;

    @Schema(description = "Number of active users")
    private Long activeUsers;

    @Schema(description = "Number of new users today")
    private Long newUsersToday;

    @Schema(description = "Users by type")
    private Map<String, Long> usersByType;

    @Schema(description = "Enrollments by course")
    private Map<String, Long> enrollmentsByCourse;

    @Schema(description = "Daily user registrations for the last 30 days")
    private Map<LocalDate, Long> dailyRegistrations;

    @Schema(description = "User growth percentage")
    private Double growthPercentage;

    @Schema(description = "Average user activity per day")
    private Double averageDailyActivity;
}
