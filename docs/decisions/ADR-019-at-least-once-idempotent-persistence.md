# ADR-019: At-least-once consumption with idempotent persistence

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §6.3, §6.5, §11.1, §11.2, §14

## Context

Central reads events from Kafka and writes them to PostgreSQL. Kafka can deliver a message more than once, and Central can crash between any two steps of processing it (§6.5). REMP does not use a transaction spanning Kafka and PostgreSQL (§6.5).

## Decision drivers

- Avoid permanently losing an event when Central crashes after acknowledging a message but before committing it (§6.5).
- Keep duplicate Kafka delivery safe for the persistence side effect (§6.3, §11.1).

## Options considered

### Option 1: Acknowledge the offset before the database commit

- Benefits: Not documented in the source.
- Costs and risks: A crash after the acknowledgement but before the database commit could permanently lose the event (§6.5).

### Option 2: An exactly-once transaction spanning Kafka and PostgreSQL

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. REMP does not promise exactly-once processing (§6.5, §11.2).

### Option 3: An Inbox table

- Benefits: Becomes more useful when one consumed message triggers several independent side effects or needs separately tracked processing state (§6.3).
- Costs and risks: Not documented in the source. Not required for V1 (§6.3).

### Option 4: Acknowledge after the commit, with an idempotent insert

- Benefits: If Central crashes after the commit but before the offset commit, Kafka redelivers the message, and the unique event ID with the idempotent insert prevents a duplicate row (§6.5).
- Costs and risks: Delivery is at-least-once, not exactly-once (§6.5).

## Decision

- Central acknowledges the Kafka offset only after the database transaction has committed (§6.5). The processing sequence is described in [Central](../architecture/central.md#consumption-and-acknowledgement-order).
- The database enforces uniqueness on `event_id`, and the insert uses PostgreSQL conflict handling, `ON CONFLICT (event_id) DO NOTHING` (§6.3).
- Persistence should own its `@Transactional` operation. Ingestion lets processing succeed and the offset be acknowledged only after that operation returns successfully (§6.5).
- Spring Kafka's acknowledgement mode and error-handler configuration must be chosen so that this ordering holds (§6.5).
- V1 has no separate Inbox table (§6.3).

## Consequences

### Positive

- Duplicate Kafka delivery is safe for the persistence side effect (§11.1).

### Negative or trade-offs

- REMP does not promise exactly-once processing across Kafka and PostgreSQL (§11.2).
- Idempotency covers the single V1 side effect, persisting the MonitoringEvent. If one message triggered more side effects, an Inbox would become more useful (§6.3).

## Follow-up

- [ ] Acknowledgement mode and error-handler configuration ([OD-06](README.md#open-decisions)).
- [x] What Central does when retries for a transient failure are exhausted: it keeps retrying ([ADR-035](ADR-035-central-failure-classification-and-retry.md)).
