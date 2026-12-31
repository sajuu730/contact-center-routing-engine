# Twilio integration guide

## Offline TaskRouter adapter

The repository includes `TwilioTaskRouterAdapter`, a dependency-free mapping boundary for TaskRouter task and worker payloads. It is intentionally safe to exercise offline: it makes no HTTP requests, has no Twilio SDK dependency, and does not require an Account SID, Auth Token or trial account.

The adapter currently maps:

- Task SID to the stable idempotency key.
- Task channel, required skill, priority and SLA seconds to the engine's validated task request.
- Worker SID and skill list to the engine's agent request.
- `Available` to `AVAILABLE`; `Offline` and `Unavailable` to `OFFLINE`.

Run the offline mapping tests with:

```bash
mvn -B -Dtest=TwilioTaskRouterAdapterTest test
```

## Not implemented / live integration boundary

This is a payload mapper, not a live TaskRouter client or webhook endpoint. It does not call Twilio, create Workspaces/Tasks/Workers, validate `X-Twilio-Signature`, or reconcile assignment callbacks. Do not expose it directly to the internet. A future webhook controller must validate the signature against the exact public URL and request parameters before mapping any payload, then use the Task SID as an idempotency key and persist provider SIDs for reconciliation.

Live trial validation requires a real Twilio account, credentials and a configured Workspace/Workflow. No credentials are stored in this repository, no live calls are made by tests, and no paid or trial usage is claimed. Provider-independent routing remains usable without Twilio.
