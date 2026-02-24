package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Request for updating user profile")
public class ProfileUpdateRequest {

    @Size(max = 500, message = "Bio must be less than 500 characters")
    @Schema(description = "User biography", example = "Passionate educator with 10 years experience")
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

    @Schema(description = "Preferred language", example = "en")
    private String language;

    @Schema(description = "Website URL", example = "https://john.doe.com")
    private String website;

    @Schema(description = "LinkedIn URL", example = "https://linkedin.com/in/johndoe")
    private String linkedinUrl;

    @Schema(description = "Twitter handle", example = "@johndoe")
    private String twitterHandle;
}
