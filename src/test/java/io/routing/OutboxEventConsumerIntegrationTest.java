package io.routing;

import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class OutboxEventConsumerIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    private JdbcTemplate db;
    private RoutingService routing;
    private OutboxEventConsumer consumer;
    private TransactionTemplate tx;

    @BeforeEach
    void setUp() {
        var dataSource = new DriverManagerDataSource(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        Flyway.configure().dataSource(dataSource).load().migrate();
        db = new JdbcTemplate(dataSource);
        db.execute("TRUNCATE consumer_inbox,outbox,tasks,agent_skills,agents");
        routing = new RoutingService(db);
        consumer = new OutboxEventConsumer(db);
        tx = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
    }

    @Test
    void persistsOneReceiptForRepeatedDelivery() {
        UUID taskId = (UUID) routing.create("inbox-valid", "CHAT", "support", 10, 60).get("id");
        var event = new ConsumerRecord<>("routing.events", 0, 10L,
                taskId.toString(), "9001:WAITING");

        tx.executeWithoutResult(status -> consumer.consume(event));
        tx.executeWithoutResult(status -> consumer.consume(event));

        assertEquals(1, db.queryForObject(
                "SELECT count(*) FROM consumer_inbox WHERE event_id = 9001", Integer.class));
        assertEquals(taskId, db.queryForObject(
                "SELECT task_id FROM consumer_inbox WHERE event_id = 9001", UUID.class));
    }

    @Test
    void rejectsEventIdReuseWithDifferentTaskAndPreservesOriginalReceipt() {
        UUID originalTask = (UUID) routing.create(
                "inbox-original", "CHAT", "support", 10, 60).get("id");
        UUID otherTask = (UUID) routing.create(
                "inbox-other", "CHAT", "support", 10, 60).get("id");
        var original = new ConsumerRecord<>("routing.events", 0, 10L,
                originalTask.toString(), "9002:WAITING");
        var conflicting = new ConsumerRecord<>("routing.events", 0, 11L,
                otherTask.toString(), "9002:WAITING");

        tx.executeWithoutResult(status -> consumer.consume(original));

        assertThrows(IllegalStateException.class,
                () -> tx.executeWithoutResult(status -> consumer.consume(conflicting)));
        assertEquals(1, db.queryForObject(
                "SELECT count(*) FROM consumer_inbox WHERE event_id = 9002", Integer.class));
        assertEquals(originalTask, db.queryForObject(
                "SELECT task_id FROM consumer_inbox WHERE event_id = 9002", UUID.class));
    }

    @Test
    void concurrentDuplicateDeliveriesPersistExactlyOneReceipt() throws Exception {
        UUID taskId = (UUID) routing.create(
                "inbox-concurrent", "CHAT", "support", 10, 60).get("id");
        var event = new ConsumerRecord<>("routing.events", 0, 14L,
                taskId.toString(), "9005:WAITING");

        var executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        var ready = new java.util.concurrent.CountDownLatch(2);
        var start = new java.util.concurrent.CountDownLatch(1);
        try {
            java.util.concurrent.Callable<Void> delivery = () -> {
                ready.countDown();
                if (!start.await(5, java.util.concurrent.TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start concurrent delivery");
                }
                tx.executeWithoutResult(status -> consumer.consume(event));
                return null;
            };
            var first = executor.submit(delivery);
            var second = executor.submit(delivery);

            assertTrue(ready.await(5, java.util.concurrent.TimeUnit.SECONDS));
            start.countDown();
            first.get(10, java.util.concurrent.TimeUnit.SECONDS);
            second.get(10, java.util.concurrent.TimeUnit.SECONDS);
        } finally {
            executor.shutdownNow();
        }

        assertEquals(1, db.queryForObject(
                "SELECT count(*) FROM consumer_inbox WHERE event_id = 9005", Integer.class));
        assertEquals(taskId, db.queryForObject(
                "SELECT task_id FROM consumer_inbox WHERE event_id = 9005", UUID.class));
    }

    @Test
    void rollsBackReceiptWhenPayloadValidationFails() {
        UUID taskId = (UUID) routing.create(
                "inbox-invalid", "CHAT", "support", 10, 60).get("id");
        var invalid = new ConsumerRecord<>("routing.events", 0, 12L,
                taskId.toString(), "9003:DEAD_LETTER");

        assertThrows(IllegalArgumentException.class,
                () -> tx.executeWithoutResult(status -> consumer.consume(invalid)));
        assertEquals(0, db.queryForObject(
                "SELECT count(*) FROM consumer_inbox WHERE event_id = 9003", Integer.class));
    }

    @Test
    void redeliveryAfterDatabaseTransactionRollbackPersistsReceiptOnce() {
        UUID taskId = (UUID) routing.create(
                "inbox-rollback", "CHAT", "support", 10, 60).get("id");
        var event = new ConsumerRecord<>("routing.events", 0, 13L,
                taskId.toString(), "9004:WAITING");

        tx.executeWithoutResult(status -> {
            consumer.consume(event);
            status.setRollbackOnly();
        });
        assertEquals(0, db.queryForObject(
                "SELECT count(*) FROM consumer_inbox WHERE event_id = 9004", Integer.class));

        tx.executeWithoutResult(status -> consumer.consume(event));
        tx.executeWithoutResult(status -> consumer.consume(event));

        assertEquals(1, db.queryForObject(
                "SELECT count(*) FROM consumer_inbox WHERE event_id = 9004", Integer.class));
    }

    @Test
    void rejectsEventIdReuseWithDifferentEventTypeAndPreservesOriginalReceipt() {
        UUID taskId = (UUID) routing.create(
                "inbox-type-conflict", "CHAT", "support", 10, 60).get("id");
        var original = new ConsumerRecord<>("routing.events", 0, 20L,
                taskId.toString(), "9010:WAITING");
        var conflicting = new ConsumerRecord<>("routing.events", 0, 21L,
                taskId.toString(), "9010:ASSIGNED");

        tx.executeWithoutResult(status -> consumer.consume(original));

        assertThrows(IllegalStateException.class,
                () -> tx.executeWithoutResult(status -> consumer.consume(conflicting)));
        assertEquals("WAITING", db.queryForObject(
                "SELECT event_type FROM consumer_inbox WHERE event_id = 9010", String.class));
    }

    @Test
    void rejectsEventIdReuseWithDifferentTopicAndPreservesOriginalReceipt() {
        UUID taskId = (UUID) routing.create(
                "inbox-topic-conflict", "CHAT", "support", 10, 60).get("id");
        var original = new ConsumerRecord<>("routing.events", 0, 22L,
                taskId.toString(), "9011:WAITING");
        var conflicting = new ConsumerRecord<>("routing.dead-letter", 0, 23L,
                taskId.toString(), "9011:DEAD_LETTER");

        tx.executeWithoutResult(status -> consumer.consume(original));

        assertThrows(IllegalStateException.class,
                () -> tx.executeWithoutResult(status -> consumer.consume(conflicting)));
        assertEquals("routing.events", db.queryForObject(
                "SELECT topic FROM consumer_inbox WHERE event_id = 9011", String.class));
        assertEquals("WAITING", db.queryForObject(
                "SELECT event_type FROM consumer_inbox WHERE event_id = 9011", String.class));
    }
}
