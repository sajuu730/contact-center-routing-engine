package io.routing;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class WorkersTest {
    private RoutingService service;
    private JdbcTemplate db;
    private KafkaTemplate<String, String> kafka;
    private StringRedisTemplate redis;
    private ValueOperations<String, String> values;
    private Workers workers;
    private SimpleMeterRegistry metrics;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        service = mock(RoutingService.class);
        db = mock(JdbcTemplate.class);
        kafka = mock(KafkaTemplate.class);
        redis = mock(StringRedisTemplate.class);
        values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        metrics = new SimpleMeterRegistry();
        workers = new Workers(service, db, kafka, redis, metrics);
    }

    @Test
    void routeSkipsWhenAnotherWorkerOwnsRedisLease() {
        when(values.setIfAbsent(eq("routing:lock"), anyString(), any(Duration.class))).thenReturn(false);
        workers.route();
        verifyNoInteractions(service);
        verify(redis, never()).execute(any(DefaultRedisScript.class), anyList(), any(Object[].class));
    }

    @Test
    void routeReleasesItsLeaseAfterDrainingQueue() {
        when(values.setIfAbsent(eq("routing:lock"), anyString(), any(Duration.class))).thenReturn(true);
        doReturn(1L).when(redis).execute(any(DefaultRedisScript.class), eq(List.of("routing:lock")), any(Object[].class));
        when(service.route()).thenReturn(true, true, false);
        workers.route();
        verify(service, times(3)).route();
        // Two renewals plus the token-checked release.
        verify(redis, times(3)).execute(any(DefaultRedisScript.class), eq(List.of("routing:lock")), any(Object[].class));
    }

    @Test
    void routeStopsAfterOneHundredAssignments() {
        when(values.setIfAbsent(eq("routing:lock"), anyString(), any(Duration.class))).thenReturn(true);
        doReturn(1L).when(redis).execute(any(DefaultRedisScript.class), eq(List.of("routing:lock")), any(Object[].class));
        when(service.route()).thenReturn(true);
        workers.route();
        verify(service, times(100)).route();
        // One renewal per assignment plus the token-checked release.
        verify(redis, times(101)).execute(any(DefaultRedisScript.class), eq(List.of("routing:lock")), any(Object[].class));
    }

    @Test
    void routeStopsDrainingWhenLeaseRenewalReportsLostOwnership() {
        when(values.setIfAbsent(eq("routing:lock"), anyString(), any(Duration.class))).thenReturn(true);
        when(service.route()).thenReturn(true, true);
        doReturn(0L).when(redis).execute(any(DefaultRedisScript.class), eq(List.of("routing:lock")), any(Object[].class));
        workers.route();
        verify(service, times(1)).route();
        // One failed renewal and one best-effort token-checked release.
        verify(redis, times(2)).execute(any(DefaultRedisScript.class), eq(List.of("routing:lock")), any(Object[].class));
    }

    @Test
    void monitorExpiresTasksAndFencesTimeoutWithCapturedAttempt() {
        UUID id = UUID.randomUUID();
        when(db.queryForList(contains("SELECT id,attempts"))).thenReturn(List.of(Map.of("id", id, "attempts", 4)));
        workers.monitor();
        verify(service).expire();
        verify(service).finish(id, 4, false);
    }

    @Test
    void publisherSkipsWhenAdvisoryLockIsUnavailable() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(false);
        workers.publish();
        verify(db, never()).queryForList(anyString());
        verifyNoInteractions(kafka);
    }

    @Test
    void publisherSendsAndMarksOutboxRowsPublished() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(contains("FROM outbox"))).thenReturn(List.of(Map.of("id", 7L, "task_id", UUID.randomUUID(), "event_type", "ASSIGNED")));
        when(kafka.send(anyString(), anyString(), anyString())).thenReturn(CompletableFuture.completedFuture(null));
        workers.publish();
        verify(kafka).send(eq("routing.events"), anyString(), eq("7:ASSIGNED"));
        verify(db).update(contains("SET published=true"), eq(7L));
    }

    @Test
    void publisherUsesDeadLetterTopicForTerminalFailures() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(contains("FROM outbox"))).thenReturn(List.of(Map.of("id", 8L, "task_id", UUID.randomUUID(), "event_type", "DEAD_LETTER")));
        when(kafka.send(anyString(), anyString(), anyString())).thenReturn(CompletableFuture.completedFuture(null));
        workers.publish();
        verify(kafka).send(eq("routing.dead-letter"), anyString(), eq("8:DEAD_LETTER"));
        verify(db).update(contains("SET published=true"), eq(8L));
    }

    @Test
    void publisherLeavesFailedSendUnpublishedAndSchedulesBoundedBackoff() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(contains("FROM outbox"))).thenReturn(List.of(Map.of("id", 9L, "task_id", UUID.randomUUID(), "event_type", "ASSIGNED")));
        when(kafka.send(anyString(), anyString(), anyString())).thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker unavailable")));
        assertDoesNotThrow(() -> workers.publish());
        verify(db, never()).update(contains("SET published=true"), (Object[]) any());
        verify(db).update(contains("attempts=attempts+1,last_error=?,next_attempt_at="), eq("IllegalStateException"), eq(9L));
        verify(db).queryForList(contains("next_attempt_at<=now()"));
    }

    @Test
    void publisherRecordsSynchronousKafkaFailureAndLeavesEventPending() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(contains("FROM outbox"))).thenReturn(List.of(Map.of("id", 11L, "task_id", UUID.randomUUID(), "event_type", "ASSIGNED")));
        when(kafka.send(anyString(), anyString(), anyString())).thenThrow(new org.springframework.kafka.KafkaException("broker unavailable"));
        assertDoesNotThrow(() -> workers.publish());
        verify(db, never()).update(contains("SET published=true"), (Object[]) any());
        verify(db).update(contains("attempts=attempts+1,last_error=?,next_attempt_at="), eq("KafkaException"), eq(11L));
    }

    @Test
    void publisherRecordsDeepestCauseTypeForWrappedKafkaFailure() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(contains("FROM outbox"))).thenReturn(List.of(Map.of("id", 12L, "task_id", UUID.randomUUID(), "event_type", "ASSIGNED")));
        when(kafka.send(anyString(), anyString(), anyString())).thenThrow(
                new org.springframework.kafka.KafkaException("send failed", new IllegalStateException("broker unavailable")));
        assertDoesNotThrow(() -> workers.publish());
        verify(db).update(contains("attempts=attempts+1,last_error=?,next_attempt_at="), eq("IllegalStateException"), eq(12L));
    }

    @Test
    void publisherRestoresInterruptAndLeavesEventPending() {
        when(db.queryForObject(contains("pg_try_advisory_xact_lock"), eq(Boolean.class))).thenReturn(true);
        when(db.queryForList(contains("FROM outbox"))).thenReturn(List.of(Map.of("id", 10L, "task_id", UUID.randomUUID(), "event_type", "ASSIGNED")));
        when(kafka.send(anyString(), anyString(), anyString())).thenReturn(new CompletableFuture<>());
        try {
            Thread.currentThread().interrupt();
            workers.publish();
            assertTrue(Thread.currentThread().isInterrupted());
            verify(db, never()).update(contains("SET published=true"), (Object[]) any());
        } finally {
            Thread.interrupted();
        }
    }
}
