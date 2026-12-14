# ADR-002: Three independently deployable applications

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §1, §1.1, §1.2, §2.1, §2.3, §3, §3.1

## Context

REMP exists to demonstrate reliable event handling, backpressure, recovery, observability, and distributed-system behaviour across Edge instances, a Central application, and a Demo UI (§1); see the [Project overview](../overview/project-overview.md). These roles have to be split into deployable units with defined ways of talking to each other.

## Decision drivers

- Simulate multiple independently deployable Edge applications (§1.1).
- Keep applications independently deployable, communicating through explicit external interfaces (§1.2, principle 5).
- Keep the monitoring pipeline independent of the Demo UI (§1.2, principle 8).

## Options considered

Not documented in the source.

The engineering standards do not make distributed services the default. REMP's reason for distributing is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).

## Decision

- REMP consists of three independently deployable Spring Boot applications: Edge, Central, and Demo UI (§2.1). Several Edge instances run at the same time (§1, §3).
- Applications communicate through HTTP APIs and Kafka messages (§3.1).
- The Demo UI must not reach into another application's internal state or database (§3.1).
- Edge and Central must keep performing their monitoring responsibilities while the Demo UI is unavailable (§3.1); see [ADR-022](ADR-022-demo-ui-independent-observer.md).
- Applications may depend on `contracts` but not on each other's implementation (§2.3); see [ADR-005](ADR-005-contracts-project-scope.md).

## Consequences

### Positive

- Monitoring and persistence continue while the Demo UI is stopped (§10, §11.1).

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] Define the HTTP request and response schemas ([OD-01](README.md#open-decisions)).
- [x] Define the security model and how far each application is exposed on the network ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
