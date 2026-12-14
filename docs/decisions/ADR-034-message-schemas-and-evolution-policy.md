# ADR-034: MonitoringEvent and DemoEvent schemas, and the schema-evolution policy

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Resolves [OD-02](README.md#resolved-decisions); decided on 2026-12-14. Background: `architecture.md` §5.1, §5.2, §5.4

## Context

`architecture.md` proposes the MonitoringEvent fields (§5.1) and gives examples of DemoEvents (§5.2), but leaves the exact field names and the evolution policy open (§13). It lists `receivedAt` among the fields of the event that Edge publishes, yet says Central assigns it (§5.1). Contracts should carry an explicit schema version, and their compatibility rules should be documented before the format becomes difficult to change (§5.4; [NFR-020](../requirements/non-functional-requirements.md)). Messages are JSON ([ADR-033](ADR-033-json-message-serialization.md)).

## Decision drivers

- Fields that one application cannot know should not be in the message it sends.
- Keep the V1 contracts minimal; optional fields can be added later without breaking anything.
- Make the compatibility rules explicit, so that a change to a contract is either safe or deliberately versioned.

## Options considered

### Option 1: `receivedAt` in the message, left empty by Edge

- Benefits: the message and the stored record have the same fields.
- Costs and risks: Edge publishes a field it can never fill, and Central would overwrite a value from the message.

### Option 2: `receivedAt` only in Central's stored record

- Benefits: each application owns the fields it can set; the contract describes only what Edge knows.
- Costs and risks: the stored record has one field that the message does not.

## Decision

Option 2, with the schemas and policy below.

**MonitoringEvent**, schema version 1. All fields are required.

| Field | Type | Meaning |
|---|---|---|
| `eventId` | UUID string | Unique identifier and idempotency key, set once when the problem is detected ([ADR-014](ADR-014-publishing-owns-events-until-confirmed.md)) |
| `edgeId` | String | Identity of the Edge that detected the problem |
| `eventType` | Enum name | What happened, such as `HIGH_LEVEL` ([ADR-028](ADR-028-event-type-and-severity-enums.md)) |
| `severity` | Enum name | How important it is: `WARNING` or `CRITICAL` |
| `occurredAt` | ISO-8601 UTC timestamp | When Edge detected the problem |
| `metric` | Enum name | The measured quantity, such as `SPL` ([ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md)) |
| `value` | Decimal number | The measured value, in `unit` |
| `unit` | String | The metric's fixed unit, such as `dB` |
| `threshold` | Decimal number | The threshold of the severity level reached, in `unit` |
| `schemaVersion` | Integer | `1` |

- **`receivedAt` is not part of the message.** Central records when it first stored the event in its own `received_at` column. Because the insert ignores duplicates ([ADR-019](ADR-019-at-least-once-idempotent-persistence.md)), a redelivered message keeps the first value.
- **`correlationId` is not part of V1.** No V1 operation needs it. If tracing is added, its context travels in Kafka headers, not in the payload.

**DemoEvent**, schema version 1. All fields are required except `details`.

| Field | Type | Meaning |
|---|---|---|
| `eventId` | UUID string | Unique identifier |
| `source` | Enum name | The application that emitted it: `EDGE` or `CENTRAL` |
| `sourceId` | String | The instance that emitted it: the `edgeId` for an Edge, the instance name for Central |
| `type` | Enum name | What happened, such as an Edge starting or Kafka connectivity being lost; the values are defined with the DemoEvents themselves |
| `occurredAt` | ISO-8601 UTC timestamp | When it happened |
| `message` | String | A short readable description for the activity log |
| `details` | Map of string to string | Optional extra values, such as an old and a new setting |
| `schemaVersion` | Integer | `1` |

**Evolution policy.**

- Every message carries its contract's `schemaVersion`.
- Consumers ignore fields they do not know.
- Adding an optional field is compatible and keeps the version.
- Any other change is breaking and increases `schemaVersion`: removing or renaming a field, changing its type or meaning, making a field required, or adding a field that is required.
- Adding a value to a MonitoringEvent enum is breaking, because Central rejects values it does not know ([ADR-028](ADR-028-event-type-and-severity-enums.md)).
- Adding a DemoEvent `type` is compatible: the Demo UI shows an unknown type with its `message` text instead of rejecting it.
- When a version changes, the consumer is deployed first and accepts both the old and the new version until no producer sends the old one.
- Central treats a MonitoringEvent with a `schemaVersion` it does not support as permanently invalid ([ADR-035](ADR-035-central-failure-classification-and-retry.md)).

## Consequences

### Positive

- The contracts contain only what their producers know, and the stored `received_at` has a single owner.
- Whether a change is safe follows from a short list of rules, and [NFR-020](../requirements/non-functional-requirements.md) is met before any message is published.

### Negative or trade-offs

- The Demo UI must deserialize DemoEvent types tolerantly, mapping an unknown value to a generic one instead of failing.
- Supporting two MonitoringEvent versions at once in Central costs extra code whenever a breaking change is made.

## Follow-up

- [ ] Define the DemoEvent types when the DemoEvents are designed ([Phase 5](../implementation/v1-reliable-event-pipeline/phase-5-demo-events-and-demo-ui.md)).
