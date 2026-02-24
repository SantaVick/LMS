package com.Notification.controller;

import com.Notification.dto.UserPreferencesRequest;
import com.Notification.Model.UserPreferences;
import com.Notification.service.UserPreferencesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
public class UserPreferencesController {

    private final UserPreferencesService userPreferencesService;

    @GetMapping("/{userId}")
    public ResponseEntity<UserPreferences> getUserPreferences(@PathVariable String userId) {
        return ResponseEntity.ok(userPreferencesService.getUserPreferences(userId));
    }

    @PutMapping
    public ResponseEntity<UserPreferences> updateUserPreferences(
            @Valid @RequestBody UserPreferencesRequest request) {
        return ResponseEntity.ok(userPreferencesService.updateUserPreferences(request));
    }
}
