# Contact Center Routing Engine
![CI](https://github.com/sajuu730/contact-center-routing-engine/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-blue)

Skill-based routing of calls, chats and emails with durable priority queues and retry handling.

```mermaid
flowchart TD
 API[REST API] --> S[Routing service]
 S --> P[(PostgreSQL tasks and outbox)]
 W[Scheduled workers] --> S
 W --> R[(Redis lock)]
 W --> K[Kafka events and dead letters]
 W --> M[Prometheus metrics]
```

## Quick start
```sh
docker compose up --build
```
Local development only; the API is unauthenticated and binds to loopback.

```sh
curl -X PUT localhost:8080/agents/00000000-0000-0000-0000-000000000001 -H 'Content-Type: application/json' -d '{"skill":"sales","status":"AVAILABLE"}'
curl -X POST localhost:8080/tasks -H 'Content-Type: application/json' -H 'Idempotency-Key: example-1' -d '{"channel":"CHAT","skill":"sales","priority":10,"slaSeconds":60}'
curl localhost:8080/actuator/prometheus
```

GET /tasks/{id} retrieves state; POST /tasks/{id}/complete releases the assigned agent. Waiting tasks are ordered by priority then age; matching agents by longest idle time. Unanswered assignments time out after 30 seconds and retry after five seconds, up to three attempts. Database locks and a unique index protect assignments; Redis coordinates workers. Kafka outbox delivery is at least once.

## Tests and performance
Run `mvn verify` with Docker running. JaCoCo report: target/site/jacoco/index.html.
Run `k6 run -e RUN_ID=$(date +%s) load/k6.js` against a fresh local stack. This measures task creation, not completed routing throughput.

| Metric | Result |
|---|---|
| Task creation throughput | Not measured |
| p95 HTTP latency | Not measured |
| Coverage | Not verified (target 85%) |

## Trade-offs and limits
PostgreSQL is the durable priority queue; Redis is used for coordination only. Single skill per agent, no JWT, no live Twilio integration. Outbox consumers must deduplicate events. See docs/runbook.md and docs/adr-001.md. This is a portfolio implementation, not a production deployment.
