package com.Notification.repository;

import com.Notification.Model.UserPreferences;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPreferencesRepository extends MongoRepository<UserPreferences,Long> {

    Optional<UserPreferences> findByUserId(String userId);
}
