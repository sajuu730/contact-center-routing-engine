package io.routing;

import java.util.Set;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Durable idempotent receipt boundary for routing outbox events.
 *
 * The database commit happens before the listener returns and Kafka commits
 * the offset. A redelivery after that boundary is harmless because event_id
 * is the inbox primary key. This component records receipts; downstream
 * business side effects must use the same event_id as their idempotency key.
 */
@Component
public class OutboxEventConsumer {
    private static final Set<String> EVENT_TYPES =
            Set.of("ASSIGNED", "COMPLETED", "WAITING", "DEAD_LETTER");

    private final JdbcTemplate db;

    public OutboxEventConsumer(JdbcTemplate db) {
        this.db = db;
    }

    @KafkaListener(
            topics = {"routing.events", "routing.dead-letter"},
            groupId = "${routing.kafka.consumer.group-id:routing-event-audit}")
    @Transactional
    public void consume(ConsumerRecord<String, String> record) {
        UUID taskId;
        try {
            taskId = UUID.fromString(record.key());
        } catch (RuntimeException invalidKey) {
            throw new IllegalArgumentException("Routing event has an invalid task key", invalidKey);
        }

        String[] value = record.value() == null ? new String[0] : record.value().split(":", 2);
        if (value.length != 2) {
            throw new IllegalArgumentException("Routing event value must contain outbox id and event type");
        }

        final long eventId;
        try {
            eventId = Long.parseLong(value[0]);
        } catch (NumberFormatException invalidId) {
            throw new IllegalArgumentException("Routing event has an invalid outbox id", invalidId);
        }
        String eventType = value[1];
        if (eventId <= 0 || !EVENT_TYPES.contains(eventType)) {
            throw new IllegalArgumentException("Routing event id or type is not supported");
        }

        String expectedTopic = "DEAD_LETTER".equals(eventType)
                ? "routing.dead-letter" : "routing.events";
        if (!expectedTopic.equals(record.topic())) {
            throw new IllegalArgumentException("Routing event type does not match its topic");
        }

        db.update("""
                INSERT INTO consumer_inbox(event_id, task_id, event_type, topic)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (event_id) DO NOTHING
                """, eventId, taskId, eventType, record.topic());

        var existing = db.queryForMap(
                "SELECT task_id, event_type, topic FROM consumer_inbox WHERE event_id = ?",
                eventId);
        UUID storedTaskId = (UUID) existing.get("task_id");
        if (!taskId.equals(storedTaskId)
                || !eventType.equals(existing.get("event_type"))
                || !record.topic().equals(existing.get("topic"))) {
            throw new IllegalStateException(
                    "Outbox event id was redelivered with a different payload");
        }
    }
}
