# Contact Center Routing Engine

A Java/Spring Boot service for skill-based assignment of call, chat and email tasks to available agents.

## Architecture (target)
```mermaid
flowchart TD
  API[Task and Agent APIs] --> Router[Routing service]
  Router --> PG[(PostgreSQL)]
  Router -. planned .-> Redis[(Redis)]
  Router -. planned .-> Kafka[Kafka events]
  Router --> Metrics[Prometheus metrics]
```

## Implementation roadmap
- [ ] PostgreSQL-backed task and agent APIs with skill and idle-time routing
- [ ] Priority ordering and SLA monitoring
- [ ] Redis coordination and concurrency tests
- [ ] Kafka events, retries and dead-letter handling
- [ ] Docker Compose, CI and k6 benchmarks
- [ ] Optional Twilio integration

## Results
No benchmark or coverage results have been measured yet. This repository is under development.
