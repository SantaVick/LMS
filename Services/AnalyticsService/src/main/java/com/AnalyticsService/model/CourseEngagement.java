package com.AnalyticsService.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "course_engagements")
@CompoundIndex(name = "user_course_idx", def = "{'userId': 1, 'courseId': 1}", unique = true)
public class CourseEngagement {
    @Id
    private String id;
    private String userId;
    private String courseId;
    private Double completionPercentage;
    private Integer totalTimeSpentMinutes;
    private LocalDateTime firstAccess;
    private LocalDateTime lastAccess;
    private Integer lessonsCompleted;
    private Integer totalLessons;
    private Map<String, Integer> resourceViews; // resourceId -> view count
    private LocalDateTime lastUpdated;

}
