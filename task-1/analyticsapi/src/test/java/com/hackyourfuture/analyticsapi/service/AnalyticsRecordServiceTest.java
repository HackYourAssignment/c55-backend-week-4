package com.hackyourfuture.analyticsapi.service;

import com.hackyourfuture.analyticsapi.dto.CreateAnalyticsRecordRequest;
import com.hackyourfuture.analyticsapi.dto.ReplaceAnalyticsRecordRequest;
import com.hackyourfuture.analyticsapi.exception.AnalyticsRecordNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyticsRecordServiceTest {

    private AnalyticsRecordService analyticsRecordService;

    @BeforeEach
    void setUp() {
        analyticsRecordService = new AnalyticsRecordService();
    }

    @Test
    void createRecord_ShouldGenerateTraceId() {
        CreateAnalyticsRecordRequest request = new CreateAnalyticsRecordRequest();
        request.setEventType("BUTTON_CLICK");
        request.setEventSource("HOME_PAGE");
        request.setAnonymizedSessionId("session-123");
        request.setTimestamp(LocalDateTime.now());

        var response = analyticsRecordService.createRecord(request);

        assertNotNull(response.getTraceId());
        assertEquals("BUTTON_CLICK", response.getEventType());
    }

    @Test
    void getAllRecords_ShouldReturnAllStoredRecords() {
        CreateAnalyticsRecordRequest request = new CreateAnalyticsRecordRequest();
        request.setEventType("BUTTON_CLICK");
        request.setEventSource("HOME_PAGE");
        request.setAnonymizedSessionId("session-123");
        request.setTimestamp(LocalDateTime.now());

        analyticsRecordService.createRecord(request);

        var records = analyticsRecordService.getAllRecords();

        assertEquals(1, records.size());
    }

    @Test
    void getRecordByTraceId_ShouldThrowException_WhenRecordDoesNotExist() {
        assertThrows(
                AnalyticsRecordNotFoundException.class,
                () -> analyticsRecordService.getRecordByTraceId("fake-id")
        );
    }

    @Test
    void deleteRecord_ShouldRemoveRecord() {
        CreateAnalyticsRecordRequest request = new CreateAnalyticsRecordRequest();
        request.setEventType("BUTTON_CLICK");
        request.setEventSource("HOME_PAGE");
        request.setAnonymizedSessionId("session-123");
        request.setTimestamp(LocalDateTime.now());

        var createdRecord = analyticsRecordService.createRecord(request);

        analyticsRecordService.deleteRecord(createdRecord.getTraceId());

        assertThrows(
                AnalyticsRecordNotFoundException.class,
                () -> analyticsRecordService.getRecordByTraceId(createdRecord.getTraceId())
        );
    }

    @Test
    void replaceRecord_ShouldUpdateExistingRecord() {
        CreateAnalyticsRecordRequest createRequest = new CreateAnalyticsRecordRequest();
        createRequest.setEventType("BUTTON_CLICK");
        createRequest.setEventSource("HOME_PAGE");
        createRequest.setAnonymizedSessionId("session-123");
        createRequest.setTimestamp(LocalDateTime.now());

        var createdRecord = analyticsRecordService.createRecord(createRequest);

        ReplaceAnalyticsRecordRequest replaceRequest = new ReplaceAnalyticsRecordRequest();
        replaceRequest.setEventType("PAGE_VIEW");
        replaceRequest.setEventSource("PRODUCT_PAGE");
        replaceRequest.setAnonymizedSessionId("session-999");
        replaceRequest.setTimestamp(LocalDateTime.now());

        var updatedRecord = analyticsRecordService.replaceRecord(
                createdRecord.getTraceId(),
                replaceRequest
        );

        assertEquals("PAGE_VIEW", updatedRecord.getEventType());
        assertEquals("PRODUCT_PAGE", updatedRecord.getEventSource());
    }

    @Test
    void getSummary_ShouldReturnCorrectSummary() {
        CreateAnalyticsRecordRequest request1 = new CreateAnalyticsRecordRequest();
        request1.setEventType("BUTTON_CLICK");
        request1.setEventSource("HOME_PAGE");
        request1.setAnonymizedSessionId("session-1");
        request1.setTimestamp(LocalDateTime.now());

        CreateAnalyticsRecordRequest request2 = new CreateAnalyticsRecordRequest();
        request2.setEventType("BUTTON_CLICK");
        request2.setEventSource("PRODUCT_PAGE");
        request2.setAnonymizedSessionId("session-2");
        request2.setTimestamp(LocalDateTime.now());

        CreateAnalyticsRecordRequest request3 = new CreateAnalyticsRecordRequest();
        request3.setEventType("PAGE_VIEW");
        request3.setEventSource("HOME_PAGE");
        request3.setAnonymizedSessionId("session-1");
        request3.setTimestamp(LocalDateTime.now());

        analyticsRecordService.createRecord(request1);
        analyticsRecordService.createRecord(request2);
        analyticsRecordService.createRecord(request3);

        var summary = analyticsRecordService.getSummary();

        assertEquals(3, summary.getTotalRecords());
        assertEquals(2, summary.getTotalsByEventType().get("BUTTON_CLICK"));
        assertEquals(1, summary.getTotalsByEventType().get("PAGE_VIEW"));
        assertEquals(2, summary.getUniqueSessions());
    }

    @Test
    void getSummary_ShouldHandleEmptyRecords() {
        var summary = analyticsRecordService.getSummary();

        assertEquals(0, summary.getTotalRecords());
        assertEquals(0, summary.getUniqueSessions());
        assertTrue(summary.getTotalsByEventType().isEmpty());
    }
}
