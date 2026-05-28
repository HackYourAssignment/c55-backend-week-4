package net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response;

import java.time.Instant;
import java.util.UUID;

public record AnalyticsRecordResponse (Instant timestamp, String eventType, String eventSource, String sessionId, UUID traceId){
}
