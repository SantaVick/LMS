package com.CourseService.CourseService.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "progress_tracking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProgressTracking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String studentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id", nullable = false)
    private CourseContent content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private Double progressPercentage;
    private Integer timeSpent;
    private Boolean isCompleted;

    @Column(nullable = false)
    private LocalDateTime lastAccessed;

    // Custom builder method for content
    public static class ProgressTrackingBuilder {
        private CourseContent content;
        private Course course;

        public ProgressTrackingBuilder content(CourseContent content) {
            this.content = content;
            // Automatically set course from content if not already set
            if (this.course == null && content != null) {
                this.course = content.getCourse();
            }
            return this;
        }

        public ProgressTrackingBuilder course(Course course) {
            this.course = course;
            return this;
        }
    }

    @PrePersist
    protected void onCreate() {
        lastAccessed = LocalDateTime.now();
        if (progressPercentage == null) progressPercentage = 0.0;
        if (timeSpent == null) timeSpent = 0;
        if (isCompleted == null) isCompleted = false;
    }
}