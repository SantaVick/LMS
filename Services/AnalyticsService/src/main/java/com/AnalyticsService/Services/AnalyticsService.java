package com.AnalyticsService.Services;

import com.AnalyticsService.KafkaDTO.CourseProgressEvent;
import com.AnalyticsService.KafkaDTO.UserActivityEvent;
import com.AnalyticsService.Repository.CourseEngagementRepository;
import com.AnalyticsService.Repository.UserActivityRepository;
import com.AnalyticsService.model.AnalyticsSummary;
import com.AnalyticsService.model.CourseEngagement;
import com.AnalyticsService.model.UserActivity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserActivityRepository userActivityRepository;
    private final CourseEngagementRepository courseEngagementRepository;
    private final MongoTemplate mongoTemplate;

    // Stream processing for user activity
    @Async
    public void processUserActivity(UserActivityEvent event) {
        try {
            // Convert to domain model
            UserActivity activity = mapToUserActivity(event);

            // Save activity
            userActivityRepository.save(activity);

            // Incremental update of engagement metrics
            updateEngagementMetrics(event);

            log.debug("Processed user activity: {}", event.getEventId());
        } catch (Exception e) {
            log.error("Failed to process user activity: {}", event.getEventId(), e);
        }
    }

    public void processCourseProgress(CourseProgressEvent event) {
        Optional<CourseEngagement> existingEngagement =
                courseEngagementRepository.findByUserIdAndCourseId(event.getUserId(), event.getCourseId());

        CourseEngagement engagement = existingEngagement.orElseGet(() ->
                new CourseEngagement(null, event.getUserId(), event.getCourseId(),
                        0.0, 0, LocalDateTime.now(), LocalDateTime.now(), 0, 0, new HashMap<>(), LocalDateTime.now()));

        // Update engagement metrics
        engagement.setCompletionPercentage(event.getProgressPercentage());
        engagement.setLastAccess(event.getTimestamp());
        engagement.setLastUpdated(LocalDateTime.now());

        courseEngagementRepository.save(engagement);
    }

    private UserActivity mapToUserActivity(UserActivityEvent event) {
        UserActivity activity = new UserActivity();
        activity.setUserId(event.getUserId());
        activity.setCourseId(event.getCourseId());
        activity.setActivityType(event.getActivityType());
        activity.setResourceId(event.getResourceId());
        activity.setTimestamp(event.getTimestamp());
        activity.setDurationSeconds(event.getDurationSeconds());

        if (event.getMetadata() != null) {
            UserActivity.ActivityMetadata metadata = new UserActivity.ActivityMetadata();
            metadata.setIpAddress((String) event.getMetadata().get("ipAddress"));
            metadata.setDeviceType((String) event.getMetadata().get("deviceType"));
            metadata.setBrowser((String) event.getMetadata().get("browser"));
            activity.setMetadata(metadata);
        }

        return activity;
    }

    private void updateEngagementMetrics(UserActivityEvent event) {
        // Incremental update logic for real-time metrics
        // This can be enhanced with more complex business logic
    }

    // Performance optimized queries with time windows
    public Map<String, Object> getCourseAnalytics(String courseId, LocalDateTime since) {
        Map<String, Object> analytics = new HashMap<>();

        // Parallel execution of multiple metrics
        CompletableFuture<Object> engagementStats = getEngagementStatsAsync(courseId, since);
        CompletableFuture<Object> completionStats = getCompletionStatsAsync(courseId);
        CompletableFuture<Object> userActivityTrend = getUserActivityTrendAsync(courseId, since);

        try {
            analytics.put("engagement", engagementStats.get());
            analytics.put("completion", completionStats.get());
            analytics.put("activityTrend", userActivityTrend.get());
        } catch (Exception e) {
            log.error("Error gathering course analytics", e);
        }

        return analytics;
    }

    @Async
    public CompletableFuture<Object> getEngagementStatsAsync(String courseId, LocalDateTime since) {
        return CompletableFuture.completedFuture(
                userActivityRepository.getEngagementStats(courseId, since)
        );
    }

    @Async
    public CompletableFuture<Object> getCompletionStatsAsync(String courseId) {
        return CompletableFuture.completedFuture(
                courseEngagementRepository.getCourseCompletionStats(courseId)
        );
    }

    @Async
    public CompletableFuture<Object> getUserActivityTrendAsync(String courseId, LocalDateTime since) {
        // Implement time-series aggregation for activity trends
        return CompletableFuture.completedFuture(Collections.emptyMap());
    }

    // Batch processing for summary generation
    @Async
    public void generateDailySummary(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        // Get distinct courses with activity
        List<String> activeCourses = getActiveCourses(startOfDay, endOfDay);

        for (String courseId : activeCourses) {
            AnalyticsSummary summary = generateCourseSummary(courseId, date);
            // Save summary for fast reporting
        }
    }

    private List<String> getActiveCourses(LocalDateTime start, LocalDateTime end) {
        // Efficient distinct query with time window
        return userActivityRepository.findDistinctCourseIdsByTimestampBetween(start, end);
    }

    private AnalyticsSummary generateCourseSummary(String courseId, LocalDate date) {
        // Use aggregation framework for efficient summary generation
        return new AnalyticsSummary(); // Implement aggregation logic
    }
}
