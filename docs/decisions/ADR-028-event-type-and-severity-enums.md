# ADR-028: Event types and severities are enums in `contracts`, checked by Central

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** Resolves [OD-16](README.md#resolved-decisions); decided on 2026-12-01. Background: `architecture.md` §2.3, §5.1, §6.2, §6.4

## Context

`contracts` holds `MonitoringEvent`, `DemoEvent`, and "their enums and value objects" (§2.3). Central also keeps an EventType catalog and records which event types each Edge is authorised to emit (§6.2). Before persisting an event, Ingestion validates its event type and severity, and checks that the Edge is authorised to emit that event type ([FR-011](../requirements/functional-requirements.md)). `architecture.md` did not say whether event types are a closed set defined in code or values defined only by Central's catalog.

## Decision drivers

- Edge and Central use the same event types and severities.
- Central rejects values it does not know before it persists an event ([ADR-018](ADR-018-validation-before-persistence.md)).

## Options considered

### Option 1: Enums in `contracts`, also checked by Central

- Benefits: Edge and Central share one definition, and a misspelt value fails at compile time.
- Costs and risks: adding a value changes the contract, so both applications have to be rebuilt.

### Option 2: Values defined only by Central's EventType catalog

- Benefits: new event types can be added as data, without changing code.
- Costs and risks: Edge can send any value, and a mistake shows up only when Central rejects the event.

## Decision

Option 1.

- Event type and severity are enums in `contracts`.
- Central checks both before persisting an event. It rejects an event whose event type or severity is not a value of the enum, in the same way as any other event that fails validation ([FR-011](../requirements/functional-requirements.md), [ADR-020](ADR-020-retry-and-dead-letter-handling.md)).
- Central's EventType catalog ([FR-013](../requirements/functional-requirements.md)) holds the values of the event-type enum. The Edge-supported event types refer to it, so Central can still check that an Edge is authorised to emit an event type.
- V1 has a single event type ([ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md)).

## Consequences

### Positive

- Edge and Central share one definition of the event types and severities.

### Negative or trade-offs

- Adding an event type or a severity is a contract change. Because the applications are deployed independently ([ADR-002](ADR-002-independently-deployable-applications.md)), Central has to run with the new value before any Edge sends it; until then, Central rejects those events.
- The EventType catalog has to stay consistent with the event-type enum.

## Follow-up

- [ ] Keep the EventType catalog consistent with the enum, for example by seeding it from the enum's values ([OD-03](README.md#open-decisions)).
- [x] Name the event type and the severity levels: `HIGH_LEVEL`, and `WARNING` and `CRITICAL` ([ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md)).
