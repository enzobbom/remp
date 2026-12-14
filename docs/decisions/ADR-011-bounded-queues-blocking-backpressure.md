# ADR-011: Bounded in-memory queues with blocking backpressure

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §1.2, §4.2, §4.4, §4.6, §11.1, §11.2, §14

## Context

Acquisition, Processing, and Publishing run at different rates (§4.1). Work accumulates whenever a consumer is slower than its producer (§4.2, §4.7). Unbounded accumulation would grow memory without limit, and dropping work would silently discard monitoring data (§1.2, §4.6).

## Decision drivers

- Prefer bounded resources (§1.2, principle 2).
- Do not silently discard important monitoring data (§1.2, principle 3).
- Use the simplest mechanism that demonstrates the required engineering concept (§1.2, principle 6).

## Options considered

### Option 1: Bounded in-memory queues whose producers block when they are full

- Benefits: Prevents unbounded memory growth and avoids silently discarding queued work while the Edge process remains alive (§4.6).
- Costs and risks: The buffers are in memory, so a process crash or power loss can lose queued measurements and unpublished events (§4.6).

### Option 2: Drop work when a queue is full

- Benefits: Not documented in the source.
- Costs and risks: Rejected; when the queue is full, Acquisition blocks "rather than silently dropping a measurement" (§4.2).

### Option 3: A local durable event store or spool, such as SQLite

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. **Future** (§4.6); see the [roadmap](../implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation).

## Decision

V1 uses bounded in-memory queues and an explicit blocking policy (§4.6):

- Acquisition and Processing communicate through a bounded Java `BlockingQueue<Measurement>` whose capacity is configurable; when it is full, Acquisition blocks (§4.2).
- The Publishing queue is bounded; when it is full, Processing blocks while handing off a detected problem (§4.4, §4.6).
- Queue overflow never intentionally drops measurements or problem events (§4.6).
- V1 favours clear, bounded in-memory behaviour over premature durable buffering (§14, item 13).

## Consequences

### Positive

- Bounded queues prevent unbounded queue growth (§11.1).
- When Processing is slower than Acquisition, the queue fills and Acquisition's effective generation rate falls to the rate at which Processing can accept work (§4.2).

### Negative or trade-offs

- An Edge process or machine failure can lose unpublished queued work. V1 does not guarantee durable offline operation (§4.6, §11.2).
- Bounded queues delay saturation but do not create additional processing capacity (§11.2).
- Blocking simulates a controlled producer slowdown. Real DAQ hardware may keep sampling and overrun its buffer, so a real integration needs an explicit policy for that (§4.2).

## Follow-up

- [ ] Queue capacities ([OD-04](README.md#open-decisions)).
- [ ] What stopping Edge does with queued work ([OD-22](README.md#open-decisions)).
