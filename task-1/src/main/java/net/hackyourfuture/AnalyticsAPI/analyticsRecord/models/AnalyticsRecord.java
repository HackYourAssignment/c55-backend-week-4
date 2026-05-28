package net.hackyourfuture.AnalyticsAPI.analyticsRecord.models;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor

public class AnalyticsRecord {
    private Instant timestamp;
    private String eventType;
    private String eventSource;
    private String sessionId;
    private UUID traceId;
}
