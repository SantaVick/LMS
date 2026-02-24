package com.AnalyticsService.Repository;

import com.AnalyticsService.model.CourseEngagement;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseEngagementRepository extends MongoRepository<CourseEngagement, String> {
    Optional<CourseEngagement> findByUserIdAndCourseId(String userId, String courseId);

    // Aggregation for course completion rates
    @Aggregation(pipeline = {
            "{ $match: { 'courseId': ?0 } }",
            "{ $group: { _id: null, avgCompletion: { $avg: '$completionPercentage' }, totalUsers: { $sum: 1 }, completedUsers: { $sum: { $cond: [{ $gte: ['$completionPercentage', 100] }, 1, 0] } } } }",
            "{ $project: { _id: 0, averageCompletionRate: '$avgCompletion', totalEnrolled: '$totalUsers', completedCount: '$completedUsers', completionRate: { $multiply: [{ $divide: ['$completedUsers', '$totalUsers'] }, 100] } } }"
    })
    CompletionStats getCourseCompletionStats(String courseId);

    interface CompletionStats {
        Double getAverageCompletionRate();
        Long getTotalEnrolled();
        Long getCompletedCount();
        Double getCompletionRate();
    }

}
