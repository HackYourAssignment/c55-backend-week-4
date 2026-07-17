package net.hackyourfuture.AnalyticsAPI.analyticsRecord;


import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.request.AnalyticsRecordRequest;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response.AnalyticsRecordResponse;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response.SummaryResponse;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.models.AnalyticsRecord;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/records")

public class AnalyticsRecordController {

    private final AnalyticsRecordService service;

    public AnalyticsRecordController(AnalyticsRecordService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AnalyticsRecordResponse>> getAllAnalyticsRecords(
            @Parameter(description = "Filter records from this timestamp (inclusive)", example = "2024-05-28T00:00:00Z")
            @RequestParam(required = false) Instant timeStart,

            @Parameter(description = "Filter records up to this timestamp (inclusive)", example = "2024-05-28T23:59:59Z")
            @RequestParam(required = false) Instant timeEnd,

            @Parameter(description = "Filter by event type", example = "PAGE_VIEW")
            @RequestParam(required = false) String eventType,

            @Parameter(description = "Filter by event source", example = "frontend")
            @RequestParam(required = false) String eventSource,

            @Parameter(description = "Filter by session id", example = "session12345")
            @RequestParam(required = false) String sessionId) {
        List<AnalyticsRecordResponse> filteredAnalyticsReports = service.getAll().stream()
                .filter(record -> timeStart == null || record.getTimestamp().compareTo(timeStart) >= 0)
                .filter(record -> timeEnd == null || record.getTimestamp().compareTo(timeEnd) <= 0)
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

    @GetMapping("/{traceId}")
    public ResponseEntity<AnalyticsRecordResponse> getAnalyticsRecordByTraceId(@PathVariable UUID traceId) {
        return service.findByTraceId(traceId)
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

    @PostMapping
    public ResponseEntity<AnalyticsRecordResponse> createAnalyticsRecord(@Valid @RequestBody AnalyticsRecordRequest record) {

        UUID newTraceId = UUID.randomUUID();

        AnalyticsRecord newRecord = new AnalyticsRecord(
                record.timestamp(),
                record.eventType(),
                record.eventSource(),
                record.sessionId(),
                newTraceId
        );

        service.add(newRecord);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{traceId}").buildAndExpand(newTraceId).toUri();

        return ResponseEntity.created(location)
                .body(
                        new AnalyticsRecordResponse(
                                newRecord.getTimestamp(),
                                newRecord.getEventType(),
                                newRecord.getEventSource(),
                                newRecord.getSessionId(),
                                newRecord.getTraceId()
                        )
                );
    }

    @PutMapping("/{traceId}")
    public ResponseEntity<AnalyticsRecordResponse> replaceAnalyticsReport(@PathVariable UUID traceId, @Valid @RequestBody AnalyticsRecordRequest updatedRecord) {
        AnalyticsRecord newRecord = new AnalyticsRecord(
                updatedRecord.timestamp(),
                updatedRecord.eventType(),
                updatedRecord.eventSource(),
                updatedRecord.sessionId(),
                traceId
        );

        AnalyticsRecord replaced = service.replace(traceId, newRecord);

        if (replaced == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                new AnalyticsRecordResponse(
                        replaced.getTimestamp(),
                        replaced.getEventType(),
                        replaced.getEventSource(),
                        replaced.getSessionId(),
                        replaced.getTraceId()
                )
        );
    }

    ;


    @DeleteMapping("/{traceId}")
    public ResponseEntity<Void> deleteAnalyticsReport(@PathVariable UUID traceId) {

        return service.delete(traceId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<SummaryResponse> getSummary() {
        return ResponseEntity.ok(service.getSummary());
    }

}




