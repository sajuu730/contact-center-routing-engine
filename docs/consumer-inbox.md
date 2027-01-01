# Durable routing-event consumer inbox

The outbox publisher emits values in the form `<outbox-id>:<event-type>`
and uses the task UUID as the Kafka record key. The listener in
`OutboxEventConsumer` validates that envelope and records the receipt in
`consumer_inbox` inside a PostgreSQL transaction.

## Redelivery contract

- `event_id` is the primary key, so a replay cannot create a second receipt.
- A replay with the same task UUID, event type and topic is accepted as a
  duplicate and returns normally; the Kafka listener can then acknowledge it.
- Reusing an event ID with a different task, type or topic throws an error.
  The transaction is rolled back and the record is not silently acknowledged.
- Invalid keys, malformed values, unknown event types and topic/type mismatches
  are rejected before a receipt is written.

The database transaction commits before the listener returns. If the process
crashes after that commit but before the Kafka offset is committed, the next
delivery hits the same primary key and is verified against the stored payload.
If the database transaction fails, the listener throws and the offset is not
successfully processed.

## Scope and limitation

This is a durable idempotent receipt boundary and audit ledger, not a claim of
exactly-once external side effects. Any future consumer that sends a webhook,
updates another service or performs another non-transactional effect must
either perform that effect in the same database transaction or use
`event_id` as the idempotency key at the downstream boundary. The inbox alone
cannot make an arbitrary remote side effect exactly once.

Migration: `V6__consumer_inbox.sql`. The listener group defaults to
`routing-event-audit` and can be overridden with
`routing.kafka.consumer.group-id`.
