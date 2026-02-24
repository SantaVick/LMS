package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
@Schema(description = "Request for bulk user import")
public class BulkImportRequest {

    @Schema(description = "CSV file containing user data")
    private MultipartFile file;

    @NotBlank(message = "User type is required")
    @Schema(description = "Type of users to import", example = "STUDENT")
    private String userType;

    @Schema(description = "Send welcome email", example = "true")
    private boolean sendWelcomeEmail = true;

    @Schema(description = "Notify users about account creation", example = "true")
    private boolean notifyUsers = true;
}
