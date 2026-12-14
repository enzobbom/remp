# Phase 6: Failure demonstrations

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Make every failure scenario in §10 something you can trigger and watch. For each one, the UI should show the queue depths, rates, lag, health transitions, and activity events that the scenario involves ([FR-029](../../requirements/functional-requirements.md#failure-demonstrations) to FR-039). `§N.N` refers to a section of [`architecture.md`](../../../architecture.md).

## Affected components

| Component/file | Intended change |
|---|---|
| `edge/`, `central/`, `demo-ui/` | Edge fault commands for a duplicate and an invalid event, a Central crash-after-commit command, and the Demo UI controls for them and for Toxiproxy ([ADR-031](../../decisions/ADR-031-failure-injection.md)) |
| `infrastructure/` | Toxiproxy between the Edges and Kafka, with a Kafka listener that the Edges reach through it ([ADR-031](../../decisions/ADR-031-failure-injection.md)) |
| `system-tests/` (if introduced) | Add automated scenario tests, if tests that span applications justify a separate directory (§2.1) |

## Steps

- [ ] Evaluate Toxiproxy against the standards' [dependency criteria](../../../../engineering-standards/principles/dependencies.md#evaluation-criteria), then add it ([ADR-031](../../decisions/ADR-031-failure-injection.md)).
- [ ] Add the fault commands, available only when a demo setting enables them ([ADR-031](../../decisions/ADR-031-failure-injection.md), [NFR-035](../../requirements/non-functional-requirements.md)).
- [ ] Make each scenario possible to trigger, and check that the UI shows the signals it involves:
  - [ ] [FR-029](../../requirements/functional-requirements.md#failure-demonstrations) Central consumer stopped
  - [ ] FR-030 Kafka unavailable
  - [ ] FR-031 Kafka restored
  - [ ] FR-032 Processing slowed
  - [ ] FR-033 Processing capacity increased
  - [ ] FR-034 Acquisition rate reduced
  - [ ] FR-035 Central throughput limited
  - [ ] FR-036 Duplicate MonitoringEvent
  - [ ] FR-037 Invalid MonitoringEvent
  - [ ] FR-038 Central crash after the DB commit but before the offset commit
  - [ ] FR-039 Demo UI stopped
- [ ] Decide whether the tests that span applications justify a `system-tests/` directory (§2.1), and where the end-to-end tests live.
- [ ] Make the end-to-end tests runnable against a Compose stack started from given image tags, so the delivery pipeline can run them before deploying ([ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)).

## Testing and verification

- [ ] Focused tests: the failure-injection mechanisms themselves.
- [ ] Relevant integration tests: the scenarios that a single application can reproduce.
- [ ] Relevant end-to-end tests: run each scenario on the Compose deployment, and record what you observe against FR-029 to FR-039.
- [ ] Build, formatting, or static checks: the Gradle build passes.
- [ ] Documentation updated: record any behaviour that differs from §10.

## Completion report

Not started.
