package net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response;

import java.util.Map;

public record SummaryResponse(long totalRecords, Map<String, Long> eventsByType, long uniqueSessions ) {
}
