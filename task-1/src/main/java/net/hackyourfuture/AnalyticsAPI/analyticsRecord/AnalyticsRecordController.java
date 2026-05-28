package net.hackyourfuture.AnalyticsAPI.analyticsRecord;


import net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response.AnalyticsRecordResponse;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.models.AnalyticsRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/records")
public class AnalyticsRecordController {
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

    @GetMapping
    public ResponseEntity<List<AnalyticsRecordResponse>> getAllAnalyticsRecords(
            @RequestParam(required=false) Instant timeStart,
            @RequestParam(required=false) Instant timeEnd,
            @RequestParam(required=false) String eventType,
            @RequestParam(required=false) String eventSource,
            @RequestParam(required=false) String sessionId){
List<AnalyticsRecordResponse> filteredAnalyticsReports = analyticsRecords.stream()
        .filter(record -> timeStart == null || record.getTimestamp().compareTo(timeStart) >= 0)
        .filter(record -> timeEnd == null || record.getTimestamp().compareTo(timeEnd) <=0)
        .filter(record -> eventType == null || record.getEventType().equalsIgnoreCase(eventType))
        .filter(record -> eventSource == null || record.getEventSource().equalsIgnoreCase(eventSource))
        .filter(record -> sessionId == null || record.getSessionId().equals(sessionId))
        .map(record -> new AnalyticsRecordResponse(
                record.getTimestamp(),
                record.getEventType(),
                record.getEventSource(),
                record.getSessionId(),
                record.getTraceId()

        )).toList();

return ResponseEntity.ok(filteredAnalyticsReports);
    }

    @GetMapping ("/{traceId}")
    public ResponseEntity<AnalyticsRecordResponse> getAnalyticsRecordByTraceId(@PathVariable UUID traceId){
        return analyticsRecords.stream()
                .filter(record -> traceId.equals(record.getTraceId()))
                .findFirst()
                .map(record -> new AnalyticsRecordResponse(
                    record.getTimestamp(),
                    record.getEventType(),
                    record.getEventSource(),
                    record.getSessionId(),
                    record.getTraceId()
                ))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}


//POST
//POST create record


//PUT
//PUT replace record
///records/{traceId}
//
//DELETE
//DELETE record
///records/{traceId}
//
//GET summary
//GET summary
///records/summary
