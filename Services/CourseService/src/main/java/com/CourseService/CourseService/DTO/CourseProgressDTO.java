package com.CourseService.CourseService.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CourseProgressDTO {

    private Long courseId;
    private String courseTitle;
    private String studentId;
    private Double overallProgress;
    private Long completedContents;
    private Long totalContents;
    private Integer totalTimeSpent;
    private LocalDateTime lastAccessed;
}
