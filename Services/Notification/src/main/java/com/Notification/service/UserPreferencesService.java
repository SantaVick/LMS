package com.Notification.service;

import com.Notification.dto.UserPreferencesRequest;
import com.Notification.Model.Notification;
import com.Notification.Model.UserPreferences;
import com.Notification.repository.UserPreferencesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class UserPreferencesService {

    private final UserPreferencesRepository userPreferencesRepository;

    public UserPreferences getUserPreferences(String userId) {
        return userPreferencesRepository.findByUserId(userId)
                .orElse(createDefaultPreferences(userId));
    }

    public UserPreferences updateUserPreferences(UserPreferencesRequest request) {
        UserPreferences preferences = getUserPreferences(request.getUserId());

        if (request.getChannelPreferences() != null) {
            preferences.setChannelPreferences(request.getChannelPreferences());
        }
        if (request.getEmailEnabled() != null) {
            preferences.setEmailEnabled(request.getEmailEnabled());
        }
        if (request.getPushEnabled() != null) {
            preferences.setPushEnabled(request.getPushEnabled());
        }
        if (request.getInAppEnabled() != null) {
            preferences.setInAppEnabled(request.getInAppEnabled());
        }
        if (request.getEmail() != null) {
            preferences.setEmail(request.getEmail());
        }
        if (request.getDeviceToken() != null) {
            preferences.setDeviceToken(request.getDeviceToken());
        }

        return userPreferencesRepository.save(preferences);
    }

    private UserPreferences createDefaultPreferences(String userId) {
        UserPreferences preferences = new UserPreferences();
        preferences.setUserId(userId);

        // Set default preferences
        HashMap<Notification.NotificationType, Boolean> defaultPrefs = new HashMap<>();
        defaultPrefs.put(Notification.NotificationType.EMAIL, true);
        defaultPrefs.put(Notification.NotificationType.PUSH, true);
        defaultPrefs.put(Notification.NotificationType.IN_APP, true);

        preferences.setChannelPreferences(defaultPrefs);
        preferences.setEmailEnabled(true);
        preferences.setPushEnabled(true);
        preferences.setInAppEnabled(true);

        return userPreferencesRepository.save(preferences);
    }
}
