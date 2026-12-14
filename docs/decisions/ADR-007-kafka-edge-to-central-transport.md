# ADR-007: Kafka as the Edge-to-Central transport

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4, §3, §5.1, §5.3, §6.5, §6.7

## Context

Edge instances publish detected problems to Central, and Edge and Central publish system activity for the Demo UI (§3, §7.1). REMP sets out to demonstrate reliable event handling, backpressure, recovery, and distributed-system behaviour (§1).

## Decision drivers

- Demonstrate reliable event handling and behaviour under failure (§1).
- Make consumer concurrency and scaling demonstrable (§6.7).

## Options considered

Alternatives to Kafka are not documented in the source.

The engineering standards do not introduce messaging merely to demonstrate familiarity with it. REMP's reason is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).

## Decision

- Apache Kafka carries events from Edge to Central and also carries DemoEvents (§2.4), on a separate topic ([ADR-009](ADR-009-separate-demo-events.md)).
- The initial topics are `monitoring.events`, `monitoring.events.dlt`, and `demo.events` (§5.3).
- The Kafka message key should be `edgeId` (§5.1).
- Initial consumption of `monitoring.events` (§6.5): three partitions, consumer group `central-ingestion`, one Central application instance, and listener concurrency initially set to one.
- The three partitions are there to make consumer concurrency and scaling demonstrable (§6.7).

Topic details are in [Contracts and messaging](../architecture/contracts-and-messaging.md#kafka-topics). Consumer scaling is in [Central](../architecture/central.md#partitions-and-scaling).

## Consequences

### Positive

- Keying by `edgeId` provides partition affinity and per-Edge ordering within a partition (§5.1).
- Up to three consumers in one consumer group can own partitions at the same time (§6.7).

### Negative or trade-offs

- With three partitions, any further consumers in the same group stay idle until more partitions are available (§6.7).
- V1 runs a single broker without broker high availability ([ADR-008](ADR-008-single-kafka-broker.md)).

## Follow-up

- [ ] Producer retry, timeout, and in-flight settings ([OD-05](README.md#open-decisions)).
- [x] Serialization format and schema registry ([ADR-033](ADR-033-json-message-serialization.md)).
- [ ] Whether per-Edge ordering is required ([OD-18](README.md#open-decisions)).
- [ ] How events spread across partitions with few Edge instances ([OD-19](README.md#open-decisions)).
- [ ] Retention, and partitions for the other topics ([OD-33](README.md#open-decisions)).
