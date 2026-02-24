package com.example.UserService.model;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserActivity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType activityType;

    @Column(nullable = false)
    private String description;

    private String ipAddress;

    private String userAgent;

    private String resourceId;

    private String resourceType;

    @Column(nullable = false)
    private LocalDateTime activityTime;

    public enum ActivityType {
        LOGIN, LOGOUT, COURSE_ACCESS, PROFILE_UPDATE,
        ENROLLMENT, COMPLETION, GRADE_UPDATE, PASSWORD_CHANGE
    }
}