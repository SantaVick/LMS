package com.Notification.service;

import com.Notification.Model.Notification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class inAppMessageService {
    public void sendInAppMessage(Notification notification) {
        // Store in-app message in database for user to retrieve
        // This could be extended to use WebSocket for real-time delivery
        log.info("In-app message stored for user: {}", notification.getUserId());
        log.info("In-App Message - Title: {}, Body: {}", notification.getTitle(), notification.getMessage());
    }


}
