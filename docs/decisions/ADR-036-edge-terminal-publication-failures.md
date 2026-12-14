# ADR-036: Edge terminal publication failures

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Resolves [OD-21](README.md#resolved-decisions); decided on 2026-12-14. Background: `architecture.md` §4.4, §4.6, §11.1

## Context

Publishing owns each event until Kafka confirms it, or until a terminal failure is explicitly reported (§4.6; [ADR-014](ADR-014-publishing-owns-events-until-confirmed.md)). `architecture.md` does not say what counts as a terminal failure, what happens to the event, or how the failure is reported. V1 has no durable store at Edge, so an event that Publishing gives up cannot be kept anywhere ([ADR-011](ADR-011-bounded-queues-blocking-backpressure.md)).

## Decision drivers

- Do not silently discard monitoring data (§1.2, principle 3).
- A Kafka outage must produce backpressure, not loss: that is what the V1 demonstrations show ([FR-030](../requirements/functional-requirements.md#failure-demonstrations)).
- Use the same rule as Central ([ADR-035](ADR-035-central-failure-classification-and-retry.md)), so the whole pipeline classifies failures the same way.

## Options considered

### Option 1: Give up after a number of attempts or a time limit

- Benefits: the pipeline keeps moving during a long outage.
- Costs and risks: a Kafka outage discards events, which removes the backpressure the demonstrations rely on.

### Option 2: Give up only when retrying the event itself cannot succeed

- Benefits: an outage causes backpressure and no loss; only a record that can never be sent is abandoned.
- Costs and risks: the pipeline stays blocked for as long as Kafka is unreachable or misconfigured.

## Decision

Option 2.

- **Terminal failures** are failures caused by the event itself, so that sending it again cannot succeed: the event cannot be serialized, or Kafka rejects the record as too large.
- **Every other failure is retried without an attempt limit**, including the broker being unreachable, timeouts, and authorization errors. These affect every event, not one. When a send fails, Publishing sends the same event again, with the same `eventId`, after a capped backoff; the producer's own retries and delivery timeout bound each attempt ([OD-05](README.md#open-decisions)). While this lasts, the queues fill and backpressure reaches Acquisition ([ADR-011](ADR-011-bounded-queues-blocking-backpressure.md)).
- **On a terminal failure**, Publishing gives up ownership of the event and reports the failure in three ways:
  - an ERROR log entry that contains the whole event;
  - a counter metric of terminal publication failures, named under [OD-08](README.md#open-decisions);
  - a DemoEvent saying that publication of the event failed permanently.

Retrying without an attempt limit departs from the standards' guidance to limit retry attempts, and is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).

## Consequences

### Positive

- A Kafka outage never discards an event while the Edge process is alive.
- A terminal failure is visible in the log, the metrics, and the Demo UI's activity log.

### Negative or trade-offs

- A terminal failure loses the event, apart from its copy in the log. V2's durable store is the place to keep it ([roadmap](../implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation)).
- Misconfigured Kafka credentials or ACLs stop the pipeline instead of failing fast; the Edge's Kafka health shows the cause.

## Follow-up

- [ ] Retry, backoff, timeout, and in-flight settings ([OD-05](README.md#open-decisions)).
- [ ] The metric name ([OD-08](README.md#open-decisions)).
- [ ] The DemoEvent type for a terminal failure ([Phase 5](../implementation/v1-reliable-event-pipeline/phase-5-demo-events-and-demo-ui.md)).
