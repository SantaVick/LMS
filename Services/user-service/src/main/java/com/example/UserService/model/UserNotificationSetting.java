package com.example.UserService.model;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_notification_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserNotificationSetting extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType notificationType;

    @Column(nullable = false)
    private boolean emailEnabled = true;

    @Column(nullable = false)
    private boolean smsEnabled = false;

    @Column(nullable = false)
    private boolean pushEnabled = true;

    @Column(nullable = false)
    private boolean inAppEnabled = true;

    public enum NotificationType {
        COURSE_ANNOUNCEMENT, GRADE_UPDATE, DEADLINE_REMINDER,
        COURSE_INVITATION, SYSTEM_ALERT, NEW_MESSAGE, CERTIFICATE_READY
    }
}
