package net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Schema(example = """
        {
          "totalRecords": 4,
          "eventsByType": {
            "PAGE_VIEW": 1,
            "BUTTON_CLICK": 1,
            "LOGIN_ATTEMPT": 1,
            "NAVIGATION": 1
          },
          "uniqueSessions": 3
        }
        """)

public record SummaryResponse(long totalRecords, Map<String, Long> eventsByType, long uniqueSessions) {
}
