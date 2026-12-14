# ADR-022: Demo UI as an independent observer and controller

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §1.2, §3.1, §7, §7.2, §11.1, §11.2, §14

## Context

The Demo UI visualises the system and controls Edge and Central (§1, §7.5). Kafka carries the DemoEvents the UI relies on, and Kafka itself may be unavailable (§7.2).

## Decision drivers

- Keep the monitoring pipeline independent of the Demo UI. The UI observes and controls the pipeline but is not a critical dependency (§1.2, principle 8).

## Options considered

### Option 1: Infer health only from DemoEvents

- Benefits: Not documented in the source.
- Costs and risks: Rejected; an unavailable Kafka cannot deliver a "Kafka is down" event (§7.2).

### Option 2: A durable state projection

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. Not part of V1 (§7.2).

## Decision

- The Demo UI is not part of the critical monitoring pipeline; Edge and Central must continue operating if it is stopped (§7).
- The Demo UI keeps an in-memory projection of relevant system state, built from DemoEvents. In V1 the projection is not durable (§7.2).
- On startup, the Demo UI should query Edge and Central for their current configuration and health, then rebuild its live view from the DemoEvents that follow (§7.2).
- The Demo UI must poll the Edge and Central health endpoints over HTTP, independently of DemoEvents (§7.2).

## Consequences

### Positive

- A Demo UI failure stops neither Edge acquisition nor Central persistence (§11.1).

### Negative or trade-offs

- Demo UI state and history are held in memory and may be lost on restart (§11.2).

## Follow-up

- [x] Where the dashboard gets metrics, lag, and health ([ADR-030](ADR-030-demo-ui-collects-dashboard-data.md)).
- [ ] Data source and scope of the event history ([OD-25](README.md#open-decisions)).
- [ ] How the Demo UI finds and addresses Edge instances ([OD-28](README.md#open-decisions)).
