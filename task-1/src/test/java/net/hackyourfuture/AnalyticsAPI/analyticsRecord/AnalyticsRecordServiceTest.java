package net.hackyourfuture.AnalyticsAPI.analyticsRecord;

import net.hackyourfuture.AnalyticsAPI.analyticsRecord.dto.response.SummaryResponse;
import net.hackyourfuture.AnalyticsAPI.analyticsRecord.models.AnalyticsRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsRecordServiceTest {
    private AnalyticsRecordService service;

    @BeforeEach
    void setUp(){
        service = new AnalyticsRecordService();
    }

    private AnalyticsRecord createTestRecord(UUID traceId) {
        return new AnalyticsRecord(
                Instant.now(),
                "TEST_EVENT",
                "backend",
                "session123",
                traceId
        );
    }


    @Test
    void testAddRecord() {
        AnalyticsRecord record = createTestRecord(UUID.randomUUID());

        service.add(record);

        assertTrue(service.getAll().contains(record));
    }

    @Test
    void testFindRecordByTraceId() {
        UUID traceId = UUID.randomUUID();
        AnalyticsRecord record = createTestRecord(traceId);

        service.add(record);

        Optional<AnalyticsRecord> foundedRecord = service.findByTraceId(traceId);
        assertTrue(foundedRecord.isPresent());
        assertEquals("TEST_EVENT", foundedRecord.get().getEventType());
    }



    @Test
    void testReplaceRecord() {
        UUID traceId = UUID.randomUUID();

        AnalyticsRecord original = createTestRecord(traceId);

        service.add(original);

        AnalyticsRecord updated = new AnalyticsRecord(
                Instant.now(),
                "NEW_EVENT",
                "backend",
                "session2",
                traceId
        );

        AnalyticsRecord result = service.replace(traceId, updated);

        assertNotNull(result);
        assertEquals("NEW_EVENT", result.getEventType());
        assertEquals("backend", result.getEventSource());

    }

    @Test
    void testReplaceRecordNotFound() {
        AnalyticsRecord updated = createTestRecord(UUID.randomUUID());

        AnalyticsRecord result = service.replace(UUID.randomUUID(), updated);

        assertNull(result);
    }

    @Test
    void testDeleteRecord() {
        UUID traceId = UUID.randomUUID();

        AnalyticsRecord record = createTestRecord(traceId);

        service.add(record);

        boolean deleted = service.delete(traceId);

        assertTrue(deleted);
        assertFalse(service.findByTraceId(traceId).isPresent());
    }

    @Test
    void getSummary() {
        SummaryResponse summary = service.getSummary();

        assertTrue(summary.totalRecords() >= 0);
        assertNotNull(summary.eventsByType());
        assertTrue(summary.uniqueSessions() >= 0);
    }
}