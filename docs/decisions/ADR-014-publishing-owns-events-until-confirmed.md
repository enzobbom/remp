# ADR-014: Publishing owns each event until Kafka confirms it

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §4.4, §4.6, §5.1, §11.1

## Context

Kafka's Java producer is asynchronous: `KafkaTemplate.send()` returns a future (§4.4). Starting an asynchronous send does not by itself prove that delivery succeeded (§4.4). Central removes duplicates by event ID ([ADR-019](ADR-019-at-least-once-idempotent-persistence.md)).

## Decision drivers

- Do not silently discard important monitoring data (§1.2, principle 3).
- Make ownership and retry behaviour explicit (§4.4).

## Options considered

### Option 1: Treat a started send as delivered

- Benefits: Not documented in the source.
- Costs and risks: Rejected; a started send is not proof of delivery (§4.4).

### Option 2: Keep ownership until Kafka confirms

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

## Decision

- An event must remain owned by the Publishing mechanism until Kafka confirms successful publication (§4.4).
- Failed or timed-out attempts must be retained for retry or handled by an explicit failure policy (§4.4).
- Publishing retries transient Kafka failures according to an explicit producer and application policy (§4.6).
- Publishing gives up ownership only after a successful publication or an explicitly reported terminal failure (§4.6, §11.1).
- `eventId` is generated once, when the problem event is created, and stays the same across publishing retries (§4.4, §5.1).

## Consequences

### Positive

- An event that is published again carries the same `eventId`, so Central's unique `event_id` and idempotent insert prevent a duplicate row (§5.1, §6.3).

### Negative or trade-offs

- In V1, ownership is held in memory, so an Edge process or machine failure can lose events that were not yet published (§11.2).

## Follow-up

- [ ] Retry, backoff, timeout, and in-flight settings ([OD-05](README.md#open-decisions)).
- [x] What a terminal failure is, what happens to the event, and how the failure is reported ([ADR-036](ADR-036-edge-terminal-publication-failures.md)).
