# ADR-031: Failure injection through fault commands and Toxiproxy

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** Resolves [OD-26](README.md#resolved-decisions); decided on 2026-12-01. Background: `architecture.md` §7.5, §10

## Context

Several failure demonstrations need failures that the §7.5 controls cannot cause: Kafka becoming unavailable and being restored, a duplicate MonitoringEvent, an invalid MonitoringEvent, and a Central crash between the database commit and the offset commit ([FR-030, FR-031, and FR-036 to FR-038](../requirements/functional-requirements.md#failure-demonstrations)). Visitors use the demo from the browser, and the Demo UI is the only service reachable from the internet ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).

## Decision drivers

- Visitors can trigger these failures from the Demo UI, including the main scenario, Kafka becoming unavailable.
- Each failure travels the real path, so what the dashboard shows is genuine.
- Nothing reachable from the internet gains control of the host.

## Options considered

### Option 1: Stop and start containers from the Demo UI

- Benefits: a real outage, with little code.
- Costs and risks: the Demo UI would need the Docker socket, which amounts to root access on the VPS for an application exposed to the internet.

### Option 2: Operator scripts

- Benefits: simple, and the outage is real.
- Costs and risks: visitors cannot trigger the failures.

### Option 3: Fault commands in the applications, and Toxiproxy for Kafka

- Benefits: visitors can trigger each failure from the Demo UI, through the real paths, without the Docker socket. The automated tests can use the same mechanisms, and Testcontainers supports Toxiproxy.
- Costs and risks: Edge and Central carry code that exists only for the demo, and Toxiproxy adds a container and a dependency.

## Decision

Option 3.

- **Duplicate MonitoringEvent ([FR-036](../requirements/functional-requirements.md#failure-demonstrations)).** An Edge fault command re-sends the last event that Kafka confirmed, with the same `eventId`.
- **Invalid MonitoringEvent ([FR-037](../requirements/functional-requirements.md#failure-demonstrations)).** An Edge fault command sends one event that Central's validation rejects, for example one from an unregistered `edgeId`.
- Both events take the real Kafka path, and Edge remains the only application that writes to `monitoring.events` ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
- **Central crash between the commits ([FR-038](../requirements/functional-requirements.md#failure-demonstrations)).** A Central fault command makes Central halt immediately after its next database commit, before it acknowledges the offset, without a graceful shutdown. Docker's restart policy starts Central again, Kafka redelivers the message, and the idempotent insert ignores the duplicate ([ADR-019](ADR-019-at-least-once-idempotent-persistence.md)).
- **Kafka unavailable and restored ([FR-030, FR-031](../requirements/functional-requirements.md#failure-demonstrations)).** The Edges reach Kafka through Toxiproxy, a TCP proxy, and the Demo UI calls Toxiproxy's API to cut and restore that connection. Central and the Demo UI connect to Kafka directly.
- **Guarding.** The fault commands exist only when a demo setting enables them. Like the rest of the Edge and Central APIs, they are reachable only inside the Compose network, through the Demo UI.

## Consequences

### Positive

- Visitors can trigger these failures from the Demo UI, and what they see is the system's real behaviour.
- The demonstrations and the automated tests use the same injection mechanisms.

### Negative or trade-offs

- Edge and Central contain demo-only code, kept behind a setting.
- Toxiproxy adds a container, a dependency, and a Kafka listener that the Edges reach through the proxy.
- In the shared demo, any visitor can cut Kafka or crash Central for everyone ([ADR-027](ADR-027-shared-demo-environment.md)). This is part of anonymous control, which is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).
- While the Edges are cut off, their DemoEvents cannot reach Kafka either ([OD-23](README.md#open-decisions)).

## Follow-up

- [ ] In Phase 6, evaluate Toxiproxy against the standards' [dependency criteria](../../../engineering-standards/principles/dependencies.md#evaluation-criteria) before adding it.
- [ ] Schemas of the fault commands ([OD-01](README.md#open-decisions)).
- [ ] Configure Central's restart policy and the Kafka listener behind Toxiproxy in the Compose deployment ([Phase 7](../implementation/v1-reliable-event-pipeline/phase-7-deployment-and-delivery.md)).
