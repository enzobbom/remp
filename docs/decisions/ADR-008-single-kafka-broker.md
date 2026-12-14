# ADR-008: A single Kafka broker in V1

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §6.8, §11.2

## Context

V1 runs on a single VPS (§12, deployment evolution). For V1, the point of Kafka is to demonstrate a complete Kafka dependency outage and the Edge buffering and backpressure that follow. Broker-level high availability is not a V1 goal (§6.8).

## Decision drivers

- Demonstrate a complete Kafka dependency outage, with Edge buffering and backpressure (§6.8).
- Avoid operational and resource complexity that would not provide host-level failure isolation (§6.8).

## Options considered

### Option 1: One broker

- Benefits: A complete Kafka dependency outage can be demonstrated (§6.8).
- Costs and risks: No broker high availability (§11.2).

### Option 2: Several replicated brokers on the same VPS

- Benefits: Could tolerate the failure of an individual broker, provided replication, in-sync replica requirements, producer acknowledgement settings, and controller quorum are configured correctly (§6.8).
- Costs and risks: Several broker containers on one VPS do not provide host-level failure isolation, and they add operational and resource complexity (§6.8).

### Option 3: A replicated Kafka deployment across several hosts

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. **Future:** it can be considered in a later infrastructure phase (§6.8).

## Decision

V1 uses a single Kafka broker (§6.8).

## Consequences

### Positive

- A complete Kafka outage can be part of the failure demonstrations (§6.8, §10).

### Negative or trade-offs

- One Kafka broker does not provide broker high availability (§11.2).

## Follow-up

- [ ] **Future:** consider a replicated deployment across several hosts in a later infrastructure phase (§6.8); see the [roadmap](../implementation/roadmap.md#future-capabilities-not-tied-to-a-version).
