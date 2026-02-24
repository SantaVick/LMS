package com.Notification.controller;

import com.Notification.dto.NotificationRequest;
import com.Notification.dto.NotificationResponse;
import com.Notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final NotificationService notificationService;

    @PostMapping("/n8n/notification")
    public ResponseEntity<Map<String, Object>> receiveFromN8n(
            @Valid @RequestBody NotificationRequest request,
            @RequestHeader(value = "X-Webhook-Secret", required = false) String webhookSecret) {

        log.info("Received webhook from n8n for user: {}", request.getUserId());

        // Optional: Validate webhook secret
        // validateWebhookSecret(webhookSecret);

        NotificationResponse response = notificationService.sendNotification(request);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("notificationId", response.getId());
        result.put("status", response.getStatus());
        result.put("message", "Notification processed successfully");

        return ResponseEntity.ok(result);
    }

    @PostMapping("/n8n/bulk-notification")
    public ResponseEntity<Map<String, Object>> receiveBulkFromN8n(
            @Valid @RequestBody List<NotificationRequest> requests,
            @RequestHeader(value = "X-Webhook-Secret", required = false) String webhookSecret) {

        log.info("Received bulk webhook from n8n with {} notifications", requests.size());

        List<NotificationResponse> responses = requests.stream()
                .map(notificationService::sendNotification)
                .collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("processedCount", responses.size());
        result.put("notifications", responses);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/n8n/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "healthy");
        status.put("service", "notification-service");
        status.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(status);
    }
}