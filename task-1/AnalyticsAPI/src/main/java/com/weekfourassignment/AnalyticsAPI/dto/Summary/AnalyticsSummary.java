package com.weekfourassignment.AnalyticsAPI.dto.Summary;

import lombok.Data;

import java.util.Map;

@Data
public class AnalyticsSummary {

	private final long totalRecords;
	private final Map<String, Long> totalsByEventType;
	private final long uniqueSessions;
}
