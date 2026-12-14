# Contracts and messaging

This document describes the message contracts that REMP's applications exchange, the Kafka topics that carry them, and the Kafka broker topology. `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## The `contracts` project

`contracts` holds only the types that independently deployable applications exchange: `MonitoringEvent`, `DemoEvent`, their enums and value objects, and the schema-version information they require. It is not a general-purpose shared library ([ADR-005](../decisions/ADR-005-contracts-project-scope.md); [NFR-017](../requirements/non-functional-requirements.md)).

## MonitoringEvent

A `MonitoringEvent` represents a detected industrial problem. Edge publishes it to Central through Kafka (§5.1).

Fields of schema version 1, all required ([ADR-034](../decisions/ADR-034-message-schemas-and-evolution-policy.md)):

| Field | Type | Purpose |
|---|---|---|
| `eventId` | UUID string | Unique identifier and idempotency key |
| `edgeId` | String | Identity of the originating Edge |
| `eventType` | Enum name | Nature of the detected problem, such as `HIGH_LEVEL` |
| `severity` | Enum name | Importance: `WARNING` or `CRITICAL` |
| `occurredAt` | ISO-8601 UTC timestamp | When Edge detected the problem |
| `metric` | Enum name | Measured quantity, such as `SPL` |
| `value` | Decimal number | Measurement value, in `unit` |
| `unit` | String | The metric's fixed unit, such as `dB` |
| `threshold` | Decimal number | Threshold of the severity level reached, in `unit` |
| `schemaVersion` | Integer | Contract version: `1` |

Two fields proposed in §5.1 are not part of the message ([ADR-034](../decisions/ADR-034-message-schemas-and-evolution-policy.md)):

- `receivedAt` is assigned by Central, so only Central's stored record has it, as `received_at`. A redelivered message keeps the first value.
- `correlationId` is not needed in V1. If tracing is added, its context travels in Kafka headers.

Event type and severity are separate concepts: the event type describes what happened, and the severity describes how important it is (§5.1). Both are enums in `contracts`, and Central rejects values outside them ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md)). V1 has one event type, `HIGH_LEVEL`, and two severities, `WARNING` and `CRITICAL`, which come from the severity thresholds. The metric is `SPL`, in `dB`, and `threshold` is the threshold of the severity level reached ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)).

`eventId` is set once, when the problem event is created, and does not change when publication is retried ([ADR-014](../decisions/ADR-014-publishing-owns-events-until-confirmed.md)). Messages are keyed by `edgeId` ([ADR-007](../decisions/ADR-007-kafka-edge-to-central-transport.md)).

