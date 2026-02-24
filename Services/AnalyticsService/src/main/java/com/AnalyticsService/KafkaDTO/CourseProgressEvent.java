package com.AnalyticsService.KafkaDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseProgressEvent {
    private String eventId;
    private String userId;
    private String courseId;
    private Double progressPercentage;
    private String lessonId;
    private LocalDateTime timestamp;
    private String action; // STARTED, COMPLETED, PAUSED
}
