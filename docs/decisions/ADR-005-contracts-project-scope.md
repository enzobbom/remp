# ADR-005: `contracts` holds only external message contracts

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.3, §5.4

## Context

Edge, Central, and the Demo UI exchange `MonitoringEvent` and `DemoEvent` messages (§2.3, §5). In V1 these types can be shared through a Gradle library (§5.4), and a shared library tends to attract code that is not a contract.

## Decision drivers

- Keep applications independently deployable (§1.2, principle 5).
- Treat messages as external contracts rather than shared in-process domain objects (§5.4).

## Options considered

### Option 1: A Gradle project restricted to message contracts

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

### Option 2: A general-purpose shared library

- Benefits: Not documented in the source.
- Costs and risks: Rejected; `contracts` "must not become a general-purpose shared library" (§2.3).

## Decision

- `contracts` contains only types exchanged between independently deployable applications: `MonitoringEvent`, `DemoEvent`, their enums and value objects, and the schema-version information those contracts require (§2.3).
- It must not contain Spring services, repositories, database entities, internal application events, or business logic (§2.3).
- Applications may depend on `contracts`, but should not depend on each other's implementation (§2.3).
- Contracts should carry an explicit schema version. Compatibility rules and schema-evolution practices should be documented before the message format becomes difficult to change (§5.4).
- V1 can use the shared Gradle contracts library while still treating the messages as external contracts (§5.4).

The contracts themselves are described in [Contracts and messaging](../architecture/contracts-and-messaging.md).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [x] Settle the field names and the schema-evolution policy ([ADR-034](ADR-034-message-schemas-and-evolution-policy.md)).
- [x] Event types and severities are enums in `contracts` ([ADR-028](ADR-028-event-type-and-severity-enums.md)).
- [x] Settle the serialization format and whether a schema registry is used: JSON, without a registry ([ADR-033](ADR-033-json-message-serialization.md)).
