# ADR-012: Hand-off from Processing to Publishing

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §3, §3.2, §4.3, §4.4, §14

## Context

Processing detects problems, while Publishing owns the transport and the external representation of events (§4.3). Spring application events run their listeners synchronously in the publisher's thread (§3.2). Kafka is a network dependency that can be slow or unavailable (§4.4).

## Decision drivers

- Processing should not depend on Kafka or on the external message contract (§4.3).
- Keep Kafka network operations out of the Processing call path (§4.4).
- Keep hand-offs between stages bounded (§1.2, principles 1 and 2).

## Options considered

### Option 1: Processing performs the Kafka I/O itself

- Benefits: Not documented in the source.
- Costs and risks: Puts Kafka network operations in the Processing call path, which dedicated Publishing workers prevent (§4.4).

### Option 2: Asynchronous application-event handling

- Benefits: Not documented in the source.
- Costs and risks: Requires explicit decisions about executors, ordering, exceptions, shutdown, and backpressure (§3.2); see [ADR-004](ADR-004-intra-application-communication.md).

### Option 3: A synchronous event whose listener hands off into a bounded queue served by dedicated workers

- Benefits: Kafka network operations stay out of the Processing call path (§4.4).
- Costs and risks: A full Publishing queue blocks the listener, and with it Processing (§4.4).

## Decision

- When a measurement crosses the configured threshold, Processing publishes an internal `ProblemDetected` Spring application event (§4.3).
- Publishing's listener only enqueues the event into a bounded Publishing queue and returns (§4.4).
- Dedicated Publishing workers take events from that queue, convert each one into the external `MonitoringEvent`, and send it to Kafka (§3, §4.4).

## Consequences

### Positive

- Kafka network operations do not run directly in the Processing call path (§4.4).

### Negative or trade-offs

- When Kafka is unavailable or slow, the Publishing queue eventually fills and the listener blocks. Backpressure then propagates to Processing and, through the measurement queue, to Acquisition (§4.4). This is the intended V1 behaviour; see [ADR-011](ADR-011-bounded-queues-blocking-backpressure.md).
- The pipeline has several buffering points, and their capacities cannot simply be added together to obtain a guaranteed outage duration (§4.4). See [Reliability model](../architecture/reliability-model.md#buffering-points).

## Follow-up

- [ ] Publishing queue capacity ([OD-04](README.md#open-decisions)).
- [ ] Whether per-Edge ordering is required ([OD-18](README.md#open-decisions)).
