# Contact Center Routing Engine

**A durable, skill-aware task routing service for omnichannel contact centers, built with Java 21 and Spring Boot.**

[![CI](https://github.com/sajuu730/contact-center-routing-engine/actions/workflows/ci.yml/badge.svg)](https://github.com/sajuu730/contact-center-routing-engine/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-ED8B00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![Redis](https://img.shields.io/badge/Redis-7-DC382D)
![Kafka](https://img.shields.io/badge/Kafka-3.9-231F20)

[Architecture](#architecture) · [Quick start](#quick-start) · [API contract](#api-contract) · [Reliability](#reliability-model) · [Benchmarks](#verified-benchmark) · [Operations](#operations)

## Overview

Contact centers must assign incoming calls, chats and emails to qualified agents while maintaining service levels and avoiding double booking under concurrent demand. This service implements the core routing concepts found in systems such as Twilio TaskRouter, independently of any commercial telephony provider.

It demonstrates transactional task assignment, skill matching, priority-aware scheduling, durable state, distributed coordination, asynchronous event delivery, bounded retries and operational visibility.

### Capabilities

| Area | Implementation |
| --- | --- |
| Channels | CALL, CHAT, EMAIL |
| Routing | Required skill, availability, priority, longest idle agent |
| Task intake | Validated REST requests and unique idempotency keys |
| Persistence | PostgreSQL, Flyway migrations, transactional row locking |
| Coordination | Redis lease with ownership-checked release |
| Events | Transactional outbox, Kafka event and dead-letter topics |
| Recovery | No-answer timeout, delayed retries, bounded attempts |
| Observability | Spring Actuator, Micrometer, Prometheus, provisioned Grafana |
| Security | Optional HS256 bearer-token verification; local demo mode |
| Delivery | Maven, Testcontainers, JaCoCo, Docker Compose, GitHub Actions, GHCR |

## Verified benchmark

The following results were captured from [CI run #3](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/48550480955) on 2026-12-10, commit [880cbf3](https://github.com/sajuu730/contact-center-routing-engine/commit/880cbf37a1a0dc7781251480b126103f8912523c).

| Metric | Observed |
| --- | ---: |
| HTTP requests | 96,037 |
| Task-intake throughput | 3,201.04 requests/s |
| Mean HTTP latency | 3.02 ms |
| Median HTTP latency | 2.33 ms |
| P90 HTTP latency | 5.17 ms |
| P95 HTTP latency | 6.84 ms |
| Maximum HTTP latency | 167.57 ms |
| HTTP failure rate | 0 / 96,037 (0.00%) |
| Integration test methods | 2 passed, 0 failed |
| Compose smoke test and image publication | Passed |

**Methodology:** GitHub-hosted Ubuntu runner, Docker Compose stack, k6 1.2.3, 10 virtual users, 30 seconds, closed-loop POST /tasks traffic with unique idempotency keys. Thresholds: p95 below 500 ms and error rate below 1%. Both passed.

**Interpretation:** this is an intake benchmark, not end-to-end routing throughput. The script does not provision a population of agents or measure assignment completion, queue wait percentiles or failover. Results depend on runner resources and workload; they are not a production capacity guarantee. JaCoCo reports are generated as CI artifacts; no coverage percentage is asserted until measured.

## Architecture

```mermaid
flowchart LR
    C[Contact center client] --> API[REST API]
    API --> S[Routing service]
    S --> DB[(PostgreSQL)]
    W[Routing worker] --> L[(Redis lease)]
    W --> S
    T[SLA and timeout worker] --> S
    DB --> O[Outbox publisher]
    O --> K[Kafka routing.events]
    O --> D[Kafka routing.dead-letter]
    API --> M[Actuator / Micrometer]
    M --> P[Prometheus]
    P --> G[Grafana]
```

### Routing policy

1. Identify eligible waiting tasks whose retry delay has elapsed and whose required skill has an available agent.
2. Select by descending priority, ascending creation time and stable task ID.
3. Select an available agent with the required skill by ascending idle timestamp and stable agent ID.
4. Acquire database row locks; skip locked rows instead of blocking competing workers.
5. Mark the agent busy and task assigned, increment its attempt count and insert an outbox event in the same transaction.
6. Publish the event asynchronously and release the scheduling lease.

Priority is best-effort across concurrent transactions because locked candidates may be skipped. A task with no matching agent remains waiting; it does not block unrelated skills.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as API
    participant P as PostgreSQL
    participant W as Worker
    participant R as Redis
    participant K as Kafka
    C->>A: POST /tasks + Idempotency-Key
    A->>P: Insert or retrieve existing task
    A-->>C: Task representation
    W->>R: Acquire short-lived lease
    W->>P: Lock eligible task and agent
    W->>P: Assign + update agent + insert outbox
    W->>R: Release if lease owner
    P-->>W: Pending outbox event
    W->>K: Publish event
    W->>P: Mark event published
```

### State machine

```mermaid
stateDiagram-v2
    [*] --> WAITING
    WAITING --> ASSIGNED: Eligible agent
    ASSIGNED --> COMPLETED: Complete
    ASSIGNED --> WAITING: Timeout / attempts remaining
    ASSIGNED --> DEAD_LETTER: Timeout / attempts exhausted
    COMPLETED --> [*]
    DEAD_LETTER --> [*]
```

## Quick start

Prerequisites: Git, Docker Engine/Desktop and Docker Compose v2. Java and Maven are only required for host-side development.

```bash
git clone https://github.com/sajuu730/contact-center-routing-engine.git
cd contact-center-routing-engine
docker compose up --build -d
curl -fsS http://localhost:8080/actuator/health
```

| Interface | Local address |
| --- | --- |
| REST API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Prometheus metrics | http://localhost:8080/actuator/prometheus |
| Prometheus UI | http://localhost:9090 |
| Grafana | http://localhost:3000 |

Grafana's local account is admin with password local-demo-only unless overridden by GRAFANA_PASSWORD. Published application ports are bound to loopback. The bundled stack is for local development and CI.

## API contract

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | /tasks | Create or retrieve a task using an idempotency key |
| GET | /tasks/{id} | Inspect task state, assignment and attempts |
| PUT | /agents/{id} | Register/update agent skills and availability |
| POST | /tasks/{id}/complete | Complete an assigned task and free the agent |

### 1. Register a multi-skilled agent

```bash
curl -X PUT http://localhost:8080/agents/00000000-0000-0000-0000-000000000001 \
  -H 'Content-Type: application/json' \
  -d '{"skill":"sales,support","status":"AVAILABLE"}'
```

Agent status accepts AVAILABLE or OFFLINE. BUSY is managed internally; an update while an assignment is active returns a conflict.

### 2. Submit a task

```bash
curl -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-chat-001' \
  -d '{"channel":"CHAT","skill":"support","priority":80,"slaSeconds":60}'
```

Copy the returned UUID into TASK_ID. The response contains persisted task attributes including state, agent_id, deadline, attempts and breached.

### 3. Inspect and complete

```bash
export TASK_ID='<returned UUID>'
curl "http://localhost:8080/tasks/$TASK_ID"
# After the task becomes ASSIGNED:
curl -X POST "http://localhost:8080/tasks/$TASK_ID/complete"
```

Repeat the original POST with the same key to retrieve the existing task rather than insert a second row.

### Validation

Channel must be CALL, CHAT or EMAIL; skill must be nonblank, priority 0–100 and SLA at least one second. Unknown task reads return 404. Invalid request bodies return 400. Idempotency currently deduplicates by key alone; conflicting payload detection is a known follow-up.

## Reliability model

| Failure / invariant | Mechanism | Boundary |
| --- | --- | --- |
| Duplicate task creation | Unique idempotency key | Same key with different payload is not yet rejected |
| Double assignment | Transactional task and agent row locks; unique partial index on assigned agent | One active task per agent |
| Redis lease expiration | Database remains authoritative; token-checked Lua release | Lease is coordination, not correctness |
| No answer | 30-second timeout, five-second retry delay, maximum three attempts | Attempt fencing is a follow-up |
| Kafka unavailable | Unpublished outbox rows retained | Publication retries on later worker ticks |
| Publish succeeds before DB acknowledgement | Event can be replayed | At-least-once delivery, deduplicate by event ID |
| SLA breach | Persisted breach flag and Prometheus gauge | Periodic scan; not a real-time guarantee |

The transactional outbox avoids a database/Kafka dual-write gap during assignment. It does not promise exactly-once message delivery. Kafka records are keyed by task ID and currently carry an outbox ID and event type.

## Configuration and security

| Variable | Development default |
| --- | --- |
| DB_URL | jdbc:postgresql://localhost:5432/routing |
| DB_USER | routing |
| DB_PASSWORD | routing |
| REDIS_HOST | localhost |
| KAFKA_BOOTSTRAP | localhost:9092 |
| ROUTING_JWT_SECRET | unset (local demo mode) |
| GRAFANA_PASSWORD | local-demo-only |

Set a base64-encoded secret of at least 32 bytes in the app environment to enable HS256 bearer authentication; token issuance is external. To generate a development key, use `openssl rand -base64 32`. Provide Authorization: Bearer TOKEN on protected requests. Keep secrets outside version control. Health and metrics remain public at the application layer and should be restricted at the network boundary. Production deployments need TLS, managed credentials, issuer/audience validation and authorization policies.

## Testing and reproducibility

```bash
mvn -B verify
k6 run -e RUN_ID="$(date +%s)" load/k6.js
```

The PostgreSQL Testcontainers integration suite exercises concurrent assignment, priority and skill matching, idempotent creation and retry exhaustion. Coverage is available at target/site/jacoco/index.html and as a workflow artifact. The target is 85%; the target is not a measured result.

CI performs Maven verification, uploads coverage, starts the Compose stack, checks application health, runs k6 thresholds, publishes a commit-addressed GHCR image on main pushes and tears down the stack.

## Operations

```bash
docker compose ps
docker compose logs --tail=100 app
curl -fsS http://localhost:8080/actuator/prometheus
docker compose exec postgres psql -U routing -d routing
```

Inspect backlog and unpublished events with read-only queries:

```sql
SELECT state, count(*) FROM tasks GROUP BY state;
SELECT count(*) FROM tasks WHERE state = 'WAITING' AND deadline < now();
SELECT count(*) FROM outbox WHERE NOT published;
```

The provisioned Grafana dashboard tracks persisted SLA breaches and HTTP traffic. Investigate dependency health, queue age and outbox backlog before restarting services. Restore Redis connectivity if routing stalls; restore Kafka to resume event publication. Never delete outstanding tasks to recover the system.

Stop the local stack with `docker compose down`. Adding `-v` deletes associated volumes and should only be used for disposable environments.

## Repository layout

```text
src/main/java/io/routing/      REST API, routing service, workers, security
src/main/resources/           Application configuration and Flyway migrations
src/test/java/io/routing/      PostgreSQL integration tests
monitoring/                   Prometheus and Grafana provisioning
load/                         k6 intake workload
docs/                         Architecture decisions, runbook, Twilio guide
.github/workflows/             CI and image delivery
compose.yaml                  Local dependency stack
Dockerfile                    Multi-stage Java image
```

## Engineering decisions and scope

- PostgreSQL is the durable priority queue and source of truth. Redis is currently a scheduling lease, not a second queue. This avoids dual-write inconsistency.
- Pull-based workers and bounded batches simplify recovery at the cost of polling overhead.
- The implementation targets a single active task per agent, not channel-specific capacity, skill proficiency or tenant isolation.
- Remaining hardening includes stale-attempt fencing, stronger idempotency semantics, durable deployment volumes, richer metrics, full dependency integration tests and an end-to-end assignment benchmark.
- Twilio TaskRouter/Flex compatibility is a design inspiration; no live Twilio integration or customer deployment is claimed.

See [architecture decision](docs/adr-001.md), [runbook](docs/runbook.md), [Twilio integration guide](docs/twilio.md), [changelog](CHANGELOG.md) and [contributing](CONTRIBUTING.md).

