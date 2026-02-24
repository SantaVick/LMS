package com.AnalyticsService.controller;

import com.AnalyticsService.Services.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<Map<String, Object>> getCourseAnalytics(@PathVariable String courseId,
                                                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {

        if (since == null) {
            since = LocalDateTime.now().minusDays(30); // Default to 30 days
        }

        Map<String, Object> analytics = analyticsService.getCourseAnalytics(courseId, since);
        return ResponseEntity.ok(analytics);
    }

    @GetMapping("/users/{userId}/engagement")
    public ResponseEntity<Map<String, Object>> getUserEngagement(
            @PathVariable String userId,
            @RequestParam(required = false) String courseId) {

        // Implementation for user engagement metrics
        return ResponseEntity.ok(Map.of());
    }


    @GetMapping("/reports/completion-rates")
    public ResponseEntity<Map<String, Object>> getCompletionRates(
            @RequestParam(required = false) String courseId) {

        // Implementation for completion rate reports
        return ResponseEntity.ok(Map.of());
    }

}
