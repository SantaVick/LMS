package com.AnalyticsService.Consumers;

import com.AnalyticsService.KafkaDTO.UserActivityEvent;
import com.AnalyticsService.Services.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserActivityConsumer {

    private final AnalyticsService analyticsService;


    @KafkaListener(topics = "${kafka.topics.user-activity}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeUserActivity(UserActivityEvent event) {
        log.debug("Received user activity event: {}", event.getEventId());

        // Async processing for better throughput
        CompletableFuture.runAsync(() -> {
            try {
                // Correct method call - pass the event object, not 'this'
                analyticsService.processUserActivity(event);
                log.debug("Successfully processed user activity event: {}", event.getEventId());
            } catch (Exception e) {
                log.error("Error processing user activity event: {}", event.getEventId(), e);
            }
        });
    }

}
