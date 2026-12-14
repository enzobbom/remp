# ADR-009: DemoEvents separate from MonitoringEvents

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §1.2, §3, §5.2, §5.3, §7.1, §7.4

## Context

The Demo UI shows meaningful system activity and state transitions (§5.2, §7.4). Monitoring events, demo activity, and metrics serve different purposes (§1.2, principle 4). A high anomaly rate could generate hundreds of MonitoringEvents per second (§7.4).

## Decision drivers

- Separate domain events from operational telemetry (§1.2, principle 4).
- Keep activity information usable at high event rates (§7.4).

## Options considered

### Option 1: A separate stream of DemoEvents for significant activity

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

### Option 2: A DemoEvent for every MonitoringEvent

- Benefits: Not documented in the source.
- Costs and risks: Rejected; DemoEvents "are intended for significant system activity, not a duplicate stream of the monitoring workload" (§5.2).

## Decision

- DemoEvents travel separately from MonitoringEvents, even when both use the same Kafka cluster (§3), on the `demo.events` topic (§5.3).
- Edge and Central publish DemoEvents for meaningful system activity or state transitions (§5.2, §7.1).
- DemoEvents must not be emitted for every MonitoringEvent at high rates (§5.2).

The DemoEvent contract and its example events (**Proposed**) are in [Contracts and messaging](../architecture/contracts-and-messaging.md#demoevent).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- DemoEvents depend on Kafka, and an unavailable Kafka cannot deliver a "Kafka is down" event. The Demo UI therefore polls health independently (§7.2); see [ADR-022](ADR-022-demo-ui-independent-observer.md).

## Follow-up

- [x] Field names ([ADR-034](ADR-034-message-schemas-and-evolution-policy.md)).
- [ ] How DemoEvent publishing behaves while Kafka is unavailable ([OD-23](README.md#open-decisions)).
- [ ] Backpressure state transitions that DemoEvents report ([OD-29](README.md#open-decisions)).
