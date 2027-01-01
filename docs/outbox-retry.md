# Kafka outbox retry policy

Migration V4 records the number of failed publication attempts and a bounded
exception-class diagnostic. Migration V5 adds `next_attempt_at` and a partial
index over unpublished rows that are due for retry.

The publisher selects only rows where `published = false` and
`next_attempt_at <= now()`. After a synchronous send failure, failed future,
or timeout, it increments `attempts`, records only the root exception class,
and schedules the next attempt using exponential backoff:

```text
delay_seconds = min(60, 2 ^ min(attempts_after_increment, 6))
```

The first recorded failure waits two seconds; the delay grows to a maximum of
60 seconds. A successful send marks the row published and clears
`last_error`. The attempt counter is retained as operational history.

This policy prevents a broker outage from causing every publisher tick to
immediately retry the same failing row. It is not a retry ceiling or a poison
message quarantine: an unpublished row remains eligible indefinitely. Alert
on old unpublished rows and inspect `attempts` and `last_error` before
operator intervention.

Delivery remains at-least-once. If Kafka acknowledges a record and the
database transaction fails before `published=true` commits, a later poll can
publish the same event again. Consumers must deduplicate using the stable
outbox row ID carried in the event value. The current project does not claim
exactly-once delivery or a verified cross-process consumer deduplication
implementation.

The PostgreSQL transaction-scoped advisory lock serializes cooperating
publishers while a batch is processed. It does not remove the broker-acknowledgement
crash window. Keep Kafka send timeouts bounded and monitor publisher transaction
duration and outbox age.
