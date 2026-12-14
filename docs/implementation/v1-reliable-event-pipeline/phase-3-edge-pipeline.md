# Phase 3: Edge pipeline

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Build the complete Edge pipeline: simulated acquisition, bounded queues, workers, the hand-off to Publishing, publication with ownership until confirmation, and the runtime configuration API. When this phase is done, Edge shows backpressure under load and during a Kafka outage, and no work is intentionally dropped.

## Affected components

| Component/file | Intended change |
|---|---|
| `edge/` Acquisition | Generate one value per chunk at the configured rate, relative to the severity thresholds, and fill the bounded measurement queue ([ADR-010](../../decisions/ADR-010-simulated-acquisition.md), [ADR-011](../../decisions/ADR-011-bounded-queues-blocking-backpressure.md), [ADR-029](../../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)) |
| `edge/` Processing | Compare values with the severity thresholds using bounded workers, and publish `ProblemDetected` with the resulting severity ([ADR-012](../../decisions/ADR-012-processing-to-publishing-hand-off.md), [ADR-013](../../decisions/ADR-013-bounded-worker-pools.md), [ADR-029](../../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)) |
| `edge/` Publishing | Listener hand-off, bounded Publishing queue, workers, ownership until confirmation, retries ([ADR-012](../../decisions/ADR-012-processing-to-publishing-hand-off.md), [ADR-014](../../decisions/ADR-014-publishing-owns-events-until-confirmed.md)) |
| `edge/` public API | Configuration and operational commands ([ADR-016](../../decisions/ADR-016-runtime-control-through-public-apis.md)) |
| `edge/` observability | Health and metrics ([ADR-023](../../decisions/ADR-023-observability-instrumentation.md)) |

## Steps

- [ ] Resolve the simulation and detection decisions:
  - [OD-10](../../decisions/README.md#open-decisions): anomaly generation approach.
  - [OD-04](../../decisions/README.md#open-decisions): the default share of each severity level.
  - [OD-34](../../decisions/README.md#open-decisions): artificial delay.
- [ ] Design how Acquisition reads the thresholds that Processing owns without creating a module cycle ([ADR-029](../../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)).
- [ ] Acquisition generates one value per chunk at `chunkRate`, relative to the current thresholds, using `anomalyProbability` and the share for each severity level ([FR-001](../../requirements/functional-requirements.md), [FR-002](../../requirements/functional-requirements.md), [FR-041](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-04](../../decisions/README.md#open-decisions) (queue capacities and worker defaults). Then add the bounded measurement queue, with Acquisition blocking when it is full ([NFR-001](../../requirements/non-functional-requirements.md), [NFR-002](../../requirements/non-functional-requirements.md)).
- [ ] Processing workers compare each measurement with the severity thresholds, using a bounded number of platform threads, and publish `ProblemDetected` with the resulting severity ([FR-003](../../requirements/functional-requirements.md), [FR-004](../../requirements/functional-requirements.md), [FR-040](../../requirements/functional-requirements.md)).
- [ ] The Publishing listener hands events off into the bounded Publishing queue, and dedicated workers send them to Kafka ([FR-006](../../requirements/functional-requirements.md), [NFR-018](../../requirements/non-functional-requirements.md)).
- [ ] Resolve the publication decisions:
  - [OD-05](../../decisions/README.md#open-decisions): retry, timeout, and in-flight settings.
  - [OD-18](../../decisions/README.md#open-decisions): ordering.
- [ ] Implement ownership until Kafka confirms, with a stable `eventId`, retries without an attempt limit, and reporting of terminal failures ([NFR-004](../../requirements/non-functional-requirements.md) to [NFR-006](../../requirements/non-functional-requirements.md), [ADR-036](../../decisions/ADR-036-edge-terminal-publication-failures.md)).
- [ ] Resolve the API decisions:
  - [OD-01](../../decisions/README.md#open-decisions): the Edge request and response schemas.
  - [OD-22](../../decisions/README.md#open-decisions): what `stop` does with queued work.
- [ ] Implement the runtime configuration API, with validation, acknowledgements, and atomic replacement of the configuration ([FR-007](../../requirements/functional-requirements.md) to [FR-009](../../requirements/functional-requirements.md), [NFR-021](../../requirements/non-functional-requirements.md)).
- [ ] Resolve the observability decisions:
  - [OD-08](../../decisions/README.md#open-decisions): Edge metric names.
  - [OD-29](../../decisions/README.md#open-decisions): operational states.
- [ ] Add Edge health and metrics, and the status endpoint that the Demo UI polls ([NFR-022](../../requirements/non-functional-requirements.md), [NFR-025](../../requirements/non-functional-requirements.md), [ADR-030](../../decisions/ADR-030-demo-ui-collects-dashboard-data.md)).

## Testing and verification

- [ ] Focused tests: the simulation's shares, threshold detection and severity assignment, validation of the configuration (thresholds that increase from level to level, shares that add up to 100%), and thread-safe updates to the configuration ([NFR-021](../../requirements/non-functional-requirements.md)).
- [ ] Relevant integration tests, using Kafka in Testcontainers:
  - full queues block their producers and do not intentionally drop work ([NFR-002](../../requirements/non-functional-requirements.md), [NFR-003](../../requirements/non-functional-requirements.md))
  - Publishing keeps an event until Kafka confirms it
  - retries keep the same `eventId`
  - a Kafka outage propagates backpressure up to Acquisition
- [ ] Relevant end-to-end tests: none in this phase.
- [ ] Build, formatting, or static checks: Spring Modulith verification shows that Processing has no dependency on Kafka or on `contracts` ([NFR-018](../../requirements/non-functional-requirements.md)).
- [ ] Documentation updated: record the resolved open decisions in [Edge](../../architecture/edge.md) or as ADRs.

## Completion report

Not started.
