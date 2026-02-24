package com.example.UserService.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String bio;

    private String avatarUrl;

    private String phoneNumber;

    private LocalDate dateOfBirth;

    private String address;

    private String city;

    private String country;

    private String postalCode;

    @Column(nullable = false)
    private String timezone;

    @Column(nullable = false)
    private String language;

    private String website;

    private String linkedinUrl;

    private String twitterHandle;
}
