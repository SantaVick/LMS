package com.AnalyticsService.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "user_activities")
@CompoundIndex(name = "user_timestamp_idx", def = "{'userId': 1, 'timestamp': -1}")
@CompoundIndex(name = "course_activity_idx", def = "{'courseId': 1, 'activityType': 1, 'timestamp': 1}")
public class UserActivity {
    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private String courseId;

    private String activityType; // LOGIN, VIEW_LESSON, COMPLETE_QUIZ, etc.
    private String resourceId;
    private LocalDateTime timestamp;
    private Integer durationSeconds;
    private ActivityMetadata metadata;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ActivityMetadata {
        private String ipAddress;
        private String deviceType;
        private String browser;
    }


}
