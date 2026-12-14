# ADR-035: Central classifies failures by cause and retries transient ones without an attempt limit

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Resolves [OD-12](README.md#resolved-decisions) and [OD-20](README.md#resolved-decisions); decided on 2026-12-14. Background: `architecture.md` §6.5, §6.6, §11.1

## Context

Central retries transient failures and sends permanently invalid messages to `monitoring.events.dlt` ([ADR-020](ADR-020-retry-and-dead-letter-handling.md)). It acknowledges an offset only after the database commit ([ADR-019](ADR-019-at-least-once-idempotent-persistence.md)). `architecture.md` leaves the classification of failures, the retry counts, and the backoff to implementation (§6.6), and does not say what happens when the retries for a transient failure run out.

## Decision drivers

- A valid event must not leave the path into PostgreSQL because a dependency was briefly unavailable.
- Permanently invalid messages must not be retried forever (§6.6; [NFR-010](../requirements/non-functional-requirements.md)).
- An outage should be visible and should resolve itself when the dependency returns, without manual intervention.

## Options considered

### Option 1: Send the message to the DLT when the retries run out

- Benefits: the partition keeps moving.
- Costs and risks: valid events end up in the DLT and need a manual replay, which V1 does not have ([OD-07](README.md#open-decisions)). The DLT would then hold both invalid and valid messages.

### Option 2: Stop the consumer when the retries run out

- Benefits: the failure is obvious.
- Costs and risks: someone has to restart consumption after the dependency recovers.

### Option 3: Keep retrying with capped backoff, without an attempt limit

- Benefits: no valid event is diverted, and consumption resumes on its own when the dependency recovers.
- Costs and risks: the partition stops advancing while the failure lasts.

## Decision

Option 3, with failures classified by cause.

**Classification.** A failure is permanent when the message itself is the cause, so retrying it cannot succeed. Everything else is transient.

| Failure | Class | Handling |
|---|---|---|
| The message cannot be deserialized ([ADR-033](ADR-033-json-message-serialization.md)) | Permanent | Sent to the DLT without retrying |
| The `schemaVersion` is not supported ([ADR-034](ADR-034-message-schemas-and-evolution-policy.md)) | Permanent | Sent to the DLT without retrying |
| Ingestion's validation rejects the message ([ADR-018](ADR-018-validation-before-persistence.md)) | Permanent | Sent to the DLT without retrying |
| A database integrity violation other than the `event_id` conflict | Permanent | Sent to the DLT without retrying |
| A duplicate `event_id` | Not a failure | The insert does nothing, and the offset is acknowledged ([ADR-020](ADR-020-retry-and-dead-letter-handling.md)) |
| Anything else, including the database or Kafka being unavailable, timeouts, and unexpected exceptions | Transient | Retried |

- Only failures known to be permanent are dead-lettered. An unexpected exception is treated as transient, so a defect stops the partition visibly instead of moving valid events to the DLT.
- A message on the DLT keeps its original key and value, and carries the reason for the failure in its headers.

**Retrying.**

- Transient failures are retried with exponential backoff and jitter, starting at about 1 second and capped at about 30 seconds. The exact values belong to [OD-05](README.md#open-decisions).
- There is no attempt limit. Central does not acknowledge the offset, dead-letter the message, or stop the consumer while the failure lasts. The affected partition stops advancing, and consumer lag grows.
- While the database is unavailable, Central's database health reports DOWN. Its liveness stays UP, so Docker does not restart it in a loop.
- When the dependency recovers, the next attempt succeeds and consumption continues from the same message.

This departs from the standards' guidance to limit retry attempts, and is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).

## Consequences

### Positive

- At-least-once persistence holds through an outage of any length that Kafka's retention covers.
- The database-outage demonstration shows the real effect: lag grows while the database is down and drains after it returns.
- The DLT contains only messages that are invalid in themselves.

### Negative or trade-offs

- A defect that throws an unexpected exception for one message blocks its partition until the defect is fixed or the message is dealt with by hand.
- An outage longer than the topic's retention loses events; retention is open ([OD-33](README.md#open-decisions)).
- Retries without an attempt limit deviate from [Resilience § Retries](../../../engineering-standards/principles/resilience.md#retries).

## Follow-up

- [ ] Exact backoff values ([OD-05](README.md#open-decisions)).
- [ ] Configure the error handler so that it retries by seeking back, keeps each wait well below `max.poll.interval.ms`, and never acknowledges before the commit ([OD-06](README.md#open-decisions)).
- [ ] Retention long enough for a realistic outage ([OD-33](README.md#open-decisions)).
