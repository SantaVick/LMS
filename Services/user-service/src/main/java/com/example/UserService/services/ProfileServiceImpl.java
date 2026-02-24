package com.example.UserService.services;

import com.example.UserService.Exceptions.ResourceNotFoundException;
import com.example.UserService.Exceptions.UserNotFoundException;
import com.example.UserService.model.User;
import com.example.UserService.model.UserProfile;
import com.example.UserService.repository.UserProfileRepository;
import com.example.UserService.repository.UserRepository;
import com.example.UserService.response.ProfileResponse;
import com.example.UserService.response.ProfileUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProfileServiceImpl implements ProfileService {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Override
    public ProfileResponse getProfile(String userId) {
        log.debug("Fetching profile for user: {}", userId);

        UUID userUuid = UUID.fromString(userId);

        UserProfile profile = profileRepository.findByUserId(userUuid)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile not found for user: " + userId));

        return ProfileResponse.fromEntity(profile);
    }

    @Override
    public ProfileResponse updateProfile(String userId, ProfileUpdateRequest request) {
        log.info("Updating profile for user: {}", userId);

        UUID userUuid = UUID.fromString(userId);

        UserProfile profile = profileRepository.findByUserId(userUuid)
                .orElseGet(() -> createProfile(userUuid));

        profile.setBio(request.getBio());
        profile.setAvatarUrl(request.getAvatarUrl());
        profile.setPhoneNumber(request.getPhoneNumber());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setAddress(request.getAddress());
        profile.setCity(request.getCity());
        profile.setCountry(request.getCountry());
        profile.setPostalCode(request.getPostalCode());
        profile.setTimezone(request.getTimezone());
        profile.setLanguage(request.getLanguage());
        profile.setWebsite(request.getWebsite());
        profile.setLinkedinUrl(request.getLinkedinUrl());
        profile.setTwitterHandle(request.getTwitterHandle());

        UserProfile updatedProfile = profileRepository.save(profile);

        return ProfileResponse.fromEntity(updatedProfile);
    }

    @Override
    public ProfileResponse updateAvatar(String userId, String avatarUrl) {
        log.info("Updating avatar for user: {}", userId);

        UUID userUuid = UUID.fromString(userId);

        UserProfile profile = profileRepository.findByUserId(userUuid)
                .orElseGet(() -> createProfile(userUuid));

        profile.setAvatarUrl(avatarUrl);

        return ProfileResponse.fromEntity(profileRepository.save(profile));
    }

    @Override
    public ProfileResponse getProfileByUsername(String username) {
        log.debug("Fetching profile by username: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found with username: " + username));

        UserProfile profile = profileRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Profile not found for user: " + user.getId()));

        return ProfileResponse.fromEntity(profile);
    }

    private UserProfile createProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found with ID: " + userId));

        UserProfile profile = UserProfile.builder()
                .user(user)
                .timezone("UTC")
                .language("en")
                .build();

        return profileRepository.save(profile);
    }
}
