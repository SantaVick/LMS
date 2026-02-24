package com.Notification.kafka;

import com.Notification.dto.NotificationRequest;
import com.Notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor

public class NotificationConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "notifications")
    public void consumeNotification(NotificationRequest request) {
        log.info("Received notification request from Kafka: {}", request);
        try {
            notificationService.sendNotification(request);
        } catch (Exception e) {
            log.error("Failed to process notification from Kafka: {}", e.getMessage());
        }
    }
}