**Open:** whether ordering per Edge is required ([OD-18](../decisions/README.md#open-decisions)).

## DemoEvent

A `DemoEvent` tells the Demo UI about meaningful system activity or state transitions ([ADR-009](../decisions/ADR-009-separate-demo-events.md)).

Fields of schema version 1, all required except `details` ([ADR-034](../decisions/ADR-034-message-schemas-and-evolution-policy.md)):

| Field | Type | Purpose |
|---|---|---|
| `eventId` | UUID string | Unique identifier |
| `source` | Enum name | Emitting application: `EDGE` or `CENTRAL` |
| `sourceId` | String | Emitting instance: the `edgeId` for an Edge, the instance name for Central |
| `type` | Enum name | What happened |
| `occurredAt` | ISO-8601 UTC timestamp | When it happened |
| `message` | String | Short readable description for the activity log |
| `details` | Map of string to string | Optional extra values |
| `schemaVersion` | Integer | Contract version: `1` |

**Proposed** examples of DemoEvent types (§5.2):

- Edge started or stopped.
- Acquisition configuration changed.
- Kafka connectivity lost or recovered.
- Central consumer stopped or restarted.
- Consumer lag crossed a meaningful threshold.
- Edge entered or left backpressure ([OD-29](../decisions/README.md#open-decisions)).

Edge also reports a terminal publication failure with a DemoEvent ([ADR-036](../decisions/ADR-036-edge-terminal-publication-failures.md)).

DemoEvents report significant system activity. They do not mirror the monitoring workload, and none is emitted per MonitoringEvent at high rates ([FR-027](../requirements/functional-requirements.md)).

**Open ([OD-23](../decisions/README.md#open-decisions)):** how DemoEvent publishing behaves while Kafka is unavailable.

## Kafka topics

The initial topics are listed below (§5.3; [ADR-007](../decisions/ADR-007-kafka-edge-to-central-transport.md)).

| Topic | Carries | Produced by | Consumed by | Partitions |
|---|---|---|---|---|
| `monitoring.events` | MonitoringEvents | Edge (Publishing) | Central (Ingestion), consumer group `central-ingestion` | Three (§6.5) |
| `monitoring.events.dlt` | Messages that cannot be processed successfully under the permanent-error policy | Central (Ingestion) | Not specified; an inspection and replay workflow can be added later ([OD-07](../decisions/README.md#open-decisions)) | Not specified ([OD-33](../decisions/README.md#open-decisions)) |
| `demo.events` | DemoEvents | Edge, Central | Demo UI | Not specified ([OD-33](../decisions/README.md#open-decisions)) |

```mermaid
flowchart LR
    EP["Edge: Publishing"] -->|"MonitoringEvent"| T1[("monitoring.events")]
    T1 --> CI["Central: Ingestion"]
    CI -->|"permanently invalid messages"| T2[("monitoring.events.dlt")]
    E["Edge"] -->|"DemoEvent"| T3[("demo.events")]
    C["Central"] -->|"DemoEvent"| T3
    T3 --> UI["Demo UI"]
```

DemoEvents travel separately from MonitoringEvents, even though both may use the same Kafka cluster (§3).

Each application connects to Kafka as its own authenticated user, and ACLs allow it only the topics it needs ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)). The Edges connect through Toxiproxy, so that the Demo UI can cut and restore their connection for the failure demonstrations ([ADR-031](../decisions/ADR-031-failure-injection.md)).

## Schema evolution

Contracts carry an explicit schema version ([ADR-005](../decisions/ADR-005-contracts-project-scope.md); [NFR-020](../requirements/non-functional-requirements.md)).

**Serialization.** Messages are JSON, written and read with Jackson from the types in `contracts`. Spring Kafka's type headers are disabled: each topic carries one contract type, so no Java class name travels in a message. Timestamps are ISO-8601 strings in UTC, and enums are written as their names. V1 uses no schema registry ([ADR-033](../decisions/ADR-033-json-message-serialization.md)).

**Compatibility rules** ([ADR-034](../decisions/ADR-034-message-schemas-and-evolution-policy.md)):

- Every message carries its contract's `schemaVersion`.
- Consumers ignore fields they do not know.
- Adding an optional field is compatible and keeps the version.
- Any other change is breaking and increases `schemaVersion`: removing or renaming a field, changing its type or meaning, or making a field required.
- Adding a value to a MonitoringEvent enum is breaking, because Central rejects values it does not know. Adding a DemoEvent `type` is compatible, because the Demo UI shows an unknown type with its `message` text.
- When a version changes, the consumer is deployed first and accepts both versions until no producer sends the old one.
- Central sends a MonitoringEvent with an unsupported `schemaVersion` to the DLT ([ADR-035](../decisions/ADR-035-central-failure-classification-and-retry.md)).

## Broker topology

V1 uses a single Kafka broker ([ADR-008](../decisions/ADR-008-single-kafka-broker.md)). The goal is to demonstrate a complete outage of the Kafka dependency, along with the buffering and backpressure it causes at Edge. Broker-level high availability is not a goal (§6.8).

**Future:** a replicated Kafka deployment across several hosts can be considered in a later infrastructure phase (§6.8).
