package com.example.UserService.response;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;

    @Size(max = 500)
    private String bio;
    private String profileImageUrl;

}
