package com.hackyourfuture.analyticsapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsRecordResponse {

    private String traceId;
    private String eventType;
    private String eventSource;
    private String anonymizedSessionId;
    private LocalDateTime timestamp;
}