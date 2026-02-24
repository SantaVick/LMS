package com.Discussion.Model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "user_reputation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserReputation {

    @Id
    private Long userId;

    @Builder.Default
    private Integer reputationPoints = 0;

    @ElementCollection
    @Builder.Default
    private Set<String> badges = new HashSet<>();

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public void addPoints(Integer points) {
        this.reputationPoints += points;
        checkAndAwardBadges();
    }

    private void checkAndAwardBadges() {
        if (reputationPoints >= 1000 && !badges.contains("EXPERT")) {
            badges.add("EXPERT");
        }
        if (reputationPoints >= 5000 && !badges.contains("MASTER")) {
            badges.add("MASTER");
        }
        if (reputationPoints >= 10000 && !badges.contains("LEGEND")) {
            badges.add("LEGEND");
        }
    }
}
