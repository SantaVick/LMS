package com.Discussion.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserReputationService {
    public void awardPoints(Long userId, int points, String reason) {
        // TODO: implement actual reputation logic (DB update, event, etc.)
        log.info("Awarded {} points to user {} for {}", points, userId, reason);
    }
}
