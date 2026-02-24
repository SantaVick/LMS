package com.gateway.Gateway_Service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import org.springframework.http.MediaType;
import reactor.core.publisher.Mono;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FallbackController {

    @GetMapping("/fallback/user")
    public ResponseEntity<String> userFallback() {
        return ResponseEntity.ok("User Service is down. Please try later.");
    }

    @GetMapping("/fallback/assessment")
    public ResponseEntity<String> assessmentFallback() {
        return ResponseEntity.ok("Assessment Service is down. Please try later.");
    }

    @GetMapping("/fallback/course")
    public ResponseEntity<String> courseFallback() {
        return ResponseEntity.ok("Course Service is down. Please try later.");
    }

    @GetMapping("/fallback/discussion")
    public ResponseEntity<String> discussionFallback() {
        return ResponseEntity.ok("Discussion Service is down. Please try later.");
    }

    @GetMapping("/fallback/notification")
    public ResponseEntity<String> notificationFallback() {
        return ResponseEntity.ok("Notification Service is down. Please try later.");
    }

    @GetMapping("/fallback/analytics")
    public ResponseEntity<String> analyticsFallback() {
        return ResponseEntity.ok("Analytics Service is down. Please try later.");
    }
}

