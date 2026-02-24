package com.AnalyticsService.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collation = "analytics_summaries")
public class AnalyticsSummary {
    @Id
    private String id;
    private LocalDate summaryDate;
    private String courseId;
    private Long totalEnrollments;
    private Long activeUsers;
    private Double averageCompletionRate;
    private Map<String, Long> dailyActivities; // activityType -> count
    private Integer newEnrollments;
}
