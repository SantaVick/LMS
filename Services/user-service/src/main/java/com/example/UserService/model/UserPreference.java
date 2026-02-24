package com.example.UserService.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreference extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private boolean emailNotifications = true;

    private boolean smsNotifications = false;

    private boolean pushNotifications = true;

    private boolean inAppNotifications = true;

    private boolean marketingEmails = false;

    @Enumerated(EnumType.STRING)
    private ThemePreference theme = ThemePreference.LIGHT;

    private boolean highContrastMode = false;

    private boolean screenReaderCompatible = false;

    private Integer fontSize = 14;

    @Column(nullable = false)
    private boolean profilePublic = true;

    @Column(nullable = false)
    private boolean showEmailPublic = false;

    @Column(nullable = false)
    private boolean showActivityPublic = true;

    public enum ThemePreference {
        LIGHT, DARK, AUTO
    }
}