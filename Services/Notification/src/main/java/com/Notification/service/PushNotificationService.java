package com.Notification.service;

import com.Notification.Model.Notification;
import com.Notification.Model.UserPreferences;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PushNotificationService {
    public void sendPushNotification(Notification notification, UserPreferences preferences) {
        if (!preferences.isPushEnabled() || preferences.getDeviceToken() == null) {
            throw new IllegalStateException("Push notifications are disabled or device token not configured");
        }

        // Implementation for push notification services (FCM, APNS, etc.)
        // This is a mock implementation
        log.info("Sending push notification to device: {}", preferences.getDeviceToken());
        log.info("Push Notification - Title: {}, Body: {}", notification.getTitle(), notification.getMessage());
    }
}
