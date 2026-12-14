# Implementation Plan: V1 — Reliable Edge-to-Central Event Pipeline

- **Status:** Agreed
- **Related requirement/issue:** [Functional requirements](../../requirements/functional-requirements.md), [Non-functional requirements](../../requirements/non-functional-requirements.md); `architecture.md` §12 (V1)

## Goal

Build a working distributed monitoring platform whose event processing and failure behaviour can be observed (§12). The expected outcome has two parts:

- Each failure demonstration, FR-029 to FR-039, can be run and watched in the Demo UI.
- The guarantees in NFR-001 to NFR-013 hold throughout.

`§N.N` refers to a section of [`architecture.md`](../../../architecture.md).

## Current state

The repository holds `architecture.md`, which is the historical source, plus this `docs/` tree and the agent instruction files. No application code, build files, or infrastructure exist yet. The architecture and the decisions are indexed in [docs/README.md](../../README.md).

## Proposed approach

The phases follow the direction in which data flows:

1. Set up the build and module foundation.
2. Build a minimal path that carries one event from Edge to PostgreSQL.
3. Deepen Edge.
4. Deepen Central.
5. Add DemoEvents and the Demo UI.
6. Prove the failure demonstrations.
7. Deploy.

Each step is implemented so that the code keeps building and the relevant tests keep passing ([Implementation § Implement incrementally](../../../../engineering-standards/workflows/implementation.md#4-implement-incrementally)). The open decisions listed for a phase are resolved before or during that phase. Each resolution is recorded as an ADR or in the document that owns the topic ([decisions/README.md](../../decisions/README.md#open-decisions)).

`architecture.md` does not prescribe this phase order. It was proposed with this documentation and agreed on 2026-12-01.

## Scope

### Included

From the V1 architecture (§12):

- Multiple independently deployable Edge applications.
- Simulated continuous acquisition and local anomaly detection.
- Bounded in-memory queues between Acquisition, Processing, and Publishing.
- Kafka as the transport between Edge and Central.
- Validation and PostgreSQL persistence in Central.
- Idempotent event handling, and acknowledgement of Kafka offsets in a safe order.
- Retry and dead-letter handling.
- An independent Demo UI with runtime controls, metrics, and failure injection.
- A Docker Compose deployment on a single VPS, with independently deployable application containers (§12, deployment evolution).

### Excluded

| Excluded from V1 | § |
|---|---|
| Durable Edge storage and offline operation (V2) | §4.6, §11.2, §12 |
| Automatic adaptive load management, and event shedding based on severity | §4.7, §11.2 |
| High availability for the Kafka broker and the database | §6.8, §11.2 |
| Exactly-once processing across Kafka and PostgreSQL | §6.5, §11.2 |
| Isolated environments per visitor | §9.3 |
| A dedicated Prometheus and Grafana deployment | §8.1 |
| Episode aggregation, deduplication of consecutive anomalies, FFT, machine learning, and complex signal processing | §4.1 |
| An Inbox table | §6.3 |
| The DLT replay and inspection workflow, which the source says can be added later | §5.3; [OD-07](../../decisions/README.md#open-decisions) |

## Phases

| Phase | Goal | Status |
|---|---|---|
| [Phase 1: Build foundation](phase-1-build-foundation.md) | Gradle multi-project build, bootable applications, module verification, CI build, and local infrastructure | In progress |
| [Phase 2: Contracts and minimal end-to-end path](phase-2-contracts-and-end-to-end-path.md) | Contracts with a schema version, and one event moving from Edge through Kafka into PostgreSQL | Not started |
| [Phase 3: Edge pipeline](phase-3-edge-pipeline.md) | Simulation, bounded queues, workers, the hand-off, ownership until Kafka confirms, and the configuration API | Not started |
| [Phase 4: Central ingestion](phase-4-central-ingestion.md) | Validation, idempotent persistence, acknowledgement after commit, retries and DLT, and controls | Not started |
| [Phase 5: DemoEvents and Demo UI](phase-5-demo-events-and-demo-ui.md) | DemoEvents, projection, health polling, SSE dashboard, activity log, and controls | Not started |
| [Phase 6: Failure demonstrations](phase-6-failure-demonstrations.md) | Every scenario in §10 can be demonstrated and observed | Not started |
| [Phase 7: Deployment and delivery](phase-7-deployment-and-delivery.md) | Images, Compose deployment, delivery to the VPS, and HTTPS | Not started |

## Risks and decisions

- **Assumptions:** the phase order was derived from the documentation, because `architecture.md` does not state one.
- **Risks** (as the source states them):
  - More workers do not guarantee linear gains in throughput (§4.3).
  - Buffer capacities cannot simply be added up to give a guaranteed outage duration (§4.4).
  - Edge queues are volatile, so a process or machine failure loses work that has not been published (§11.2).
  - Visitors share one environment and may affect each other's state (§9.3).
  - The contract's compatibility rules should be documented before the message format becomes difficult to change (§5.4).
- **Open decisions:** each phase lists the ones it needs. The full list is in [decisions/README.md](../../decisions/README.md#open-decisions). The security model is decided in [ADR-032](../../decisions/ADR-032-security-model-for-the-public-demo.md) and is applied before anything is exposed publicly.
