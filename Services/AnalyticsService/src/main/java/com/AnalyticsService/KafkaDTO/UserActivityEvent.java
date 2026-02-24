package com.AnalyticsService.KafkaDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserActivityEvent {
    private String eventId;
    private String userId;
    private String courseId;
    private String activityType;
    private String resourceId;
    private LocalDateTime timestamp;
    private Integer durationSeconds;
    private Map<String, Object> metadata;
}
