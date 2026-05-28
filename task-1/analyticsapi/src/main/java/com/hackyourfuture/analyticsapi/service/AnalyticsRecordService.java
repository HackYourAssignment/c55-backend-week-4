package com.hackyourfuture.analyticsapi.service;

import com.hackyourfuture.analyticsapi.dto.AnalyticsRecordResponse;
import com.hackyourfuture.analyticsapi.dto.AnalyticsSummaryResponse;
import com.hackyourfuture.analyticsapi.dto.CreateAnalyticsRecordRequest;
import com.hackyourfuture.analyticsapi.dto.ReplaceAnalyticsRecordRequest;
import com.hackyourfuture.analyticsapi.exception.AnalyticsRecordNotFoundException;
import com.hackyourfuture.analyticsapi.exception.InvalidDateRangeException;
import com.hackyourfuture.analyticsapi.model.AnalyticsRecord;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AnalyticsRecordService {

    private final Map<String, AnalyticsRecord> records = new HashMap<>();

    /**
     * Creates a new analytics record with a freshly generated trace ID and stores it.
     *
     * @param request the validated payload containing the record's fields
     * @return the persisted record mapped to its response representation
     */
    public AnalyticsRecordResponse createRecord(CreateAnalyticsRecordRequest request) {
        String traceId = UUID.randomUUID().toString();

        AnalyticsRecord record = AnalyticsRecord.builder()
                .traceId(traceId)
                .eventType(request.getEventType())
                .eventSource(request.getEventSource())
                .anonymizedSessionId(request.getAnonymizedSessionId())
                .timestamp(request.getTimestamp())
                .build();

        records.put(traceId, record);

        return mapToResponse(record);
    }

    /**
     * Returns every stored analytics record as a list of response DTOs.
     *
     * @return the list of all analytics records (empty if none exist)
     */
    public List<AnalyticsRecordResponse> getAllRecords() {
        return records.values()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Retrieves a single analytics record by its trace ID.
     *
     * @param traceId the unique identifier of the record to fetch
     * @return the matching analytics record
     * @throws AnalyticsRecordNotFoundException if no record exists for the given trace ID
     */
    public AnalyticsRecordResponse getRecordByTraceId(String traceId) {
        AnalyticsRecord record = records.get(traceId);

        if (record == null) {
            throw new AnalyticsRecordNotFoundException(
                    "Analytics record not found with trace ID: " + traceId
            );
        }

        return mapToResponse(record);
    }

    /**
     * Deletes the analytics record identified by the given trace ID.
     *
     * @param traceId the unique identifier of the record to delete
     * @throws AnalyticsRecordNotFoundException if no record exists for the given trace ID
     */
    public void deleteRecord(String traceId) {
        AnalyticsRecord record = records.get(traceId);

        if (record == null) {
            throw new AnalyticsRecordNotFoundException(
                    "Analytics record not found with trace ID: " + traceId
            );
        }

        records.remove(traceId);
    }

    /**
     * Fully replaces the analytics record identified by the given trace ID with
     * the values from the supplied request.
     *
     * @param traceId the unique identifier of the record to replace
     * @param request the validated payload containing the new field values
     * @return the updated record mapped to its response representation
     * @throws AnalyticsRecordNotFoundException if no record exists for the given trace ID
     */
    public AnalyticsRecordResponse replaceRecord(String traceId, ReplaceAnalyticsRecordRequest request) {
        if (!records.containsKey(traceId)) {
            throw new AnalyticsRecordNotFoundException(
                    "Analytics record not found with trace ID: " + traceId
            );
        }

        AnalyticsRecord updatedRecord = AnalyticsRecord.builder()
                .traceId(traceId)
                .eventType(request.getEventType())
                .eventSource(request.getEventSource())
                .anonymizedSessionId(request.getAnonymizedSessionId())
                .timestamp(request.getTimestamp())
                .build();

        records.put(traceId, updatedRecord);

        return mapToResponse(updatedRecord);
    }

    /**
     * Returns the subset of analytics records that match all supplied filters.
     * Each filter parameter is optional; {@code null} values are skipped.
     * String comparisons for {@code eventType} and {@code eventSource} are
     * case-insensitive. Timestamp bounds are inclusive on both ends.
     *
     * @param eventType   optional event type to match (case-insensitive)
     * @param eventSource optional event source to match (case-insensitive)
     * @param startTime   optional inclusive lower bound on record timestamp
     * @param endTime     optional inclusive upper bound on record timestamp
     * @return the matching analytics records (empty list if none match)
     * @throws InvalidDateRangeException if {@code startTime} is after {@code endTime}
     */
    public List<AnalyticsRecordResponse> getFilteredRecords(
            String eventType,
            String eventSource,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        validateDateRange(startTime, endTime);

        return records.values()
                .stream()
                .filter(record -> eventType == null || record.getEventType().equalsIgnoreCase(eventType))
                .filter(record -> eventSource == null || record.getEventSource().equalsIgnoreCase(eventSource))
                .filter(record -> startTime == null || !record.getTimestamp().isBefore(startTime))
                .filter(record -> endTime == null || !record.getTimestamp().isAfter(endTime))
                .map(this::mapToResponse)
                .toList();
    }

    /**
     * Computes an aggregated summary of all stored analytics records, including
     * the total record count, a count per event type, and the number of distinct
     * anonymized sessions.
     *
     * @return the aggregated summary across all stored records
     */
    public AnalyticsSummaryResponse getSummary() {
        Map<String, Integer> totalsByEventType = new HashMap<>();
        Set<String> uniqueSessions = new HashSet<>();

        for (AnalyticsRecord record : records.values()) {
            totalsByEventType.put(
                    record.getEventType(),
                    totalsByEventType.getOrDefault(record.getEventType(), 0) + 1
            );
            uniqueSessions.add(record.getAnonymizedSessionId());
        }

        return AnalyticsSummaryResponse.builder()
                .totalRecords(records.size())
                .totalsByEventType(totalsByEventType)
                .uniqueSessions(uniqueSessions.size())
                .build();
    }

    /**
     * Validates that the provided date range is well-formed when both bounds are
     * supplied. A {@code null} bound is treated as unbounded and is therefore valid.
     *
     * @param startTime the lower bound of the range, or {@code null} if unbounded
     * @param endTime   the upper bound of the range, or {@code null} if unbounded
     * @throws InvalidDateRangeException if both bounds are non-null and {@code startTime}
     *                                   is after {@code endTime}
     */
    private void validateDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime != null && endTime != null && startTime.isAfter(endTime)) {
            throw new InvalidDateRangeException("startTime must be before endTime");
        }
    }

    /**
     * Converts an internal {@link AnalyticsRecord} domain object into its outward
     * facing {@link AnalyticsRecordResponse} representation.
     *
     * @param record the domain record to convert
     * @return the response DTO populated from the given record
     */
    private AnalyticsRecordResponse mapToResponse(AnalyticsRecord record) {
        return AnalyticsRecordResponse.builder()
                .traceId(record.getTraceId())
                .eventType(record.getEventType())
                .eventSource(record.getEventSource())
                .anonymizedSessionId(record.getAnonymizedSessionId())
                .timestamp(record.getTimestamp())
                .build();
    }
}
