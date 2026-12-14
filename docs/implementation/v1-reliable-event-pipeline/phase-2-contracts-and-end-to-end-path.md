# Phase 2: Contracts and minimal end-to-end path

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Define the external message contracts, then move a single MonitoringEvent from Edge through Kafka into PostgreSQL. With that path working, later phases deepen a pipeline that already runs end to end instead of connecting finished parts at the end.

## Affected components

| Component/file | Intended change |
|---|---|
| `contracts/` | `MonitoringEvent` and `DemoEvent`, their enums and value objects, and schema-version information ([ADR-005](../../decisions/ADR-005-contracts-project-scope.md), [ADR-028](../../decisions/ADR-028-event-type-and-severity-enums.md)) |
| `edge/` | Minimal Publishing that sends a MonitoringEvent to `monitoring.events` ([ADR-007](../../decisions/ADR-007-kafka-edge-to-central-transport.md)) |
| `central/` | Minimal Ingestion and Persistence, and the first Flyway migration ([ADR-017](../../decisions/ADR-017-postgresql-spring-jdbc-flyway.md)) |
| `infrastructure/compose/` | The initial topics ([ADR-007](../../decisions/ADR-007-kafka-edge-to-central-transport.md)) |

## Steps

- [x] Resolve these open decisions ([decisions/README.md](../../decisions/README.md#resolved-decisions)):
  - OD-02: field names and the schema-evolution policy, including `receivedAt` ([ADR-034](../../decisions/ADR-034-message-schemas-and-evolution-policy.md)).
  - OD-17: JSON, without a schema registry ([ADR-033](../../decisions/ADR-033-json-message-serialization.md)).
- [ ] Define `MonitoringEvent` and `DemoEvent` in `contracts` with the fields of schema version 1, serialized as JSON without type headers ([ADR-033](../../decisions/ADR-033-json-message-serialization.md), [ADR-034](../../decisions/ADR-034-message-schemas-and-evolution-policy.md), [NFR-017](../../requirements/non-functional-requirements.md), [NFR-020](../../requirements/non-functional-requirements.md)).
- [ ] Define the enums: event type `HIGH_LEVEL`, severities `WARNING` and `CRITICAL`, and metric `SPL` ([ADR-028](../../decisions/ADR-028-event-type-and-severity-enums.md), [ADR-029](../../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)).
- [ ] Create the topics `monitoring.events` with three partitions, `monitoring.events.dlt`, and `demo.events` ([ADR-007](../../decisions/ADR-007-kafka-edge-to-central-transport.md)).
- [ ] Publish a MonitoringEvent from Edge to `monitoring.events`, keyed by `edgeId` ([FR-006](../../requirements/functional-requirements.md)).
- [ ] Consume the event in Central as consumer group `central-ingestion`, and persist it through the first Flyway migration ([FR-010](../../requirements/functional-requirements.md), [FR-012](../../requirements/functional-requirements.md)).

## Testing and verification

- [ ] Focused tests: contracts serialize and deserialize correctly, including the schema version.
- [ ] Relevant integration tests: one event goes from Edge through Kafka to Central and into PostgreSQL, tested with Testcontainers ([ADR-024](../../decisions/ADR-024-testing-toolset.md)).
- [ ] Relevant end-to-end tests: none in this phase.
- [ ] Build, formatting, or static checks: the Gradle build and Spring Modulith verification pass.
- [ ] Documentation updated: [Contracts and messaging](../../architecture/contracts-and-messaging.md) matches the implemented contracts.

## Completion report

Not started.
