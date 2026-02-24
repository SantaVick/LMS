package com.Notification.service;

import com.Notification.dto.NotificationRequest;
import com.Notification.dto.NotificationResponse;
import com.Notification.Model.Notification;
import com.Notification.Model.UserPreferences;
import com.Notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserPreferencesService userPreferencesService;
    private final EmailService emailService;
    private final PushNotificationService pushNotificationService;
    private final inAppMessageService inAppMessageService;



    public List<NotificationResponse> getUserNotifications(String userId) {
        return notificationRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private NotificationResponse mapToResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setUserId(notification.getUserId());
        response.setTitle(notification.getTitle());
        response.setMessage(notification.getMessage());
        response.setType(notification.getType());
        response.setStatus(notification.getStatus());
        response.setCreatedAt(notification.getCreatedAt());
        response.setSentAt(notification.getSentAt());
        return response;
    }

    public NotificationResponse sendNotification(NotificationRequest request) {
        log.info("Sending notification to user: {}", request.getUserId());

        // Check user preferences
        UserPreferences preferences = userPreferencesService.getUserPreferences(request.getUserId());
        if (!preferences.isChannelEnabled(request.getType())) {
            throw new IllegalArgumentException("Notification channel is disabled for user");
        }

        // Create notification record
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(request.getType());
        notification.setStatus(Notification.NotificationStatus.PENDING);
        notification.setCreatedAt(LocalDateTime.now());

        notification = notificationRepository.save(notification);

        try {
            // Send notification based on type
            switch (request.getType()) {
                case EMAIL:
                    emailService.sendEmail(
                            notification,
                            preferences,
                            request.getAdditionalData()  // Pass template data
                    );
                    break;
                case PUSH:
                    pushNotificationService.sendPushNotification(notification, preferences);
                    break;
                case IN_APP:
                    inAppMessageService.sendInAppMessage(notification);
                    break;
            }

            notification.setStatus(Notification.NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());

        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
            notification.setStatus(Notification.NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
        }

        notification = notificationRepository.save(notification);
        return mapToResponse(notification);
    }
}
