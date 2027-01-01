# ADR 002: Routing correctness, failure boundaries and scale validation

Status: Accepted for the current single-region demonstration; extensions below are proposed, not implemented.

## Context and invariants

A task must not be created twice for the same idempotency key, and an agent must not hold two active assignments. Assignment and its outbox event must commit atomically. Priority ordering is best-effort under concurrency.

## Decisions and trade-offs

| Decision | Alternative | Rationale and cost |
| --- | --- | --- |
| PostgreSQL row locks and unique partial index | Redis-only distributed locking | Database enforces durable assignment invariants even when a lease expires; contention and database write capacity bound scaling. |
| Redis ownership-checked scheduling lease | Independent competing pollers | Reduces redundant scans; Redis outage can stall scheduling. Do not bypass database invariants. |
| Transactional outbox with Kafka | Synchronous dual write | Avoids losing the event between assignment and publication; duplicates remain possible, consumers need stable event-ID deduplication. |
| Skip locked candidates | Strict global FIFO | Reduces head-of-line blocking; sacrifices strict ordering and may need aging to prevent starvation. |
| Bounded timeout retries | Infinite retries | Limits runaway work; exhausted tasks require operator review. |

## Failure boundaries

- Redis unavailable: monitor stalled scheduling and restore connectivity; no claim of automatic failover.
- Kafka unavailable: retain unpublished outbox records; measure backlog and catch-up after restoration.
- Worker crash after publish but before acknowledgement: replay is possible; consumers must deduplicate.
- Stale completion after reassignment: completion and timeout transitions match the captured assignment attempt; the PostgreSQL regression suite verifies that an old attempt cannot release a newer assignment. Cross-process fault injection remains outstanding.
- PostgreSQL unavailable: durable assignment cannot proceed; multi-region replication and failover are not implemented.

## Evidence and next experiment

[CI run 48550480955](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/48550480955) observed 96,037 POST /tasks requests, 3,201.04 requests/s, 6.84 ms p95 and zero HTTP failures with ten virtual users over 30 seconds. This is task intake only, not assignment throughput.

Next: provision a fixed agent population; submit unique tasks concurrently; poll until assigned; complete tasks and record intake-to-observed-assignment latency, completion count, timeouts and duplicate assignment invariant. Repeat with Redis and Kafka interruptions separately; record recovery time and backlog. Report runner resources, workload, raw output and commit SHA. No proposed result is a measured result.

## Future tenant and regional design

Tenant-scoped keys, authorization and quotas must be enforced at every persistence and API boundary before claiming isolation. Regional ownership and fencing must prevent concurrent writers for the same task or agent before claiming failover. Choose replication and recovery objectives explicitly; test partition behavior rather than implying active-active availability.
