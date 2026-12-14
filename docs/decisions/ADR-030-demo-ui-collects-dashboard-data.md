# ADR-030: The Demo UI collects the dashboard data itself

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** Resolves [OD-24](README.md#resolved-decisions); decided on 2026-12-01. Background: `architecture.md` §7.1–§7.3, §8.1–§8.4

## Context

The dashboard shows rates, queue depths and capacities, consumer lag, totals, and the health of Edge, Central, Kafka, and the database ([FR-020](../requirements/functional-requirements.md)). DemoEvents report only significant activity ([FR-027](../requirements/functional-requirements.md)), so they cannot supply these numbers. The browser talks only to the Demo UI, which forwards commands and pushes updates over SSE ([FR-015](../requirements/functional-requirements.md), [FR-017](../requirements/functional-requirements.md)). The Demo UI must not read Central's database ([NFR-015](../requirements/non-functional-requirements.md)), and consumer lag comes from consumer-group state ([NFR-026](../requirements/non-functional-requirements.md)). `architecture.md` did not say where the dashboard gets its data.

## Decision drivers

- Lag and Kafka health stay visible while Central is stopped or has crashed, which is when the failure demonstrations need them ([FR-029](../requirements/functional-requirements.md#failure-demonstrations), [FR-038](../requirements/functional-requirements.md#failure-demonstrations)).
- The dashboard updates in near real time.
- Start with the simplest design that works.

## Options considered

### Option 1: The Demo UI's server collects the data

- Benefits: no new application or container, and the data reaches browsers over the existing SSE stream.
- Costs and risks: collection lives in the Demo UI, so replacing the UI would mean moving it.

### Option 2: A separate collector service that the Demo UI reads from

- Benefits: collection stays independent of the UI, so the UI could be replaced without a larger refactor.
- Costs and risks: one more application to build, deploy, and secure, while the Demo UI is its only consumer.

### Option 3: Prometheus as the data source

- Benefits: standard tooling, with history and an easy path to Grafana.
- Costs and risks: a dedicated Prometheus deployment is not part of V1 ([ADR-023](ADR-023-observability-instrumentation.md)). It adds containers, its scrape interval delays a live dashboard, and health still has to be checked directly ([FR-019](../requirements/functional-requirements.md)).

## Decision

Option 1, to start simple. A separate collector (Option 2) can be reconsidered if the UI is ever replaced.

The Demo UI's server side collects the dashboard data and pushes it to browsers over SSE:

- **Status and health.** About once per second, it polls a status endpoint and the health endpoint of each Edge instance and of Central ([FR-019](../requirements/functional-requirements.md)). A status response is one snapshot of counters, queue depths and capacities, and operational state. §4.5 already proposes `GET /api/edge/status` for Edge.
- **Consumer lag and Kafka health.** It reads them directly from Kafka. Lag is the difference between the end offsets of `monitoring.events` and the offsets committed by `central-ingestion` ([NFR-026](../requirements/non-functional-requirements.md)).
- **Database health.** It comes from Central's health endpoint. The Demo UI never connects to the database ([NFR-015](../requirements/non-functional-requirements.md)).
- **Rates.** The Demo UI computes them from successive counter values ([FR-021](../requirements/functional-requirements.md)).
- **DemoEvents** still feed the activity log and the projection of state transitions ([FR-016](../requirements/functional-requirements.md)).

## Consequences

### Positive

- Lag and Kafka health stay accurate whatever state Central is in.
- V1 needs no extra application or infrastructure.
- The metrics stay ready for a later Prometheus deployment ([NFR-024](../requirements/non-functional-requirements.md)), and adding one would not change what the browser receives.

### Negative or trade-offs

- Collection lives in the Demo UI. Replacing the UI would mean moving it, or introducing a separate collector at that point.
- Edge and Central each need a status endpoint, and the Demo UI needs read access to consumer-group offsets in Kafka ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
- Polling adds a steady stream of requests that grows with the number of Edge instances.

## Follow-up

- [ ] Keep the collection in a Demo UI module separate from the Dashboard presentation layer, so that moving it into its own service later stays a small change ([Phase 5](../implementation/v1-reliable-event-pipeline/phase-5-demo-events-and-demo-ui.md)).
- [ ] Schemas of the status endpoints ([OD-01](README.md#open-decisions)), and the exact polling interval and rate windows ([OD-08](README.md#open-decisions)).
- [ ] How the Demo UI finds the Edge instances it polls ([OD-28](README.md#open-decisions)).
