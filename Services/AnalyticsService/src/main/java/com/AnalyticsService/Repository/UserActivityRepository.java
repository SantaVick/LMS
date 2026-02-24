package com.AnalyticsService.Repository;

import com.AnalyticsService.model.UserActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityRepository extends MongoRepository<UserActivity, String> {

    @Query(value = "{'userId': ?0, 'timestamp': {$gte: ?1}}", fields = "{'activityType': 1, 'timestamp': 1, 'courseId': 1}")
    Page<UserActivity> findRecentActivitiesByUser(String userId, LocalDateTime since, Pageable pageable);

    // Aggregation for engagement metrics
    @Aggregation(pipeline = {
            "{ $match: { 'courseId': ?0, 'timestamp': { $gte: ?1 } } }",
            "{ $group: { _id: '$activityType', count: { $sum: 1 }, uniqueUsers: { $addToSet: '$userId' } } }",
            "{ $project: { activityType: '$_id', totalCount: '$count', uniqueUserCount: { $size: '$uniqueUsers' } } }"
    })
    List<EngagementStats> getEngagementStats(String courseId, LocalDateTime since);

    interface EngagementStats {
        String getActivityType();

        Long getTotalCount();

        Integer getUniqueUserCount();
    }

    // Time-window optimized query
    @Query(value = "{'timestamp': {$gte: ?0, $lte: ?1}}", count = true)
    Long countActivitiesInTimeWindow(LocalDateTime start, LocalDateTime end);

    // ADD THIS MISSING METHOD - Get distinct course IDs within time window
    @Query(value = "{'timestamp': {$gte: ?0, $lte: ?1}}", fields = "{'courseId': 1}")
    List<UserActivity> findActivitiesByTimestampBetween(LocalDateTime start, LocalDateTime end);

    // Alternative implementation using aggregation for distinct course IDs
    @Aggregation(pipeline = {
            "{ $match: { 'timestamp': { $gte: ?0, $lte: ?1 } } }",
            "{ $group: { _id: '$courseId' } }",
            "{ $project: { _id: 0, courseId: '$_id' } }"
    })
    List<String> findDistinctCourseIdsByTimestampBetween(LocalDateTime start, LocalDateTime end);

    // Additional useful query methods
    @Query(value = "{'courseId': ?0, 'timestamp': {$gte: ?1}}", count = true)
    Long countActivitiesByCourseAndTime(String courseId, LocalDateTime since);

    List<UserActivity> findByUserIdAndTimestampBetween(String userId, LocalDateTime start, LocalDateTime end);
}