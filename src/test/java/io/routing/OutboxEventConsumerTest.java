package io.routing;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OutboxEventConsumerTest {
    private final JdbcTemplate db = mock(JdbcTemplate.class);
    private final OutboxEventConsumer consumer = new OutboxEventConsumer(db);

    @Test
    void recordsAValidEventReceipt() {
        UUID taskId = UUID.randomUUID();
        when(db.queryForMap(anyString(), eq(41L))).thenReturn(
                Map.of("task_id", taskId, "event_type", "ASSIGNED", "topic", "routing.events"));

        consumer.consume(new ConsumerRecord<>("routing.events", 0, 10L,
                taskId.toString(), "41:ASSIGNED"));

        verify(db).update(contains("INSERT INTO consumer_inbox"), eq(41L), eq(taskId),
                eq("ASSIGNED"), eq("routing.events"));
    }

    @Test
    void redeliveryWithSameIdentityIsIdempotent() {
        UUID taskId = UUID.randomUUID();
        when(db.queryForMap(anyString(), eq(41L))).thenReturn(
                Map.of("task_id", taskId, "event_type", "ASSIGNED", "topic", "routing.events"));

        var record = new ConsumerRecord<>("routing.events", 0, 10L,
                taskId.toString(), "41:ASSIGNED");
        consumer.consume(record);
        consumer.consume(record);

        verify(db, times(2)).update(contains("ON CONFLICT (event_id) DO NOTHING"),
                eq(41L), eq(taskId), eq("ASSIGNED"), eq("routing.events"));
    }

    @Test
    void rejectsReuseOfEventIdWithDifferentPayload() {
        UUID originalTask = UUID.randomUUID();
        UUID differentTask = UUID.randomUUID();
        when(db.queryForMap(anyString(), eq(41L))).thenReturn(
                Map.of("task_id", originalTask, "event_type", "ASSIGNED", "topic", "routing.events"));

        assertThrows(IllegalStateException.class, () -> consumer.consume(
                new ConsumerRecord<>("routing.events", 0, 11L,
                        differentTask.toString(), "41:ASSIGNED")));
    }

    @Test
    void rejectsMalformedAndMisroutedEventsBeforeWriting() {
        UUID taskId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () -> consumer.consume(
                new ConsumerRecord<>("routing.events", 0, 1L, taskId.toString(), "not-an-event")));
        assertThrows(IllegalArgumentException.class, () -> consumer.consume(
                new ConsumerRecord<>("routing.events", 0, 2L, taskId.toString(), "42:DEAD_LETTER")));
        verifyNoInteractions(db);
    }

    @Test
    void acceptsDeadLetterOnlyOnDeadLetterTopic() {
        UUID taskId = UUID.randomUUID();
        when(db.queryForMap(anyString(), eq(42L))).thenReturn(
                Map.of("task_id", taskId, "event_type", "DEAD_LETTER", "topic", "routing.dead-letter"));

        consumer.consume(new ConsumerRecord<>("routing.dead-letter", 0, 12L,
                taskId.toString(), "42:DEAD_LETTER"));

        verify(db).update(contains("INSERT INTO consumer_inbox"), eq(42L), eq(taskId),
                eq("DEAD_LETTER"), eq("routing.dead-letter"));
    }
}
