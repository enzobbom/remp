# Phase 5: DemoEvents and Demo UI

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Make the system observable and controllable from the browser:

- Edge and Central emit DemoEvents.
- The Demo UI builds an in-memory projection from those events and polls the health of Edge and Central.
- The Demo UI serves the dashboard and the activity log over SSE, and forwards controls to the public APIs of the application that owns each one.

## Affected components

| Component/file | Intended change |
|---|---|
| `edge/`, `central/` | Emit DemoEvents to `demo.events` for significant activity only ([ADR-009](../../decisions/ADR-009-separate-demo-events.md)) |
| `demo-ui/` | Projection, health and status polling, lag from Kafka, SSE dashboard, activity log, controls, and event history ([ADR-021](../../decisions/ADR-021-demo-ui-technology.md), [ADR-022](../../decisions/ADR-022-demo-ui-independent-observer.md), [ADR-016](../../decisions/ADR-016-runtime-control-through-public-apis.md), [ADR-030](../../decisions/ADR-030-demo-ui-collects-dashboard-data.md)) |

## Steps

- [ ] Resolve [OD-23](../../decisions/README.md#open-decisions): how DemoEvent publishing behaves while Kafka is unavailable.
- [ ] Emit DemoEvents from Edge and Central for significant activity only ([FR-027](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-28](../../decisions/README.md#open-decisions): how the Demo UI addresses Edge instances.
- [ ] Build the Demo UI's in-memory projection from DemoEvents ([FR-016](../../requirements/functional-requirements.md)).
- [ ] Rebuild the projection on startup ([FR-018](../../requirements/functional-requirements.md)).
- [ ] Poll Edge and Central health over HTTP ([FR-019](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-27](../../decisions/README.md#open-decisions) (what a demo session is).
- [ ] Collect the dashboard data in the Demo UI's server, in a module separate from the Dashboard presentation layer: poll the status and health endpoints, read lag and Kafka health from Kafka, and compute rates ([ADR-030](../../decisions/ADR-030-demo-ui-collects-dashboard-data.md)).
- [ ] Build the SSE dashboard with the key metrics, counters, and rates ([FR-017](../../requirements/functional-requirements.md), [FR-020](../../requirements/functional-requirements.md), [FR-021](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-40](../../decisions/README.md#open-decisions): what the activity log uses as the source of a command's entry.
- [ ] Build the activity log ([FR-022](../../requirements/functional-requirements.md), [FR-023](../../requirements/functional-requirements.md)).
- [ ] Show the actual Edge configuration ([FR-024](../../requirements/functional-requirements.md)).
- [ ] Resolve [OD-11](../../decisions/README.md#open-decisions): which controls the initial UI shows.
- [ ] Add controls through the public APIs of the application that owns each one ([FR-015](../../requirements/functional-requirements.md), [FR-026](../../requirements/functional-requirements.md), [NFR-015](../../requirements/non-functional-requirements.md)).
- [ ] Resolve [OD-25](../../decisions/README.md#open-decisions) (the scope of the event history and its Central query API).
- [ ] If the event history is in scope for V1, build it ([FR-025](../../requirements/functional-requirements.md)).

## Testing and verification

- [ ] Focused tests: the projection updates correctly, no DemoEvent is emitted per MonitoringEvent, and a command appears in the activity log only after the target application confirms it ([FR-023](../../requirements/functional-requirements.md)).
- [ ] Relevant integration tests: health is still reported while Kafka is unavailable ([FR-019](../../requirements/functional-requirements.md)), and lag stays correct while Central's consumer is stopped ([ADR-030](../../decisions/ADR-030-demo-ui-collects-dashboard-data.md)).
- [ ] Relevant end-to-end tests: stopping the Demo UI does not affect Edge or Central ([NFR-013](../../requirements/non-functional-requirements.md)).
- [ ] Build, formatting, or static checks: the Gradle build and Spring Modulith verification pass.
- [ ] Documentation updated: record the resolved open decisions in [Demo UI](../../architecture/demo-ui.md) or as ADRs.

## Completion report

Not started.
