package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
@Schema(description = "Profile response DTO")
public class ProfileResponse {

    @Schema(description = "Profile ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @Schema(description = "User ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;

    @Schema(description = "Biography", example = "Passionate educator with 10 years experience")
    private String bio;

    @Schema(description = "Avatar URL", example = "https://example.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "Phone number", example = "+1234567890")
    private String phoneNumber;

    @Schema(description = "Date of birth", example = "1990-01-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Address", example = "123 Main St")
    private String address;

    @Schema(description = "City", example = "New York")
    private String city;

    @Schema(description = "Country", example = "USA")
    private String country;

    @Schema(description = "Postal code", example = "10001")
    private String postalCode;

    @Schema(description = "Timezone", example = "America/New_York")
    private String timezone;

    @Schema(description = "Language", example = "en")
    private String language;

    @Schema(description = "Website URL", example = "https://john.doe.com")
    private String website;

    @Schema(description = "LinkedIn URL", example = "https://linkedin.com/in/johndoe")
    private String linkedinUrl;

    @Schema(description = "Twitter handle", example = "@johndoe")
    private String twitterHandle;

    public static ProfileResponse fromEntity(com.example.UserService.model.UserProfile profile) {
        return ProfileResponse.builder()
                .id(profile.getId().toString())
                .userId(profile.getUser().getId().toString())
                .bio(profile.getBio())
                .avatarUrl(profile.getAvatarUrl())
                .phoneNumber(profile.getPhoneNumber())
                .dateOfBirth(profile.getDateOfBirth())
                .address(profile.getAddress())
                .city(profile.getCity())
                .country(profile.getCountry())
                .postalCode(profile.getPostalCode())
                .timezone(profile.getTimezone())
                .language(profile.getLanguage())
                .website(profile.getWebsite())
                .linkedinUrl(profile.getLinkedinUrl())
                .twitterHandle(profile.getTwitterHandle())
                .build();
    }
}
