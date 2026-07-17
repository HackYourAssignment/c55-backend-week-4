package net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

public record AnalyticsRecordResponse (@Schema(example = "2024-05-28T10:15:30Z") Instant timestamp,
                                       @Schema(example = "PAGE_VIEW") String eventType,
                                       @Schema(example = "frontend") String eventSource,
                                       @Schema(example = "session12345") String sessionId,
                                       @Schema(example = "11111111-1111-1111-1111-111111111111") UUID traceId){
}
