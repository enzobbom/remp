# ADR-018: Central validates events against its registries before persisting them

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §6, §6.2, §6.4, §14

## Context

In Central, the Ingestion module receives MonitoringEvents from Kafka and the Persistence module stores them (§6). Central keeps registries of Edges, of event types, and of which event types each Edge is authorised to emit (§6.2).

## Decision drivers

- Reliably ingest, validate, and persist events centrally (§1.1).
- Keep message acceptance policy out of the persistence layer (§6.4).

## Options considered

### Option 1: Ingestion owns acceptance, Persistence owns integrity constraints

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

### Option 2: Persistence owns the message acceptance policy

- Benefits: Not documented in the source.
- Costs and risks: Rejected; Persistence "should not become the owner of message acceptance policy" (§6.4).

## Decision

- Ingestion owns Kafka consumption, deserialization, validation, acceptance rules, error handling, and acknowledgement coordination. Persistence owns the database schema and the persistence implementation (§6).
- Ingestion calls Persistence through its public module API. It must not access Persistence repositories or JDBC implementation details directly (§6).
- Ingestion validates each message before asking Persistence to store it. The checks include whether the Edge is registered and whether it is authorised to emit the event type (§6.4).
- Persistence enforces database integrity constraints (§6.4), as required by [Persistence § Schema and integrity](../../../engineering-standards/principles/persistence.md#schema-and-integrity) in the engineering standards.
- Central stores an Edge registry, an EventType catalog, and the event types each Edge supports (§6.2).

The full list of checks is in [Central](../architecture/central.md#validation).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] Seed data and registration workflow ([OD-03](README.md#open-decisions)).
- [x] Event types and severities are enums, and the EventType catalog holds the event-type values ([ADR-028](ADR-028-event-type-and-severity-enums.md)).
- [x] Whether the `edgeId` carried in a message is authenticated: Central trusts it from an authenticated Edge client, which is recorded as a deviation ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
- [ ] The other business acceptance rules ([OD-38](README.md#open-decisions)).
