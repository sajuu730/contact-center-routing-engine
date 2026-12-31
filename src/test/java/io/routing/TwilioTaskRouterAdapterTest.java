package io.routing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TwilioTaskRouterAdapterTest {
    private final TwilioTaskRouterAdapter adapter = new TwilioTaskRouterAdapter();

    @Test
    void mapsTaskSidToStableIdempotencyKeyAndNormalizesChannel() {
        var mapped = adapter.mapTask(new TwilioTaskRouterAdapter.TaskPayload(
                " WT123 ", "chat", " billing ", 80, 45));

        assertEquals("WT123", mapped.idempotencyKey());
        assertEquals("CHAT", mapped.task().channel());
        assertEquals("billing", mapped.task().skill());
        assertEquals(80, mapped.task().priority());
        assertEquals(45, mapped.task().slaSeconds());
    }

    @Test
    void rejectsUnsupportedChannel() {
        assertThrows(IllegalArgumentException.class, () -> adapter.mapTask(
                new TwilioTaskRouterAdapter.TaskPayload("WT1", "sms", "support", 10, 30)));
    }

    @Test
    void rejectsInvalidPriorityAndSla() {
        assertThrows(IllegalArgumentException.class, () -> adapter.mapTask(
                new TwilioTaskRouterAdapter.TaskPayload("WT1", "CALL", "support", 101, 30)));
        assertThrows(IllegalArgumentException.class, () -> adapter.mapTask(
                new TwilioTaskRouterAdapter.TaskPayload("WT2", "CALL", "support", 10, 0)));
    }

    @Test
    void mapsAvailableAndOfflineWorkerActivities() {
        var available = adapter.mapWorker(new TwilioTaskRouterAdapter.WorkerPayload(
                "WK1", "sales,billing", "Available"));
        var offline = adapter.mapWorker(new TwilioTaskRouterAdapter.WorkerPayload(
                "WK2", "support", "Unavailable"));

        assertEquals("WK1", available.externalWorkerId());
        assertEquals("AVAILABLE", available.agent().status());
        assertEquals("sales,billing", available.agent().skill());
        assertEquals("OFFLINE", offline.agent().status());
    }

    @Test
    void rejectsUnknownWorkerActivityAndMissingIdentifiers() {
        assertThrows(IllegalArgumentException.class, () -> adapter.mapWorker(
                new TwilioTaskRouterAdapter.WorkerPayload("WK1", "support", "Busy")));
        assertThrows(IllegalArgumentException.class, () -> adapter.mapTask(
                new TwilioTaskRouterAdapter.TaskPayload(" ", "CALL", "support", 10, 30)));
        assertThrows(IllegalArgumentException.class, () -> adapter.mapWorker(
                new TwilioTaskRouterAdapter.WorkerPayload("WK1", " ", "Available")));
    }

    @Test
    void rejectsNullPayloads() {
        assertThrows(NullPointerException.class, () -> adapter.mapTask(null));
        assertThrows(NullPointerException.class, () -> adapter.mapWorker(null));
    }
}
