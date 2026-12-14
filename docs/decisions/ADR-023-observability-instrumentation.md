# ADR-023: Observability with Actuator, Micrometer, and structured logs

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4, §8, §8.1, §8.3, §8.4

## Context

§8 treats observability as a core project concern rather than a UI feature. Kafka can be unavailable while Edge stays alive and buffers events (§4.8, §8.4).

## Decision drivers

- Expose meaningful operational metrics and health information (§1.1).
- Make a dependency failure visible without declaring a process that is still alive dead (§8.4).

## Options considered

### Option 1: A dedicated Prometheus and Grafana deployment in V1

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. Not required in V1 (§8.1).

## Decision

- The applications use Spring Boot Actuator and Micrometer for health and metrics (§2.4, §8.1).
- Logs are structured and carry enough identifiers to correlate activity across Edge, Kafka, and Central (§8.1).
- Metrics should be exposed so that a Prometheus and Grafana deployment could be added later (§8.1).
- Health reporting separates application liveness from dependency and pipeline health (§8.4).
- Consumer lag should come from Kafka consumer-group state or suitable instrumentation, not from a simple application counter (§8.3).

General guidance is in the engineering standards' [Observability](../../../engineering-standards/principles/observability.md). REMP's metrics and health semantics are in [Observability](../architecture/observability.md).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] Metric names, labels, and intervals ([OD-08](README.md#open-decisions)).
- [x] How the Demo UI obtains metrics and health ([ADR-030](ADR-030-demo-ui-collects-dashboard-data.md)).
- [ ] Edge operational states ([OD-29](README.md#open-decisions)).
- [ ] **Future:** a dedicated Prometheus and Grafana deployment (§8.1).
