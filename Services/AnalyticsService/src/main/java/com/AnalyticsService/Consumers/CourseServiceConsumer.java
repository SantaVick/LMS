package com.AnalyticsService.Consumers;

import com.AnalyticsService.KafkaDTO.CourseProgressEvent;
import com.AnalyticsService.Services.AnalyticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CourseServiceConsumer {

    private final AnalyticsService analyticsService;

    @KafkaListener(topics = "${kafka.topics.course-progress}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeCourseProgress(CourseProgressEvent event) {
        log.debug("Received course progress event: {}", event.getEventId());
        analyticsService.processCourseProgress(event);
    }
}
