package com.Notification.Model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Data
@Document(collation = "user_preferences")
public class UserPreferences {
    @Id
    private String userId;
    private Map<Notification.NotificationType, Boolean> channelPreferences;
    private boolean emailEnabled;
    private boolean pushEnabled;
    private boolean inAppEnabled;
    private String email;
    private String deviceToken;

    public boolean isChannelEnabled(Notification.NotificationType type) {
        return channelPreferences.getOrDefault(type, true);
    }
}
