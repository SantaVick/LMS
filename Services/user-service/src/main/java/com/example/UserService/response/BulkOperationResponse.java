package com.example.UserService.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@Schema(description = "Bulk operation response DTO")
public class BulkOperationResponse {

    @Schema(description = "Operation status", example = "COMPLETED")
    private String status;

    @Schema(description = "Total records processed", example = "100")
    private int totalRecords;

    @Schema(description = "Successfully processed records", example = "95")
    private int successfulRecords;

    @Schema(description = "Failed records", example = "5")
    private int failedRecords;

    @Schema(description = "Processing errors")
    private List<ProcessingError> errors;

    @Schema(description = "Result file URL (if any)")
    private String resultFileUrl;

    @Schema(description = "Operation duration in milliseconds", example = "1500")
    private long durationMs;

    @Data
    @Builder
    @Schema(description = "Processing error details")
    public static class ProcessingError {

        @Schema(description = "Record identifier", example = "john.doe@example.com")
        private String recordId;

        @Schema(description = "Error message", example = "Email already exists")
        private String error;

        @Schema(description = "Error details")
        private Map<String, Object> details;
    }
}
