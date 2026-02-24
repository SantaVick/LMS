package com.Notification.service;

import com.Notification.Model.Notification;
import com.Notification.Model.UserPreferences;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class N8nWebhookService {

    private final RestTemplate restTemplate;

    @Value("${app.notification.n8n.webhook-url}")
    private String webhookUrl;

    public void sendToN8n(Notification notification, UserPreferences preferences) {

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", notification.getUserId());
        payload.put("title", notification.getTitle());
        payload.put("message", notification.getMessage());
        payload.put("email", preferences.getEmail());
        payload.put("type", notification.getType());

        restTemplate.postForObject(webhookUrl, payload, String.class);

        log.info("Notification sent to n8n webhook");
    }
}
