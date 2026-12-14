# Phase 4: Central ingestion

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Make Central ingestion reliable. Central validates each event against its registries, persists it idempotently, and acknowledges the Kafka offset only after the commit. Transient failures are retried, and permanently invalid messages go to the dead-letter topic (DLT). Central also exposes its demonstration controls, health, and metrics.

## Affected components

| Component/file | Intended change |
|---|---|
| `central/` Ingestion | Validation, acknowledgement after commit, retry handling, DLT routing, and controls ([ADR-018](../../decisions/ADR-018-validation-before-persistence.md), [ADR-019](../../decisions/ADR-019-at-least-once-idempotent-persistence.md), [ADR-020](../../decisions/ADR-020-retry-and-dead-letter-handling.md), [ADR-016](../../decisions/ADR-016-runtime-control-through-public-apis.md)) |
| `central/` Persistence | Registries, the idempotent insert, and the transactional operation ([ADR-017](../../decisions/ADR-017-postgresql-spring-jdbc-flyway.md), [ADR-019](../../decisions/ADR-019-at-least-once-idempotent-persistence.md)) |
| `central/` Flyway migrations | Tables for the Edge registry, the EventType catalog, Edge-supported event types, and MonitoringEvents ([FR-013](../../requirements/functional-requirements.md)) |
| `central/` observability | Health, metrics, and the status endpoint ([ADR-023](../../decisions/ADR-023-observability-instrumentation.md), [ADR-030](../../decisions/ADR-030-demo-ui-collects-dashboard-data.md)) |

## Steps

- [ ] Resolve the registry and validation decisions:
  - [OD-03](../../decisions/README.md#open-decisions): seed data and registration
  - [OD-38](../../decisions/README.md#open-decisions): other acceptance rules
- [ ] Create the registries with Flyway migrations. The EventType catalog holds the values of the event-type enum ([FR-013](../../requirements/functional-requirements.md), [ADR-028](../../decisions/ADR-028-event-type-and-severity-enums.md)).
- [ ] Validate each message before it is persisted ([FR-011](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-06](../../decisions/README.md#open-decisions) (acknowledgement mode and error handler). Then add the idempotent insert and acknowledge offsets only after the commit ([NFR-007](../../requirements/non-functional-requirements.md), [NFR-008](../../requirements/non-functional-requirements.md), [NFR-011](../../requirements/non-functional-requirements.md)).
- [ ] Resolve [OD-05](../../decisions/README.md#open-decisions) (Central retry settings). Then add retry and DLT handling: permanent failures go to the DLT without retrying, and transient failures are retried without an attempt limit ([NFR-009](../../requirements/non-functional-requirements.md), [NFR-010](../../requirements/non-functional-requirements.md), [ADR-035](../../decisions/ADR-035-central-failure-classification-and-retry.md)).
- [ ] Resolve the control decisions:
  - [OD-01](../../decisions/README.md#open-decisions): Central request and response schemas
  - [OD-30](../../decisions/README.md#open-decisions): pause/resume vs stop/restart
- [ ] Add the control endpoints ([FR-014](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-19](../../decisions/README.md#open-decisions) (how events spread across partitions) and [OD-31](../../decisions/README.md#open-decisions) (several instances, and how concurrency changes) for the consumer-scaling demonstration ([ADR-007](../../decisions/ADR-007-kafka-edge-to-central-transport.md)).
- [ ] Resolve [OD-08](../../decisions/README.md#open-decisions) (Central metric names). Then add Central's health and metrics, and the status endpoint that the Demo UI polls ([NFR-022](../../requirements/non-functional-requirements.md), [ADR-030](../../decisions/ADR-030-demo-ui-collects-dashboard-data.md)). The Demo UI reads consumer lag from Kafka itself ([NFR-026](../../requirements/non-functional-requirements.md)).

## Testing and verification

- [ ] Focused tests: validation rules and failure classification.
- [ ] Relevant integration tests with PostgreSQL and Kafka in Testcontainers:
  - a duplicate delivery creates no new row
  - no offset is committed before the database commit
  - a crash between the database commit and the offset commit causes a redelivery but no duplicate row
  - invalid messages reach the DLT
  - transient failures are retried
- [ ] Relevant end-to-end tests: none in this phase.
- [ ] Build, formatting, or static checks: Spring Modulith verification shows that Ingestion uses only Persistence's public API ([NFR-019](../../requirements/non-functional-requirements.md)).
- [ ] Documentation updated: record each resolved open decision in [Central](../../architecture/central.md) or as an ADR.

## Completion report

Not started.
