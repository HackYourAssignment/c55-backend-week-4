package net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


import java.time.Instant;

public record AnalyticsRecordRequest (
        @NotNull(message = "Timestamp is required.")
        @Schema(example = "2024-05-28T10:15:30Z")
        Instant timestamp,

        @NotBlank(message = "Event type is required.")
        @Schema(example = "BUTTON_CLICK")
        String eventType,

        @NotBlank(message = "Event source is required.")
        @Schema (example = "frontend")
        String eventSource,

        @NotBlank(message = "Session id is required.")
        @Size(min = 6, max = 64, message = "Session id must be between 6 and 64 symbols.")
        @Schema(example = "mobileSession98765")
        String sessionId) {
}
