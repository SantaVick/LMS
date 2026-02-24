package com.Notification.dto;

import com.Notification.Model.Notification;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class UserPreferencesRequest {
    @NotBlank(message = "User ID is required")
    private String userId;

    private Map<Notification.NotificationType, Boolean> channelPreferences;
    private Boolean emailEnabled;
    private Boolean pushEnabled;
    private Boolean inAppEnabled;

    @Email(message = "Invalid email format")
    private String email;

    private String deviceToken;
}
