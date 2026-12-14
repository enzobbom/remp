# ADR-016: Runtime configuration and control through the owning application's public API

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §3.1, §4.5, §6.9, §7.5

## Context

The Demo UI changes Edge configuration and triggers operations in Edge and Central (§4.5, §6.9, §7.5). Edge workers keep running while their configuration changes (§4.5).

## Decision drivers

- The Demo UI stays out of other applications' internals (§3.1; [ADR-002](ADR-002-independently-deployable-applications.md)).
- The caller needs to know whether a command succeeded or failed (§4.5).
- Runtime configuration updates must be thread-safe (§4.5).

## Options considered

### Option 1: The owning application's public API, which validates, applies, and acknowledges each command

- Benefits: The caller receives a success or failure acknowledgement (§4.5).
- Costs and risks: Not documented in the source.

### Option 2: The Demo UI reaches into internal modules or Kafka listener internals

- Benefits: Not documented in the source.
- Costs and risks: Rejected (§4.5, §6.9, §7.5).

### Option 3: Mutating several configuration fields independently while workers run

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. The source prefers replacing an immutable configuration object atomically (§4.5).

## Decision

- Edge exposes a public HTTP API for configuration and operational commands. The Demo UI uses this API instead of accessing Edge's internal modules (§4.5).
- Commands should validate their input and delegate to the appropriate module API through direct calls (§4.5).
- Runtime configuration updates must be thread-safe. Replacing an immutable configuration object atomically is preferred over mutating several fields independently (§4.5).
- Central should expose public control endpoints specific to the demonstration. Central implements and acknowledges its own control operations, and the Demo UI must not manipulate Kafka listener internals (§6.9).
- Controls must invoke explicit public APIs. They must not mutate internal state directly or bypass the owning application (§7.5).

The candidate endpoints and the ownership of each setting are in [Edge](../architecture/edge.md#runtime-configuration-and-control) and [Central](../architecture/central.md#runtime-controls).

## Consequences

### Positive

- The UI can show the configuration that Edge actually applied, instead of assuming that a requested change succeeded (§4.5).

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] Request and response schemas ([OD-01](README.md#open-decisions)).
- [ ] Which controls the initial UI exposes ([OD-11](README.md#open-decisions)).
- [ ] Naming of Central's consumption controls ([OD-30](README.md#open-decisions)).
- [x] Access control for the control APIs ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
