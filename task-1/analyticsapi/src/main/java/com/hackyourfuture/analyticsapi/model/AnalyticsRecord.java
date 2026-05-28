package com.hackyourfuture.analyticsapi.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnalyticsRecord {
    private String traceId;
    private String eventType;
    private String eventSource;
    private String anonymizedSessionId;
    private LocalDateTime timestamp;
}
