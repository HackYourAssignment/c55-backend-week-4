package net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


import java.time.Instant;

public record AnalyticsRecordRequest (
        @NotNull(message = "Timestamp is required.")
        Instant timestamp,

        @NotBlank(message = "Event type is required.")
        String eventType,

        @NotBlank(message = "Event source is required.")
        String eventSource,

        @NotBlank(message = "Session id is required.")
        @Size(min = 6, max = 64, message = "Session id must be between 6 and 64 symbols.")
        String sessionId) {
}
