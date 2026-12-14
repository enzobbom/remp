# Reliability model

This document describes how REMP V1 handles accumulated work, failures, and recovery, from Edge through to PostgreSQL. The guarantees are stated as [non-functional requirements](../requirements/non-functional-requirements.md#delivery-and-data-integrity), and the scenarios that demonstrate them are the [failure demonstrations](../requirements/functional-requirements.md#failure-demonstrations). `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Delivery path

| Stage | Mechanism | What V1 provides | Limitation or open point |
|---|---|---|---|
| Edge queues | Bounded in-memory queues whose producers block when they are full ([ADR-011](../decisions/ADR-011-bounded-queues-blocking-backpressure.md)) | No intentional dropping while the process is alive ([NFR-002](../requirements/non-functional-requirements.md)) | Contents are lost if the process or machine fails (§11.2) |
| Edge publication | Publishing keeps each event until Kafka confirms it, and the `eventId` stays the same across retries ([ADR-014](../decisions/ADR-014-publishing-owns-events-until-confirmed.md)) | Transient Kafka failures are retried without an attempt limit ([NFR-005](../requirements/non-functional-requirements.md)) | An event that can never be sent, because it cannot be serialized or is too large, is given up and reported ([ADR-036](../decisions/ADR-036-edge-terminal-publication-failures.md)) |
| Kafka | A single broker ([ADR-008](../decisions/ADR-008-single-kafka-broker.md)) | — | No broker high availability (§11.2) |
| Central consumption | Offset acknowledged after the commit; idempotent insert ([ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md)) | Duplicate delivery is safe ([NFR-008](../requirements/non-functional-requirements.md)) | Not exactly-once (§11.2) |
| Central failures | Transient failures retried; permanent failures sent to the DLT ([ADR-020](../decisions/ADR-020-retry-and-dead-letter-handling.md)) | Invalid messages are not retried indefinitely ([NFR-010](../requirements/non-functional-requirements.md)); transient failures are retried without an attempt limit, so valid events are never dead-lettered ([ADR-035](../decisions/ADR-035-central-failure-classification-and-retry.md)) | A transient failure stops its partition until the dependency recovers; an outage longer than the topic's retention loses events ([OD-33](../decisions/README.md#open-decisions)) |
| PostgreSQL | A single instance ([ADR-025](../decisions/ADR-025-docker-compose-deployment.md)) | — | No database high availability (§11.2) |
| Demo UI | An independent observer ([ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md)) | The pipeline is unaffected when the Demo UI fails ([NFR-013](../requirements/non-functional-requirements.md)) | State and history are lost on restart (§11.2) |

## Buffering points

The Edge pipeline buffers work at three points (§4.4):

1. The Publishing queue, which the application manages.
2. The internal buffer of the Kafka producer.
3. The measurement queue between Acquisition and Processing.

These buffers sit at different stages and serve different purposes. Adding their capacities together does not give a guaranteed outage duration. How long the pipeline can actually buffer depends on the rates, the queue capacities, worker concurrency, in-flight requests, and the kind of failure (§4.4).

## Backpressure and recovery

Backpressure limits how much work piles up. It does not, on its own, bring the producer and the consumer back into a sustainable balance (§4.7).

The model uses three quantities (§4.7):

- `λ` is the incoming work rate (producer throughput).
- `μ` is the processing capacity (consumer throughput).
- `Q` is the current backlog.

How the backlog changes depends on how they compare:

| Condition | Effect on the backlog |
|---|---|
| `λ > μ` | It grows. |
| `λ = μ` | It stays roughly constant and does not drain. |
| `λ < μ` | It shrinks. |

Recovery requires consumer throughput to exceed the incoming workload for a while, or the incoming workload to be reduced.

When rates are constant and the backlog is stable, the approximate drain time is `Q / (μ - λ)`, provided `μ > λ`. For example, suppose 10,000 items are queued, consumers process 150 items/s, and new work arrives at 100 items/s. The backlog then drains at 50 items/s and clears in about 200 seconds (§4.7).

The source lists four possible real-world ways to recover (§4.7):

1. **Increase consumer capacity.** Add workers, increase concurrency, batch work, or optimise processing. This only helps if the workload can be parallelised and the system has spare CPU or other resources.
2. **Reduce producer throughput.** Throttle acquisition, or ask upstream equipment to lower its rate where that is supported.
3. **Reduce the work per item.** Simplify processing, or use hardware-side preprocessing where appropriate.
4. **Apply an explicit load-shedding policy.** Under carefully defined overload conditions, aggregate or discard lower-priority work while protecting critical events. This needs explicit rules for priority, starvation, accounting, and observability, and it is not an accidental side effect of a queue overflowing.

V1 relies on manual runtime controls and implements neither automatic adaptation nor shedding ([ADR-015](../decisions/ADR-015-manual-capacity-controls.md)). [NFR-012](../requirements/non-functional-requirements.md) covers any intentional reduction or loss of data.

**Future** (§4.7): if automatic adaptation is added later, it should use hysteresis and recover gradually. For example, the system might enter a degraded mode when queue occupancy rises above a high threshold, and return to normal only once occupancy has fallen below a much lower one. Restoring acquisition gradually avoids triggering a new burst.

## V1 limitations

The source lists these V1 limitations explicitly (§11.2):

- Edge queues and Kafka producer buffers live in memory, so if the Edge process or its machine fails, queued work that was not yet published can be lost.
- With only one Kafka broker, the broker is not highly available.
- With only one PostgreSQL instance, the database is not highly available.
- The simulator does not model how physical DAQ hardware buffers samples or overruns.
- REMP does not promise exactly-once processing across Kafka and PostgreSQL.
- Demo UI state and history live in memory and may be lost on restart.
- Automatic adaptive load management and severity-based event shedding are not implemented.
- If the workload stays above processing capacity, backpressure eventually follows. Bounded queues delay saturation, but they do not add processing capacity.

Durability beyond these limits is the direction for V2; see the [roadmap](../implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation).
