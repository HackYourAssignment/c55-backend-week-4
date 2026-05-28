package com.hackyourfuture.analyticsapi.controller;

import com.hackyourfuture.analyticsapi.dto.AnalyticsRecordResponse;
import com.hackyourfuture.analyticsapi.dto.AnalyticsSummaryResponse;
import com.hackyourfuture.analyticsapi.dto.CreateAnalyticsRecordRequest;
import com.hackyourfuture.analyticsapi.dto.ReplaceAnalyticsRecordRequest;
import com.hackyourfuture.analyticsapi.service.AnalyticsRecordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics-records")
public class AnalyticsRecordController {

    private final AnalyticsRecordService analyticsRecordService;

    /**
     * Constructs the controller with its required service dependency.
     *
     * @param analyticsRecordService the service used to handle analytics record operations
     */
    public AnalyticsRecordController(AnalyticsRecordService analyticsRecordService) {
        this.analyticsRecordService = analyticsRecordService;
    }

    /**
     * Creates a new analytics record from the supplied payload.
     *
     * @param request the validated request body containing the new record's fields
     * @return a {@link ResponseEntity} with HTTP 201 (Created) wrapping the persisted record
     */
    @PostMapping
    public ResponseEntity<AnalyticsRecordResponse> createRecord(
            @Valid @RequestBody CreateAnalyticsRecordRequest request
    ) {
        AnalyticsRecordResponse response = analyticsRecordService.createRecord(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Returns every analytics record currently stored.
     *
     * @return the list of all analytics records (empty if none exist)
     */
    @GetMapping
    public List<AnalyticsRecordResponse> getAllRecords() {
        return analyticsRecordService.getAllRecords();
    }

    /**
     * Retrieves a single analytics record by its trace ID.
     *
     * @param traceId the unique identifier of the record to fetch
     * @return the matching analytics record
     * @throws com.hackyourfuture.analyticsapi.exception.AnalyticsRecordNotFoundException
     *         if no record exists for the given trace ID
     */
    @GetMapping("/{traceId}")
    public AnalyticsRecordResponse getRecordByTraceId(@PathVariable String traceId) {
        return analyticsRecordService.getRecordByTraceId(traceId);
    }

    /**
     * Deletes the analytics record identified by the given trace ID.
     *
     * @param traceId the unique identifier of the record to delete
     * @return a {@link ResponseEntity} with HTTP 204 (No Content) on success
     * @throws com.hackyourfuture.analyticsapi.exception.AnalyticsRecordNotFoundException
     *         if no record exists for the given trace ID
     */
    @DeleteMapping("/{traceId}")
    public ResponseEntity<Void> deleteRecord(@PathVariable String traceId) {
        analyticsRecordService.deleteRecord(traceId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Replaces the entire content of an existing analytics record.
     *
     * @param traceId the unique identifier of the record to replace
     * @param request the validated request body containing the new field values
     * @return the updated analytics record
     * @throws com.hackyourfuture.analyticsapi.exception.AnalyticsRecordNotFoundException
     *         if no record exists for the given trace ID
     */
    @PutMapping("/{traceId}")
    public AnalyticsRecordResponse replaceRecord(
            @PathVariable String traceId,
            @Valid @RequestBody ReplaceAnalyticsRecordRequest request
    ) {
        return analyticsRecordService.replaceRecord(traceId, request);
    }

    /**
     * Returns analytics records that match the supplied filter parameters. All
     * filter parameters are optional; omitted parameters are not applied to the
     * filter.
     *
     * @param eventType   optional case-insensitive event type filter
     * @param eventSource optional case-insensitive event source filter
     * @param startTime   optional inclusive lower bound on the record timestamp
     * @param endTime     optional inclusive upper bound on the record timestamp
     * @return the list of analytics records matching all supplied filters
     * @throws com.hackyourfuture.analyticsapi.exception.InvalidDateRangeException
     *         if {@code startTime} is after {@code endTime}
     */
    @GetMapping("/filter")
    public List<AnalyticsRecordResponse> getFilteredRecords(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String eventSource,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) {
        return analyticsRecordService.getFilteredRecords(eventType, eventSource, startTime, endTime);
    }

    /**
     * Produces an aggregated summary across all stored analytics records,
     * including total counts, per-event-type totals, and the number of unique
     * anonymized sessions.
     *
     * @return the aggregated summary
     */
    @GetMapping("/summary")
    public AnalyticsSummaryResponse getSummary() {
        return analyticsRecordService.getSummary();
    }
}
