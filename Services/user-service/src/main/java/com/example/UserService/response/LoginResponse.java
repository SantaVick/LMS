package com.example.UserService.response;
import com.example.UserService.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Login response DTO")
public class LoginResponse {

    @Schema(description = "User ID", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;

    @Schema(description = "User email", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Username", example = "johndoe")
    private String username;

    @Schema(description = "First name", example = "John")
    private String firstName;

    @Schema(description = "Last name", example = "Doe")
    private String lastName;

    @Schema(description = "User type/role", example = "STUDENT")
    private User.UserType userType;

    @Schema(description = "Is this the first login?", example = "true")
    private boolean isFirstLogin;

    @Schema(description = "JWT access token")
    private String accessToken;

    @Schema(description = "JWT refresh token")
    private String refreshToken;

    @Schema(description = "Token expiration in seconds", example = "3600")
    private Long expiresIn;
}
