# ADR-033: JSON message serialization without a schema registry

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Resolves [OD-17](README.md#resolved-decisions); decided on 2026-12-14. Background: `architecture.md` §2.3, §5.4

## Context

Edge and Central exchange MonitoringEvents, and Edge and Central send DemoEvents to the Demo UI, all through Kafka ([ADR-007](ADR-007-kafka-edge-to-central-transport.md), [ADR-009](ADR-009-separate-demo-events.md)). `architecture.md` requires an explicit schema version (§5.4) but does not say how messages are serialized or whether a schema registry is used. Every producer and consumer is built in this monorepo from the same `contracts` project ([ADR-001](ADR-001-monorepo-gradle-multi-project.md), [ADR-005](ADR-005-contracts-project-scope.md)).

## Decision drivers

- Keep the setup simple: no infrastructure or tooling that V1 does not need.
- Messages should be easy to read in logs, Kafka tooling, and the DLT, because REMP is a demonstration.
- Messages are external contracts, so they must not depend on Java class names or other implementation details (§5.4).

## Options considered

### Option 1: JSON, without a schema registry

- Benefits: readable; supported directly by Spring Kafka and Jackson; no extra container or code generation.
- Costs and risks: nothing outside the code enforces the schema; compatibility depends on the rules in [ADR-034](ADR-034-message-schemas-and-evolution-policy.md) and on tests.

### Option 2: Avro or Protobuf, with a schema registry

- Benefits: the registry enforces compatibility, and the encoding is compact.
- Costs and risks: a registry container, schema files, and code generation. The benefit is small while every producer and consumer shares one `contracts` build.

## Decision

Option 1.

- Messages on `monitoring.events` and `demo.events` are JSON, written and read with Jackson from the types in `contracts`.
- Spring Kafka's type headers are disabled. Each topic carries exactly one contract type, and the consumer deserializes into that type, so no Java class name travels in a message.
- Timestamps are ISO-8601 strings in UTC, and enums are written as their names.
- V1 uses no schema registry. The schema version travels inside the message as `schemaVersion` ([ADR-034](ADR-034-message-schemas-and-evolution-policy.md)).
- When Central cannot deserialize a message, that is a permanent failure, and the message goes to the DLT ([ADR-035](ADR-035-central-failure-classification-and-retry.md)).

## Consequences

### Positive

- Messages, including those on the DLT, can be read without special tools.
- No extra container, schema files, or code generation.

### Negative or trade-offs

- JSON is larger and slower to parse than a binary format. At V1 rates this does not matter.
- Compatibility is checked by tests and review, not by a registry.

## Follow-up

- [ ] Revisit Avro or Protobuf with a schema registry if a producer or consumer outside this monorepo ever needs the contracts.
