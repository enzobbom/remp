# ADR-015: Manual capacity controls, without adaptive control or load shedding, in V1

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §4.7, §11.2, §14

## Context

Backpressure controls how much work accumulates, but it does not by itself restore a sustainable balance between producer and consumer. Recovery requires consumer throughput to exceed the incoming workload temporarily, or the incoming workload to be reduced (§4.7). The model behind this is described in [Reliability model](../architecture/reliability-model.md#backpressure-and-recovery).

## Decision drivers

- Distinguish backpressure from recovery (§1.2, principle 7).
- Intentional reduction or loss of monitoring data must be an explicit, observable policy (§1.2, principle 3).
- Use the simplest mechanism that demonstrates the required engineering concept (§1.2, principle 6).

## Options considered

### Option 1: Manual runtime controls

- Benefits: A configurable artificial processing delay can create a visible bottleneck, and changing the Processing worker count or reducing `chunkRate` shows how capacity can be restored and a backlog drained (§4.7).
- Costs and risks: Not documented in the source.

### Option 2: An automatic adaptive controller

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. If it is introduced later, it should use hysteresis and gradual recovery (§4.7). **Future.**

### Option 3: An explicit load-shedding policy, such as severity-based event shedding

- Benefits: Not documented in the source.
- Costs and risks: Needs explicit rules for priority, starvation, accounting, and observability (§4.7). **Future.**

## Decision

- V1 will expose manual runtime controls for acquisition rate and processing capacity (§4.7).
- V1 will not implement an automatic adaptive controller or severity-based event shedding (§4.7).
- Any intentional reduction, aggregation, or loss of monitoring data must be observable and explicitly reported, and critical events must not be silently sacrificed (§4.7).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- V1 has no automatic adaptive load management and no severity-based event shedding (§11.2).

## Follow-up

- [ ] Status of the artificial processing delay ([OD-34](README.md#open-decisions)).
- [ ] **Future:** automatic adaptation with hysteresis, and explicit load shedding (§4.7); see the [roadmap](../implementation/roadmap.md#future-capabilities-not-tied-to-a-version).
