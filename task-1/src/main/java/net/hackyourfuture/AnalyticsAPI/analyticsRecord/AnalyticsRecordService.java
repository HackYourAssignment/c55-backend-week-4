package net.hackyourfuture.AnalyticsAPI.analyticsRecord;

import net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response.SummaryResponse;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.models.AnalyticsRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsRecordService {
    private final List<AnalyticsRecord> analyticsRecords = new ArrayList<>(List.of(
            new AnalyticsRecord(
                    Instant.parse("2024-05-28T10:15:30Z"),
                    "PAGE_VIEW",
                    "frontend",
                    "session12345",
                    UUID.fromString("11111111-1111-1111-1111-111111111111")
            ),
            new AnalyticsRecord(
                    Instant.parse("2024-05-28T13:16:10Z"),
                    "BUTTON_CLICK",
                    "frontend",
                    "session12345",
                    UUID.fromString("22222222-2222-2222-2222-222222222222")
            ),
            new AnalyticsRecord(
                    Instant.parse("2024-05-28T17:05:00Z"),
                    "LOGIN_ATTEMPT",
                    "mobile",
                    "mobileSession98765",
                    UUID.fromString("33333333-3333-3333-3333-333333333333")
            ),
            new AnalyticsRecord(
                    Instant.parse("2024-05-28T21:30:45Z"),
                    "NAVIGATION",
                    "frontend",
                    "session55555",
                    UUID.fromString("44444444-4444-4444-4444-444444444444")
            )

    ));

    public List<AnalyticsRecord> getAll() {
        return Collections.unmodifiableList(analyticsRecords);
    }

    public Optional<AnalyticsRecord> findByTraceId(UUID traceId) {
        return analyticsRecords.stream()
                .filter(record -> record.getTraceId().equals(traceId))
                .findFirst();
    }

    public AnalyticsRecord add(AnalyticsRecord record) {
        analyticsRecords.add(record);
        return record;
    }

    public AnalyticsRecord replace(UUID traceId, AnalyticsRecord newReport) {
        for (int i = 0; i < analyticsRecords.size(); i++) {
            if (analyticsRecords.get(i).getTraceId().equals(traceId)) {
                analyticsRecords.set(i, newReport);
                return newReport;
            }
        }
        return null;
    }

    public boolean delete(UUID traceId) {
        return analyticsRecords.removeIf(report -> report.getTraceId().equals(traceId));
    }

    public SummaryResponse getSummary() {
        long totalRecords = analyticsRecords.size();

        Map<String, Long> eventsByType = analyticsRecords.stream().
                collect(Collectors.groupingBy(AnalyticsRecord::getEventType, Collectors.counting()));


        long uniqueSessions = analyticsRecords.stream().map(AnalyticsRecord::getSessionId).distinct().count();

        return new SummaryResponse(totalRecords, eventsByType, uniqueSessions);
    }
}
