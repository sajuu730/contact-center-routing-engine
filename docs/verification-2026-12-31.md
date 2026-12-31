# Verification record — 2026-12-31

## CI run #90 (commit `0bcaa590b14bbabd2a2590145f655309c56d5007`)

Source: [GitHub Actions run #90](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53012748584), verify job logs and coverage artifact.

| Check | Observed |
|---|---:|
| Maven tests | 47 passed |
| Failures / errors / skipped | 0 / 0 / 0 |
| JaCoCo instructions | 671 / 774 (86.69%) |
| JaCoCo branches | 51 / 56 (91.07%) |
| JaCoCo lines | 63 / 73 (86.30%) |
| k6 HTTP requests | 48,253 |
| k6 throughput | 1,608.11 requests/s |
| k6 mean latency | 6.07 ms |
| k6 median latency | 5.07 ms |
| k6 p90 latency | 9.86 ms |
| k6 p95 latency | 12.89 ms |
| HTTP failures | 0 / 48,253 |
| Failed checks | 0 / 48,253 |

The job built and health-checked the runtime image, ran k6 and pushed the image to GHCR. The registry reported image digest:

`sha256:4f82892217f3110cb233e2b2622bcc97fabc70f14bd241fbfbfe7305105c68aa`

Coverage artifact: [run #90 coverage](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53012748584/artifacts/18349720981).

### Interpretation

The 85% instruction coverage gate passed. The k6 script measures task-intake HTTP traffic only; it does not measure successful agent assignment throughput, queue wait time, multi-process failover or end-to-end completion. This run is a green CI milestone, not sufficient evidence for the v1.0.0 release gate.

## Offline TaskRouter adapter

An offline-only payload mapper and unit tests were added in commits:

- [Adapter implementation](https://github.com/sajuu730/contact-center-routing-engine/commit/59ef76e1deb68f54f538e5c10b1b330799ca63da)
- [Adapter unit tests](https://github.com/sajuu730/contact-center-routing-engine/commit/5c152c5113e42587ca5d212ad4b4491718ee24f9)
- [Integration boundary documentation](https://github.com/sajuu730/contact-center-routing-engine/commit/92c28fe50b4e3f99390e4e0baf42b114be621af1)

The adapter maps TaskRouter task fields and worker activities into the engine's API records. It makes no network calls and uses no Twilio credentials. It is not a webhook endpoint and does not implement Twilio signature verification or live TaskRouter operations. CI run [#93](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53021017735) is the verification run for these additions; its outcome must be checked before claiming these new tests passed.

## Release blockers

- Multi-process Redis lease-expiry and recovery fault injection.
- Kafka acknowledgement followed by database-commit crash-window test and consumer deduplication verification.
- End-to-end assignment throughput and queue-wait benchmark under competing workers.
- Live Twilio trial validation, which requires a real account, Workspace and credentials.

No live Twilio request, trial usage or charge is claimed. No `v1.0.0` tag or release is published.
