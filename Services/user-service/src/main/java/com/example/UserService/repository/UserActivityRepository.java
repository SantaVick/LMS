package com.example.UserService.repository;

import com.example.UserService.model.UserActivity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, UUID> {

    Page<UserActivity> findByUserId(UUID userId, Pageable pageable);

    @Query("""
        SELECT a
        FROM UserActivity a
        WHERE a.user.id = :userId
          AND a.activityTime >= :since
    """)
    List<UserActivity> findUserActivitiesSince(
            @Param("userId") UUID userId,
            @Param("since") LocalDateTime since
    );

    @Query("""
        SELECT a
        FROM UserActivity a
        WHERE a.activityTime BETWEEN :start AND :end
    """)
    Page<UserActivity> findActivitiesBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable
    );
}
