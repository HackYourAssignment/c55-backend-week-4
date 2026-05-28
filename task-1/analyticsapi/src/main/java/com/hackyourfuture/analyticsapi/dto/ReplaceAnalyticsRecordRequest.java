package com.hackyourfuture.analyticsapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReplaceAnalyticsRecordRequest {

    @NotBlank(message = "Event type must not be blank")
    private String eventType;

    @NotBlank(message = "Event source must not be blank")
    private String eventSource;

    @NotBlank(message = "Anonymized session ID must not be blank")
    private String anonymizedSessionId;

    @NotNull(message = "Timestamp is required")
    private LocalDateTime timestamp;
}